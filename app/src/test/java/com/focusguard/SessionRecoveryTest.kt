package com.focusguard

import com.focusguard.session.*
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionRecoveryTest {
    private val running = Session().start(60_000, 1_000)
    @Test fun rebootPauses() {
        val s = running.recover(sameBoot = false, now = 5)
        assertEquals(State.PAUSED, s.state)
        assertEquals(60_000L, s.left(5))
    }
    @Test fun processDeathKeepsRunning() = assertEquals(running, running.recover(true, 30_000))
    @Test fun expiredSessionFinishes() = assertEquals(State.FINISHED, running.recover(true, 99_000).state)
}
