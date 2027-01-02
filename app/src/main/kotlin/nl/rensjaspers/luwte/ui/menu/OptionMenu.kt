package nl.rensjaspers.luwte.ui.menu

import nl.rensjaspers.luwte.ui.input.RemotePress

enum class OptionMark { NONE, CHOSEN, ON, OFF }

data class MenuOption(val label: String, val explanation: String? = null, val mark: OptionMark = OptionMark.NONE, val run: () -> Unit) {
    companion object {
        fun createSwitch(label: String, explanation: String, isOn: Boolean, toggle: () -> Unit): MenuOption {
            val mark = OptionMark.ON.takeIf { isOn } ?: OptionMark.OFF
            return MenuOption(label, explanation, mark, toggle)
        }

        fun createChoice(label: String, explanation: String, isChosen: Boolean, choose: () -> Unit): MenuOption {
            val mark = OptionMark.CHOSEN.takeIf { isChosen } ?: OptionMark.NONE
            return MenuOption(label, explanation, mark, choose)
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
