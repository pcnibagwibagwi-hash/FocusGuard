package com.focusguard

import com.focusguard.session.*
import org.junit.Assert.assertEquals
import org.junit.Test

class TimerCalculationTest {
    @Test fun countdownContinuesThroughUnlock() {
        val s = Session().start(600_000, 0).unlock(100_000)
        assertEquals(400_000L, s.left(200_000))
        val locked = s.relock(450_000)
        assertEquals(State.RUNNING, locked.state)
        assertEquals(150_000L, locked.left(450_000))
    }
    @Test fun neverNegative() = assertEquals(0, Session().start(1_000, 0).left(9_000))
}
