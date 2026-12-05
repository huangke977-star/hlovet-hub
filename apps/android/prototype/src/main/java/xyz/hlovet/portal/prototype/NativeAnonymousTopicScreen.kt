@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package xyz.hlovet.portal.prototype

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 区分公开讨论和管理员审核入口，权限不足时不得退回公开模式。 */
internal enum class NativeAnonymousTopicAccess {
    Public,
    Management,
    Denied,
}

/** 根据 management 请求和 isAdministrator 权限返回入口类型，Denied 表示不可加载管理数据。 */
internal fun nativeAnonymousTopicAccess(management: Boolean, isAdministrator: Boolean): NativeAnonymousTopicAccess = when {
    // 公开入口不因当前账号有管理权限而自动升级为审核模式。
    !management -> NativeAnonymousTopicAccess.Public
    isAdministrator -> NativeAnonymousTopicAccess.Management
    else -> NativeAnonymousTopicAccess.Denied
}

/** 记录一次详情读取失败，重试时沿用同一话题和历史消息游标。 */
private data class AnonymousTopicLoadFailure(val id: Int, val beforeSequence: Int?, val message: String)

/** 绑定系统附件选择与发起的话题草稿，同一话题重开后使用新的关闭版本。 */
private data class AnonymousTopicFilePickerOrigin(val topicId: Int, val dismissVersion: Int)

// 与 PC 发言输入区及创建消息接口的正文上限一致。
private const val ANONYMOUS_MESSAGE_MAX_LENGTH = 2_000

/** 返回当前话题是否能发言，输入区和提交入口共用此规则。 */
private fun NativeAnonymousTopicSummary.acceptsMessages(): Boolean {
    // 隐藏或关闭的话题即使能查看详情，也不能发送正文或附件。
    return status == "active" && !isHidden
}

/** 合并历史消息与当前窗口，保留当前窗口中同编号消息的最新互动状态。 */
private fun mergeAnonymousTopicMessages(
    olderMessages: List<NativeAnonymousTopicMessage>,
    currentMessages: List<NativeAnonymousTopicMessage>,
): List<NativeAnonymousTopicMessage> {
    // 历史回包可能覆盖当前窗口的边界消息，先排除已存在的编号，再按当前阅读顺序保留消息。
    val currentIds = currentMessages.map { it.id }.toSet()
    return olderMessages.filterNot { it.id in currentIds }
        .plus(currentMessages)
        .distinctBy { it.id }
}

/** 展示 session 对应的匿名列表与讨论弹窗；management 仅用于审核入口，onBack 返回宿主。
 * @param session 当前登录会话；为空时按访客身份访问公开匿名内容。
 * @param management 是否来自管理员审核入口；开启时必须校验管理员权限和登录令牌。
 * @param showBackNavigation 是否显示返回宿主的导航控件。
 * @param onBack 返回上级页面的操作。
 */
@Composable
internal fun NativeAnonymousTopicsScreen(
    session: NativeSession?,
    management: Boolean = false,
    showBackNavigation: Boolean = true,
    onBack: () -> Unit,
) {
    // 话题、编辑草稿和匿名身份留在本页面，公开与管理请求沿用同一套组件及服务端权限。
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val access = nativeAnonymousTopicAccess(
        management = management,
        isAdministrator = session?.isSuperAdmin == true || session?.isAdministrator == true,
    )
    val manager = access == NativeAnonymousTopicAccess.Management
    val managementDenied = access == NativeAnonymousTopicAccess.Denied
    var page by remember { mutableIntStateOf(1) }
    var pageTotal by remember { mutableIntStateOf(1) }
    var items by remember { mutableStateOf<List<NativeAnonymousTopicSummary>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf("time") }
    var visibility by remember { mutableStateOf("visible") }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var listError by remember { mutableStateOf<String?>(null) }
    var createError by remember { mutableStateOf<String?>(null) }
    var identityError by remember { mutableStateOf<String?>(null) }
    var detailError by remember { mutableStateOf<String?>(null) }
    var topicLoadFailure by remember { mutableStateOf<AnonymousTopicLoadFailure?>(null) }
    var favoriteError by remember { mutableStateOf<String?>(null) }
    var favoritePending by remember { mutableStateOf(false) }
    var topic by remember { mutableStateOf<NativeAnonymousTopicDetail?>(null) }
    var topicLoading by remember { mutableStateOf(false) }
    // 写入可以晚于弹窗关闭完成，关闭次数用于区分再次打开的同一话题。
    var topicDismissVersion by remember { mutableIntStateOf(0) }
    var createOpen by remember { mutableStateOf(false) }
    var identityOpen by remember { mutableStateOf(false) }
    var identityCreate by remember { mutableStateOf(false) }
    var titleDraft by remember { mutableStateOf("") }
    var nicknameDraft by remember { mutableStateOf("") }
    var passwordDraft by remember { mutableStateOf("") }
    var identityNickname by remember { mutableStateOf("") }
    var identityPassword by remember { mutableStateOf("") }
    var messageDraft by remember { mutableStateOf("") }
    var pendingFiles by remember { mutableStateOf<List<NativeUploadFile>>(emptyList()) }
    // 记录打开选择器时的话题与弹窗版本，返回结果只能交给原来的草稿。
    var filePickerOrigin by remember { mutableStateOf<AnonymousTopicFilePickerOrigin?>(null) }
    var filterDialogOpen by remember { mutableStateOf(false) }
    val topicListState = rememberLazyListState()
    val listRequestGeneration = remember { NativeRequestGeneration() }
    val topicRequestGeneration = remember { NativeRequestGeneration() }

    // 系统选择器返回时重新核对话题状态，再校验附件限制；拒绝时保留已有草稿。
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        val origin = filePickerOrigin
        filePickerOrigin = null
        val selected = topic?.summary ?: return@rememberLauncherForActivityResult
        if (origin == null || origin.topicId != selected.id || origin.dismissVersion != topicDismissVersion ||
            uris.isEmpty() || saving || !selected.acceptsMessages()
        ) return@rememberLauncherForActivityResult
        if (nativeAttachmentSelectionExceedsLimit(pendingFiles.size, uris.size)) {
            detailError = nativePhrase(
                "一条匿名发言最多包含 $NATIVE_CHAT_MAX_ATTACHMENTS 个附件。",
                "An anonymous message can include up to $NATIVE_CHAT_MAX_ATTACHMENTS attachments.",
            )
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    uris.map { uri -> readNativeChatUploadFile(context, uri) }
                }
            }.onSuccess { files ->
                // 读取完成时仍需确认原弹窗在场且允许发言，重新打开同一话题属于新草稿。
                val current = topic?.summary
                if (current?.id != origin.topicId || origin.dismissVersion != topicDismissVersion ||
                    saving || !current.acceptsMessages()
                ) return@onSuccess
                if (nativeAttachmentSelectionExceedsLimit(pendingFiles.size, files.size)) {
                    detailError = nativePhrase(
                        "一条匿名发言最多包含 $NATIVE_CHAT_MAX_ATTACHMENTS 个附件。",
                        "An anonymous message can include up to $NATIVE_CHAT_MAX_ATTACHMENTS attachments.",
                    )
                } else if ((pendingFiles + files).sumOf { it.bytes.size.toLong() } > NATIVE_CHAT_MAX_BATCH_BYTES) {
                    detailError = nativePhrase("附件总大小不能超过 50 MB。", "Attachments cannot exceed 50 MB in total.")
                } else {
                    pendingFiles += files
                }
            }.onFailure {
                // 读取失败也只显示在发起选择的弹窗里。
                if (topic?.summary?.id == origin.topicId && origin.dismissVersion == topicDismissVersion) {
                    detailError = it.message ?: nativePhrase("附件读取失败。", "Could not read the attachment.")
                }
            }
        }
    }

    /**
     * 读取当前公开或管理范围内的话题；追加失败时保留已读页面。
     * @param reset 为 true 时重读第一页，否则追加下一页。
     */
    fun loadTopics(reset: Boolean = true) {
        // 只有追加分页需要等待当前请求结束；新的搜索或筛选条件必须开启新代际，不能被旧请求阻塞。
        if (!reset && loading) return
        // 管理权限拒绝不能降级成公开列表。
        if (managementDenied) {
            listError = nativePhrase("需要管理员权限才能打开匿名话题管理。", "Administrator access is required to manage anonymous topics.")
            loading = false
            return
        }
        // 管理入口的登录令牌失效时停止请求，禁止静默退回权限范围更窄但语义不同的公开列表。
        if (management && session?.accessToken.isNullOrBlank()) {
            listError = nativePhrase("管理员登录状态已失效，请重新登录。", "The administrator session has expired. Please sign in again.")
            loading = false
            return
        }
        // 每次重读或分页都登记请求代际，回包只允许更新当前条件对应的列表。
        val requestGeneration = listRequestGeneration.begin()
        loading = true
        listError = null
        val targetPage = if (reset) 1 else page + 1
        if (reset) {
            // 新条件开始后立即移除旧结果，避免旧关键词的内容在等待期间继续显示。
            page = 1
            pageTotal = 1
            items = emptyList()
        }
        // 网络在 IO 线程执行，成功后以稳定编号合并；失败保留当前列表并反馈原因。
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    if (manager && session?.accessToken?.isNotBlank() == true) {
                        NativeAnonymousTopicApi.listAdmin(session.accessToken, targetPage, if (management) 20 else 12, query, sort, visibility)
                    } else {
                        NativeAnonymousTopicApi.list(context, targetPage, 12, query, sort)
                    }
                }
            }.onSuccess { result ->
                if (listRequestGeneration.isCurrent(requestGeneration)) {
                    // 第一页替换旧条件，后续页按稳定话题编号合并，避免分页重复。
                    items = if (reset) result.items else (items + result.items).distinctBy { it.id }
                    page = result.page
                    pageTotal = result.totalPages
                    listError = null
                    // 读到第一页即可恢复喜欢按钮，不重发先前结果不明的切换请求。
                    if (reset) favoriteError = null
                }
            }.onFailure {
                if (listRequestGeneration.isCurrent(requestGeneration)) {
                    // 列表错误独立于详情和编辑弹窗，触底失败不会污染其它操作的错误提示。
                    listError = it.message ?: nativePhrase("匿名话题加载失败，请稍后重试。", "Could not load anonymous topics. Please try again later.")
                }
            }
            // 旧请求结束时不能关闭新请求的加载状态。
            if (listRequestGeneration.isCurrent(requestGeneration)) loading = false
        }
    }

    /**
     * 读取指定话题的最新消息，或按消息序号向前加载历史；失败时保留当前阅读内容。
     * @param id 要读取的话题编号。
     * @param beforeSequence 仅读取该序号之前的消息；为空时读取最新消息窗口。
     */
    fun loadTopic(id: Int, beforeSequence: Int? = null) {
        // 详情与列表使用相同角色范围，管理权限不足时不请求任何详情。
        if (managementDenied) {
            detailError = nativePhrase("需要管理员权限才能打开匿名话题管理。", "Administrator access is required to manage anonymous topics.")
            return
        }
        // 管理页面的详情读取必须携带登录令牌，不能在会话失效后回落到公开详情接口。
        if (management && session?.accessToken.isNullOrBlank()) {
            detailError = nativePhrase("管理员登录状态已失效，请重新登录。", "The administrator session has expired. Please sign in again.")
            return
        }
        // 详情切换、刷新和加载历史都开启新代际，旧话题的迟到回包不能覆盖当前弹窗。
        val requestGeneration = topicRequestGeneration.begin()
        topicLoading = true
        topicLoadFailure = null
        // 历史消息按服务端编号去重，最新窗口由服务端重新核对可见性。
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    if (manager && session?.accessToken?.isNotBlank() == true) {
                        NativeAnonymousTopicApi.getAdmin(session.accessToken, id, beforeSequence)
                    } else {
                        NativeAnonymousTopicApi.get(context, id, beforeSequence)
                    }
                }
            }.onSuccess { result ->
                // 只有当前详情代际仍有效时，才合并消息并打开对应话题。
                if (topicRequestGeneration.isCurrent(requestGeneration)) {
                    val opened = topic
                    val detail = if (beforeSequence != null && opened?.summary?.id == id) {
                        result.copy(messages = mergeAnonymousTopicMessages(result.messages, opened.messages))
                    } else result
                    topic = detail
                }
            }.onFailure {
                // 加载失败保留原阅读内容，并按当前目标记录独立重试入口；动作错误仍使用 detailError。
                if (topicRequestGeneration.isCurrent(requestGeneration)) {
                    topicLoadFailure = AnonymousTopicLoadFailure(
                        id,
                        beforeSequence,
                        it.message ?: nativePhrase("无法打开匿名话题。", "Could not open the anonymous topic."),
                    )
                }
            }
            // 旧详情结束时不能误关闭新详情的加载状态。
            if (topicRequestGeneration.isCurrent(requestGeneration)) topicLoading = false
        }
    }

    // 搜索输入短暂防抖；筛选和会话变化时重新读取真实列表。
    LaunchedEffect(query, sort, visibility, manager, management, session?.accessToken) {
        // 搜索和筛选只更新列表，已选话题的读取与失败重试仍沿用原话题编号。
        topicListState.scrollToItem(0)
        delay(if (query.isBlank()) 0 else 220)
        loadTopics()
    }

    // 话题列表接近底部时自动请求下一页，让匿名内容保持连续阅读体验。
    LaunchedEffect(topicListState, page, pageTotal, loading, listError) {
        snapshotFlow {
            val layout = topicListState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: 0
            layout.totalItemsCount > 0 && lastVisible >= layout.totalItemsCount - 3
        }.collect { nearEnd ->
            // 分页失败后不在底部循环重试，用户通过明确按钮决定何时再次请求。
            if (nearEnd && !loading && page < pageTotal && listError.isNullOrBlank()) loadTopics(reset = false)
        }
    }

    LaunchedEffect(topic?.summary?.id, manager, management, session?.accessToken) {
        val id = topic?.summary?.id ?: return@LaunchedEffect
        while (true) {
            delay(5_000)
            // 轮询不覆盖历史加载错误，也不在保存操作提交期间读取旧的审核状态。
            if (topic?.summary?.id == id && !saving && !topicLoading && topicLoadFailure == null) loadTopic(id)
        }
    }

    /** 打开全新的创建草稿，同时清理前一次操作的错误反馈。 */
    fun openCreate() {
        // 每次发起都从空草稿开始，不带入其它话题的昵称和密码。
        titleDraft = ""
        nicknameDraft = ""
        passwordDraft = ""
        createError = null
        createOpen = true
    }

    /** 提交当前话题草稿，成功后保存创建者身份并打开详情；失败保留弹窗输入。 */
    fun createTopic() {
        // 防止重复创建和无效草稿进入网络请求。
        if (saving || titleDraft.isBlank() || nicknameDraft.isBlank() || passwordDraft.length < 6) return
        saving = true
        createError = null
        // 只有服务端创建成功才绑定新身份，不能在失败时丢失用户输入。
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) { NativeAnonymousTopicApi.create(context, titleDraft, nicknameDraft, passwordDraft) }
            }.onSuccess { created ->
                NativeAnonymousTopicApi.saveIdentity(context, created.summary.id, created.identity)
                createOpen = false
                items = emptyList()
                loadTopics()
                loadTopic(created.summary.id)
            }.onFailure { createError = it.message ?: nativePhrase("发起匿名话题失败。", "Could not create the anonymous topic.") }
            saving = false
        }
    }

    /** 通过当前话题密码创建或恢复昵称，成功才覆盖该话题的本地身份。 */
    fun claimIdentity() {
        // 本地身份只属于当前话题，重复提交期间不得启动第二次恢复。
        val current = topic ?: return
        if (saving || identityPassword.length < 6) return
        saving = true
        identityError = null
        // 失败将具体错误保留在身份弹窗，成功后清除本次密码草稿。
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    NativeAnonymousTopicApi.claimIdentity(
                        context = context,
                        topicId = current.summary.id,
                        password = identityPassword,
                        nickname = identityNickname.takeIf { identityCreate },
                        create = identityCreate,
                    )
                }
            }.onSuccess { identity ->
                NativeAnonymousTopicApi.saveIdentity(context, current.summary.id, identity)
                identityOpen = false
                identityPassword = ""
                identityNickname = ""
            }.onFailure { identityError = it.message ?: nativePhrase("无法设置或恢复昵称。", "Could not set or restore the nickname.") }
            saving = false
        }
    }

    /** 提交当前话题的发言，服务端确认后更新仍打开的详情和列表。 */
    fun sendMessage() {
        // 以提交时的话题、正文和附件为准，弹窗关闭后修改的草稿不影响已经提交的请求。
        val current = topic ?: return
        val draft = messageDraft
        val attachments = pendingFiles
        if (!current.summary.acceptsMessages() || saving || (draft.isBlank() && attachments.isEmpty())) return
        val topicId = current.summary.id
        val dismissVersion = topicDismissVersion
        saving = true
        detailError = null
        // 仅使用当前话题的匿名凭据，登录账号本身不代表匿名身份。
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val identity = NativeAnonymousTopicApi.readIdentity(context, topicId)
                    NativeAnonymousTopicApi.sendMessage(context, topicId, draft, identity?.identityToken, attachments)
                }
            }.onSuccess { sent ->
                // 仅更新提交时的弹窗。直接使用服务端返回的消息，保留用户已经读到的历史。
                val opened = topic?.takeIf { it.summary.id == topicId && topicDismissVersion == dismissVersion }
                if (opened != null) {
                    // 在途读取可能早于写入快照，避免迟到的列表窗口覆盖已确认的消息。
                    if (topicLoading) {
                        topicRequestGeneration.invalidate()
                        topicLoading = false
                    }
                    val newCount = if (opened.messages.any { it.id == sent.id }) 0 else 1
                    topic = opened.copy(
                        summary = opened.summary.copy(messageCount = opened.summary.messageCount + newCount),
                        messages = opened.messages.filterNot { it.id == sent.id } + sent,
                    )
                    messageDraft = ""
                    pendingFiles = emptyList()
                }
                // 发言已经保存，即使用户离开详情也刷新列表中的计数和排序。
                loadTopics()
            }.onFailure {
                // 写入失败时保留原稿，仅在原来的弹窗中提示。
                if (topic?.summary?.id == topicId && topicDismissVersion == dismissVersion) {
                    detailError = it.message ?: nativePhrase("匿名发言失败。", "Could not send the anonymous message.")
                }
            }
            saving = false
        }
    }

    /** 对 message 执行 value 点赞/踩切换，以服务端计数替换同编号消息。 */
    fun react(message: NativeAnonymousTopicMessage, value: String) {
        // 服务端负责单访客反应互斥，本地不自行叠加计数。
        detailError = null
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) { NativeAnonymousTopicApi.react(context, message.id, value) }
            }.onSuccess { updated ->
                topic = topic?.copy(messages = topic!!.messages.map { if (it.id == updated.id) updated else it })
                loadTopics()
            }.onFailure { detailError = it.message ?: nativePhrase("操作失败。", "Action failed.") }
        }
    }

    /**
     * 切换访客喜欢状态，同步列表及已打开详情；未收到确认时先读取列表再允许切换。
     * @param item 要切换喜欢状态的话题摘要。
     */
    fun favorite(item: NativeAnonymousTopicSummary) {
        // 切换接口不幂等：请求中禁用重复点击，异常后先从服务端读取实际状态。
        if (favoritePending || favoriteError != null) return
        favoritePending = true
        scope.launch {
            // 计数和状态以服务端确认值为准；排行榜则由服务端重新排序和分页。
            runCatching {
                withContext(Dispatchers.IO) { NativeAnonymousTopicApi.favorite(context, item.id) }
            }.onSuccess { value ->
                val favorited = value.optBoolean("favorited")
                val count = value.optInt("favoriteCount", item.favoriteCount)
                items = items.map { current ->
                    if (current.id == item.id) current.copy(favorited = favorited, favoriteCount = count) else current
                }
                topic?.takeIf { it.summary.id == item.id }?.let { current ->
                    topic = current.copy(summary = current.summary.copy(favorited = favorited, favoriteCount = count))
                }
                if (sort == "favorites" || sort == "home") loadTopics()
            }.onFailure {
                // 请求失败不代表服务端没写入，只发 GET 确认，避免把已生效的喜欢反向切换。
                favoriteError = nativePhrase("无法确认喜欢状态，请刷新列表。", "Could not confirm the favorite status. Refresh the list.")
            }
            favoritePending = false
        }
    }

    /** 由创建者或当前管理入口切换话题关闭状态，不把普通登录身份当作权限。 */
    fun changeTopicStatus() {
        // 等待已发出的详情读取完成，再保存状态，避免旧回包恢复原来的发言权限。
        val current = topic ?: return
        if (saving || topicLoading) return
        // 权限取决于管理入口或该话题创建者凭据，与是否登录无关。
        val nextStatus = if (current.summary.status == "active") "closed" else "active"
        val identity = NativeAnonymousTopicApi.readIdentity(context, current.summary.id)
        if (!manager && identity?.isCreator != true) {
            detailError = nativePhrase("只有话题创建者或管理员可以操作话题状态。", "Only the topic creator or an administrator can change its status.")
            return
        }
        val dismissVersion = topicDismissVersion
        saving = true
        detailError = null
        // 管理员走登录鉴权，创建者走话题凭据；服务端确认后保留访客收藏状态。
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    if (manager && !session?.accessToken.isNullOrBlank()) {
                        NativeAnonymousTopicApi.updateTopic(session!!.accessToken, current.summary.id, status = nextStatus)
                    } else {
                        NativeAnonymousTopicApi.updateTopicAsCreator(context, current.summary.id, nextStatus, identity!!.identityToken)
                    }
                }
            }.onSuccess { updated ->
                // 状态回包只更新发起保存时的弹窗，列表始终重新读取已保存的状态。
                val opened = topic
                if (opened?.summary?.id == current.summary.id && topicDismissVersion == dismissVersion) {
                    topic = opened.copy(summary = updated.copy(favorited = opened.summary.favorited))
                }
                loadTopics()
            }.onFailure {
                // 用户已关闭原弹窗时，失败提示不出现在后来打开的话题。
                if (topic?.summary?.id == current.summary.id && topicDismissVersion == dismissVersion) {
                    detailError = it.message ?: nativePhrase("话题状态更新失败。", "Could not update the topic status.")
                }
            }
            saving = false
        }
    }

    /** 管理员切换当前话题可见性，失败保留详情和现有审核状态。 */
    fun toggleTopicHidden() {
        // 公开模式不能调用审核接口；读取期间不能并行切换状态。
        val current = topic ?: return
        val token = session?.accessToken
        if (!manager || token.isNullOrBlank() || saving || topicLoading) return
        val dismissVersion = topicDismissVersion
        saving = true
        detailError = null
        // 隐藏/恢复由服务端执行，返回后刷新列表对应的筛选范围。
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { NativeAnonymousTopicApi.updateTopic(token, current.summary.id, isHidden = !current.summary.isHidden) } }
                .onSuccess { updated ->
                    // 只刷新发起操作的详情，列表按当前筛选读取审核结果。
                    val opened = topic
                    if (opened?.summary?.id == current.summary.id && topicDismissVersion == dismissVersion) {
                        topic = opened.copy(summary = updated.copy(favorited = opened.summary.favorited))
                    }
                    loadTopics()
                }
                .onFailure {
                    // 审核失败只显示在发起操作的弹窗。
                    if (topic?.summary?.id == current.summary.id && topicDismissVersion == dismissVersion) {
                        detailError = it.message ?: nativePhrase("话题可见性更新失败。", "Could not update the topic visibility.")
                    }
                }
            saving = false
        }
    }

    /**
     * 切换当前话题中的消息可见性，成功后刷新列表计数。
     * @param message 管理员选择隐藏或恢复的消息。
     */
    fun toggleMessageHidden(message: NativeAnonymousTopicMessage) {
        // 管理请求使用当前登录令牌，已有读取或保存进行时避免提交相冲突的状态。
        val current = topic ?: return
        val token = session?.accessToken
        if (!manager || token.isNullOrBlank() || saving || topicLoading) return
        val dismissVersion = topicDismissVersion
        saving = true
        detailError = null
        // 以服务端返回的消息替换目标行，保留同一弹窗中已读取的历史。
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { NativeAnonymousTopicApi.updateMessage(token, message.id, !message.isHidden) } }
                .onSuccess { updated ->
                    val opened = topic
                    if (opened?.summary?.id == current.summary.id && topicDismissVersion == dismissVersion) {
                        topic = opened.copy(messages = opened.messages.map { if (it.id == updated.id) updated else it })
                    }
                    loadTopics()
                }
                .onFailure {
                    // 关闭后重新打开的话题沿用它自己的错误反馈。
                    if (topic?.summary?.id == current.summary.id && topicDismissVersion == dismissVersion) {
                        detailError = it.message ?: nativePhrase("消息可见性更新失败。", "Could not update the message visibility.")
                    }
                }
            saving = false
        }
    }

    // 列表、创建、身份和详情分别维护错误状态，避免一个区域的失败提示串到其他弹窗。
    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            // 公开匿名页把发起入口移出首行，避免搜索框被操作按钮挤窄；管理页继续使用顶部新增按钮。
            if (!management && !managementDenied) {
                FloatingActionButton(
                    onClick = { if (!saving) openCreate() },
                    modifier = Modifier.testTag("anonymous-topic-create-fab"),
                    containerColor = HlovetUi.accent,
                    contentColor = Color.White,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = nativePhrase("发起匿名话题", "Create anonymous topic"))
                }
            }
        },
        topBar = {
            if (management || showBackNavigation) {
                TopAppBar(
                    title = {
                        Text(
                            if (management) nativePhrase("匿名话题管理", "Anonymous topic management")
                            else nativePhrase("匿名", "Anonymous"),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = nativePhrase("返回", "Back")) } },
                    actions = {
                        if (management && !managementDenied) {
                            IconButton(onClick = { loadTopics() }, enabled = !loading && !saving) { Icon(Icons.Filled.Refresh, contentDescription = nativePhrase("刷新", "Refresh")) }
                            IconButton(onClick = ::openCreate, enabled = !saving, modifier = Modifier.testTag("anonymous-topic-create")) { Icon(Icons.Filled.Add, contentDescription = nativePhrase("发起匿名话题", "Create anonymous topic")) }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            // 搜索工具栏固定在匿名信息流上方，筛选入口不会随列表滚动离开首屏。
            if (!managementDenied) {
                NativeFeedToolbar(
                    query = query,
                    onQueryChange = { query = it },
                    onClearQuery = { query = "" },
                    onFilterClick = { filterDialogOpen = true },
                    queryTag = "anonymous-topic-search",
                    filterTag = "anonymous-topic-filter",
                    placeholder = nativePhrase("搜索匿名话题", "Search anonymous topics"),
                    searchContentDescription = nativePhrase("搜索匿名话题", "Search anonymous topics"),
                    clearContentDescription = nativePhrase("清除搜索", "Clear search"),
                    filterContentDescription = nativePhrase("筛选", "Filter"),
                    hasActiveFilter = sort != "time" || (manager && visibility != "visible"),
                )
                // 工具栏与匿名话题流直接衔接，避免分隔线把第一条内容继续向下推。
            }
            // 喜欢结果未确认时保留原列表，只提供只读刷新入口。
            favoriteError?.let { message ->
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("anonymous-topic-favorite-error"),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(message, color = HlovetUi.secondaryAccent, fontSize = 12.sp)
                    TextButton(
                        onClick = { loadTopics() },
                        enabled = !loading,
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                        modifier = Modifier.testTag("anonymous-topic-favorite-refresh"),
                    ) {
                        Text(nativePhrase("刷新列表", "Refresh list"), fontSize = 12.sp)
                    }
                }
            }
            // 初次打开失败时把重试放在滚动区外，无需返回列表顶部即可重试。
            topicLoadFailure?.takeIf { topic == null }?.let { failure ->
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).testTag("anonymous-topic-load-error"),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(failure.message, color = HlovetUi.secondaryAccent, fontSize = 12.sp)
                    TextButton(
                        onClick = { loadTopic(failure.id, failure.beforeSequence) },
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                        modifier = Modifier.testTag("anonymous-topic-load-retry"),
                    ) {
                        Text(nativePhrase("重试打开", "Retry open"), fontSize = 12.sp)
                    }
                }
            }
            LazyColumn(
                state = topicListState,
                modifier = Modifier.fillMaxWidth().weight(1f).testTag("anonymous-topic-list"),
                // 列表从工具栏下一行直接开始，避免额外卡片边距挤压匿名话题内容。
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                if (managementDenied) {
                    item {
                        Text(nativePhrase("当前账号没有匿名话题管理权限。", "This account cannot manage anonymous topics."), color = HlovetUi.secondaryAccent, fontSize = 13.sp)
                    }
                }
                listError?.let { message ->
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(message, color = HlovetUi.secondaryAccent, fontSize = 12.sp)
                            TextButton(
                                onClick = {
                                    // 已有内容只重试下一页；首屏失败则重新读取当前条件的第一页。
                                    listError = null
                                    loadTopics(reset = items.isEmpty())
                                },
                                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                            ) {
                                Text(nativePhrase("重试", "Retry"), fontSize = 12.sp)
                            }
                        }
                    }
                }
                if (loading && items.isEmpty()) item { Text(nativePhrase("正在读取匿名话题…", "Loading anonymous topics..."), color = HlovetUi.muted, fontSize = 12.sp) }
                if (!managementDenied && !loading && listError.isNullOrBlank() && items.isEmpty()) item { Text(nativePhrase("暂时没有匿名话题。发起一个让大家聊聊。", "No anonymous topics yet. Start one for the community."), color = HlovetUi.muted, fontSize = 12.sp) }
                items(items, key = { it.id }) { item ->
                    AnonymousTopicListRow(
                        item = item,
                        favoriteEnabled = !favoritePending && favoriteError == null,
                        onOpen = { loadTopic(item.id) },
                        onFavorite = { favorite(item) },
                    )
                }
                if (loading && items.isNotEmpty()) item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text(nativePhrase("正在加载更多…", "Loading more..."), color = HlovetUi.muted, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (filterDialogOpen) {
        HlovetAlertDialog(
            onDismissRequest = { filterDialogOpen = false },
            title = { Text(nativePhrase("筛选匿名话题", "Filter anonymous topics")) },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(nativePhrase("排序方式", "Sort by"), color = HlovetUi.muted, fontSize = 12.sp)
                    // 将 PC 首页的话题推荐放在移动端匿名页的排序选项中，沿用现有底部导航。
                    listOf(
                        "time" to nativePhrase("最近活跃", "Recently active"),
                        "home" to nativePhrase("综合推荐", "Recommended"),
                        "participation" to nativePhrase("参与最多", "Most participation"),
                        "likes" to nativePhrase("点赞最多", "Most liked"),
                        "favorites" to nativePhrase("喜欢最多", "Most favorited"),
                    ).forEach { (value, label) ->
                        TextButton(onClick = { sort = value; filterDialogOpen = false }, modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(label, fontSize = 13.sp)
                                if (sort == value) Icon(Icons.Filled.Done, contentDescription = nativePhrase("当前排序", "Current sorting"), tint = HlovetUi.accent, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (manager) {
                        Text(nativePhrase("可见性", "Visibility"), color = HlovetUi.muted, fontSize = 12.sp)
                        listOf("visible" to nativePhrase("正常", "Visible"), "hidden" to nativePhrase("已隐藏", "Hidden"), "all" to nativePhrase("全部", "All")).forEach { (value, label) ->
                            TextButton(onClick = { visibility = value; filterDialogOpen = false }, modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(label, fontSize = 13.sp)
                                    if (visibility == value) Icon(Icons.Filled.Done, contentDescription = nativePhrase("当前可见性", "Current visibility"), tint = HlovetUi.accent, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    if (!management) {
                        TextButton(
                            onClick = { filterDialogOpen = false; loadTopics() },
                            enabled = !loading && !saving,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(nativePhrase("刷新列表", "Refresh list"), fontSize = 13.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { filterDialogOpen = false }) { Text(nativePhrase("关闭", "Close")) } },
        )
    }

    if (createOpen) {
        HlovetAlertDialog(
            onDismissRequest = { if (!saving) createOpen = false },
            title = { Text(nativePhrase("发起匿名话题", "Create anonymous topic")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(titleDraft, { titleDraft = it.take(120) }, modifier = Modifier.fillMaxWidth().testTag("anonymous-topic-create-title"), singleLine = true, label = { Text(nativePhrase("话题", "Topic")) }, colors = loginFieldColors())
                    OutlinedTextField(nicknameDraft, { nicknameDraft = it.take(32) }, modifier = Modifier.fillMaxWidth().testTag("anonymous-topic-create-nickname"), singleLine = true, label = { Text(nativePhrase("昵称", "Nickname")) }, colors = loginFieldColors())
                    // 密码用于跨设备恢复创建者身份，输入时遮蔽字符并使用密码键盘。
                    OutlinedTextField(
                        value = passwordDraft,
                        onValueChange = { passwordDraft = it.take(128) },
                        modifier = Modifier.fillMaxWidth().testTag("anonymous-topic-create-password"),
                        singleLine = true,
                        label = { Text(nativePhrase("密码（至少 6 位，用于恢复昵称）", "Password (at least 6 characters, used to restore the nickname)")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = loginFieldColors(),
                    )
                    if (!createError.isNullOrBlank()) Text(createError!!, color = HlovetUi.secondaryAccent, fontSize = 12.sp, modifier = Modifier.testTag("anonymous-create-error"))
                }
            },
            confirmButton = { TextButton(onClick = ::createTopic, enabled = !saving && titleDraft.isNotBlank() && nicknameDraft.isNotBlank() && passwordDraft.length >= 6, modifier = Modifier.testTag("anonymous-topic-create-submit")) { Text(if (saving) nativePhrase("创建中…", "Creating...") else nativePhrase("创建并进入", "Create and open")) } },
            dismissButton = { TextButton(onClick = { createOpen = false }, enabled = !saving) { Text(nativePhrase("取消", "Cancel")) } },
        )
    }

    if (identityOpen) {
        HlovetAlertDialog(
            onDismissRequest = { if (!saving) identityOpen = false },
            title = { Text(if (identityCreate) nativePhrase("创建昵称", "Create nickname") else nativePhrase("获取昵称", "Restore nickname")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (identityCreate) nativePhrase("昵称和密码只在当前话题内绑定，创建后不能修改。", "The nickname and password only apply to this topic and cannot be changed later.") else nativePhrase("输入已绑定的密码，即可恢复这个话题中的昵称。", "Enter the linked password to restore this topic nickname."), color = HlovetUi.muted, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HlovetCheckbox(identityCreate, { identityCreate = it }, enabled = !saving)
                        Text(nativePhrase("创建新昵称", "Create a new nickname"), fontSize = 12.sp)
                    }
                    if (identityCreate) OutlinedTextField(identityNickname, { identityNickname = it.take(32) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(nativePhrase("昵称", "Nickname")) }, colors = loginFieldColors())
                    // 创建或恢复昵称共用密码字段，不在界面上显示可重复使用的原文。
                    OutlinedTextField(
                        value = identityPassword,
                        onValueChange = { identityPassword = it.take(128) },
                        modifier = Modifier.fillMaxWidth().testTag("anonymous-identity-password"),
                        singleLine = true,
                        label = { Text(nativePhrase("密码", "Password")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = loginFieldColors(),
                    )
                    if (!identityError.isNullOrBlank()) Text(identityError!!, color = HlovetUi.secondaryAccent, fontSize = 12.sp, modifier = Modifier.testTag("anonymous-identity-error"))
                }
            },
            confirmButton = { TextButton(onClick = ::claimIdentity, enabled = !saving && identityPassword.length >= 6 && (!identityCreate || identityNickname.isNotBlank()), modifier = Modifier.testTag("anonymous-identity-submit")) { Text(if (saving) nativePhrase("处理中…", "Working...") else nativePhrase("确认", "Confirm")) } },
            dismissButton = { TextButton(onClick = { identityOpen = false }, enabled = !saving) { Text(nativePhrase("取消", "Cancel")) } },
        )
    }

    topic?.let { selected ->
        // 只有当前话题的失败可以在详情内重试，执行时沿用记录的请求游标。
        val failure = topicLoadFailure?.takeIf { it.id == selected.summary.id }
        AnonymousTopicDialog(
            context = context,
            topic = selected,
            manager = manager,
            loading = topicLoading,
            saving = saving,
            message = messageDraft,
            pendingFiles = pendingFiles,
            detailError = detailError,
            topicLoadError = failure?.message,
            onRetryLoad = { failure?.let { loadTopic(it.id, it.beforeSequence) } },
            // 限制粘贴和键盘录入长度，避免客户端接收服务端会拒绝的超长正文。
            onMessageChange = { messageDraft = it.take(ANONYMOUS_MESSAGE_MAX_LENGTH) },
            onClose = {
                // 关闭详情立即废弃正在进行的请求，避免迟到回包重新写入已关闭的弹窗。
                topicRequestGeneration.invalidate()
                topicDismissVersion += 1
                topic = null
                topicLoading = false
                identityOpen = false
                identityError = null
                detailError = null
                topicLoadFailure = null
                messageDraft = ""
                identityNickname = ""
                identityPassword = ""
                pendingFiles = emptyList()
            },
            onLoadOlder = { selected.messages.firstOrNull()?.sequence?.let { loadTopic(selected.summary.id, it) } },
            onOpenIdentity = {
                val identity = NativeAnonymousTopicApi.readIdentity(context, selected.summary.id)
                identityCreate = false
                identityNickname = identity?.nickname.orEmpty()
                identityPassword = ""
                identityError = null
                identityOpen = true
            },
            onPickFiles = {
                // 系统窗口与附件读取均是异步操作，打开前先把结果归属绑定到当前草稿。
                filePickerOrigin = AnonymousTopicFilePickerOrigin(selected.summary.id, topicDismissVersion)
                filePicker.launch(arrayOf("image/*", "video/*", "audio/*", "text/*", "application/*"))
            },
            onRemoveFile = { file -> pendingFiles = pendingFiles - file },
            onSend = ::sendMessage,
            onReact = { message, value -> react(message, value) },
            onToggleMessageHidden = ::toggleMessageHidden,
            onToggleTopicHidden = ::toggleTopicHidden,
            onChangeTopicStatus = ::changeTopicStatus,
        )
    }
}

/**
 * 展示匿名话题列表行和赞同、反对摘要。
 * @param item 当前页面的服务端话题摘要。
 * @param favoriteEnabled 是否允许切换喜欢，禁用不影响打开详情。
 * @param onOpen 点击话题主体时读取详情。
 * @param onFavorite 点击喜欢时切换当前项。
 */
@Composable
private fun AnonymousTopicListRow(
    item: NativeAnonymousTopicSummary,
    favoriteEnabled: Boolean,
    onOpen: () -> Unit,
    onFavorite: () -> Unit,
) {
    // 匿名话题与发现文章共用连续信息流行，避免大卡片把首屏内容切成互不连贯的块。
    Column(Modifier.fillMaxWidth().testTag("anonymous-topic-${item.id}")) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .testTag("anonymous-topic-open-${item.id}")
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                // 话题标题在信息流中保持单行，长标题通过省略号处理，不挤压后续话题。
                Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    buildString {
                        append(formatAnonymousTime(item.updatedAt))
                        append(" · ")
                        append(if (item.status == "closed") nativePhrase("已关闭", "Closed") else nativePhrase("${item.messageCount} 条发言", "${item.messageCount} messages"))
                        if (item.isHidden) append(" · ${nativePhrase("已隐藏", "Hidden")}")
                    },
                    color = HlovetUi.muted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                // 同时保留 PC 列表中的正向与负向高频消息线索，并将长正文限制在单行。
                item.topLikedMessage?.let { highlight ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ThumbUp, contentDescription = nativePhrase("点赞最多", "Most liked"), tint = HlovetUi.accent, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("#${highlight.sequence}: ${highlight.body}", color = HlovetUi.accent, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                item.topDislikedMessage?.let { highlight ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ThumbDown, contentDescription = nativePhrase("点踩最多", "Most disliked"), tint = HlovetUi.secondaryAccent, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("#${highlight.sequence}: ${highlight.body}", color = HlovetUi.secondaryAccent, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            // 切换中或等待确认时禁用喜欢，避免连续提交反向操作。
            IconButton(onClick = onFavorite, enabled = favoriteEnabled, modifier = Modifier.size(30.dp).testTag("anonymous-topic-favorite-${item.id}")) {
                Icon(if (item.favorited) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = if (item.favorited) nativePhrase("取消喜欢", "Unfavorite") else nativePhrase("喜欢话题", "Favorite topic"), tint = if (item.favorited) HlovetUi.secondaryAccent else HlovetUi.muted, modifier = Modifier.size(18.dp))
            }
            Text("${item.favoriteCount}", color = HlovetUi.muted, fontSize = 10.sp)
        }
        HorizontalDivider(color = HlovetUi.divider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 12.dp))
    }
}

/**
 * 展示匿名话题详情、发言草稿和审核操作；详情读取失败有独立的重试入口。
 * @param context 用于读取该话题的本地匿名身份。
 * @param topic 已加载的详情及当前消息窗口。
 * @param manager 当前入口是否允许审核。
 * @param loading 是否正在读取详情或更早消息。
 * @param saving 是否正在保存发言或审核变更。
 * @param message 尚未发送的发言正文。
 * @param pendingFiles 尚未发送的附件。
 * @param detailError 发言、附件或审核错误；为空时不显示。
 * @param topicLoadError 详情读取错误；为空时不显示重试。
 * @param onRetryLoad 按原话题和游标重新读取。
 * @param onMessageChange 更新发言草稿。
 * @param onClose 关闭弹窗并废弃当前读取请求。
 * @param onLoadOlder 读取当前消息窗口之前的历史。
 * @param onOpenIdentity 打开昵称设置或恢复表单。
 * @param onPickFiles 打开系统附件选择器。
 * @param onRemoveFile 从草稿移除指定附件。
 * @param onSend 提交当前发言及附件。
 * @param onReact 对指定发言点赞或点踩。
 * @param onToggleMessageHidden 隐藏或恢复指定发言。
 * @param onToggleTopicHidden 隐藏或恢复当前话题。
 * @param onChangeTopicStatus 关闭或重新开放当前话题。
 */
@Composable
private fun AnonymousTopicDialog(
    context: Context,
    topic: NativeAnonymousTopicDetail,
    manager: Boolean,
    loading: Boolean,
    saving: Boolean,
    message: String,
    pendingFiles: List<NativeUploadFile>,
    detailError: String?,
    topicLoadError: String?,
    onRetryLoad: () -> Unit,
    onMessageChange: (String) -> Unit,
    onClose: () -> Unit,
    onLoadOlder: () -> Unit,
    onOpenIdentity: () -> Unit,
    onPickFiles: () -> Unit,
    onRemoveFile: (NativeUploadFile) -> Unit,
    onSend: () -> Unit,
    onReact: (NativeAnonymousTopicMessage, String) -> Unit,
    onToggleMessageHidden: (NativeAnonymousTopicMessage) -> Unit,
    onToggleTopicHidden: () -> Unit,
    onChangeTopicStatus: () -> Unit,
) {
    // 匿名昵称按话题读取，管理角色和创建者权限决定头部操作是否可见。
    val identity = NativeAnonymousTopicApi.readIdentity(context, topic.summary.id)
    // 已关闭或隐藏时保留草稿，恢复开放后才允许继续编辑和发送。
    val canCompose = topic.summary.acceptsMessages()
    val composerLabel = when {
        topic.summary.isHidden -> nativePhrase("已隐藏", "Hidden")
        !canCompose -> nativePhrase("已关闭", "Closed")
        else -> nativePhrase("说点什么", "Say something")
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxWidth(.94f).heightIn(min = 420.dp, max = 730.dp).testTag("anonymous-topic-dialog-${topic.summary.id}"), shape = HlovetUi.cardShape, color = HlovetUi.glassFallback) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Message, contentDescription = null, tint = HlovetUi.accent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(topic.summary.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            buildString {
                                if (identity != null) append(nativePhrase("昵称：${identity.nickname} · ", "Nickname: ${identity.nickname} · "))
                                append(if (topic.summary.isHidden) nativePhrase("已隐藏", "Hidden") else if (topic.summary.status == "closed") nativePhrase("已关闭", "Closed") else nativePhrase("${topic.summary.messageCount} 条发言", "${topic.summary.messageCount} messages"))
                            },
                            color = HlovetUi.muted,
                            fontSize = 10.sp,
                        )
                    }
                    if (manager) {
                        IconButton(onClick = onToggleTopicHidden, enabled = !saving && !loading, modifier = Modifier.size(32.dp)) { Icon(if (topic.summary.isHidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = if (topic.summary.isHidden) nativePhrase("恢复话题", "Restore topic") else nativePhrase("隐藏话题", "Hide topic"), modifier = Modifier.size(17.dp)) }
                    }
                    if (manager || identity?.isCreator == true) {
                        IconButton(onClick = onChangeTopicStatus, enabled = !saving && !loading, modifier = Modifier.size(32.dp).testTag("anonymous-topic-status")) { Icon(if (topic.summary.status == "active") Icons.Filled.Lock else Icons.Filled.LockOpen, contentDescription = if (topic.summary.status == "active") nativePhrase("关闭话题", "Close topic") else nativePhrase("重新开放话题", "Reopen topic"), modifier = Modifier.size(17.dp)) }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(32.dp).testTag("anonymous-topic-close")) { Icon(Icons.Filled.Close, contentDescription = nativePhrase("关闭", "Close"), modifier = Modifier.size(18.dp)) }
                }
                // 读取错误与写操作错误分开，重试不清空草稿或已显示的消息。
                topicLoadError?.let { loadError ->
                    Column(
                        modifier = Modifier.fillMaxWidth().testTag("anonymous-topic-detail-load-error"),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(loadError, color = HlovetUi.secondaryAccent, fontSize = 12.sp)
                        TextButton(
                            onClick = onRetryLoad,
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                            enabled = !loading && !saving,
                            modifier = Modifier.testTag("anonymous-topic-detail-load-retry"),
                        ) {
                            Text(nativePhrase("重试加载", "Retry load"), fontSize = 12.sp)
                        }
                    }
                }
                if (!detailError.isNullOrBlank()) {
                    Text(detailError, color = HlovetUi.secondaryAccent, fontSize = 12.sp, modifier = Modifier.testTag("anonymous-topic-error"))
                }
                // 与 PC 一致，已绑定昵称也能打开表单恢复其他身份，不会先清除当前身份。
                TextButton(onClick = onOpenIdentity, modifier = Modifier.testTag("anonymous-topic-identity-open"), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (identity == null) nativePhrase("获取昵称后可在其他设备恢复", "Restore this nickname on another device")
                        else nativePhrase("获取或创建昵称", "Restore or create nickname"),
                        fontSize = 11.sp,
                    )
                }
                // 消息窗口独立滚动，读取更早内容时不遮住底部输入区。
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    if (topic.hasMore) TextButton(onClick = onLoadOlder, enabled = !loading && !saving) { Text(if (loading) nativePhrase("读取中…", "Loading...") else nativePhrase("加载更早消息", "Load earlier messages"), fontSize = 11.sp) }
                    if (topic.messages.isEmpty()) Text(nativePhrase("还没有匿名发言。", "No anonymous messages yet."), color = HlovetUi.muted, fontSize = 12.sp)
                    topic.messages.forEach { item ->
                        key(item.id) {
                            // 历史消息插入或审核状态更新时，附件播放器与对应消息保持绑定。
                            AnonymousMessageRow(
                                message = item,
                                manager = manager,
                                moderationEnabled = !saving && !loading,
                                showAttachments = !topic.summary.isHidden && !item.isHidden,
                                onReact = onReact,
                                onToggleHidden = onToggleMessageHidden,
                            )
                        }
                    }
                }
                // 附件仍属发言草稿，话题允许编辑时才可单独移除。
                if (pendingFiles.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        pendingFiles.forEach { file ->
                            FilterChip(selected = true, enabled = canCompose && !saving, onClick = { onRemoveFile(file) }, label = { Text(file.name, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }, leadingIcon = { Icon(Icons.Filled.Close, contentDescription = nativePhrase("移除附件", "Remove attachment"), modifier = Modifier.size(13.dp)) }, border = null)
                        }
                    }
                }
                // 关闭或隐藏是只读状态，三个提交入口一起禁用并在输入区显示原因。
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onPickFiles, enabled = canCompose && !saving, modifier = Modifier.size(38.dp).testTag("anonymous-topic-pick-files")) { Icon(Icons.Filled.AttachFile, contentDescription = nativePhrase("添加附件", "Add attachment"), tint = HlovetUi.muted) }
                    OutlinedTextField(value = message, onValueChange = onMessageChange, enabled = canCompose && !saving, modifier = Modifier.weight(1f).testTag("anonymous-topic-message-input"), minLines = 1, maxLines = 4, label = { Text(composerLabel, fontSize = 11.sp) }, colors = loginFieldColors())
                    IconButton(onClick = onSend, enabled = canCompose && !saving && (message.isNotBlank() || pendingFiles.isNotEmpty()), modifier = Modifier.size(40.dp).testTag("anonymous-topic-send")) { Icon(if (saving) Icons.Filled.Done else Icons.Filled.Send, contentDescription = nativePhrase("发送", "Send"), tint = HlovetUi.accent) }
                }
            }
        }
    }
}

/**
 * 展示匿名消息及管理状态；隐藏消息仅管理员可查看正文和附件，互动计数只读。
 * @param message 当前消息及审核可见性、正文、附件和互动计数。
 * @param manager 当前入口是否具备管理员审核权限。
 * @param moderationEnabled 当前详情是否可以提交消息审核。
 * @param showAttachments 话题和消息都可见时才为 true，与服务端附件下载范围一致。
 * @param onReact 提交点赞或点踩操作。
 * @param onToggleHidden 切换消息隐藏状态。
 */
@Composable
private fun AnonymousMessageRow(
    message: NativeAnonymousTopicMessage,
    manager: Boolean,
    moderationEnabled: Boolean,
    showAttachments: Boolean,
    onReact: (NativeAnonymousTopicMessage, String) -> Unit,
    onToggleHidden: (NativeAnonymousTopicMessage) -> Unit,
) {
    // 账号无关的公开附件沿用公共缓存范围，始终按当前消息可见性挂载。
    GlassCard(modifier = Modifier.fillMaxWidth().testTag("anonymous-message-${message.id}"), shape = HlovetUi.rowShape) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("#${message.sequence}", color = HlovetUi.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Text(message.nickname ?: nativePhrase("匿名用户", "Anonymous user"), color = HlovetUi.muted, fontSize = 10.sp)
                Spacer(Modifier.weight(1f))
                Text(formatAnonymousTime(message.createdAt), color = HlovetUi.muted, fontSize = 9.sp)
                if (manager) IconButton(onClick = { onToggleHidden(message) }, enabled = moderationEnabled, modifier = Modifier.size(25.dp)) { Icon(if (message.isHidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = if (message.isHidden) nativePhrase("恢复消息", "Restore message") else nativePhrase("隐藏消息", "Hide message"), modifier = Modifier.size(14.dp)) }
            }
            if (message.isHidden && !manager) {
                // 普通用户不能看到被审核隐藏的正文和附件，只保留状态提示。
                Text(nativePhrase("此消息已隐藏", "This message is hidden"), color = HlovetUi.secondaryAccent, fontSize = 11.sp)
            } else {
                // 管理员可核对隐藏正文。附件仍遵循公开下载权限，隐藏后停止预览并卸载播放器。
                if (showAttachments) {
                    message.attachments.forEach { attachment ->
                        key(attachment.id) { AnonymousAttachmentRow(attachment) }
                    }
                }
                if (message.body.isNotBlank()) Text(
                    message.body,
                    color = if (message.isHidden) HlovetUi.muted else Color.Unspecified,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textDecoration = if (message.isHidden) TextDecoration.LineThrough else TextDecoration.None,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // 隐藏消息保留计数但禁止互动，避免审核内容仍被普通操作修改。
                TextButton(onClick = { onReact(message, "up") }, enabled = !message.isHidden, modifier = Modifier.testTag("anonymous-message-like-${message.id}"), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) { Icon(Icons.Filled.ThumbUp, contentDescription = nativePhrase("点赞", "Like"), modifier = Modifier.size(14.dp)); Spacer(Modifier.width(3.dp)); Text(message.likeCount.toString(), fontSize = 10.sp) }
                TextButton(onClick = { onReact(message, "down") }, enabled = !message.isHidden, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) { Icon(Icons.Filled.ThumbDown, contentDescription = nativePhrase("踩", "Dislike"), modifier = Modifier.size(14.dp)); Spacer(Modifier.width(3.dp)); Text(message.dislikeCount.toString(), fontSize = 10.sp) }
            }
        }
    }
}

/** 展示匿名发言的 attachment，图片可预览，音视频和普通文件复用原生媒体操作。 */
@Composable
private fun AnonymousAttachmentRow(attachment: NativeArticleAttachment) {
    // 匿名附件使用公开下载路径，不能把会话令牌传给附件接口。
    val preview = remember(attachment) { attachment.toChatAttachmentPreview() }
    var imageOpen by remember { mutableStateOf(false) }
    NativeChatAttachmentItem(preview, accessToken = null, cacheOwner = NativeOfflineOwner.PUBLIC, onPreview = { imageOpen = true })
    // 图片预览与当前附件行共存，消息或话题隐藏后随行一起关闭。
    if (imageOpen) {
        NativeChatImagePreviewDialog(preview, accessToken = null, cacheOwner = NativeOfflineOwner.PUBLIC, onDismiss = { imageOpen = false })
    }
}

private fun formatAnonymousTime(value: String): String = runCatching {
    val parsed = java.time.Instant.parse(value)
    SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date.from(parsed))
}.getOrElse { value.take(16).replace('T', ' ') }

private fun Boolean?.orFalse(): Boolean = this == true
