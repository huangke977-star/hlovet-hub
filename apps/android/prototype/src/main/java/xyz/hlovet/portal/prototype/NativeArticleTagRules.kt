package xyz.hlovet.portal.prototype

internal const val NATIVE_ARTICLE_TAG_LIMIT = 6

/** 统一解析文章与模板表单中的标签，去重并保留 PC 端逗号分隔规则及移动端常用分隔符。 */
internal fun parseNativeArticleTags(value: String): List<String> {
    // 空标签不参与计数，保留首次出现顺序以稳定编辑器回显。
    return value.split(',', '，', '、')
        .map(String::trim)
        .filter(String::isNotBlank)
        .distinct()
}

/** 允许普通标签编辑不超过上限，并允许历史超限文章或模板只删减既有标签。 */
internal fun canUpdateNativeArticleTags(currentValue: String, proposedValue: String): Boolean {
    // 历史超限数据必须保留为原集合的子集，不能用更少的新标签替换后绕过只删减规则。
    val currentTags = parseNativeArticleTags(currentValue)
    val proposedTags = parseNativeArticleTags(proposedValue)
    if (currentTags.size > NATIVE_ARTICLE_TAG_LIMIT) return currentTags.containsAll(proposedTags)

    // 普通数据按不同标签计数，空片段和重复项不占用名额。
    return proposedTags.size <= NATIVE_ARTICLE_TAG_LIMIT
}

/** 切换一个文章或模板标签；返回 null 表示新增会超过六个，已选标签始终可移除。 */
internal fun toggleNativeArticleTag(currentValue: String, tag: String): String? {
    // 已选项只执行移除，兼容服务端历史上超过上限的模板。
    val currentTags = parseNativeArticleTags(currentValue)
    val nextTags = if (tag in currentTags) {
        currentTags.filterNot { it == tag }
    } else {
        // 新建或正常模板达到上限后，不再接受第七个不同标签。
        if (currentTags.size >= NATIVE_ARTICLE_TAG_LIMIT) return null
        currentTags + tag
    }

    // 芯片操作统一回写为 PC 表单使用的逗号分隔格式。
    return nextTags.joinToString(", ")
}
