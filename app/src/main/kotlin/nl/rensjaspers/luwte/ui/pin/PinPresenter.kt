package nl.rensjaspers.luwte.ui.pin

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import nl.rensjaspers.luwte.ui.input.RemotePress

class PinPresenter {
    private val current = MutableStateFlow<PinState?>(null)
    private var submitCode: (String) -> String? = { null }
    val state: StateFlow<PinState?> = current.asStateFlow()

    fun ask(title: String, submitCode: (String) -> String?) {
        this.submitCode = submitCode
        current.value = PinState(title)
    }

    fun cancel() {
        current.value = null
    }

    fun handle(state: PinState, press: RemotePress) {
        when (press) {
            RemotePress.BACK -> cancel()
            RemotePress.OK -> handleOk(state)
            else -> current.value = state.move(press)
        }
    }

    fun typeDigit(state: PinState, digit: Int) = update(state.type(digit.toString()))

    private fun handleOk(state: PinState) {
        if (PinState.KEYS[state.selected] == PinState.CANCEL) {
            cancel()
            return
        }
        update(state.pressSelected())
    }

    private fun update(next: PinState) {
        current.value = next
        if (next.isComplete) {
            submit(next)
        }
    }

    private fun submit(state: PinState) {
        cancel()
        val notice = submitCode(state.digits) ?: return
        current.value = PinState(state.title, notice)
    }
}
