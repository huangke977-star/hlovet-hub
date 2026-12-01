package xyz.hlovet.portal.prototype

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.SystemClock
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import java.io.ByteArrayOutputStream
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 从真实应用入口验收生产匿名话题操作，每次使用单独标记并保留本轮测试数据。 */
@RunWith(AndroidJUnit4::class)
class NativeProductionAnonymousTopicDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    /** 创建并验证单个话题的发言、附件、身份恢复、关闭及重新开放。 */
    @Test
    fun anonymousTopicLifecycleOnProduction() {
        // 本轮必须使用全新隔离包名和一次性场景编号，避免覆盖设备上已有 QA 包的数据。
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val arguments = InstrumentationRegistry.getArguments()
        val caseId = arguments.getString("productionAnonymousCase").orEmpty()
        val expectedPackage = arguments.getString("productionAnonymousPackage").orEmpty()
        assumeTrue(
            BuildConfig.API_BASE_URL == "https://5200918.xyz/api" &&
                BuildConfig.PORTAL_BASE_URL == "https://5200918.xyz" &&
                expectedPackage.matches(Regex("xyz\\.hlovet\\.portal\\.productionqa\\.run[A-Za-z0-9]{8,20}")) &&
                context.packageName == expectedPackage &&
                caseId.matches(Regex("[A-Za-z0-9-]{8,24}")),
        )
        val title = "Android QA $caseId"
        val nickname = "Android QA"
        val password = UUID.randomUUID().toString()
        check(NativeAnonymousTopicApi.list(context, query = title).items.none { it.title == title }) {
            "The production scenario already exists: $caseId"
        }
        val intent = Intent(context, MainActivity::class.java).setAction(Intent.ACTION_VIEW)
            .setData(Uri.parse("${BuildConfig.PORTAL_BASE_URL}/voices"))
        ActivityScenario.launch<MainActivity>(intent).use {
            // 从真实页面发起创建，再按唯一标题回读服务器记录，确认当前弹窗对应新话题。
            tap("anonymous-topic-create-fab")
            compose.onNodeWithTag("anonymous-topic-create-title").performTextReplacement(title)
            compose.onNodeWithTag("anonymous-topic-create-nickname").performTextReplacement(nickname)
            compose.onNodeWithTag("anonymous-topic-create-password").performTextReplacement(password)
            tap("anonymous-topic-create-submit")
            compose.waitUntil(20_000) {
                compose.onAllNodes(hasTestTag("anonymous-topic-create-submit")).fetchSemanticsNodes(atLeastOneRootRequired = false).isEmpty()
            }
            val id = NativeAnonymousTopicApi.list(context, query = title).items.single { it.title == title }.id
            val dialog = hasTestTag("anonymous-topic-dialog-$id")
            waitFor(dialog)
            assertTrue(NativeAnonymousTopicApi.readIdentity(context, id)?.isCreator == true)

            // 发言从 Android 输入框提交，等到消息进入详情后按服务端记录核对正文与归属。
            val body = "Android QA message $caseId"
            compose.onNodeWithTag("anonymous-topic-message-input").performTextReplacement(body)
            tap("anonymous-topic-send")
            waitFor(hasText(body) and !hasTestTag("anonymous-topic-message-input"))
            val serverMessage = NativeAnonymousTopicApi.get(context, id).messages.single { it.body == body }
            assertEquals(nickname, serverMessage.nickname)
            waitFor(hasTestTag("anonymous-message-${serverMessage.id}"))
            val messageSeenAt = SystemClock.elapsedRealtime()

            // 回到当前话题的身份表单，通过密码实际恢复创建者身份。
            tap("anonymous-topic-identity-open")
            compose.onNodeWithTag("anonymous-identity-password").performTextReplacement(password)
            tap("anonymous-identity-submit")
            compose.waitUntil(20_000) {
                compose.onAllNodes(hasTestTag("anonymous-identity-submit")).fetchSemanticsNodes(atLeastOneRootRequired = false).isEmpty()
            }
            assertTrue(NativeAnonymousTopicApi.readIdentity(context, id)?.isCreator == true)

            // 当前访客有发言间隔。用真实 multipart API 追加一张小图，核对页面加载原图的行为。
            SystemClock.sleep((6_300 - (SystemClock.elapsedRealtime() - messageSeenAt)).coerceAtLeast(0))
            val name = "android-qa-$caseId.png"
            val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.CYAN) }
            val png = ByteArrayOutputStream().use { stream ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream))
                stream.toByteArray()
            }
            val identity = checkNotNull(NativeAnonymousTopicApi.readIdentity(context, id))
            val sent = NativeAnonymousTopicApi.sendMessage(context, id, "", identity.identityToken, listOf(NativeUploadFile(name, "image/png", png)))
            assertEquals(name, sent.attachments.single().originalName)
            val image = hasContentDescription(name)
            val thumbnail = image and hasAnyAncestor(dialog)
            waitFor(thumbnail)
            compose.onNode(thumbnail and hasClickAction()).performSemanticsAction(SemanticsActions.OnClick) { assertTrue(it()) }
            waitFor(image and !hasAnyAncestor(dialog))
            compose.onNode(image and !hasAnyAncestor(dialog), useUnmergedTree = true).assertIsDisplayed()
            UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).pressBack()

            // 关闭、重开再关闭本次创建的话题，确认页面发言权限与服务端状态同步。
            val input = hasTestTag("anonymous-topic-message-input")
            val status = hasTestTag("anonymous-topic-status")
            tap("anonymous-topic-status")
            waitFor(status and isEnabled())
            waitFor(input and isNotEnabled())
            assertEquals("closed", NativeAnonymousTopicApi.get(context, id).summary.status)
            tap("anonymous-topic-status")
            waitFor(status and isEnabled())
            waitFor(input and isEnabled())
            assertEquals("active", NativeAnonymousTopicApi.get(context, id).summary.status)
            tap("anonymous-topic-status")
            waitFor(status and isEnabled())
            waitFor(input and isNotEnabled())
            val closed = NativeAnonymousTopicApi.get(context, id)
            assertEquals("closed", closed.summary.status)
            assertFalse(closed.summary.isHidden)
        }
    }

    /** 等待 matcher 对应的交互节点在真实页面出现。 */
    private fun waitFor(matcher: SemanticsMatcher) {
        // 后端请求和页面重组独立完成，用节点条件等待效果，超时保留失败。
        compose.waitUntil(22_000) {
            compose.onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        }
    }

    /** 等待 tag 入口启用再执行一次点击，生产写入由应用正常回调发起。 */
    private fun tap(tag: String) {
        // 不对已经点击的按钮自动重试，避免回包慢时重复提交真实数据。
        waitFor(hasTestTag(tag) and isEnabled())
        compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick) { assertTrue(it()) }
    }
}
