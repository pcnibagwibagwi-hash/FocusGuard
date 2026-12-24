package com.focusguard

import com.focusguard.data.*
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StatsCalculatorTest {
    @Test fun unfinishedTodayKeepsStreak() {
        val days = mapOf("2026-12-21" to 60_000L, "2026-12-22" to 60_000L)
        assertEquals(2, focusStreak(days, 1, LocalDate.of(2026, 12, 23)))
    }
    @Test fun screenTimeIsClippedToRange() =
        assertEquals(70L, screenOnMillis(listOf(0L to true, 120L to false, 150L to true), 100, 200))
}
