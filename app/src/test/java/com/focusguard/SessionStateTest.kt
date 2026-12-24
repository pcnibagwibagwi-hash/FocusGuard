package com.focusguard

import com.focusguard.session.Session
import org.junit.Assert.*
import org.junit.Test

class SessionStateTest {
    @Test fun finishedOnlyReturnsToIdle() {
        val done = Session().start(1000, 0).finish(100)
        assertFalse(com.focusguard.session.allowed(done.state, com.focusguard.session.State.RUNNING))
        assertEquals(com.focusguard.session.State.IDLE, done.reset().state)
    }
    @Test fun pausedTimeIsNotCounted() {
        val s = Session().start(1000, 0).pause(400).resume(5000)
        assertEquals(500L, s.left(5100))
        assertEquals(0L, s.left(9000))
    }
    @Test(expected = IllegalArgumentException::class) fun cannotResumeWhenIdle() { Session().resume(0) }
}
