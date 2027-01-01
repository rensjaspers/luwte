package nl.rensjaspers.luwte.ui.pin

import nl.rensjaspers.luwte.ui.input.RemotePress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PinPresenterTest {
    private val pin = PinPresenter()
    private val submitted = mutableListOf<String>()

    @Test
    fun `submits after four typed digits`() {
        ask(notice = null)
        listOf(0, 4, 2, 7).forEach(::type)
        assertEquals(listOf("0427"), submitted)
        assertNull(pin.state.value)
    }

    @Test
    fun `mixes typed digits with the keypad and starts over after a wrong code`() {
        ask(notice = "fout")
        listOf(0, 4, 2).forEach(::type)
        pin.handle(pin.state.value!!, RemotePress.OK)
        assertEquals(listOf("0425"), submitted)
        assertEquals(PinState("Code", "fout"), pin.state.value)
    }

    private fun ask(notice: String?) = pin.ask("Code") { code ->
        submitted += code
        notice
    }

    private fun type(digit: Int) = pin.typeDigit(pin.state.value!!, digit)
}
