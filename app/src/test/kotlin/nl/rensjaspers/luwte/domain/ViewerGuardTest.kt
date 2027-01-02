package nl.rensjaspers.luwte.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ViewerGuardTest {
    private class FakeProfiles(var exists: Boolean = true, var childActive: Boolean = false) : ViewerProfiles {
        override fun hasAny() = exists
        override fun isChildActive() = childActive
    }

    private val profiles = FakeProfiles()
    private val viewer = ViewerGuard(profiles)

    @Test
    fun `treats a TV without other profiles as an adult TV`() {
        profiles.exists = false
        assertTrue(viewer.isAdult())
        profiles.childActive = true
        assertFalse(viewer.isAdult())
    }

    @Test
    fun `stays away until an adult home screen was seen`() {
        assertFalse(viewer.isAdult())
        assertTrue(viewer.confirmAdult())
        assertTrue(viewer.isAdult())
        viewer.recordChoosing()
        assertFalse(viewer.isAdult())
    }

    @Test
    fun `stays away as soon as a child profile is active`() {
        viewer.confirmAdult()
        profiles.childActive = true
        assertFalse(viewer.isAdult())
        assertFalse(viewer.confirmAdult())
    }

    @Test
    fun `needs a new confirmation after every child visit`() {
        viewer.confirmAdult()
        repeat(2) { viewer.recordChild() }
        assertEquals(2, viewer.childVisits.value)
        assertFalse(viewer.isAdult())
        assertTrue(viewer.confirmAdult())
        assertTrue(viewer.isAdult())
    }

    @Test
    fun `opens no apps during the choice or for a child profile`() {
        assertTrue(viewer.canOpenApps())
        viewer.recordChoosing()
        assertFalse(viewer.canOpenApps())
        viewer.confirmAdult()
        assertTrue(viewer.canOpenApps())
        profiles.childActive = true
        assertFalse(viewer.canOpenApps())
    }
}
