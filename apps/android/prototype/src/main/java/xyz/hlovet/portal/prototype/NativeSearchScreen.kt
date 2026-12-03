@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package xyz.hlovet.portal.prototype

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fireplace
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Topic
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.distinctUntilChanged

/** 保存搜索页离开详情前的查询条件、分页和列表滚动位置，便于返回时恢复用户上下文。 */
internal data class NativeSearchScreenState(
    val query: String = "",
    val scopeFilter: String = "all",
    val sort: String = "relevance",
    val category: String = "",
    val page: Int = 1,
    val firstVisibleItemIndex: Int = 0,
    val firstVisibleItemScrollOffset: Int = 0,
)

/**
 * 将 PC 搜索链接的 query、tab、sort、category 和 page 转为原生初始状态。
 * 缺失或无效条件回到搜索默认值，页码只对单一结果类型生效。
 */
internal fun nativeSearchRouteState(
    query: String?,
    tab: String?,
    sort: String?,
    category: String?,
    page: String?,
): NativeSearchScreenState {
    // PC 的 tab 对应搜索 API 的 scope，限制为客户端可展示的结果类型。
    val scope = when (tab) {
        "articles", "users", "navigation", "tools", "topics", "collections", "groups", "announcements" -> tab
        else -> "all"
    }
    val sorting = when (sort) {
        "latest", "popular" -> sort
        else -> "relevance"
    }

    // 分类和关键词使用接口的长度上限；PC 的全部结果链接始终从第一页开启。
    return NativeSearchScreenState(
        query = normalizeNativeRouteQuery(query),
        scopeFilter = scope,
        sort = sorting,
        category = normalizeNativeRouteQuery(category),
        page = if (scope == "all") 1 else page?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
    )
}

/** 保存无匹配时可继续浏览的专题和积分资源；不可用的来源以空列表表示。 */
private data class SearchDiscoveryFallback(
    val topics: List<RemoteTopic>,
    val resources: List<NativeResourceCatalogItem>,
)

/**
 * 展示全站搜索、历史、筛选和多类型结果；无匹配时提供可继续浏览的站内内容。
 *
 * @param session 当前登录会话；空值表示以匿名身份读取公开搜索内容。
 * @param initialQuery 从站内搜索入口传入的初始关键词。
 * @param initialState 页面恢复或 PC 搜索链接解析出的完整查询状态。
 * @param onStateChanged 查询条件或可视列表锚点变化时向宿主报告最新状态。
 * @param onBack 用户离开搜索页时执行的宿主导航回调。
 * @param onOpenArticle 打开文章时接收文章 slug 和点击瞬间的搜索状态。
 * @param onOpenTopic 打开专题时接收专题 slug 和点击瞬间的搜索状态。
 * @param onOpenCollection 打开合集时接收合集标识和点击瞬间的搜索状态。
 * @param onOpenUser 打开用户主页时接收用户名和点击瞬间的搜索状态。
 * @param onOpenAnnouncement 打开公告时接收公告标识和点击瞬间的搜索状态。
 * @param onOpenGroup 打开群聊时接收群聊信息和点击瞬间的搜索状态。
 * @param onOpenEntry 打开导航或工具结果时接收对应入口信息。
 * @param onOpenResourceCatalog 打开完整积分资源目录时接收点击瞬间的搜索状态。
 */
@Composable
internal fun NativeSearchScreen(
    session: NativeSession?,
    initialQuery: String = "",
    initialState: NativeSearchScreenState = NativeSearchScreenState(query = initialQuery),
    onStateChanged: (NativeSearchScreenState) -> Unit = {},
    onBack: () -> Unit,
    onOpenArticle: (String, NativeSearchScreenState) -> Unit,
    onOpenTopic: (String, NativeSearchScreenState) -> Unit,
    onOpenCollection: (Int, NativeSearchScreenState) -> Unit,
    onOpenUser: (String, NativeSearchScreenState) -> Unit,
    onOpenAnnouncement: (Int, NativeSearchScreenState) -> Unit,
    onOpenGroup: (NativeSearchChatGroup, NativeSearchScreenState) -> Unit,
    onOpenEntry: (NativeSearchEntry) -> Unit,
    onOpenResourceCatalog: (NativeSearchScreenState) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val token = session?.accessToken
    val restoredState = remember { initialState }
    var query by remember { mutableStateOf((restoredState.query.ifBlank { initialQuery }).take(80)) }
    var scopeFilter by remember { mutableStateOf(restoredState.scopeFilter.ifBlank { "all" }) }
    var sort by remember { mutableStateOf(restoredState.sort.ifBlank { "relevance" }) }
    var category by remember { mutableStateOf(restoredState.category) }
    var page by remember { mutableIntStateOf(restoredState.page.coerceAtLeast(1)) }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = restoredState.firstVisibleItemIndex.coerceAtLeast(0),
        initialFirstVisibleItemScrollOffset = restoredState.firstVisibleItemScrollOffset.coerceAtLeast(0),
    )
    var result by remember { mutableStateOf<NativeSearchResult?>(null) }
    var history by remember(token) { mutableStateOf<List<NativeSearchHistory>>(emptyList()) }
    var hot by remember { mutableStateOf<List<NativeSearchHistory>>(emptyList()) }
    var fallback by remember(token) { mutableStateOf<SearchDiscoveryFallback?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var clearHistoryConfirm by remember { mutableStateOf(false) }
    var lastRecorded by remember { mutableStateOf("") }
    var lastToken by remember { mutableStateOf(token) }
    var restoredAnchorApplied by remember { mutableStateOf(false) }
    val searchRequestGeneration = remember { NativeRequestGeneration() }

    LaunchedEffect(Unit) {
        // 详情页返回后仍向宿主报告当前条件和锚点，下一次进入详情时不会丢失用户浏览位置。
        snapshotFlow {
            NativeSearchScreenState(
                query = query,
                scopeFilter = scopeFilter,
                sort = sort,
                category = category,
                page = page,
                firstVisibleItemIndex = listState.firstVisibleItemIndex,
                firstVisibleItemScrollOffset = listState.firstVisibleItemScrollOffset,
            )
        }.distinctUntilChanged().collect(onStateChanged)
    }

    LaunchedEffect(result, loading) {
        // 只在恢复进入详情前的首次结果时应用锚点，后续切换筛选或分页不能被旧锚点拉回去。
        if (!restoredAnchorApplied && !loading && result != null && (restoredState.firstVisibleItemIndex > 0 || restoredState.firstVisibleItemScrollOffset > 0)) {
            listState.scrollToItem(
                restoredState.firstVisibleItemIndex.coerceAtLeast(0),
                restoredState.firstVisibleItemScrollOffset.coerceAtLeast(0),
            )
            restoredAnchorApplied = true
        }
    }

    LaunchedEffect(token) {
        // 首次进入时保留宿主传入的页码；只有登录状态真正变化时才重新从第一页查询。
        if (lastToken != token) {
            page = 1
            lastToken = token
        }
        hot = withContext(Dispatchers.IO) { runCatching { NativeSearchApi.hot(8) }.getOrDefault(emptyList()) }
        if (!token.isNullOrBlank()) {
            history = withContext(Dispatchers.IO) { runCatching { NativeSearchApi.history(token) }.getOrDefault(emptyList()) }
        } else {
            history = emptyList()
        }
    }

    LaunchedEffect(query, scopeFilter, sort, category, page, token) {
        // 每次搜索条件变化都开启新代际，旧关键词或旧筛选条件的回包不得覆盖当前结果。
        val requestGeneration = searchRequestGeneration.begin()
        val keyword = query.trim()
        if (keyword.isBlank()) {
            result = null
            loading = false
            error = null
            return@LaunchedEffect
        }
        loading = true
        error = null
        delay(350)
        runCatching {
            withContext(Dispatchers.IO) {
                NativeSearchApi.search(token, keyword, scopeFilter, sort, category.takeIf { it.isNotBlank() }, page)
            }
        }.onSuccess { found ->
            // 首次无结果时按当前会话加载推荐，其他搜索继续复用当前会话已读到的推荐。
            if (!searchRequestGeneration.isCurrent(requestGeneration)) return@LaunchedEffect
            if (found.matchCount() == 0 && fallback == null) {
                fallback = coroutineScope {
                    val topics = async(Dispatchers.IO) {
                        runCatching { NativeDiscoveryApi.listDiscoveryPage(token, page = 1, pageSize = 4, contentMode = "专题").topics }
                            .getOrDefault(emptyList())
                    }
                    val resources = async(Dispatchers.IO) {
                        runCatching { NativeResourceApi.listCatalog(token, pageSize = 3, sort = "popular").items }
                            .getOrDefault(emptyList())
                    }
                    SearchDiscoveryFallback(topics.await(), resources.await())
                }
            }
            // 搜索和推荐都就绪后再一起展示，返回页面时可恢复到推荐项所在的滚动位置。
            if (!searchRequestGeneration.isCurrent(requestGeneration)) return@LaunchedEffect
            result = found
            if (!token.isNullOrBlank() && keyword != lastRecorded) {
                lastRecorded = keyword
                scope.launch(Dispatchers.IO) { runCatching { NativeSearchApi.record(token, keyword) } }
            }
        }.onFailure {
            if (searchRequestGeneration.isCurrent(requestGeneration)) {
                error = it.message ?: nativePhrase("搜索失败，请稍后重试。", "Search failed. Please try again later.")
            }
        }
        // 旧请求结束时不能把新请求误标记为已完成。
        if (searchRequestGeneration.isCurrent(requestGeneration)) loading = false
    }

    fun chooseKeyword(keyword: String) {
        query = keyword
        scopeFilter = "all"
        sort = "relevance"
        category = ""
        page = 1
    }

    fun chooseScope(value: String) {
        scopeFilter = value
        if (value != "articles" && value != "all") category = ""
        page = 1
    }

    /** 同步捕获结果点击时的搜索条件和滚动锚点，避免异步状态回传落后于用户操作。 */
    fun currentSearchState(): NativeSearchScreenState = NativeSearchScreenState(
        query = query,
        scopeFilter = scopeFilter,
        sort = sort,
        category = category,
        page = page,
        firstVisibleItemIndex = listState.firstVisibleItemIndex,
        firstVisibleItemScrollOffset = listState.firstVisibleItemScrollOffset,
    )

    val total = result?.matchCount() ?: 0
    val maxPages = result?.let {
        maxOf(
            it.articles.effectiveTotalPages(),
            it.users.effectiveTotalPages(),
            it.navigation.effectiveTotalPages(),
            it.tools.effectiveTotalPages(),
            it.topics.effectiveTotalPages(),
            it.collections.effectiveTotalPages(),
            it.groups.effectiveTotalPages(),
            it.announcements.effectiveTotalPages(),
        )
    } ?: 1
    val scopeOptions = listOf(
        "all" to nativePhrase("全部", "All"),
        "articles" to nativePhrase("文章", "Articles"),
        "users" to nativePhrase("用户", "Users"),
        "navigation" to nativePhrase("导航", "Navigation"),
        "tools" to nativePhrase("工具", "Tools"),
        "topics" to nativePhrase("专题", "Topics"),
        "collections" to nativePhrase("合集", "Collections"),
        "groups" to nativePhrase("群聊", "Groups"),
        "announcements" to nativePhrase("公告", "Announcements"),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("native-search-list"),
        state = listState,
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            TopAppBar(
                title = { Text(nativePhrase("全站搜索", "Search"), fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, nativePhrase("返回", "Back")) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it.take(80); page = 1 },
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth().testTag("native-search-input"),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = HlovetUi.accent) },
                trailingIcon = if (query.isNotBlank()) ({
                    IconButton(onClick = { query = ""; page = 1 }) { Icon(Icons.Filled.Clear, nativePhrase("清空", "Clear")) }
                }) else null,
                placeholder = { Text(nativePhrase("搜索文章、用户、专题、合集、群聊和公告", "Search articles, users, topics, collections, groups, and announcements")) },
                colors = searchFieldColors(),
            )
        }
        if (query.isBlank()) {
            if (history.isNotEmpty()) {
                item { SearchSubheading(nativePhrase("最近搜索", "Recent searches"), Icons.Filled.Search, action = { clearHistoryConfirm = true }) }
                items(history.take(8), key = { "history-${it.id}" }) { item ->
                    SearchKeywordRow(
                        keyword = item.keyword,
                        detail = nativePhrase("搜索 ${item.searchCount.coerceAtLeast(1)} 次", "${item.searchCount.coerceAtLeast(1)} searches"),
                        icon = Icons.Filled.Search,
                        onClick = { chooseKeyword(item.keyword) },
                        onDelete = {
                            token?.let { currentToken ->
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { NativeSearchApi.deleteHistory(currentToken, item.id) } }
                                        .onSuccess { history = history.filterNot { entry -> entry.id == item.id } }
                                        .onFailure { error = it.message ?: nativePhrase("搜索记录删除失败。", "Failed to delete search history.") }
                                }
                            }
                        },
                    )
                }
            }
            if (hot.isNotEmpty()) {
                item { SearchSubheading(nativePhrase("热门搜索", "Popular searches"), Icons.Filled.Fireplace) }
                items(hot, key = { "hot-${it.keyword}" }) { item ->
                    SearchKeywordRow(
                        keyword = item.keyword,
                        detail = nativePhrase("${item.searchCount} 次搜索", "${item.searchCount} searches"),
                        icon = Icons.Filled.Fireplace,
                        onClick = { chooseKeyword(item.keyword) },
                    )
                }
            }
            if (history.isEmpty() && hot.isEmpty()) item { searchEmpty(nativePhrase("输入关键词开始搜索。", "Enter a keyword to start searching.")) }
        } else {
            item {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    scopeOptions.forEach { (value, label) ->
                        FilterChip(
                            selected = scopeFilter == value,
                            onClick = { chooseScope(value) },
                            label = { Text(label, fontSize = 10.sp) },
                            border = null,
                            modifier = Modifier.testTag("native-search-scope-$value"),
                        )
                    }
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(nativePhrase("排序", "Sort"), color = HlovetUi.muted, fontSize = 11.sp)
                    listOf("relevance" to nativePhrase("综合", "Relevance"), "latest" to nativePhrase("最新", "Latest"), "popular" to nativePhrase("热门", "Popular")).forEach { (value, label) ->
                        FilterChip(
                            selected = sort == value,
                            onClick = { sort = value; page = 1 },
                            label = { Text(label, fontSize = 10.sp) },
                            border = null,
                            modifier = Modifier.testTag("native-search-sort-$value"),
                        )
                    }
                }
            }
            val categoryFilters = when (scopeFilter) {
                "navigation" -> result?.filters?.navigationCategories.orEmpty()
                "tools" -> result?.filters?.toolCategories.orEmpty()
                else -> result?.filters?.articleCategories.orEmpty()
            }
            if (scopeFilter in listOf("all", "articles", "navigation", "tools") && categoryFilters.isNotEmpty()) {
                item {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(nativePhrase("分类", "Category"), color = HlovetUi.muted, fontSize = 11.sp)
                        FilterChip(
                            selected = category.isBlank(),
                            onClick = { category = ""; page = 1 },
                            label = { Text(nativePhrase("全部", "All"), fontSize = 10.sp) },
                            border = null,
                            modifier = Modifier.testTag("native-search-category-all"),
                        )
                        categoryFilters.forEach { (label, value) ->
                            FilterChip(
                                selected = category == value,
                                onClick = { category = value; page = 1 },
                                label = { Text(label, fontSize = 10.sp) },
                                border = null,
                                modifier = Modifier.testTag("native-search-category-$value"),
                            )
                        }
                    }
                }
            }
            if (loading) item { searchEmpty(nativePhrase("正在搜索…", "Searching...")) }
            error?.let { message -> item { searchEmpty(message, isError = true) } }
            if (!loading && error == null && result != null && total == 0) {
                // 推荐项不计入搜索总数，专题和文章沿用结果页的详情跳转及返回锚点。
                item { searchEmpty(nativePhrase("没有找到匹配内容。", "No matching content found.")) }
                if (hot.isNotEmpty()) {
                    item { SearchSubheading(nativePhrase("热门搜索", "Trending searches"), Icons.Filled.Fireplace) }
                    items(hot.take(6), key = { "fallback-keyword-${it.keyword}" }) { keyword ->
                        SearchRow(keyword.keyword, "", Icons.Filled.Search) { chooseKeyword(keyword.keyword) }
                    }
                }
                fallback?.topics?.takeIf { it.isNotEmpty() }?.let { topics ->
                    item { SearchSubheading(nativePhrase("探索专题", "Explore topics"), Icons.Filled.Topic) }
                    items(topics, key = { "fallback-topic-${it.id}" }) { topic ->
                        SearchRow(topic.title, nativePhrase("${topic.articleCount} 篇文章", "${topic.articleCount} articles"), Icons.Filled.Topic) {
                            onOpenTopic(topic.slug, currentSearchState())
                        }
                    }
                }
                fallback?.resources?.takeIf { it.isNotEmpty() }?.let { resources ->
                    item { SearchSubheading(nativePhrase("积分资源", "Point resources"), Icons.Filled.MonetizationOn) }
                    items(resources, key = { "fallback-resource-${it.article.id}" }) { resource ->
                        SearchRow(resource.article.title, nativePhrase("${resource.minimumPointCost} 积分", "${resource.minimumPointCost} points"), Icons.Filled.MonetizationOn) {
                            onOpenArticle(resource.article.slug, currentSearchState())
                        }
                    }
                    item {
                        TextButton(onClick = { onOpenResourceCatalog(currentSearchState()) }, modifier = Modifier.padding(horizontal = 20.dp)) {
                            Text(nativePhrase("查看全部积分资源", "View all point resources"))
                        }
                    }
                }
            }
            result?.let { data ->
                if ((scopeFilter == "all" || scopeFilter == "articles") && data.articles.items.isNotEmpty()) {
                    item { SearchGroupHeader(nativePhrase("文章", "Articles"), data.articles.total, Icons.Filled.Article) }
                    items(data.articles.items, key = { "article-${it.id}" }) { article ->
                        SearchRow(
                            article.title,
                            "${article.authorName} · ${article.category.ifBlank { nativePhrase("随笔", "Notes") }} · ${article.viewCount} ${nativePhrase("阅读", "views")} · ${article.commentCount} ${nativePhrase("评论", "comments")}",
                            Icons.Filled.Article,
                            onClick = { onOpenArticle(article.slug, currentSearchState()) },
                            testTag = "native-search-article-${article.id}",
                        )
                    }
                }
                if ((scopeFilter == "all" || scopeFilter == "users") && data.users.items.isNotEmpty()) {
                    item { SearchGroupHeader(nativePhrase("用户", "Users"), data.users.total, Icons.Filled.Person) }
                    items(data.users.items, key = { "user-${it.id}" }) { user ->
                        SearchRow(
                            user.nickname,
                            "@${user.username}${user.roleName.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}${user.bio.takeIf { it.isNotBlank() }?.let { "\n$it" }.orEmpty()}",
                            Icons.Filled.Person,
                            testTag = "native-search-user-${user.id}",
                            onClick = { onOpenUser(user.username, currentSearchState()) },
                        )
                    }
                }
                if ((scopeFilter == "all" || scopeFilter == "navigation") && data.navigation.items.isNotEmpty()) {
                    item { SearchGroupHeader(nativePhrase("导航", "Navigation"), data.navigation.total, Icons.Filled.Explore) }
                    items(data.navigation.items, key = { "navigation-${it.id}" }) { entry ->
                        SearchRow(entry.title, "${entry.categoryName}${entry.description.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}", Icons.Filled.Explore) { onOpenEntry(entry) }
                    }
                }
                if ((scopeFilter == "all" || scopeFilter == "tools") && data.tools.items.isNotEmpty()) {
                    item { SearchGroupHeader(nativePhrase("工具", "Tools"), data.tools.total, Icons.Filled.Build) }
                    items(data.tools.items, key = { "tool-${it.id}" }) { entry ->
                        SearchRow(entry.title, "${entry.categoryName}${entry.description.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}", Icons.Filled.Build) { onOpenEntry(entry) }
                    }
                }
                if ((scopeFilter == "all" || scopeFilter == "topics") && data.topics.items.isNotEmpty()) {
                    item { SearchGroupHeader(nativePhrase("专题", "Topics"), data.topics.total, Icons.Filled.Topic) }
                    items(data.topics.items, key = { "topic-${it.id}" }) { topic ->
                        SearchRow(topic.title, "${topic.articleCount} ${nativePhrase("篇文章", "articles")} · ${topic.subscriberCount} ${nativePhrase("人订阅", "subscribers")}\n${topic.description}", Icons.Filled.Topic) { onOpenTopic(topic.slug, currentSearchState()) }
                    }
                }
                if ((scopeFilter == "all" || scopeFilter == "collections") && data.collections.items.isNotEmpty()) {
                    item { SearchGroupHeader(nativePhrase("合集", "Collections"), data.collections.total, Icons.Filled.CollectionsBookmark) }
                    items(data.collections.items, key = { "collection-${it.id}" }) { collection ->
                        SearchRow(collection.name, "${collection.articleCount} ${nativePhrase("篇文章", "articles")} · ${collection.subscriberCount} ${nativePhrase("人订阅", "subscribers")} · ${collection.ownerName}", Icons.Filled.CollectionsBookmark) { onOpenCollection(collection.id, currentSearchState()) }
                    }
                }
                if ((scopeFilter == "all" || scopeFilter == "groups") && data.groups.items.isNotEmpty()) {
                    item { SearchGroupHeader(nativePhrase("群聊", "Groups"), data.groups.total, Icons.Filled.Groups) }
                    items(data.groups.items, key = { "group-${it.id}" }) { group ->
                        SearchRow(
                            group.name,
                            "${if (group.isMember) nativePhrase("已加入", "Joined") else nativePhrase("可申请加入", "Joinable")} · ${group.memberCount} ${nativePhrase("人", "members")}${group.announcement.takeIf { it.isNotBlank() }?.let { "\n$it" }.orEmpty()}",
                            Icons.Filled.Groups,
                            testTag = "native-search-group-${group.id}",
                            onClick = { onOpenGroup(group, currentSearchState()) },
                        )
                    }
                }
                if ((scopeFilter == "all" || scopeFilter == "announcements") && data.announcements.items.isNotEmpty()) {
                    item { SearchGroupHeader(nativePhrase("站点公告", "Site announcements"), data.announcements.total, Icons.Filled.NotificationsNone) }
                    items(data.announcements.items, key = { "announcement-${it.id}" }) { announcement ->
                        SearchRow(
                            announcement.title,
                            announcement.summary.ifBlank { if (announcement.pinned) nativePhrase("置顶公告", "Pinned announcement") else nativePhrase("打开查看详情", "Open details") },
                            Icons.Filled.NotificationsNone,
                            testTag = "native-search-announcement-${announcement.id}",
                            onClick = { onOpenAnnouncement(announcement.id, currentSearchState()) },
                        )
                    }
                }
                if (maxPages > 1) {
                    item {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(nativePhrase("第 $page / $maxPages 页", "Page $page / $maxPages"), color = HlovetUi.muted, fontSize = 11.sp)
                            Row {
                                TextButton(onClick = { page -= 1 }, enabled = !loading && page > 1) { Text(nativePhrase("上一页", "Previous"), fontSize = 11.sp) }
                                TextButton(
                                    onClick = { page += 1 },
                                    enabled = !loading && page < maxPages,
                                    modifier = Modifier.testTag("native-search-next-page"),
                                ) { Text(nativePhrase("下一页", "Next"), fontSize = 11.sp) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (clearHistoryConfirm) HlovetAlertDialog(
        onDismissRequest = { clearHistoryConfirm = false },
        title = { Text(nativePhrase("清空搜索记录", "Clear search history")) },
        text = { Text(nativePhrase("确定清空当前账号的搜索记录吗？", "Clear search history for this account?")) },
        confirmButton = {
            TextButton(onClick = {
                scope.launch {
                    token?.let { withContext(Dispatchers.IO) { NativeSearchApi.clearHistory(it) } }
                    history = emptyList()
                    clearHistoryConfirm = false
                }
            }) { Text(nativePhrase("清空", "Clear"), color = HlovetUi.secondaryAccent) }
        },
        dismissButton = { TextButton(onClick = { clearHistoryConfirm = false }) { Text(nativePhrase("取消", "Cancel")) } },
    )
}

/** 返回服务端各类搜索结果的合计，供空态和查询结果使用。 */
private fun NativeSearchResult.matchCount(): Int {
    // 总数按所请求的范围计算，与当前页已加载的行数无关。
    return articles.total + users.total + navigation.total + tools.total +
        topics.total + collections.total + groups.total + announcements.total
}

/** 用服务端页数和总数/页大小共同推导可用页数，兼容旧接口缺少页数元数据的响应。 */
private fun NativeSearchGroup<*>.effectiveTotalPages(): Int {
    // 总数为零时仍保留一页，避免空结果状态被错误地判定为不可分页。
    val derived = if (pageSize > 0) ((total + pageSize - 1) / pageSize).coerceAtLeast(1) else 1
    return maxOf(totalPages.coerceAtLeast(1), derived)
}

@Composable
private fun SearchSubheading(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, action: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = HlovetUi.accent, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
        if (action != null) TextButton(onClick = action) { Text(nativePhrase("清空", "Clear"), fontSize = 11.sp) }
    }
}

@Composable
private fun SearchGroupHeader(title: String, count: Int, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = HlovetUi.accent, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(Modifier.width(5.dp))
        Text("$count", color = HlovetUi.muted, fontSize = 10.sp)
    }
}

@Composable
private fun SearchKeywordRow(
    keyword: String,
    detail: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    GlassCard(Modifier.padding(horizontal = 20.dp).fillMaxWidth().clickable(onClick = onClick), HlovetUi.rowShape) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = HlovetUi.accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) { Text(keyword, fontSize = 13.sp, fontWeight = FontWeight.SemiBold); Text(detail, color = HlovetUi.muted, fontSize = 10.sp) }
            if (onDelete != null) {
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Clear, contentDescription = nativePhrase("删除搜索记录", "Delete search history"), tint = HlovetUi.muted, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
/** 渲染带可选点击行为和测试语义标签的搜索结果行。 */
private fun SearchRow(title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector, testTag: String? = null, onClick: (() -> Unit)? = null) {
    val base = Modifier.padding(horizontal = 20.dp).fillMaxWidth().let { modifier -> testTag?.let { modifier.testTag(it) } ?: modifier }
    val rowModifier = onClick?.let { base.clickable(onClick = it) } ?: base
    GlassCard(rowModifier, HlovetUi.rowShape) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = HlovetUi.accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(detail, color = HlovetUi.muted, fontSize = 10.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            if (onClick != null) Icon(Icons.Filled.Link, null, tint = HlovetUi.muted, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun searchEmpty(message: String, isError: Boolean = false) {
    GlassCard(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), HlovetUi.rowShape) {
        Text(message, color = if (isError) HlovetUi.secondaryAccent else HlovetUi.muted, fontSize = 13.sp, modifier = Modifier.padding(18.dp))
    }
}

@Composable
private fun searchFieldColors() = HlovetUi.fieldColors()
