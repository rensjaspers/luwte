package nl.rensjaspers.luwte.ui.menu

import nl.rensjaspers.luwte.ui.input.RemotePress

enum class OptionMark { NONE, CHOSEN, ON, OFF }

data class MenuOption(val label: String, val explanation: String? = null, val mark: OptionMark = OptionMark.NONE, val run: () -> Unit) {
    companion object {
        fun createSwitch(label: String, explanation: String, isOn: Boolean, toggle: () -> Unit): MenuOption {
            if (isOn) {
                return MenuOption(label, explanation, OptionMark.ON, toggle)
            }
            return MenuOption(label, explanation, OptionMark.OFF, toggle)
        }

        fun createChoice(label: String, explanation: String, isChosen: Boolean, choose: () -> Unit): MenuOption {
            if (isChosen) {
                return MenuOption(label, explanation, OptionMark.CHOSEN, choose)
            }
            return MenuOption(label, explanation, run = choose)
        }
    }
}

data class OptionMenu(val title: String, val options: List<MenuOption>, val selected: Int = 0) {
    val hasExplanations: Boolean get() = options.any { it.explanation != null }

    val selectedExplanation: String get() = options.getOrNull(selected)?.explanation.orEmpty()

    fun move(press: RemotePress): OptionMenu = when (press) {
        RemotePress.UP -> copy(selected = (selected - 1).coerceAtLeast(0))
        RemotePress.DOWN -> copy(selected = (selected + 1).coerceAtMost(options.lastIndex))
        else -> this
    }
}
