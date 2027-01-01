package nl.rensjaspers.luwte.ui.theme

import androidx.compose.ui.graphics.Color

class FocusStyle(private val isFocused: Boolean) {
    fun findScale(): Float = choose(1.06f, 1f)

    fun findOutline(): Color = choose(Palette.focus, Color.Transparent)

    fun findFill(resting: Color): Color = choose(Palette.focus, resting)

    fun findContent(resting: Color): Color = choose(Palette.onFocus, resting)

    fun findCaption(): Color = choose(Palette.text, Palette.muted)

    private fun <T> choose(focused: T, resting: T): T {
        if (isFocused) {
            return focused
        }
        return resting
    }
}
