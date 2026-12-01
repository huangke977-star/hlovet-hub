package xyz.hlovet.portal.prototype

import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 验证文章和模板共用的格式转换，不依赖远程文章或已安装设备。 */
class NativeHtmlToMarkdownTest {
    /** 标题、行内格式、图片与链接使用可编辑的 Markdown 表达。 */
    @Test
    fun convertsHeadingsInlineFormattingLinksAndImages() {
        // 使用多段混合标记，验证转出的链接文本和值不会互换。
        val markdown = requireNotNull(nativeHtmlToMarkdown(
            "<h2>Title</h2><p><strong>Bold</strong> and <em>italic</em> <a href=\"https://example.com/a\">read</a>.</p><p><img src=\"/uploads/a.png\" alt=\"A picture\"></p>",
        ))

        assertTrue(markdown.contains("## Title"))
        assertTrue(markdown.contains("**Bold** and *italic* [read](https://example.com/a)."))
        assertTrue(markdown.contains("![A picture](/uploads/a.png)"))
    }

    /** HTML 与 Markdown 往返时保留媒体播放器属性、source 顺序和格式类型。 */
    @Test
    fun roundTripsNestedMediaSourcesAndInlineVideoPlayback() {
        // 使用多个 source，确保格式切换不会只保留播放器的 src 而丢失候选媒体。
        val html = "<video controls playsinline poster=\"/poster.png\"><source src=\"/video.webm\" type=\"video/webm\"><source src=\"/video.mp4\" type=\"video/mp4\">Fallback</video>"
        val markdown = requireNotNull(nativeHtmlToMarkdown(html))

        // HTML 序列化器可以改写布尔属性的外观，验证播放器契约而不绑定属性字节顺序。
        val markdownVideo = Jsoup.parseBodyFragment(markdown).selectFirst("video")
        assertTrue(markdownVideo?.hasAttr("controls") == true)
        assertTrue(markdownVideo?.hasAttr("playsinline") == true)
        assertEquals("/poster.png", markdownVideo?.attr("poster"))
        assertEquals(
            listOf("/video.webm", "/video.mp4"),
            markdownVideo?.select("source")?.map { it.attr("src") },
        )
        assertEquals(
            listOf("video/webm", "video/mp4"),
            markdownVideo?.select("source")?.map { it.attr("type") },
        )
        assertTrue(markdownVideo?.text()?.contains("Fallback") == true)

        // 恢复后的 HTML 允许布尔属性使用空值序列化，只校验播放器实际可消费的结构和属性。
        val restored = requireNotNull(nativeMarkdownToHtml(markdown))
        val restoredVideo = Jsoup.parseBodyFragment(sanitizeNativeArticleHtml(restored)).selectFirst("video")
        assertTrue(restoredVideo?.hasAttr("controls") == true)
        assertTrue(restoredVideo?.hasAttr("playsinline") == true)
        assertEquals("/poster.png", restoredVideo?.attr("poster"))
        assertEquals(
            listOf("/video.webm", "/video.mp4"),
            restoredVideo?.select("source")?.map { it.attr("src") },
        )
        assertEquals(
            listOf("video/webm", "video/mp4"),
            restoredVideo?.select("source")?.map { it.attr("type") },
        )
        assertTrue(restoredVideo?.text()?.contains("Fallback") == true)
    }

    /** 任务状态、子任务与有序编号仍可在 Markdown 中继续编辑。 */
    @Test
    fun preservesOrderedAndTaskLists() {
        // 已完成项、待办项和从 3 起始的列表同时存在，覆盖不同列表语义。
        val markdown = requireNotNull(nativeHtmlToMarkdown(
            "<ul data-type=\"taskList\"><li data-type=\"taskItem\" data-checked=\"true\"><label><input type=\"checkbox\" checked><span></span></label><div><p>Done</p><ul><li>Subtask</li></ul></div></li><li data-type=\"taskItem\" data-checked=\"false\"><label><input type=\"checkbox\"><span></span></label><div><p>Next</p></div></li></ul><ol start=\"3\"><li>First</li><li>Second</li></ol>",
        ))

        assertTrue(markdown.contains("- [x] Done"))
        assertTrue(markdown.contains("  - Subtask"))
        assertTrue(markdown.contains("- [ ] Next"))
        assertTrue(markdown.contains("3. First"))
        assertTrue(markdown.contains("4. Second"))
    }

    /** 混合结构转换时，不将代码、表格或积分正文合并到相邻段落。 */
    @Test
    fun preservesCodeLanguageResourceAndTable() {
        // 让付费段位于代码和表格之间，核对闭合标记和两侧块结构。
        val markdown = requireNotNull(nativeHtmlToMarkdown(
            "<pre data-language=\"json\"><code class=\"language-json\">{\"ok\":true}</code></pre><resource-block data-points=\"12\"><p>Paid text</p></resource-block><table><thead><tr><th>A</th><th>B</th></tr></thead><tbody><tr><td>1</td><td>2</td></tr></tbody></table>",
        ))

        assertTrue(markdown.contains("```json\n{\"ok\":true}\n```"))
        assertTrue(markdown.contains(":::resource{points=12}\nPaid text\n:::"))
        assertTrue(markdown.contains("|A|B|"))
        assertTrue(markdown.contains("|---|---|"))
        assertTrue(markdown.contains("|1|2|"))
    }

    /** 原有 HTML 安全白名单在源码转换时仍生效。 */
    @Test
    fun sanitizesUnsafeMarkupBeforeConversion() {
        // 脚本节点和不安全链接被清除，可读文字继续保留。
        val markdown = requireNotNull(nativeHtmlToMarkdown(
            "<script>alert(1)</script><p onclick=\"alert(2)\">safe</p><a href=\"javascript:alert(3)\">bad</a>",
        ))

        assertEquals("safe\n\nbad", markdown)
        assertFalse(markdown.contains("script", ignoreCase = true))
        assertFalse(markdown.contains("onclick", ignoreCase = true))
    }

    /** 公开段与两块付费正文往返后，积分、顺序和归属都不变。 */
    @Test
    fun roundTripsPaidBlocksWithQuoteListAndAttachment() {
        // 使用 CRLF、BOM、排版空格和带前导零的价格，覆盖服务端接受的旧 Markdown。
        val markdown = "Public lead\r\n\uFEFF:::resource{points=0012}\u202F\r\n> Paid quote\r\n\r\n" +
            "- [Download](/articles/attachments/42/download)\r\n:::\r\nPublic middle\r\n" +
            ":::resource{points=3}\r\n**Paid second**\r\n:::\r\nPublic tail"
        val html = requireNotNull(nativeMarkdownToHtml(markdown))
        val doc = Jsoup.parseBodyFragment(html).body()

        // 断言正文归属，而非只确认文档某处仍有相同字符串。
        assertEquals(listOf("p", "resource-block", "p", "resource-block", "p"), doc.children().map { it.normalName() })
        assertEquals(listOf("12", "3"), doc.select("resource-block").map { it.attr("data-points") })
        assertEquals("Paid quote", doc.select("resource-block > blockquote").text())
        assertEquals("/articles/attachments/42/download", doc.select("resource-block > ul a").attr("href"))
        assertEquals("Paid second", doc.select("resource-block > p > strong").text())
        assertEquals(html, nativeMarkdownToHtml(requireNotNull(nativeHtmlToMarkdown(html))))
    }

    /** 段内换行在阅读、预览和格式往返后都可见，围栏代码里的换行仍是代码文本。 */
    @Test
    fun preservesMarkdownLineBreaksInPublicAndPaidParagraphs() {
        // 普通段内换行按 PC 的规则显示，积分段中的显式硬换行不能丢失。
        val publicBody = "First line\nSecond line"
        val paidBody = "Paid first  \nPaid second"
        val source = "$publicBody\n\n:::resource{points=12}\n$paidBody\n:::\n\n```text\nCode first\nCode second\n```"
        val html = requireNotNull(nativeMarkdownToHtml(source))
        val converted = Jsoup.parseBodyFragment(html)
        assertEquals(1, converted.select("body > p > br").size)
        assertEquals(1, converted.select("resource-block[data-points=12] > p > br").size)
        assertEquals("Code first\nCode second\n", converted.selectFirst("pre > code")?.wholeText())
        assertEquals(html, nativeMarkdownToHtml(requireNotNull(nativeHtmlToMarkdown(html))))

        // 读取已解锁分段和编辑器预览同样使用共享规则，不靠切换成 HTML 才能显示换行。
        val unlockedBody = "Paid first\nPaid second"
        assertEquals(1, Jsoup.parse(buildNativeArticleBodyHtml(unlockedBody, "markdown")).select("p > br").size)
        assertEquals(1, Jsoup.parse(buildPreviewHtml("Preview", "", "", publicBody, "markdown")).select("p > br").size)
    }

    /** HTML 的排版换行不进入正文；已有的 br 标签仍留在积分段落内。 */
    @Test
    fun distinguishesHtmlSourceWhitespaceFromAuthoredBreaks() {
        // 同时构造只有源码换行的公开段和显式换行的付费段，避免将两者视为同一种格式。
        val html = "<p>Public first\n  Public second</p>" +
            "<resource-block data-points=\"7\"><p>Paid first<br>\n  Paid second</p></resource-block>"
        val markdown = requireNotNull(nativeHtmlToMarkdown(html))
        val restored = Jsoup.parseBodyFragment(requireNotNull(nativeMarkdownToHtml(markdown)))
        assertEquals("Public first Public second", restored.select("body > p").text())
        assertTrue(restored.select("body > p > br").isEmpty())
        assertEquals(1, restored.select("resource-block[data-points=7] > p > br").size)
    }

    /** 公开代码中的资源语法仍是字面文本，不能变成需要兑换的块。 */
    @Test
    fun keepsLiteralResourceMarkersInPublicCode() {
        // 示例里也有完整的结束标记，确保不是单纯因为缺少结束标记才没有生成资源。
        val markdown = "~~~markdown\n:::resource{points=8}\nExample\n:::\n~~~\n\n" +
            ":::resource{points=4}\nActual paid text\n:::"
        val html = requireNotNull(nativeMarkdownToHtml(markdown))
        val doc = Jsoup.parseBodyFragment(html)
        assertTrue(doc.select("pre code").text().contains(":::resource{points=8}"))
        assertEquals("Actual paid text", doc.select("resource-block").single().text())
        assertTrue(requireNotNull(nativeHtmlToMarkdown(html)).contains("```markdown\n:::resource{points=8}"))
    }

    /** 有歧义的 Markdown 保留原稿，不通过格式切换修补或解释未完成的积分块。 */
    @Test
    fun rejectsUnclosedOrAmbiguousMarkdownResources() {
        // 覆盖服务端会拒绝的语法、不能映射的空 HTML 资源，以及会使付费段提前结束的字面标记。
        val inputs = listOf(
            ":::resource{points=2}\nPaid body",
            ":::resource{points=10001}\nPaid body\n:::",
            ":::resource{points=2}\n:::resource{points=3}\nNested\n:::\n:::",
            ":::resource{points=2}\n```text\n:::\nStill paid\n```\n:::",
            "````text\n```\n:::resource{points=2}\nFenced example\n:::\n````",
            ":::resource{points=2}\n![](/uploads/a.png)\n:::",
            "<resource-block data-points=\"2\"><p>Not a Markdown resource</p></resource-block>",
        )
        inputs.forEach { assertNull(it, nativeMarkdownToHtml(it)) }
    }

    /** HTML 中的资源不能因转换而丢失嵌套层级、附件内容或原有兑换键。 */
    @Test
    fun rejectsHtmlResourcesThatCannotKeepTheirBoundary() {
        // Markdown 只能在根层开启积分块；付费段中的字面结束标记和无对应样式也必须保留原稿。
        val block = "<resource-block data-points=\"12\"><p>Paid body</p></resource-block>"
        val inputs = listOf(
            "<blockquote>$block</blockquote>",
            "<ul><li><p>Entry</p>$block</li></ul>",
            "<resource-block data-points=\"1\"><p>Outer</p>$block</resource-block>",
            "<resource-block data-points=\"1\"><p>Missing end</p>",
            "<resource-block data-points=\"1\"><pre><code>:::\nkept</code></pre></resource-block>",
            "<resource-block data-points=\"1\"><p><span style=\"font-size:20px\">Styled</span></p></resource-block>",
            "<resource-block data-points=\"1\"><p>Recorded content</p><audio src=\"/uploads/a.mp3\" controls></audio></resource-block>",
        )
        inputs.forEach { assertNull(it, nativeHtmlToMarkdown(it)) }

        // 已发布文章格式切换不能产生不同的资源正文指纹。
        assertNull(nativeHtmlToMarkdown(block, allowResourceConversion = false))
        assertNull(nativeMarkdownToHtml(":::resource{points=12}\nPaid body\n:::", allowResourceConversion = false))
        assertEquals("<p>Public</p>", nativeMarkdownToHtml("Public", allowResourceConversion = false))
    }

    /** 半行选区独立成为资源，前后正文和已有付费块不受影响。 */
    @Test
    fun markdownInsertionProtectsOnlyTheSelectedText() {
        // 先保留一个旧块，再从同一行中切出新块；两侧文本都应留在公开段。
        val source = ":::resource{points=2}\nPrevious\n:::\n\nOpen before, private here, open after."
        val start = source.indexOf("private here")
        val end = start + "private here".length
        val replacement = requireNotNull(nativeMarkdownResourceInsertion(source, start, end, 7, "Placeholder"))
        val html = requireNotNull(nativeMarkdownToHtml(source.replaceRange(start, end, replacement)))
        val blocks = Jsoup.parseBodyFragment(html).body().children()
        assertEquals(listOf("resource-block", "p", "resource-block", "p"), blocks.map { it.normalName() })
        assertEquals(listOf("Previous", "Open before,", "private here", ", open after."), blocks.map { it.text() })
        assertEquals("7", blocks[2].attr("data-points"))
    }

    /** 代码示例和已有积分正文内部不能新增无法独立兑换的资源。 */
    @Test
    fun markdownInsertionRejectsCodeAndExistingPaidSections() {
        // 同样的选区分别落在公开围栏和已有资源中，两种场景都不能产生独立块。
        listOf("```text\nCurrent body\n```", ":::resource{points=2}\nCurrent body\n:::").forEach { source ->
            val start = source.indexOf("Current body")
            assertNull(nativeMarkdownResourceInsertion(source, start, start + 7, 5, "Placeholder"))
        }
    }
}
