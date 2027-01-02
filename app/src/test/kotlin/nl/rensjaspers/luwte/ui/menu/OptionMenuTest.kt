package nl.rensjaspers.luwte.ui.menu

import nl.rensjaspers.luwte.ui.input.RemotePress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OptionMenuTest {
    @Test
    fun `explains the option that has focus`() {
        val menu = OptionMenu("Menu", listOf(MenuOption("A", "Uitleg A") {}, MenuOption("B", "Uitleg B") {}))
        assertTrue(menu.hasExplanations)
        assertEquals("Uitleg B", menu.move(RemotePress.DOWN).selectedExplanation)
    }

    @Test
    fun `has no explanation when the labels say enough`() {
        assertFalse(OptionMenu("Bronnen", listOf(MenuOption("HDMI 1") {})).hasExplanations)
    }

    @Test
    fun `shows both states of a switch but only the chosen one of a choice`() {
        val marks = listOf(true, false).flatMap { isOn ->
            listOf(MenuOption.createSwitch("A", "", isOn) {}.mark, MenuOption.createChoice("A", "", isOn) {}.mark)
        }
        assertEquals(listOf(OptionMark.ON, OptionMark.CHOSEN, OptionMark.OFF, OptionMark.NONE), marks)
    }
}
