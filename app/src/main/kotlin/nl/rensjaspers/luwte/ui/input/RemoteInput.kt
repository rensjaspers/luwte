package nl.rensjaspers.luwte.ui.input

import android.view.KeyEvent

class RemoteInput(private val onPress: (RemotePress) -> Unit, private val onDigit: (Int) -> Unit) {
    private var isHoldHandled = false
    private var isOkDown = false
    private var lastPressAt = 0L

    fun handle(event: KeyEvent): Boolean {
        if (event.keyCode in OK_KEYS) {
            handleOk(event)
            return true
        }
        val press = KEYS[event.keyCode] ?: return handleDigit(event)
        if (event.action == KeyEvent.ACTION_DOWN && isDue(event, press)) {
            onPress(press)
        }
        return true
    }

    private fun handleDigit(event: KeyEvent): Boolean {
        val digit = DIGIT_KEYS.map { event.keyCode - it.first }.find { it in 0..9 } ?: return false
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            onDigit(digit)
        }
        return true
    }

    private fun handleOk(event: KeyEvent) {
        if (event.action == KeyEvent.ACTION_DOWN) {
            handleOkDown(event)
            return
        }
        if (isOkDown && !isHoldHandled && !event.isCanceled) {
            onPress(RemotePress.OK)
        }
        isOkDown = false
    }

    private fun handleOkDown(event: KeyEvent) {
        if (event.repeatCount == 0) {
            isOkDown = true
            isHoldHandled = false
        }
        val isHeld = event.isLongPress || event.eventTime - event.downTime >= HOLD_MS
        if (isOkDown && isHeld && !isHoldHandled) {
            isHoldHandled = true
            onPress(RemotePress.HOLD_OK)
        }
    }

    private fun isDue(event: KeyEvent, press: RemotePress): Boolean {
        val isTooSoon = event.eventTime - lastPressAt < REPEAT_INTERVAL_MS
        if (event.repeatCount > 0 && (press !in REPEATING || isTooSoon)) {
            return false
        }
        lastPressAt = event.eventTime
        return true
    }

    private companion object {
        const val HOLD_MS = 600L
        const val REPEAT_INTERVAL_MS = 120L
        val OK_KEYS = setOf(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_BUTTON_A)
        val DIGIT_KEYS = listOf(KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9)
        val REPEATING = setOf(RemotePress.UP, RemotePress.DOWN, RemotePress.LEFT, RemotePress.RIGHT)
        val KEYS = mapOf(
            KeyEvent.KEYCODE_DPAD_UP to RemotePress.UP,
            KeyEvent.KEYCODE_DPAD_DOWN to RemotePress.DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT to RemotePress.LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT to RemotePress.RIGHT,
            KeyEvent.KEYCODE_MENU to RemotePress.HOLD_OK,
        )
    }
}
