package nl.rensjaspers.luwte.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeCheckTest {
    @Test
    fun `trusts an adult home after it settled`() {
        val check = HomeCheck(settleMs = 1_200, startedWithChild = false)
        assertEquals(HomeVerdict.WAIT, check.decide(1_100, isChildActive = false))
        assertEquals(HomeVerdict.ADULT, check.decide(1_200, isChildActive = false))
    }

    @Test
    fun `gives way at once when a child profile starts`() {
        val check = HomeCheck(settleMs = 1_200, startedWithChild = false)
        assertEquals(HomeVerdict.CHILD, check.decide(400, isChildActive = true))
    }

    @Test
    fun `waits for the previous child profile to stop`() {
        val check = HomeCheck(settleMs = 1_200, startedWithChild = true)
        assertEquals(HomeVerdict.WAIT, check.decide(500, isChildActive = false))
        assertEquals(HomeVerdict.WAIT, check.decide(2_000, isChildActive = true))
        assertEquals(HomeVerdict.ADULT, check.decide(2_100, isChildActive = false))
        assertEquals(HomeVerdict.SHOW_OTHER_HOME, check.decide(3_000, isChildActive = true))
        assertEquals(HomeVerdict.CHILD, check.decide(10_000, isChildActive = true))
    }
}
