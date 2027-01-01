package nl.rensjaspers.luwte.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ViewerGuardTest {
    private class FakeMemory : ViewerMemory {
        override var isRestricted = false
    }

    private class FakeProfiles(var exists: Boolean = true, var active: Boolean = false) : ViewerProfiles {
        override fun hasAny() = exists
        override fun isAnyActive() = active
    }

    private val memory = FakeMemory()
    private val profiles = FakeProfiles()
    private val viewer = ViewerGuard(memory, profiles)

    @Test
    fun `treats a TV without other profiles as an adult TV`() {
        profiles.exists = false
        memory.isRestricted = true
        assertTrue(viewer.isAdult())
        assertEquals(HomeCheck.ADULT, viewer.checkHome())
    }

    @Test
    fun `stays away until an adult home screen was seen`() {
        assertFalse(viewer.isAdult())
        assertEquals(HomeCheck.ADULT, viewer.checkHome())
        assertTrue(viewer.isAdult())
        viewer.recordChoosing()
        assertFalse(viewer.isAdult())
    }

    @Test
    fun `stays away as soon as a child profile runs`() {
        viewer.checkHome()
        profiles.active = true
        assertFalse(viewer.isAdult())
        assertEquals(HomeCheck.UNDECIDED, viewer.checkHome())
    }

    @Test
    fun `only the chooser ends a child visit, also after a restart`() {
        viewer.recordRestricted()
        val restarted = ViewerGuard(memory, profiles)
        assertEquals(HomeCheck.RESTRICTED, restarted.checkHome())
        assertFalse(restarted.isAdult())
        restarted.recordChoosing()
        assertEquals(HomeCheck.ADULT, restarted.checkHome())
        assertTrue(restarted.isAdult())
        assertFalse(memory.isRestricted)
    }
}
