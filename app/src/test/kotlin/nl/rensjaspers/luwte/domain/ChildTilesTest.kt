package nl.rensjaspers.luwte.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ChildTilesTest {
    private val layout = HomeLayout(listOf(Shortcut(listOf("video", "jellyfin"), "video"), Shortcut(listOf("netflix")), Shortcut(listOf("spotify"))))

    @Test
    fun `puts allowed apps first and keeps the others disallowed`() {
        val tiles = ChildTiles().arrange(layout, createApps("jellyfin", "spotify", "drawing"))
        assertEquals(listOf("jellyfin", "spotify", "drawing", "netflix"), tiles.map { it.app.packageName })
        assertEquals(listOf(true, true, true, false), tiles.map { it.app.isAllowed })
    }

    @Test
    fun `shows the usual apps as disallowed when nothing is allowed`() {
        val tiles = ChildTiles().arrange(layout, createApps())
        assertEquals(listOf("video", "netflix", "spotify"), tiles.map { it.app.packageName })
        assertEquals(listOf(false, false, false), tiles.map { it.app.isAllowed })
    }

    private fun createApps(vararg allowed: String): List<InstalledApp> {
        return listOf("video", "jellyfin", "netflix", "spotify", "drawing").map { InstalledApp(it, it, it in allowed) }
    }
}
