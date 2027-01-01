package nl.rensjaspers.luwte.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TakeoverGuardTest {
    private class FakeMemory : TakeoverMemory {
        override var isEnabled = true
        override var unconfirmedStarts = 0
    }

    private val memory = FakeMemory()
    private val guard = TakeoverGuard(memory)

    @Test
    fun `gives the Home key back after three starts that never came up`() {
        repeat(3) {
            assertTrue(guard.canTakeHomeKey())
            guard.recordStart()
        }
        assertFalse(TakeoverGuard(memory).canTakeHomeKey())
        guard.confirmStart()
        assertTrue(guard.canTakeHomeKey())
    }

    @Test
    fun `leaves the other home alone after it was opened on purpose`() {
        guard.allowOtherHome()
        assertFalse(guard.canReplaceOtherHome())
        assertTrue(guard.canTakeHomeKey())
        guard.confirmStart()
        assertFalse(guard.canReplaceOtherHome())
        guard.endOtherHomeVisit()
        assertTrue(guard.canReplaceOtherHome())
    }

    @Test
    fun `does nothing when switched off`() {
        guard.setEnabled(false)
        assertFalse(guard.canTakeHomeKey())
        assertFalse(guard.canReplaceOtherHome())
    }
}
