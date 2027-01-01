package nl.rensjaspers.luwte.system

import android.view.KeyEvent

class CoveredKeys {
    private val heldBack = mutableSetOf<Int>()

    fun shouldHoldBack(event: KeyEvent, isCovered: Boolean): Boolean {
        if (event.action == KeyEvent.ACTION_UP) {
            return heldBack.remove(event.keyCode)
        }
        if (isCovered && event.repeatCount == 0 && event.keyCode in CONFIRM_KEYS) {
            heldBack.add(event.keyCode)
        }
        return event.keyCode in heldBack
    }

    fun isConfirmed(event: KeyEvent): Boolean = event.action == KeyEvent.ACTION_UP && event.keyCode in CONFIRM_KEYS && !event.isCanceled

    private companion object {
        val CONFIRM_KEYS = setOf(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_BUTTON_A)
    }
}
