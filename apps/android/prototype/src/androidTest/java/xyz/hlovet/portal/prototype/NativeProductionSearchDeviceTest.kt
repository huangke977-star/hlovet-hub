package xyz.hlovet.portal.prototype

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 通过 MainActivity 验收生产搜索空态的推荐入口和原生返回路径。 */
@RunWith(AndroidJUnit4::class)
class NativeProductionSearchDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    /** 读取生产推荐，验证真实详情返回和已打开搜索页接收新链接。 */
    @Test fun emptySearchOpensProductionDiscoveryAndRestoresQuery() {
        // 使用明确指定的独立验收包，游客请求沿用生产站点已有的公开内容。
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val expectedPackage = InstrumentationRegistry.getArguments().getString("productionAnonymousPackage").orEmpty()
        assumeTrue(BuildConfig.API_BASE_URL == "https://5200918.xyz/api" &&
            expectedPackage.matches(Regex("xyz\\.hlovet\\.portal\\.productionqa\\.run[A-Za-z0-9]{8,20}")) &&
            context.packageName == expectedPackage)
        check(NativeSessionStore.load(context) == null) { "Production search requires the anonymous QA app session" }
        val topic = NativeDiscoveryApi.listDiscoveryPage(null, page = 1, pageSize = 4, contentMode = "专题").topics.first()
        val resource = NativeResourceApi.listCatalog(null, pageSize = 3, sort = "popular").items.first()
        val query = "androidqa-nohit-${UUID.randomUUID()}"
        val intent = Intent(context, MainActivity::class.java).setAction(Intent.ACTION_VIEW)
            .setData(Uri.parse("${BuildConfig.PORTAL_BASE_URL}/search?q=$query"))
        val back = (hasContentDescription("返回") or hasContentDescription("Back")) and hasClickAction()

        ActivityScenario.launch<MainActivity>(intent).use { scenario ->
            // 以生产专题标题找到推荐行并检查它实际进入专题详情。
            clickSearchResult(hasText(topic.title) and hasClickAction())
            waitFor(hasTestTag("discovery-detail-back"))
            compose.onNodeWithTag("discovery-detail-back").performClick()

            // 用文章与资源中心自身的返回按钮，验证两条原生导航都恢复搜索条件。
            clickSearchResult(hasText(resource.article.title) and hasClickAction())
            waitFor(hasTestTag("article-detail-list"))
            compose.onNode(back).performClick()

            // 目录从真实资源中心返回，返回的页面仍可以找到原搜索词。
            clickSearchResult((hasText("查看全部积分资源") or hasText("View all point resources")) and hasClickAction())
            waitFor(hasText("资源中心") or hasText("Resource center"))
            compose.onNode(back).performClick()
            val list = compose.onNodeWithTag("native-search-list")
            waitFor(hasTestTag("native-search-list"))
            list.performScrollToNode(hasTestTag("native-search-input"))
            compose.onNode(hasTestTag("native-search-input") and hasText(query)).assertIsDisplayed()

            // 在搜索仍打开时按 PC 链接格式切换查询，必须重建输入、排序和结果类型。
            val nextQuery = "$query-scoped"
            val nextUri = Uri.parse(BuildConfig.PORTAL_BASE_URL).buildUpon()
                .appendPath("search")
                .appendQueryParameter("q", nextQuery)
                .appendQueryParameter("tab", "articles")
                .appendQueryParameter("sort", "popular")
                .appendQueryParameter("page", "2")
                .build()
            try {
                scenario.onActivity { activity ->
                    activity.startActivity(Intent(activity, MainActivity::class.java).setAction(Intent.ACTION_VIEW)
                        .setData(nextUri).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP))
                }
                waitFor(hasTestTag("native-search-input") and hasText(nextQuery))
                list.performScrollToNode(hasTestTag("native-search-scope-articles"))
                compose.onNodeWithTag("native-search-scope-articles").assertIsSelected()
                list.performScrollToNode(hasTestTag("native-search-sort-popular"))
                compose.onNodeWithTag("native-search-sort-popular").assertIsSelected()
                clickSearchResult(hasText(topic.title) and hasClickAction())
                waitFor(hasTestTag("discovery-detail-back"))
                compose.onNodeWithTag("discovery-detail-back").performClick()

                // 返回搜索页时，查询与筛选应恢复至点击专题时的状态。
                waitFor(hasTestTag("native-search-list"))
                list.performScrollToNode(hasTestTag("native-search-input"))
                compose.onNode(hasTestTag("native-search-input") and hasText(nextQuery)).assertIsDisplayed()
                list.performScrollToNode(hasTestTag("native-search-scope-articles"))
                compose.onNodeWithTag("native-search-scope-articles").assertIsSelected()
                list.performScrollToNode(hasTestTag("native-search-sort-popular"))
                compose.onNodeWithTag("native-search-sort-popular").assertIsSelected()
            } finally {
                // ActivityScenario 仅跟踪启动 Intent 匹配的实例，验收完成后恢复它以便接收销毁事件。
                scenario.onActivity { activity -> activity.intent = intent }
            }
        }
    }

    /** 等待 matcher 对应的生产页面节点进入语义树。 */
    private fun waitFor(matcher: SemanticsMatcher) {
        // 尚未结束真实网络请求时持续等待页面呈现，不用等待固定时长替代断言。
        compose.waitUntil(25_000) {
            compose.onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        }
        compose.onNode(matcher).assertIsDisplayed()
    }

    /** 滚动到 matcher 对应的搜索推荐，再调用该行的原生点击行为。 */
    private fun clickSearchResult(matcher: SemanticsMatcher) {
        // 从详情返回时列表位置可能已恢复，按语义滚动可在不同屏幕寻找同一入口。
        val list = compose.onNodeWithTag("native-search-list")
        compose.waitUntil(25_000) { runCatching { list.performScrollToNode(matcher) }.isSuccess }
        compose.onNode(matcher).performClick()
    }
}
