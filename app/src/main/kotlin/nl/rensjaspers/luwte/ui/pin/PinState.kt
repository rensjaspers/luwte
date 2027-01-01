package nl.rensjaspers.luwte.ui.pin

import nl.rensjaspers.luwte.ui.input.RemotePress

data class PinState(val title: String, val notice: String? = null, val digits: String = "", val selected: Int = MIDDLE) {
    val isComplete: Boolean get() = digits.length == LENGTH

    fun move(press: RemotePress): PinState = when (press) {
        RemotePress.UP -> select(selected - COLUMNS)
        RemotePress.DOWN -> select(selected + COLUMNS)
        RemotePress.LEFT -> select(selected - minOf(selected % COLUMNS, 1))
        RemotePress.RIGHT -> select(selected + minOf(COLUMNS - 1 - selected % COLUMNS, 1))
        else -> this
    }

    fun pressSelected(): PinState = when (val key = KEYS[selected]) {
        DELETE -> copy(digits = digits.dropLast(1))
        else -> type(key)
    }

    fun type(digit: String): PinState = copy(digits = digits + digit, notice = null)

    private fun select(target: Int): PinState {
        if (target !in KEYS.indices) {
            return this
        }
        return copy(selected = target)
    }

    companion object {
        const val LENGTH = 4
        const val COLUMNS = 3
        const val DELETE = "Wis"
        const val CANCEL = "Stop"
        const val MIDDLE = 4
        val KEYS = (1..9).map(Int::toString) + listOf(DELETE, "0", CANCEL)
    }
}
