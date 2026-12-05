package xyz.hlovet.portal.prototype

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.net.InetAddress
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/** 在设备内验证发现和匿名话题的分页、详情重试、喜欢和发言状态，不访问生产接口。 */
@RunWith(AndroidJUnit4::class)
class NativeDiscoverAnonymousLayoutDeviceTest {
    @get:Rule(order = 0) val network = NativeLoopbackNetworkRule()
    @get:Rule(order = 1) val compose = createNativeComposeRule()

    private val host = NativeComposeTestHost(compose)
    private lateinit var server: MockWebServer
    private val requestPaths = Collections.synchronizedList(mutableListOf<String>())
    private val raceDelayCount = AtomicInteger(0)
    private val detailRequestCount = AtomicInteger(0)
    private val favoriteToggleCount = AtomicInteger(0)
    private val retryReplyGate = CountDownLatch(1)
    private val sendReplyGate = CountDownLatch(1)
    @Volatile private var delaySendSuccess = false
    @Volatile private var exerciseDetailRetry = false
    @Volatile private var delaySecondDetailSuccess = false
    @Volatile private var exerciseFavoriteRank = false
    @Volatile private var moderatedStatus = "active"
    @Volatile private var moderatedHidden = false
    private var delayRaceRecommendedResponse = false
    private var oldLocale = "zh-CN"

    /** 只允许专用回环构建启动夹具，避免测试包把请求发往生产站点。 */
    @Before
    fun startFixture() {
        // 地址不匹配时让 Gradle 设备任务跳过，而不是替换测试配置或触碰真实数据。
        assumeTrue("Requires a device-local preview build", BuildConfig.API_BASE_URL == "http://127.0.0.1:39871")
        oldLocale = NativeI18n.locale
        delayRaceRecommendedResponse = false
        raceDelayCount.set(0)
        detailRequestCount.set(0)
        favoriteToggleCount.set(0)
        exerciseDetailRetry = false
        delaySecondDetailSuccess = false
        exerciseFavoriteRank = false
        moderatedStatus = "active"
        moderatedHidden = false
        InstrumentationRegistry.getInstrumentation().runOnMainSync { NativeI18n.applyLocale("zh-CN") }
        server = MockWebServer().apply {
            // 只按页面实际路径返回固定列表，第二页用于验证滚动触发的请求。
            dispatcher = object : Dispatcher() {
                /** 返回发现和匿名页各自的分页夹具，未声明的请求直接失败。 */
                override fun dispatch(request: RecordedRequest): MockResponse = respond(request)
            }
            start(InetAddress.getByName("127.0.0.1"), 39871)
        }
    }

    /** 卸载 Compose 页面、关闭夹具并恢复测试前语言，避免影响同一设备上的后续用例。 */
    @After
    fun stopFixture() {
        if (!::server.isInitialized) return
        // 提前失败时也放行尚未返回的夹具请求，确保拆卸宿主和服务器不会相互等待。
        retryReplyGate.countDown()
        sendReplyGate.countDown()
        try {
            host.dispose()
        } finally {
            try {
                server.shutdown()
            } finally {
                InstrumentationRegistry.getInstrumentation().runOnMainSync { NativeI18n.applyLocale(oldLocale) }
            }
        }
    }

    /** 验证发现页只有紧凑搜索筛选首行，并在滚动到末项时自动追加第二页文章。 */
    @Test
    fun discoverKeepsToolbarAndLoadsNextArticlePage() {
        // 直接挂载真实发现页面组合，首批数据由设备内接口夹具提供。
        host.setContent {
            HlovetTheme {
                DiscoverScreen(
                    scaffoldPadding = PaddingValues(),
                    session = null,
                    initialMode = "文章",
                    articles = emptyList(),
                    topics = emptyList(),
                    collections = emptyList(),
                    onLogin = {},
                )
            }
        }
        waitTag("discover-search")
        compose.onNodeWithTag("discover-search").assertIsDisplayed()
        compose.onNodeWithTag("discover-filter").assertIsDisplayed()
        compose.onNodeWithTag("discover-feed-list").assertIsDisplayed()
        waitTag("discover-article-1")

        // 通过真实筛选弹窗切到最新排序，确认首行仍保持不变且列表继续可用。
        compose.onNodeWithTag("discover-filter").performClick()
        compose.onNodeWithText("最新", substring = false).performClick()
        waitTag("discover-article-1")
        compose.onNodeWithTag("discover-feed-list").performScrollToNode(hasTestTag("discover-article-8"))
        waitTag("discover-article-9")

        // 先切回文章模式并再次滚到列表深处，确保后续排序动作确实有旧滚动位置可复用。
        compose.onNodeWithTag("discover-filter").performClick()
        compose.onNodeWithText("发现", substring = false).performClick()
        waitTag("discover-article-1")
        compose.onNodeWithTag("discover-feed-list").performScrollToNode(hasTestTag("discover-article-8"))
        waitTag("discover-article-9")

        // 切换文章排序后第一条必须回到可见区域，不能沿用旧滚动位置。
        compose.onNodeWithTag("discover-filter").performClick()
        compose.onNodeWithText("最多点赞", substring = false).performClick()
        waitTag("discover-article-1")
        compose.onNodeWithTag("discover-article-1").assertIsDisplayed()
    }

    /** 验证发现搜索把关键词传给分页接口，并且搜索后的结果仍能继续触底加载。 */
    @Test
    fun discoverSearchUsesQueryAndLoadsNextPage() {
        // 直接挂载文章信息流，搜索输入沿用真实工具栏和发现分页请求。
        host.setContent {
            HlovetTheme {
                DiscoverScreen(
                    scaffoldPadding = PaddingValues(),
                    session = null,
                    initialMode = "文章",
                    articles = emptyList(),
                    topics = emptyList(),
                    collections = emptyList(),
                    onLogin = {},
                )
            }
        }
        waitTag("discover-search")
        waitTag("discover-article-1")

        // 输入搜索词后等待带关键词的首屏请求完成，确认不是只在客户端过滤已有列表。
        compose.onNodeWithTag("discover-search").performTextInput("filter")
        compose.waitUntil(15_000) {
            synchronized(requestPaths) { requestPaths.any { it.contains("search=filter") } }
        }
        waitTag("discover-article-1")

        // 搜索结果仍使用同一个分页信息流，滚到首屏末尾后应请求并展示第二页。
        compose.onNodeWithTag("discover-feed-list").performScrollToNode(hasTestTag("discover-article-8"))
        waitTag("discover-article-9")
        synchronized(requestPaths) {
            check(requestPaths.any { it.contains("page=2") && it.contains("search=filter") })
        }
    }

    /** 验证慢速旧筛选回包不能阻塞新筛选，也不能在新结果后覆盖当前文章流。 */
    @Test
    fun discoverFilterReplacesSlowPreviousRequest() {
        // 让初始推荐请求延迟返回，再立即切换最新；新请求应先完成并成为页面唯一结果。
        delayRaceRecommendedResponse = true
        host.setContent {
            HlovetTheme {
                DiscoverScreen(
                    scaffoldPadding = PaddingValues(),
                    session = null,
                    initialMode = "文章",
                    initialQuery = "race",
                    articles = emptyList(),
                    topics = emptyList(),
                    collections = emptyList(),
                    onLogin = {},
                )
            }
        }
        waitTag("discover-filter")
        // 先确认旧推荐请求已经进入夹具，再切换筛选，测试才真正覆盖乱序回包而不是提前切换。
        compose.waitUntil(15_000) {
            synchronized(requestPaths) {
                requestPaths.any { it.contains("search=race") && it.contains("sort=recommended") }
            }
        }
        compose.onNodeWithTag("discover-filter").performClick()
        compose.onNodeWithText("最新", substring = false).performClick()
        waitTag("discover-article-101")

        // 等待旧推荐响应真正返回，确认代际保护没有把旧文章追加回新结果。
        Thread.sleep(1_100)
        compose.waitForIdle()
        compose.onNodeWithTag("discover-article-101").assertIsDisplayed()
        compose.onAllNodesWithTag("discover-article-1").assertCountEquals(0)
        synchronized(requestPaths) {
            check(requestPaths.any { it.contains("search=race") && it.contains("sort=recommended") })
            check(requestPaths.any { it.contains("search=race") && it.contains("sort=latest") })
        }
    }

    /** 退出发现页会取消未完成的请求，返回后应加载原条件且不显示取消异常。 */
    @Test
    fun discoverReloadsInterruptedFirstPageAfterReturning() {
        // 页面开关模拟底部导航切换，共用宿主状态保留原搜索条件。
        delayRaceRecommendedResponse = true
        val showDiscover = mutableStateOf(true)
        val state = NativeDiscoverState()
        host.setContent {
            HlovetTheme {
                if (showDiscover.value) {
                    DiscoverScreen(
                        scaffoldPadding = PaddingValues(),
                        session = null,
                        discoveryState = state,
                        initialMode = "文章",
                        initialQuery = "race",
                        articles = emptyList(),
                        topics = emptyList(),
                        collections = emptyList(),
                        onLogin = {},
                    )
                }
            }
        }

        // 确认请求已发出后卸载页面，在回包结束后检查取消没有被记录为接口错误。
        compose.waitUntil(15_000) { synchronized(requestPaths) { requestPaths.any { it.contains("search=race") } } }
        compose.runOnIdle { showDiscover.value = false }
        compose.waitUntil(15_000) { compose.runOnUiThread { !state.loadingMore } }
        compose.runOnIdle {
            assertEquals(null, state.loadMoreError)
            assertTrue(state.needsReload)
            showDiscover.value = true
        }

        // 原筛选重新加载后恢复首篇文章，不要求用户再次输入搜索词。
        waitTag("discover-article-1")
        compose.onNodeWithTag("discover-article-1").assertIsDisplayed()
        synchronized(requestPaths) { assertEquals(2, requestPaths.count { it.contains("search=race") && it.contains("page=1&") }) }
    }

    /** 验证匿名页搜索筛选首行不被返回按钮挤压，并在触底后追加第二页匿名话题。 */
    @Test
    fun anonymousKeepsToolbarAndLoadsNextTopicPage() {
        // 使用公开匿名入口，页面只应显示列表工具栏和发起入口，不需要登录会话。
        host.setContent {
            HlovetTheme {
                NativeAnonymousTopicsScreen(
                    session = null,
                    showBackNavigation = false,
                    onBack = {},
                )
            }
        }
        waitTag("anonymous-topic-search")
        compose.onNodeWithTag("anonymous-topic-search").assertIsDisplayed()
        compose.onNodeWithTag("anonymous-topic-filter").assertIsDisplayed()
        compose.onNodeWithTag("anonymous-topic-list").assertIsDisplayed()
        waitTag("anonymous-topic-1")
        compose.onNodeWithTag("anonymous-topic-list").performScrollToNode(hasTestTag("anonymous-topic-12"))
        waitTag("anonymous-topic-13")

        // 搜索会重读第一页；输入前列表位于末尾，搜索后第一条话题应回到顶部可见。
        // 使用 ASCII 夹具词，避免设备未配置中文输入法时把 UI 注入失败误判为产品问题。
        compose.onNodeWithTag("anonymous-topic-search").performTextInput("filter")
        waitTag("anonymous-topic-1")
        compose.onNodeWithTag("anonymous-topic-1").assertIsDisplayed()
    }

    /**
     * 按请求路径返回分页或详情夹具，详情重试场景注入错误响应。
     * @param request 设备发出的请求，以方法、路径和分页条件选择夹具。
     * @return 设备内 MockWebServer 要返回的响应。
     */
    private fun respond(request: RecordedRequest): MockResponse {
        // 测试夹具只关心路径和页码，不把请求头、访客标识或正文写入结果文件。
        val path = request.path.orEmpty()
        requestPaths += path
        val delayOldRecommended = delayRaceRecommendedResponse &&
            raceDelayCount.getAndIncrement() == 0 &&
            path.contains("search=race") &&
            path.contains("sort=recommended")
        // 审核写入只更新回环服务器的夹具状态，后续详情 GET 返回相同状态。
        if (path == "/anonymous-topics/admin/1" && request.method == "PATCH") {
            val update = JSONObject(request.body.readUtf8())
            moderatedStatus = update.optString("status", moderatedStatus)
            moderatedHidden = update.optBoolean("isHidden", moderatedHidden)
            return MockResponse().addHeader("Content-Type", "application/json")
                .setBody(anonymousTopicDetail(1, isHistory = false, managed = true).toString())
        }
        // 提交请求在关闭弹窗后才放行，回包表示新消息已经由服务端持久化。
        if (delaySendSuccess && request.method == "POST" && path == "/anonymous-topics/1/messages") {
            check(sendReplyGate.await(8, TimeUnit.SECONDS)) { "Send response still blocked" }
            return MockResponse().setResponseCode(201).addHeader("Content-Type", "application/json")
                .setBody(anonymousTopicDetail(1, isHistory = false, managed = false).getJSONArray("messages")
                    .getJSONObject(0).put("id", 3).put("sequence", 3).put("body", "已发送的夹具发言").toString())
        }
        // 用错误编号的 200 回包及历史读取失败复现两种重试，成功回包保持服务端的扁平结构。
        val detailId = Regex("^/anonymous-topics/(?:admin/)?(\\d+)\\?").find(path)?.groupValues?.get(1)?.toIntOrNull()
        if (detailId != null) {
            val requestNumber = detailRequestCount.getAndIncrement()
            val isHistory = path.contains("beforeSequence=")
            if (exerciseDetailRetry && requestNumber == 2) {
                return MockResponse()
                    .setResponseCode(500)
                    .addHeader("Content-Type", "application/json")
                    .setBody(JSONObject().put("message", "匿名详情暂时不可用").toString())
            }
            // 等待列表搜索请求确实到达夹具后，再让第二次详情回包进入界面状态。
            if (delaySecondDetailSuccess && requestNumber == 1) {
                check(retryReplyGate.await(8, TimeUnit.SECONDS)) { "Detail retry response still blocked" }
            }
            return MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody(anonymousTopicDetail(
                    id = if (exerciseDetailRetry && requestNumber == 0) 0 else detailId,
                    isHistory = isHistory,
                    managed = path.startsWith("/anonymous-topics/admin/"),
                ).toString())
        }
        // 第二次切换模拟服务端已保存但回包失败，客户端必须通过列表 GET 确认，不能重发 POST。
        if (exerciseFavoriteRank && request.method == "POST" && path == "/anonymous-topics/2/favorite") {
            val count = favoriteToggleCount.incrementAndGet()
            return MockResponse()
                .setResponseCode(if (count == 1) 200 else 500)
                .addHeader("Content-Type", "application/json")
                .setBody(if (count == 1) """{"id":2,"favorited":true,"favoriteCount":1}""" else """{"message":"操作结果暂不可用"}""")
        }
        val body = when {
            path.startsWith("/articles?") -> articleResponse(path).toString()
            path.startsWith("/discovery/topics?") || path.startsWith("/discovery/collections?") -> emptyPage().toString()
            path.startsWith("/anonymous-topics?") || path.startsWith("/anonymous-topics/admin?") -> anonymousPage(
                page = if (path.contains("page=2")) 2 else 1,
                ranked = exerciseFavoriteRank && request.requestUrl?.queryParameter("sort") == "favorites",
            ).toString()
            else -> return MockResponse().setResponseCode(404).setBody(JSONObject().put("message", "Unexpected fixture request: $path").toString())
        }
        return MockResponse()
            .addHeader("Content-Type", "application/json")
            .setBody(body)
            .also {
                // 仅延迟旧推荐请求，让新筛选有机会先完成并渲染。
                if (delayOldRecommended) it.setBodyDelay(900, TimeUnit.MILLISECONDS)
            }
    }

    /** 验证匿名话题初始加载与历史加载失败后，列表和弹窗重试都不在组合阶段自动发起请求。 */
    @Test
    fun anonymousDetailLoadRetryWaitsForExplicitClick() {
        // 首次打开收到无效的详情编号，之后再注入一次历史页失败。
        exerciseDetailRetry = true
        host.setContent {
            HlovetTheme {
                NativeAnonymousTopicsScreen(
                    session = null,
                    showBackNavigation = false,
                    onBack = {},
                )
            }
        }

        // 打开第二页话题，确认失败后的重试不需要把列表滚回第一行。
        waitTag("anonymous-topic-1")
        compose.onNodeWithTag("anonymous-topic-list").performScrollToNode(hasTestTag("anonymous-topic-12"))
        waitTag("anonymous-topic-13")
        compose.onNodeWithTag("anonymous-topic-open-13").performClick()
        waitTag("anonymous-topic-load-error")
        compose.onNodeWithTag("anonymous-topic-load-retry").assertIsDisplayed()
        compose.onAllNodesWithTag("anonymous-topic-dialog-0").assertCountEquals(0)
        assertEquals(1, detailRequestCount.get())

        // 第二次读取匹配请求编号后，详情和最新消息都必须可见。
        compose.onNodeWithTag("anonymous-topic-load-retry").performClick()
        waitTag("anonymous-topic-dialog-13")
        waitTag("anonymous-message-2")
        assertEquals(2, detailRequestCount.get())

        // 经过一个轮询周期，历史加载失败仍保留旧内容和手动重试入口。
        compose.onNodeWithText("加载更早消息").performClick()
        waitTag("anonymous-topic-detail-load-error")
        waitTag("anonymous-topic-detail-load-retry")
        val pollDeadline = android.os.SystemClock.elapsedRealtime() + 5_500
        compose.waitUntil(7_000) { android.os.SystemClock.elapsedRealtime() >= pollDeadline }
        compose.onNodeWithTag("anonymous-topic-detail-load-retry").assertIsDisplayed()
        compose.onNodeWithTag("anonymous-message-2").assertIsDisplayed()
        assertEquals(3, detailRequestCount.get())

        // 只有点击弹窗重试才发起第 4 次请求；成功后错误入口消失且已有消息保留。
        compose.onNodeWithTag("anonymous-topic-detail-load-retry").performClick()
        compose.waitUntil(15_000) { detailRequestCount.get() == 4 }
        waitTag("anonymous-message-1")
        waitTag("anonymous-message-2")
        compose.waitUntil(15_000) {
            compose.onAllNodesWithTag("anonymous-topic-detail-load-retry")
                .fetchSemanticsNodes(atLeastOneRootRequired = false)
                .isEmpty()
        }
        synchronized(requestPaths) {
            assertEquals(2, requestPaths.count { it.startsWith("/anonymous-topics/13?") && it.contains("beforeSequence=2") })
        }
    }

    /** 验证重试前和重试期间修改搜索条件，详情都沿用原话题编号。 */
    @Test
    fun anonymousDetailRetrySurvivesSearchChange() {
        // 首次打开用错误话题编号触发手动重试，并延迟第二次成功回包。
        exerciseDetailRetry = true
        delaySecondDetailSuccess = true
        host.setContent {
            HlovetTheme {
                NativeAnonymousTopicsScreen(
                    session = null,
                    showBackNavigation = false,
                    onBack = {},
                )
            }
        }

        // 从第二页打开话题，确保搜索变化与详情读取并行而非初始列表加载重叠。
        waitTag("anonymous-topic-1")
        compose.onNodeWithTag("anonymous-topic-list").performScrollToNode(hasTestTag("anonymous-topic-12"))
        waitTag("anonymous-topic-13")
        compose.onNodeWithTag("anonymous-topic-open-13").performClick()
        waitTag("anonymous-topic-load-error")

        // 改变搜索并等列表重新请求，确认失败入口不随旧列表移除。
        compose.onNodeWithTag("anonymous-topic-search").performTextInput("first")
        compose.waitUntil(5_000) {
            synchronized(requestPaths) { requestPaths.any { it.startsWith("/anonymous-topics?") && it.contains("q=first") } }
        }
        compose.onNodeWithTag("anonymous-topic-load-retry").assertIsDisplayed()

        // 第二次详情请求到达夹具后再次改变搜索，等新列表先于详情成功回包开始读取。
        compose.onNodeWithTag("anonymous-topic-load-retry").performClick()
        compose.waitUntil(10_000) { detailRequestCount.get() == 2 }
        compose.onNodeWithTag("anonymous-topic-search").performTextReplacement("filter")
        compose.waitUntil(5_000) {
            synchronized(requestPaths) { requestPaths.any { it.startsWith("/anonymous-topics?") && it.contains("q=filter") } }
        }
        compose.onNodeWithTag("anonymous-topic-dialog-13").assertDoesNotExist()
        retryReplyGate.countDown()

        // 详情仍指向重试时捕获的话题，成功后显示消息并清除列表上的错误和重试控件。
        waitTag("anonymous-topic-dialog-13")
        compose.onNodeWithTag("anonymous-message-2").assertIsDisplayed()
        compose.onNodeWithTag("anonymous-topic-dialog-13").assertIsDisplayed()
        compose.onNodeWithTag("anonymous-topic-load-retry").assertDoesNotExist()
        assertEquals(2, detailRequestCount.get())
    }

    /** 验证发言保存结束后会刷新列表，并保持用户在回包前手动关闭的详情弹窗已关闭。 */
    @Test
    fun anonymousSendDoesNotReopenDismissedTopic() {
        // 用回环夹具让 POST 保持在途，用户可以在不取消已经提交的发言时离开详情。
        delaySendSuccess = true
        host.setContent {
            HlovetTheme { NativeAnonymousTopicsScreen(session = null, showBackNavigation = false, onBack = {}) }
        }
        waitTag("anonymous-topic-1")
        compose.onNodeWithTag("anonymous-topic-open-1").performClick()
        waitTag("anonymous-topic-dialog-1")
        compose.onNodeWithTag("anonymous-topic-message-input").performTextInput("async send")
        compose.onNodeWithTag("anonymous-topic-send").performNativeStableClick(compose)
        compose.waitUntil(5_000) { requestPaths.contains("/anonymous-topics/1/messages") }
        // 触发关闭按钮的语义操作，将回包状态断言与系统输入法的窗口位置分开。
        compose.onNodeWithTag("anonymous-topic-close").performSemanticsAction(SemanticsActions.OnClick) { assertTrue(it()) }
        compose.onNodeWithTag("anonymous-topic-dialog-1").assertDoesNotExist()

        // 等待写入成功触发首屏请求，核对离开后的写入回调没有再发详情 GET。
        sendReplyGate.countDown()
        compose.waitUntil(5_000) {
            synchronized(requestPaths) { requestPaths.count { it.startsWith("/anonymous-topics?page=1&") } >= 2 }
        }
        waitTag("anonymous-topic-1")
        compose.onNodeWithTag("anonymous-topic-dialog-1").assertDoesNotExist()
        assertEquals(1, detailRequestCount.get())
    }

    /** 验证喜欢榜跟随服务端重新排序，结果不明确时只能通过 GET 恢复。 */
    @Test
    fun anonymousFavoriteRankRefreshesWithoutReplayingToggle() {
        // 用两条话题固定榜单，并用夹具模拟一次成功和一次结果不明确的切换。
        exerciseFavoriteRank = true
        host.setContent {
            HlovetTheme { NativeAnonymousTopicsScreen(session = null, showBackNavigation = false, onBack = {}) }
        }
        waitTag("anonymous-topic-1")
        compose.onNodeWithTag("anonymous-topic-filter").performClick()
        compose.onNodeWithText("喜欢最多").performClick()
        compose.waitUntil(15_000) {
            synchronized(requestPaths) { requestPaths.any { it.contains("sort=favorites") } }
        }

        // 首次切换后按榜单 GET 确认第 2 条从第二行移到第一行。
        waitTag("anonymous-topic-favorite-2")
        compose.onNodeWithTag("anonymous-topic-favorite-2").performClick()
        compose.waitUntil(15_000) {
            synchronized(requestPaths) { requestPaths.count { it.contains("sort=favorites") } >= 2 }
        }
        waitTag("anonymous-topic-2")
        val firstRow = compose.onNodeWithTag("anonymous-topic-1")
        val secondRow = compose.onNodeWithTag("anonymous-topic-2")
        assertTrue(secondRow.fetchSemanticsNode().boundsInRoot.top < firstRow.fetchSemanticsNode().boundsInRoot.top)

        // 第二次切换的服务端状态已变化；刷新前禁用按钮，刷新后以 GET 恢复榜单且不增加 POST。
        compose.onNodeWithTag("anonymous-topic-favorite-2").performClick()
        waitTag("anonymous-topic-favorite-error")
        compose.onNodeWithTag("anonymous-topic-favorite-2").assertIsNotEnabled()
        compose.onNodeWithTag("anonymous-topic-favorite-refresh").performClick()
        compose.waitUntil(15_000) {
            compose.onAllNodesWithTag("anonymous-topic-favorite-error").fetchSemanticsNodes(atLeastOneRootRequired = false).isEmpty()
        }
        compose.onAllNodesWithTag("anonymous-topic-favorite-error").assertCountEquals(0)
        compose.onNodeWithContentDescription("取消喜欢").assertDoesNotExist()
        assertTrue(firstRow.fetchSemanticsNode().boundsInRoot.top < secondRow.fetchSemanticsNode().boundsInRoot.top)
        assertEquals(2, favoriteToggleCount.get())
    }

    /** 验证关闭或隐藏后只能阅读，重新开放或恢复可见后能继续使用同一草稿。 */
    @Test
    fun anonymousModerationKeepsDraftWithoutAllowingPostsWhileReadOnly() {
        // 使用仅对回环夹具有意义的管理员会话，不登录或修改设备既有账户。
        val admin = NativeSession(
            accessToken = "fixture-topic-admin",
            refreshToken = "fixture-refresh",
            username = "fixture",
            nickname = "夹具管理员",
            appearance = PreviewAppearance("sky-blue", "#0284C7", "#1F2937", "#52616F", "#FFFFFF", 50, 18, "#FFFFFF", 46),
            isAdministrator = true,
        )
        host.setContent {
            HlovetTheme { NativeAnonymousTopicsScreen(session = admin, management = true, onBack = {}) }
        }
        waitTag("anonymous-topic-1")
        compose.onNodeWithTag("anonymous-topic-open-1").performClick()
        waitTag("anonymous-topic-dialog-1")
        val input = compose.onNodeWithTag("anonymous-topic-message-input")
        val attachment = compose.onNodeWithContentDescription("添加附件")
        val send = compose.onNodeWithTag("anonymous-topic-send")
        val draft = "未发送的草稿"
        input.performTextInput(draft)
        send.assertIsEnabled()

        // 草稿非空时关闭话题，确保禁用来自审核状态，而不是正文为空。
        compose.onNodeWithTag("anonymous-topic-status").performClick()
        compose.waitUntil(10_000) { moderatedStatus == "closed" }
        waitEnabledTag("anonymous-topic-status")
        input.assertIsNotEnabled().assertTextContains(draft)
        attachment.assertIsNotEnabled()
        send.assertIsNotEnabled()
        compose.onNodeWithTag("anonymous-message-2").assertIsDisplayed()
        compose.onNodeWithTag("anonymous-topic-status").performClick()
        waitEnabledTag("anonymous-topic-send")
        input.assertIsEnabled().assertTextContains(draft)

        // 隐藏也会阻断发言，恢复可见后标题和交互恢复，整个过程不发送草稿。
        compose.onNodeWithContentDescription("隐藏话题").performClick()
        compose.waitUntil(10_000) { moderatedHidden }
        waitEnabledTag("anonymous-topic-status")
        input.assertIsNotEnabled().assertTextContains(draft)
        attachment.assertIsNotEnabled()
        send.assertIsNotEnabled()
        compose.onNodeWithContentDescription("恢复话题").performClick()
        waitEnabledTag("anonymous-topic-send")
        input.assertIsEnabled().assertTextContains(draft)
        attachment.assertIsEnabled()
        synchronized(requestPaths) {
            assertEquals(4, requestPaths.count { it == "/anonymous-topics/admin/1" })
            assertTrue(requestPaths.none { it == "/anonymous-topics/1/messages" })
        }
    }

    /** 验证创建话题与恢复昵称的凭据均由 Compose 按密码字段处理。 */
    @Test
    fun anonymousPasswordFieldsUsePasswordSemantics() {
        // 只打开表单并核对遮蔽语义，不提交密码或保存身份。
        host.setContent {
            HlovetTheme { NativeAnonymousTopicsScreen(session = null, showBackNavigation = false, onBack = {}) }
        }
        waitTag("anonymous-topic-create-fab")
        compose.onNodeWithTag("anonymous-topic-create-fab").performClick()
        waitTag("anonymous-topic-create-password")
        val create = compose.onNodeWithTag("anonymous-topic-create-password").fetchSemanticsNode()
        assertTrue(create.config.contains(SemanticsProperties.Password))
        compose.onNodeWithText("取消").performClick()
        waitTag("anonymous-topic-1")

        // 从话题详情进入恢复表单，确保两处入口都没有裸露密码字段。
        compose.onNodeWithTag("anonymous-topic-open-1").performClick()
        waitTag("anonymous-topic-identity-open")
        compose.onNodeWithTag("anonymous-topic-identity-open").performClick()
        waitTag("anonymous-identity-password")
        val restore = compose.onNodeWithTag("anonymous-identity-password").fetchSemanticsNode()
        assertTrue(restore.config.contains(SemanticsProperties.Password))
    }

    /** 等待 tag 对应的操作恢复可用，避免在异步保存完成之前读取草稿状态。 */
    private fun waitEnabledTag(tag: String) {
        // 等待保存回包驱动的语义状态，而不是等待固定时长。
        compose.waitUntil(15_000) {
            compose.onAllNodes(hasTestTag(tag) and isEnabled()).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        }
    }

    /** 根据筛选条件构造文章分页响应，竞态测试的延迟由响应分发器统一控制。 */
    private fun articleResponse(path: String): JSONObject {
        // 最新筛选返回独立编号，便于确认旧推荐回包没有覆盖当前结果。
        val raceLatest = path.contains("search=race") && path.contains("sort=latest")
        val page = if (path.contains("page=2")) 2 else 1
        return if (raceLatest) articlePage(page, startOverride = 101, totalPagesOverride = 1) else articlePage(page)
    }

    /** 构造两页文章列表，页面编号稳定便于滚动断言和重复请求核对。 */
    private fun articlePage(page: Int, startOverride: Int? = null, totalPagesOverride: Int = 2): JSONObject {
        val start = startOverride ?: if (page == 1) 1 else 9
        val end = if (startOverride != null) startOverride else if (page == 1) 8 else 10
        val items = JSONArray()
        for (id in start..end) items.put(article(id))
        return JSONObject().put("items", items).put("total", if (startOverride != null) 1 else 10).put("page", page).put("pageSize", 8).put("totalPages", totalPagesOverride)
    }

    /** 构造空专题和合集页，避免非文章内容占用发现文章流的首屏空间。 */
    private fun emptyPage(): JSONObject = JSONObject()
        .put("items", JSONArray())
        .put("total", 0)
        .put("page", 1)
        .put("pageSize", 8)
        .put("totalPages", 1)

    /**
     * 构造可滚动的话题分页或两条话题的服务端喜欢榜。
     * @param page 请求页码；非榜单模式的第二页供触底验证。
     * @param ranked 是否按夹具中的喜欢状态重排两条话题。
     * @return 包含摘要列表和分页元数据的公开回包。
     */
    private fun anonymousPage(page: Int, ranked: Boolean): JSONObject {
        // 榜单模拟第 2 条喜欢数从 0 变成 1 后升至榜首，再取消喜欢恢复原序。
        val favored = ranked && favoriteToggleCount.get() % 2 == 1
        val ids = if (ranked) {
            if (favored) listOf(2, 1) else listOf(1, 2)
        } else if (page == 1) 1..12 else 13..14
        val items = JSONArray()
        for (id in ids) {
            val isFavorite = favored && id == 2
            items.put(
                JSONObject()
                    .put("id", id)
                    .put("title", "匿名话题 $id")
                    .put("status", "active")
                    .put("messageCount", id)
                    .put("messageLikeCount", 0)
                    .put("favoriteCount", if (isFavorite) 1 else 0)
                    .put("favorited", isFavorite)
                    .put("createdAt", "2026-11-06T00:00:00.000Z")
                    .put("updatedAt", "2026-11-06T00:00:00.000Z"),
            )
        }
        // 榜单只有一页，避免自动分页请求影响切换结果断言。
        return JSONObject().put("items", items).put("total", if (ranked) 2 else 14)
            .put("page", page).put("pageSize", 12).put("totalPages", if (ranked) 1 else 2)
    }

    /**
     * 构造与 PC 和服务端一致的扁平详情回包。
     * @param id 服务端返回的话题编号，0 用于模拟无效回包。
     * @param isHistory 是否读取历史末页；末页无更早消息。
     * @param managed 是否返回回环管理员更新后的状态。
     * @return 带顶层话题摘要、消息列表及历史分页标记的 JSON。
     */
    private fun anonymousTopicDetail(id: Int, isHistory: Boolean, managed: Boolean): JSONObject {
        // 最新页和历史页各一条消息，用于验证按游标补齐且保留原消息。
        val sequence = if (isHistory) 1 else 2
        val message = JSONObject()
            .put("id", sequence)
            .put("sequence", sequence)
            .put("body", "匿名详情重试夹具")
            .put("nickname", "夹具用户")
            .put("isHidden", false)
            .put("likeCount", 0)
            .put("dislikeCount", 0)
            .put("attachments", JSONArray())
            .put("createdAt", "2026-11-06T00:01:00.000Z")
        // 和公开接口一致，将摘要字段与消息、分页状态放在同一层。
        return JSONObject()
            .put("id", id)
            .put("title", "匿名话题 $id")
            .put("status", if (managed) moderatedStatus else "active")
            .put("isHidden", managed && moderatedHidden)
            .put("messageCount", 2)
            .put("messageLikeCount", 0)
            .put("favoriteCount", 0)
            .put("favorited", false)
            .put("createdAt", "2026-11-06T00:00:00.000Z")
            .put("updatedAt", "2026-11-06T00:00:00.000Z")
            .put("messages", JSONArray().put(message))
            .put("hasMore", !isHistory)
    }

    /** 构造发现列表可直接显示的公开文章最小字段集合。 */
    private fun article(id: Int): JSONObject = JSONObject()
        .put("id", id)
        .put("title", "发现文章 $id")
        .put("slug", "discover-$id")
        .put("summary", "布局分页夹具")
        .put("content", "<p>布局分页夹具</p>")
        .put("contentFormat", "html")
        .put("category", "测试")
        .put("tags", JSONArray())
        .put("viewCount", 0)
        .put("likeCount", 0)
        .put("favoriteCount", 0)
        .put("commentCount", 0)
        .put("author", JSONObject().put("id", 99).put("username", "feed-author").put("nickname", "信息流作者"))
        .put("status", "published")
        .put("visibility", "public")
        .put("images", JSONArray())

    /** 等待指定语义标签进入 Compose 树，超时直接暴露页面加载失败。 */
    private fun waitTag(tag: String, timeoutMillis: Long = 15_000) {
        // 网络回调和列表分页都是异步的，条件等待比固定睡眠更能区分真正的布局回归。
        compose.waitUntil(timeoutMillis) {
            compose.onAllNodesWithTag(tag).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        }
    }
}
