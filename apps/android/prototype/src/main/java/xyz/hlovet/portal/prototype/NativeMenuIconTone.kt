package xyz.hlovet.portal.prototype

import androidx.compose.ui.graphics.Color

/** 定义后台和“更多”页入口共用的语义色调，避免所有功能图标只依赖同一个主题色。 */
internal enum class NativeMenuIconTone {
    BLUE,
    INDIGO,
    TEAL,
    AMBER,
    ORANGE,
    ROSE,
    VIOLET,
    GREEN,
    RED,
    SLATE,
}

/** 按入口功能语义返回稳定的图标颜色，保证不同主题下仍能快速区分入口。 */
internal fun nativeMenuIconTint(tone: NativeMenuIconTone): Color = when (tone) {
    NativeMenuIconTone.BLUE -> Color(0xFF2878C8)
    NativeMenuIconTone.INDIGO -> Color(0xFF6356C7)
    NativeMenuIconTone.TEAL -> Color(0xFF168B83)
    NativeMenuIconTone.AMBER -> Color(0xFFAA7100)
    NativeMenuIconTone.ORANGE -> Color(0xFFC56825)
    NativeMenuIconTone.ROSE -> Color(0xFFBF4C72)
    NativeMenuIconTone.VIOLET -> Color(0xFF8556BF)
    NativeMenuIconTone.GREEN -> Color(0xFF348B58)
    NativeMenuIconTone.RED -> Color(0xFFC24F4F)
    NativeMenuIconTone.SLATE -> Color(0xFF5B6D7A)
}
