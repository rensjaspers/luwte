package nl.rensjaspers.luwte.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LayoutEditorTest {
    private val editor = LayoutEditor()
    private val films = Shortcut(listOf("new.films", "old.films"))
    private val missing = Shortcut(listOf("not.installed"))
    private val music = Shortcut(listOf("music"))
    private val layout = HomeLayout(listOf(films, missing, music))
    private val oldFilms = InstalledApp("old.films", "Old films")
    private val newFilms = InstalledApp("new.films", "New films")
    private val musicApp = InstalledApp("music", "Music")

    @Test
    fun `uses the fallback app until the preferred one is installed`() {
        assertEquals(listOf(oldFilms, musicApp), findApps(layout, listOf(oldFilms, musicApp)))
        assertEquals(listOf(newFilms, musicApp), findApps(layout, listOf(oldFilms, newFilms, musicApp)))
    }

    @Test
    fun `keeps an explicit choice and falls back when it disappears`() {
        val chosen = editor.chooseApp(layout, films, "old.films")
        assertEquals(oldFilms, findApps(chosen, listOf(oldFilms, newFilms)).first())
        assertEquals(newFilms, findApps(chosen, listOf(newFilms)).first())
    }

    @Test
    fun `swapping visible tiles leaves the hidden shortcut in place`() {
        assertEquals(listOf(music, missing, films), editor.swap(layout, films, music).shortcuts)
    }

    @Test
    fun `adds at the end and removes`() {
        val added = editor.add(layout, "radio")
        assertEquals("radio", added.shortcuts.last().packages.single())
        assertEquals(layout, editor.remove(added, added.shortcuts.last()))
    }

    @Test
    fun `shows an app once when two shortcuts lead to it`() {
        assertEquals(listOf(oldFilms), findApps(editor.add(layout, "old.films"), listOf(oldFilms)))
    }

    private fun findApps(layout: HomeLayout, apps: List<InstalledApp>) = editor.arrangeTiles(layout, apps).map { it.app }
}
