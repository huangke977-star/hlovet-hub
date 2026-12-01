package xyz.hlovet.portal.prototype

import org.commonmark.ext.gfm.tables.TablesExtension
import org.commonmark.ext.task.list.items.TaskListItemsExtension
import org.commonmark.node.AbstractVisitor
import org.commonmark.node.FencedCodeBlock
import org.commonmark.node.IndentedCodeBlock
import org.commonmark.parser.IncludeSourceSpans
import org.commonmark.parser.Parser
import org.commonmark.renderer.html.HtmlRenderer
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode

private val nativeArticleTags = setOf(
    "p", "br", "h1", "h2", "h3", "h4", "h5", "h6", "strong", "b", "em", "i", "s", "strike", "del", "u",
    "blockquote", "ul", "ol", "li", "pre", "code", "a", "img", "audio", "video", "source", "hr", "table",
    "thead", "tbody", "tr", "th", "td", "div", "span", "label", "input", "resource-block",
)

private val nativeArticleAttributes = mapOf(
    "a" to setOf("href", "target", "rel"),
    "img" to setOf("src", "alt", "title"),
    "audio" to setOf("src", "controls", "preload"),
    "video" to setOf("src", "controls", "preload", "playsinline", "poster"),
    "source" to setOf("src", "type"),
    "ul" to setOf("data-type"),
    "ol" to setOf("start"),
    "li" to setOf("class", "data-type", "data-checked"),
    "input" to setOf("type", "checked"),
    "span" to setOf("style"),
    "pre" to setOf("data-language"),
    "code" to setOf("class"),
    "resource-block" to setOf("data-points"),
)

private val nativeArticleLanguages = setOf(
    "plaintext", "html", "css", "javascript", "typescript", "json", "sql", "python", "bash",
    "java", "go", "c", "cpp", "csharp", "php", "rust", "xml", "yaml", "markdown",
)

private val nativeUnsafeContainerTags = setOf("script", "style", "iframe", "object", "embed", "svg", "math", "template")
private val nativeArticleMediaTags = setOf("audio", "video", "source")
private val safeFontSize = Regex("^\\s*font-size\\s*:\\s*(?:\\d+(?:\\.\\d+)?(?:px|rem|em|%)|small|medium|large)\\s*;?\\s*$", RegexOption.IGNORE_CASE)
private val safeCodeClass = Regex("language-([a-z0-9+#-]+)", RegexOption.IGNORE_CASE)

/** 按文章接口白名单净化 HTML，保留可安全加载的媒体及 source 子节点。 */
internal fun sanitizeNativeArticleHtml(source: String): String {
    // 将片段解析为正文节点，避免依赖完整 HTML 文档结构。
    val document = Jsoup.parseBodyFragment(source)
    // 关闭自动排版，减少保存和格式转换产生的无关空白。
    document.outputSettings().prettyPrint(false).syntax(Document.OutputSettings.Syntax.html)
    // 逐个处理根节点；不安全容器会连同其内容一起删除。
    document.body().childNodes().toList().forEach(::sanitizeNativeArticleNode)
    return document.body().html().trim()
}

/** 递归净化文章节点，只保留 PC/API 契约允许的标签、属性和媒体地址。 */
private fun sanitizeNativeArticleNode(node: Node) {
    // 纯文本没有可执行属性，无需继续处理。
    if (node !is Element) return
    // 先净化子树，确保保留的容器也不会携带不安全后代。
    node.childNodes().toList().forEach(::sanitizeNativeArticleNode)
    val tag = node.normalName()
    // 活动内容容器整体丢弃，避免把脚本或嵌入内容降级后继续展示。
    if (tag in nativeUnsafeContainerTags) {
        node.remove()
        return
    }
    // 不支持的普通标签只去掉外壳，保留用户可读文本。
    if (tag !in nativeArticleTags) {
        node.unwrap()
        return
    }

    // 按标签白名单校验属性，并限制媒体 src 不使用邮件协议。
    val supportedAttributes = nativeArticleAttributes[tag].orEmpty()
    node.attributes().asList().forEach { attribute ->
        val name = attribute.key.lowercase()
        val value = attribute.value.trim()
        val keep = name in supportedAttributes && when (name) {
            "href" -> isNativeArticleSafeUrl(value)
            "src" -> if (tag in nativeArticleMediaTags) isNativeArticleSafeMediaUrl(value) else isNativeArticleSafeUrl(value)
            "style" -> safeFontSize.matches(value)
            "class" -> tag != "code" || safeCodeClass.matches(value)
            "type" -> tag != "input" || value.equals("checkbox", ignoreCase = true)
            else -> true
        }
        if (!keep) node.removeAttr(attribute.key)
    }

    // 交互控件仅允许文章任务清单使用的复选框。
    if (tag == "input" && !node.attr("type").equals("checkbox", ignoreCase = true)) {
        node.remove()
        return
    }
    // 复选框状态以文章节点的 data-checked 为准，并同步到实际控件。
    if (tag == "li" && node.attr("data-type") == "taskItem") {
        val checkbox = node.selectFirst("input[type=checkbox]")
        val checked = node.attr("data-checked").equals("true", ignoreCase = true) || checkbox?.hasAttr("checked") == true
        node.attr("data-checked", checked.toString())
        if (checked) checkbox?.attr("checked", "") else checkbox?.removeAttr("checked")
    }
    // 统一代码块语言标记，确保编辑器、预览与阅读使用同一支持列表。
    if (tag == "pre") {
        val code = node.children().firstOrNull { it.normalName() == "code" }
        val classLanguage = code?.attr("class")?.let(safeCodeClass::matchEntire)?.groupValues?.getOrNull(1)
        val rawLanguage = node.attr("data-language").ifBlank { classLanguage.orEmpty() }
            .replaceFirst(Regex("^language-", RegexOption.IGNORE_CASE), "")
            .lowercase()
        val language = rawLanguage.takeIf(nativeArticleLanguages::contains) ?: "plaintext"
        node.attr("data-language", language)
        code?.attr("class", "language-$language")
    }
}

internal fun isNativeArticleSafeUrl(value: String): Boolean =
    (value.startsWith("/") && !value.startsWith("//")) ||
        value.startsWith("https://", ignoreCase = true) ||
        value.startsWith("http://", ignoreCase = true) ||
        value.startsWith("mailto:", ignoreCase = true)

/** 媒体资源仅允许站内绝对路径或 HTTP(S)，与 API 的媒体 scheme 白名单一致。 */
private fun isNativeArticleSafeMediaUrl(value: String): Boolean =
    (value.startsWith("/") && !value.startsWith("//")) ||
        value.startsWith("https://", ignoreCase = true) ||
        value.startsWith("http://", ignoreCase = true)

internal val previewMarkdownParser: Parser by lazy {
    Parser.builder()
        .extensions(listOf(TablesExtension.create(), TaskListItemsExtension.create()))
        .includeSourceSpans(IncludeSourceSpans.BLOCKS)
        .build()
}

/** 阅读、预览和格式转换使用同一套 Markdown 输出规则，与 PC 一样保留段内换行。 */
internal val nativeArticleMarkdownRenderer: HtmlRenderer by lazy {
    HtmlRenderer.builder()
        .extensions(listOf(TablesExtension.create(), TaskListItemsExtension.create()))
        .softbreak("<br />\n")
        .build()
}

/** 一段服务端可单独渲染的 Markdown；没有积分表示公开段落。 */
private data class NativeMarkdownResourcePart(val text: String, val points: Int? = null)

private val nativeResourceOpening = Regex("^:::resource\\{points=([0-9]+)\\}$")

/** 去除和服务端 JavaScript trim 相同的行首尾空白，返回用于识别积分块的文本。 */
private fun String.trimNativeResourceWhitespace(): String =
    // BOM 和排版空格也可出现在复制来的标记行，不能使服务端识别到的积分段变成公开段。
    trim { character ->
        character in '\u0009'..'\u000D' || character in '\u2000'..'\u200A' ||
            character in " \u00A0\u1680\u2028\u2029\u202F\u205F\u3000\uFEFF"
    }

/** 按服务端的独立行标记切分 source；标记未闭合、价格无效或与代码块边界冲突时返回 null。 */
private fun nativeMarkdownResourceParts(source: String): List<NativeMarkdownResourcePart>? {
    // 服务端先切分积分块，再各自渲染正文；不能用整个文档渲染后的文本反推付费范围。
    val normalized = source.replace("\r\n", "\n")
    if (!normalized.contains(":::resource{")) return listOf(NativeMarkdownResourcePart(normalized))
    if ('\r' in normalized) return null
    val codeLines = mutableSetOf<Int>()
    previewMarkdownParser.parse(normalized).accept(object : AbstractVisitor() {
        /** 记录围栏代码 node 的行号，避免 CommonMark 与服务端对围栏的不同判定改变资源边界。 */
        override fun visit(node: FencedCodeBlock) {
            // 围栏内的标记是字面示例，不能变成独立积分块。
            node.sourceSpans.mapTo(codeLines) { it.lineIndex }
        }

        /** 记录缩进代码 node 的行号；服务端去除行首缩进后仍可能识别到标记。 */
        override fun visit(node: IndentedCodeBlock) {
            // 转换不能把缩进代码中的字面标记移到根层。
            node.sourceSpans.mapTo(codeLines) { it.lineIndex }
        }
    })

    // 服务端在公开段按每个 ```/~~~ 开头的行切换围栏状态，付费段则遇到首个独立 ::: 即结束。
    val parts = mutableListOf<NativeMarkdownResourcePart>()
    val lines = normalized.split('\n')
    var start = 0
    var points: Int? = null
    var fenced = false
    lines.forEachIndexed { index, line ->
        val marker = line.trimNativeResourceWhitespace()
        if (points != null && marker == ":::") {
            if (index in codeLines) return null
            val resource = lines.subList(start, index).joinToString("\n").trimNativeResourceWhitespace()
            if (resource.isEmpty()) return null
            parts += NativeMarkdownResourcePart(resource, points)
            points = null
            start = index + 1
        } else if (marker.startsWith(":::resource{")) {
            if (points != null) {
                if (index !in codeLines) return null
            } else if (!fenced) {
                if (index in codeLines) return null
                points = nativeResourceOpening.matchEntire(marker)?.groupValues?.get(1)
                    ?.trimStart('0')?.toIntOrNull()?.takeIf { it in 1..10000 } ?: return null
                val publicText = lines.subList(start, index).joinToString("\n").trimNativeResourceWhitespace()
                if (publicText.isNotEmpty()) parts += NativeMarkdownResourcePart(publicText)
                start = index + 1
            }
        } else if (points == null && (marker.startsWith("```") || marker.startsWith("~~~"))) {
            fenced = !fenced
        }
    }
    // 最后一段必须是公开正文；缺少结束标记时保留原稿，不把尾部正文移出积分块。
    if (points != null) return null
    val trailing = lines.subList(start, lines.size).joinToString("\n").trimNativeResourceWhitespace()
    if (trailing.isNotEmpty()) parts += NativeMarkdownResourcePart(trailing)
    return parts
}

/** 将 source 的 [start, end) 选区包为 points 积分块，空选区用 placeholder；无效时返回 null。 */
internal fun nativeMarkdownResourceInsertion(source: String, start: Int, end: Int, points: Int, placeholder: String): String? {
    // 即使选区从一行中间开始或结束，资源标记也必须在独立行上才能由服务端识别。
    val body = source.substring(start, end).replace("\r\n", "\n").trimNativeResourceWhitespace().ifEmpty { placeholder }
    val prefix = if (start > 0) "\n\n" else ""
    val suffix = if (end < source.length) "\n\n" else ""
    val insertion = "$prefix:::resource{points=$points}\n$body\n:::$suffix"

    // 只允许新增一个指定正文的块；代码围栏、已有积分区或跨边界选区不能改变旧的保护范围。
    val existing = nativeMarkdownResourceParts(source)?.filter { it.points != null } ?: return null
    val updated = nativeMarkdownResourceParts(source.replaceRange(start, end, insertion))?.filter { it.points != null } ?: return null
    if (updated.size != existing.size + 1) return null
    val insertedAt = existing.indices.firstOrNull { existing[it] != updated[it] } ?: existing.size
    if (updated[insertedAt] != NativeMarkdownResourcePart(body, points) ||
        existing.drop(insertedAt) != updated.drop(insertedAt + 1)
    ) return null
    return insertion
}

/** 从 source 生成安全 HTML；allowResourceConversion 控制是否可转换积分块，不能保留边界时返回 null。 */
internal fun nativeMarkdownToHtml(source: String, allowResourceConversion: Boolean = true): String? {
    // 各段单独渲染，防止前一个公开段的未闭合标记吞掉后续积分块。
    val parts = nativeMarkdownResourceParts(source) ?: return null
    return parts.map { part ->
        val safeHtml = sanitizeNativeArticleHtml(nativeArticleMarkdownRenderer.render(previewMarkdownParser.parse(part.text)))
        val body = Jsoup.parseBodyFragment(safeHtml).body()
        // Markdown 中原样写入的 HTML 资源节点不属于后端积分块，不可在转换时意外激活。
        if (body.selectFirst("resource-block") != null) return null
        if (part.points == null) safeHtml else {
            // 已发布过的文章需保持资源正文原始字节，避免兑换记录因资源键变化而失效。
            if (!allowResourceConversion || body.text().isBlank()) return null
            "<resource-block data-points=\"${part.points}\">$safeHtml</resource-block>"
        }
    }.joinToString("\n")
}

/** 从 source 生成 Markdown；allowResourceConversion 为 false 禁止转换积分块，不能保持层级或正文时返回 null。 */
internal fun nativeHtmlToMarkdown(source: String, allowResourceConversion: Boolean = true): String? {
    // Markdown 积分语法只能独立成段；引用、列表或另一个积分块内的节点不能拆到根层。
    if (source.contains("resource-block", ignoreCase = true)) {
        val raw = Jsoup.parse(source, "", org.jsoup.parser.Parser.htmlParser().setTrackPosition(true))
        if (raw.select("resource-block").any { resource ->
                !allowResourceConversion || resource.parent() != raw.body() ||
                    !resource.endSourceRange().isTracked || resource.endSourceRange().isImplicit
            }) return null
    }
    val document = Jsoup.parseBodyFragment(sanitizeNativeArticleHtml(source))
    document.outputSettings().prettyPrint(false)
    val resources = document.select("resource-block")
    // PC 的 Markdown 阅读器不还原行内 HTML；受保护媒体或下划线不能用原样标签冒充无损转换。
    if (resources.any { it.selectFirst("u, audio, video") != null }) return null
    val prices = resources.map { resource ->
        resource.attr("data-points").takeIf { it.matches(Regex("[0-9]+")) }
            ?.trimStart('0')?.toIntOrNull()?.takeIf { it in 1..10000 } ?: return null
    }
    val markdown = nativeMarkdownBlocks(document.body()).trim()

    // 重新按服务端语法校验成品，禁止普通文本意外变成积分块，也禁止内部 ::: 提前截断付费正文。
    val parts = nativeMarkdownResourceParts(markdown)?.filter { it.points != null } ?: return null
    if (parts.map { it.points } != prices) return null
    parts.forEachIndexed { index, part ->
        val rendered = nativeMarkdownToHtml(part.text) ?: return null
        if (nativeResourceBodyHtml(rendered) != nativeResourceBodyHtml(resources[index].html())) return null
    }
    return markdown
}

/** 比较资源 source 的 HTML 结构和文本，只忽略浏览器不显示的换行排版空白和围栏附带的一处行尾换行。 */
private fun nativeResourceBodyHtml(source: String): String {
    // 不能只比较纯文本，附件地址、代码语言和列表结构也是付费正文的一部分。
    val body = Jsoup.parseBodyFragment(source).body()
    body.select("pre > code").forEach { code -> code.text(code.wholeText().removeSuffix("\n")) }
    // CommonMark 会在 <br> 后附带源码换行；普通段落不显示这段缩进，预格式化内容仍保留原样。
    body.select("br").forEach { breakElement ->
        if (breakElement.parents().any { it.normalName() == "pre" }) return@forEach
        val following = breakElement.nextSibling() as? TextNode ?: return@forEach
        following.text(following.wholeText.trimStart { it in " \t\r\n\u000C" })
    }
    return body.html()
}

/** 将 parent 的子节点按原有顺序输出为 Markdown。 */
private fun nativeMarkdownBlocks(parent: Element): String =
    // 保留节点顺序和段落，而不是拼接纯文本。
    parent.childNodes().joinToString("") { node -> nativeMarkdownBlock(node) }

/** 将正文 node 转为 Markdown 片段，普通段落与积分块按独立行分隔。 */
private fun nativeMarkdownBlock(node: Node): String = when (node) {
    // 文本保留字面内容，可独立成块的元素按各自结构转换。
    is TextNode -> nativeMarkdownText(node)
    is Element -> when (node.normalName()) {
        "h1", "h2", "h3", "h4", "h5", "h6" -> {
            "${"#".repeat(node.normalName().drop(1).toInt())} ${nativeMarkdownInline(node).trim()}\n\n"
        }
        "p" -> "${nativeMarkdownInline(node).trim()}\n\n"
        "blockquote" -> {
            val body = nativeMarkdownBlocks(node).trim()
            if (body.isBlank()) "" else body.lines().joinToString("\n") { line -> "> $line" } + "\n\n"
        }
        "ul", "ol" -> nativeMarkdownList(node) + "\n\n"
        "pre" -> {
            val code = node.children().toList().firstOrNull { it.normalName() == "code" }
            val language = node.attr("data-language").ifBlank {
                code?.classNames()?.firstOrNull { it.startsWith("language-") }?.removePrefix("language-").orEmpty()
            }.ifBlank { "plaintext" }
            val value = code?.wholeText() ?: node.wholeText()
            // 使用比正文最长反引号串更长的围栏，不裁掉代码末尾的空格或空行。
            val fence = "`".repeat(maxOf(3, Regex("`+").findAll(value).maxOfOrNull { it.value.length + 1 } ?: 3))
            "$fence$language\n$value${if (value.endsWith('\n')) "" else "\n"}$fence\n\n"
        }
        "hr" -> "---\n\n"
        "table" -> nativeMarkdownTable(node) + "\n\n"
        "resource-block" -> {
            // 价格已在转换前校验；先换行，避免紧邻的公开文本与资源开头拼成同一行。
            "\n\n:::resource{points=${node.attr("data-points")}}\n${nativeMarkdownBlocks(node).trim()}\n:::\n\n"
        }
        "div" -> nativeMarkdownBlocks(node) + if (node.children().any { it.normalName() in nativeMarkdownBlockTags }) "\n" else ""
        "audio", "video" -> nativeMarkdownRawElement(node) + "\n\n"
        "br" -> "  \n"
        else -> nativeMarkdownInlineNode(node)
    }
    else -> ""
}

private val nativeMarkdownBlockTags = setOf(
    "h1", "h2", "h3", "h4", "h5", "h6", "p", "blockquote", "ul", "ol", "pre", "hr", "table", "resource-block",
)

/** 将 parent 内的行内节点依次转换，保留原有顺序和链接目标。 */
private fun nativeMarkdownInline(parent: Element): String =
    // 只转换子节点，外层元素的语法由调用方决定。
    parent.childNodes().joinToString("", transform = ::nativeMarkdownInlineNode)

/** 将普通 HTML 文本 node 转为 Markdown 字面内容，不把 HTML 源码的排版空白变成可见换行。 */
private fun nativeMarkdownText(node: TextNode): String {
    // 单个换行在 Markdown 可见，在 HTML 普通文本中只等同于空格；真正的 <br> 由标签分支转换。
    val text = node.wholeText.replace('\r', ' ').replace('\n', ' ')
    val followsBreak = (node.previousSibling() as? Element)?.normalName() == "br"
    return nativeMarkdownEscape(if (followsBreak) text.trimStart { it in " \t\u000C" } else text)
}

/** 转换单个行内 node；紧凑列表里的链接和图片可以直接作为列表项的子节点。 */
private fun nativeMarkdownInlineNode(node: Node): String = when (node) {
    // 独立行内节点也要保留外层语义，不能仅取子文本，否则附件地址和格式会丢失。
    is TextNode -> nativeMarkdownText(node)
    is Element -> when (node.normalName()) {
        "strong", "b" -> "**${nativeMarkdownInline(node)}**"
        "em", "i" -> "*${nativeMarkdownInline(node)}*"
        "s", "strike", "del" -> "~~${nativeMarkdownInline(node)}~~"
        "u" -> "<u>${nativeMarkdownInline(node)}</u>"
        "code" -> "`${node.wholeText().replace("`", "\\`")}`"
        "a" -> {
            // 不安全链接已由白名单去掉地址，剩余标签只以普通文字保留。
            val href = node.attr("href")
            val label = nativeMarkdownInline(node).ifBlank { nativeMarkdownEscape(href) }
            if (href.isBlank()) label else "[$label](${nativeMarkdownUrl(href)})"
        }
        "img" -> "![${nativeMarkdownEscape(node.attr("alt"))}](${nativeMarkdownUrl(node.attr("src"))})"
        "br" -> "  \n"
        "ul", "ol", "pre", "blockquote", "p", "div" -> nativeMarkdownBlock(node)
        "audio", "video" -> nativeMarkdownRawElement(node)
        else -> nativeMarkdownInline(node)
    }
    else -> ""
}

/** 按 list 的任务状态或有序编号生成 Markdown 列表，indent 为嵌套列表的缩进。 */
private fun nativeMarkdownList(list: Element, indent: String = ""): String = buildString {
    // 计算每一项的编号和完成状态；任务的输入控件不属于正文。
    val orderedStart = list.attr("start").toIntOrNull()?.takeIf { it > 0 } ?: 1
    list.children().toList().filter { it.normalName() == "li" }.forEachIndexed { index, item ->
        val task = item.attr("data-type") == "taskItem"
        val checkbox = item.children().toList().firstOrNull { it.normalName() == "label" }
            ?.children()?.toList()?.firstOrNull { it.normalName() == "input" && it.attr("type").equals("checkbox", ignoreCase = true) }
        val checked = item.attr("data-checked").equals("true", ignoreCase = true) || checkbox?.hasAttr("checked") == true
        // 正文和子列表分别转换，紧凑列表的直属文本同样使用普通 HTML 空白规则。
        val contentContainer = item.children().toList().firstOrNull { it.normalName() == "div" }
        val nestedLists = buildList {
            item.children().toList().filter { it.normalName() == "ul" || it.normalName() == "ol" }.forEach(::add)
            contentContainer?.children()?.toList()?.filter { it.normalName() == "ul" || it.normalName() == "ol" }?.forEach(::add)
        }.distinct()
        val contentNodes = (contentContainer?.childNodes() ?: item.childNodes()).filterNot { child ->
            child is Element && (child.normalName() == "label" || child.normalName() == "ul" || child.normalName() == "ol")
        }
        val content = contentNodes.joinToString("", transform = ::nativeMarkdownBlock).trim()
        // 先输出本项，再按层级追加子列表，不重复输出任务容器里的节点。
        val listIndex = orderedStart + index
        val listMarker = if (task) "- [${if (checked) "x" else " "}] " else if (list.normalName() == "ol") "$listIndex. " else "- "
        append(indent).append(listMarker).append(content.ifBlank { " " }).append('\n')
        nestedLists.forEach { nested -> append(nativeMarkdownList(nested, "$indent  ")).append('\n') }
    }
}.toString().trimEnd()

private fun nativeMarkdownTable(table: Element): String {
    val rows = table.children().toList().flatMap { section ->
        when (section.normalName()) {
            "thead", "tbody" -> section.children().toList().filter { it.normalName() == "tr" }
            "tr" -> listOf(section)
            else -> emptyList()
        }
    }
    if (rows.isEmpty()) return ""
    val values = rows.map { row ->
        row.children().toList().filter { it.normalName() == "th" || it.normalName() == "td" }.map { cell ->
            nativeMarkdownInline(cell).replace("|", "\\|").replace(Regex("\\s+"), " ").trim()
        }
    }
    val width = values.maxOfOrNull { it.size } ?: 0
    if (width == 0) return ""
    val normalized = values.map { it + List(width - it.size) { "" } }
    return buildString {
        append('|').append(normalized.first().joinToString("|", prefix = "", postfix = "|"))
        append('\n').append('|').append(List(width) { "---" }.joinToString("|", prefix = "", postfix = "|"))
        normalized.drop(1).forEach { row -> append('\n').append('|').append(row.joinToString("|", prefix = "", postfix = "|")) }
    }
}

/** 将已净化的播放器及其 source 子节点序列化为 Markdown 可保留的原始 HTML。 */
private fun nativeMarkdownRawElement(element: Element): String {
    // 仅输出对应标签的白名单属性，避免 HTML 转 Markdown 时重新引入未知属性。
    val tag = element.normalName()
    val supportedAttributes = when (tag) {
        "audio" -> setOf("src", "controls", "preload")
        "video" -> setOf("src", "controls", "preload", "playsinline", "poster")
        else -> emptySet()
    }
    val attrs = element.attributes().asList().filter { it.key in supportedAttributes }
        .joinToString(" ") { attribute -> "${attribute.key}=\"${nativeMarkdownHtmlAttribute(attribute.value)}\"" }
    // 子节点来自同一净化树，保留 source 选择顺序及浏览器可读的回退内容。
    val children = element.childNodes().joinToString("") { it.outerHtml() }
    return "<$tag${if (attrs.isBlank()) "" else " $attrs"}>$children</$tag>"
}

/** 转义 HTML 属性分隔符，避免合法媒体地址破坏 raw HTML 标签结构。 */
private fun nativeMarkdownHtmlAttribute(value: String): String = value
    .replace("&", "&amp;")
    .replace("\"", "&quot;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")

private fun nativeMarkdownUrl(value: String): String = value.replace(")", "\\)").replace("(", "\\(")

private fun nativeMarkdownEscape(value: String): String = value
    .replace("\\", "\\\\")
    .replace("`", "\\`")
    .replace("*", "\\*")
    .replace("_", "\\_")
    .replace("[", "\\[")
    .replace("]", "\\]")
