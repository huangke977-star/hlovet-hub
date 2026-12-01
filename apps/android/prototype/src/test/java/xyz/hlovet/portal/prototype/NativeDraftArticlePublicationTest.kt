package xyz.hlovet.portal.prototype

import org.json.JSONObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 核对编辑回包如何区分首次发布前的真草稿和不能更换兑换键的文章。 */
class NativeDraftArticlePublicationTest {
    /** 只有明确的草稿状态和 JSON null 发布时间同时成立，才认定文章从未发布。 */
    @Test
    fun requiresExplicitDraftStatusAndNullFirstPublication() {
        // 正常服务端草稿同时提供两个字段，允许转换积分资源格式。
        val draft = NativeArticleApi.parseDraftArticle(JSONObject("""{"status":"draft","publishedAt":null}"""))
        assertTrue(draft.neverPublishedDraft)

        // 覆盖曾发布后恢复、缺字段及异常值，不能用编辑器的默认状态猜测发布历史。
        listOf(
            """{"status":"draft","publishedAt":"2026-10-12T01:00:00.000Z"}""",
            """{"status":"draft"}""",
            """{"publishedAt":null}""",
            """{"status":"unpublished","publishedAt":null}""",
            """{"status":"draft","publishedAt":"null"}""",
        ).forEach { response ->
            assertFalse(response, NativeArticleApi.parseDraftArticle(JSONObject(response)).neverPublishedDraft)
        }
    }
}
