package xyz.hlovet.portal.prototype

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.SystemClock
import android.provider.MediaStore
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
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
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.regex.Pattern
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

            // 系统最近文件会聚合多个来源，直接到 Downloads 选取这次生成的 PNG。
            val name = "android-qa-$caseId.png"
            createImageInDownloads(context, name)
            val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
            val pickerPackage = Pattern.compile("com\\.(?:google\\.)?android\\.documentsui")
            tap("anonymous-topic-pick-files")
            val roots = By.pkg(pickerPackage).desc(Pattern.compile("Show roots|显示根目录"))
            clickPickerControl(device, roots, "侧栏按钮")
            val downloads = By.pkg(pickerPackage).text(Pattern.compile("Downloads|下载"))
            clickPickerControl(device, downloads, "Downloads 目录")
            val document = By.pkg(pickerPackage).text(name)
            clickPickerControl(device, document, name, longPress = true)
            // 长按进入多选模式，从系统确认入口把 URI 交回 Android 发言区。
            val confirm = By.pkg(pickerPackage).res(Pattern.compile(".*/action_menu_(select|open)"))
            clickPickerControl(device, confirm, "确认选取")
            waitFor(hasText(name))
            // 站点要求同一访客的连续发言留出间隔，选取文件期间可与等待重叠。
            SystemClock.sleep((6_300 - (SystemClock.elapsedRealtime() - messageSeenAt)).coerceAtLeast(0))
            tap("anonymous-topic-send")
            val image = hasContentDescription(name)
            val thumbnail = image and hasAnyAncestor(dialog)
            waitFor(thumbnail)
            val attachment = NativeAnonymousTopicApi.get(context, id).messages.flatMap { it.attachments }.single { it.originalName == name }
            assertEquals("image/png", attachment.mimeType)
            compose.onNode(thumbnail and hasClickAction()).performSemanticsAction(SemanticsActions.OnClick) { assertTrue(it()) }
            // 预览图片已有独立 testTag，直接按图片节点断言，避免跨 Dialog 根节点筛选祖先。
            val previewClose = hasContentDescription("关闭图片预览") or hasContentDescription("Close image preview")
            waitFor(previewClose)
            compose.onNode(previewClose).assertIsDisplayed()
            val previewImage = hasTestTag("native-chat-image-preview-${attachment.id}")
            val previewFailure = hasText("图片加载失败，请检查网络后重试。") or
                hasText("Image loading failed. Check your connection and try again.")
            // 图片下载最多等待 60 秒，测试需等到成功图片或明确失败文案再判断结果。
            compose.waitUntil(65_000) {
                val imageReady = compose.onAllNodes(previewImage, useUnmergedTree = true)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
                val imageFailed = compose.onAllNodes(previewFailure, useUnmergedTree = true)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
                imageReady || imageFailed
            }
            if (compose.onAllNodes(previewFailure, useUnmergedTree = true)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
            ) {
                error("生产匿名附件预览已显示加载失败状态，attachmentId=${attachment.id}, downloadPath=${attachment.downloadUrl.substringBefore('?')}")
            }
            compose.onNode(previewImage).assertIsDisplayed()
            val original = requireNotNull(
                NativeOfflineCache.loadCachedMediaFile(context, attachment.downloadUrl, NativeOfflineOwner.PUBLIC),
            )
            val decoded = requireNotNull(BitmapFactory.decodeFile(original.absolutePath))
            assertEquals(32, decoded.width)
            assertEquals(32, decoded.height)
            decoded.recycle()
            device.pressBack()

            // 点赞只作用于本场景新发的消息，核对生产计数随页面提交变化。
            tap("anonymous-message-like-${serverMessage.id}")
            waitFor(hasTestTag("anonymous-message-like-${serverMessage.id}") and hasAnyDescendant(hasText("1")))
            assertEquals(1, NativeAnonymousTopicApi.get(context, id).messages.single { it.id == serverMessage.id }.likeCount)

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

    /**
     * 在 device 的系统选择器内操作 selector 对应的控件。
     * @param device 当前真实系统窗口所在设备。
     * @param selector 限定系统包名和目标控件的查找条件。
     * @param label 控件在此步骤的用途，用于失败定位。
     * @param longPress 为 true 时长按条目启动多选，否则单击。
     */
    private fun clickPickerControl(device: UiDevice, selector: BySelector, label: String, longPress: Boolean = false) {
        // 来源侧栏打开时系统会重新创建节点，旧节点失效时重新查找同一控件。
        val deadline = SystemClock.uptimeMillis() + 20_000
        while (SystemClock.uptimeMillis() < deadline) {
            val node = device.wait(Until.findObject(selector), 1_000) ?: continue
            try {
                if (longPress) node.longClick() else node.click()
                return
            } catch (_: StaleObjectException) {
                SystemClock.sleep(250)
            }
        }
        error("系统文件选择器无法操作 $label，当前前台为 ${device.currentPackageName}")
    }

    /**
     * 新增测试所用 PNG，供 Android 系统文件选择器读取，保留系统文件和测试话题作为证据。
     * @param context 隔离测试包的上下文。
     * @param name 本次运行专属的文件名。
     */
    private fun createImageInDownloads(context: Context, name: String) {
        // 生成最小 PNG，避免依赖联网下载和模拟器预置媒体。
        val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.CYAN) }
        val bytes = ByteArrayOutputStream().use { output ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
            output.toByteArray()
        }
        bitmap.recycle()
        // 先写入完整文件再设为可见，选择器不会读到不完整的图片。
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = checkNotNull(resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values))
        checkNotNull(resolver.openOutputStream(uri)).use { it.write(bytes) }
        check(resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null) == 1)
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
