package xyz.hlovet.portal.prototype

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 验证模板标签上限及历史超限数据的兼容编辑规则。 */
class NativeArticleTagRulesTest {
    /** 解析标签时按 PC 端逗号规则去重，并兼容已有中文分隔输入。 */
    @Test
    fun parsesUniqueTagsAndIgnoresEmptyValues() {
        // 混用空格、重复项和中文分隔符，确认计数与表单回显一致。
        assertEquals(listOf("Android", "Compose", "UI"), parseNativeArticleTags(" Android, Compose，，Android、UI ,, "))
    }

    /** 普通模板可编辑到六个不同标签，但不能再输入第七个。 */
    @Test
    fun rejectsSeventhTagWithoutTruncatingExistingInput() {
        // 输入限制只判定新增值，不改写或截短调用方已有文本。
        val sixTags = "one, two, three, four, five, six"
        assertTrue(canUpdateNativeArticleTags("", sixTags))
        assertFalse(canUpdateNativeArticleTags(sixTags, "$sixTags, seven"))
    }

    /** 历史超限模板保持原样可保存，并可逐项删减但不能继续增加。 */
    @Test
    fun preservesLegacyOverflowWhileAllowingOnlyRemoval() {
        // 不变和子集都能回写；即使最终标签少于上限，替换历史标签仍必须拒绝。
        val legacyTags = "one, two, three, four, five, six, seven"
        assertTrue(canUpdateNativeArticleTags(legacyTags, legacyTags))
        assertTrue(canUpdateNativeArticleTags(legacyTags, "one, two, three, four, five, six"))
        assertFalse(canUpdateNativeArticleTags(legacyTags, "one, two, three, four, five, six, new"))
        assertFalse(canUpdateNativeArticleTags(legacyTags, "one, two, three, four, five, new"))
    }

    /** 芯片操作对普通标签执行六个上限，对旧超限集合只允许移除。 */
    @Test
    fun togglesWithinLimitAndRemovesFromLegacyOverflow() {
        // 新增第六个成功，第七个失败；历史集合中的已选标签仍能取消。
        assertEquals("one, two, three, four, five, six", toggleNativeArticleTag("one, two, three, four, five", "six"))
        assertNull(toggleNativeArticleTag("one, two, three, four, five, six", "seven"))
        assertEquals("one, two, three, four, five, six", toggleNativeArticleTag("one, two, three, four, five, six, seven", "seven"))
    }

    /** AI taxonomy 支持中文分隔符，并清除连续的 Markdown 标签前缀。 */
    @Test
    fun parsesAiTaxonomyWithChineseSeparatorsAndRepeatedHashPrefixes() {
        // 模型可能输出 ##Android 或 ###Compose，最终都应回到可提交的纯标签名。
        val result = parseNativeAiTaxonomy("分类：Android\n标签：##Compose, ###Kotlin，#UI、")

        assertEquals("Android", result?.first)
        assertEquals(listOf("Compose", "Kotlin", "UI"), result?.second)
    }
}
