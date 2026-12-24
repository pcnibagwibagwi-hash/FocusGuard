package com.focusguard

import com.focusguard.blocker.isNewAttempt
import org.junit.Assert.*
import org.junit.Test

class BlockingRulesTest {
    @Test fun repeatsWithinFiveSecondsAreIgnored() {
        assertTrue(isNewAttempt(null, 100))
        assertFalse(isNewAttempt(100, 4000))
        assertTrue(isNewAttempt(100, 5100))
    }
}
