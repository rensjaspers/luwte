package nl.rensjaspers.luwte.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChildLockTest {
    private class Memory(override var code: HashedCode? = null, override var allowedApps: Set<String> = setOf("music")) : ChildLockMemory

    private val memory = Memory()
    private var nowMs = 0L

    @Test
    fun `stays open without a code`() {
        val lock = createLock()
        lock.lock()
        assertEquals(LockState(isEnabled = false, isLocked = false), lock.state.value)
    }

    @Test
    fun `starts locked when a code was saved`() {
        createLock().saveCode("0427")
        val restarted = createLock()
        assertTrue(restarted.isLocked)
        assertEquals(UnlockResult.WRONG_CODE, restarted.unlock("0428"))
        assertTrue(restarted.isLocked)
        assertEquals(UnlockResult.UNLOCKED, restarted.unlock("0427"))
        assertFalse(restarted.isLocked)
    }

    @Test
    fun `refuses even the right code for a minute after five wrong ones`() {
        val lock = createLock().apply { saveCode("0427") }
        lock.lock()
        val results = List(ChildLock.MAX_WRONG_CODES) { lock.unlock("1111") }
        assertEquals(UnlockResult.MUST_WAIT, results.last())
        assertEquals(UnlockResult.MUST_WAIT, lock.unlock("0427"))
        nowMs = ChildLock.WAIT_MS
        assertEquals(UnlockResult.UNLOCKED, lock.unlock("0427"))
    }

    @Test
    fun `remembers which apps are allowed`() {
        createLock().toggleApp("video")
        createLock().toggleApp("music")
        assertTrue(createLock().isAllowed("video"))
        assertFalse(createLock().isAllowed("music"))
    }

    private fun createLock() = ChildLock(memory, CodeHasher()) { nowMs }
}
