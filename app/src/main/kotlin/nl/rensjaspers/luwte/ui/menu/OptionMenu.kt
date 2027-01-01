package nl.rensjaspers.luwte.ui.menu

import nl.rensjaspers.luwte.ui.input.RemotePress

data class MenuOption(val label: String, val isChecked: Boolean = false, val run: () -> Unit)

data class OptionMenu(val title: String, val options: List<MenuOption>, val selected: Int = 0) {
    fun move(press: RemotePress): OptionMenu = when (press) {
        RemotePress.UP -> copy(selected = (selected - 1).coerceAtLeast(0))
        RemotePress.DOWN -> copy(selected = (selected + 1).coerceAtMost(options.lastIndex))
        else -> this
    }
}
