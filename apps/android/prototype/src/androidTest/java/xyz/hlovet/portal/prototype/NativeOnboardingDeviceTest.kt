package xyz.hlovet.portal.prototype

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 验证首次登录引导能独立展示和提交同编号的专题与创作者。 */
@RunWith(AndroidJUnit4::class)
class NativeOnboardingDeviceTest {
    @get:Rule val compose = createNativeComposeRule()

    /** 同一个编号在两类候选项中均可选择，两者分别进入对应的提交参数。 */
    @Test fun topicAndCreatorWithSameIdCanBothBeSelected() {
        // 让两个来源返回相同编号，复现它们同时进入一个懒加载列表的场景。
        val state = NativeOnboardingState(
            completed = false,
            topics = listOf(NativeOnboardingTopic(1, "Test topic", "", 0, 0, null, false)),
            authors = listOf(NativeOnboardingAuthor(1, "Test creator", "qa_creator", null, "", false)),
        )
        var submitted: Pair<List<Int>, List<Int>>? = null
        NativeComposeTestHost(compose).setContent {
            HlovetTheme {
                NativeOnboardingDialog(
                    state = state,
                    saving = false,
                    error = null,
                    onComplete = { topics, authors -> submitted = topics to authors },
                    onSkip = {},
                )
            }
        }

        // 在实际弹窗中选择并提交两项，核对编号重叠时也不会混淆两类选择。
        compose.onNodeWithText("Test topic").assertIsDisplayed().performClick()
        compose.onNodeWithText("Test creator").assertIsDisplayed().performClick()
        compose.onNodeWithText(nativePhrase("完成", "Done")).performClick()
        compose.runOnIdle { assertEquals(listOf(1) to listOf(1), submitted) }
    }
}
