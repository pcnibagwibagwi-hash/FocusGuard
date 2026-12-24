package com.focusguard

import com.focusguard.routine.nextTrigger
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneOffset
import java.time.ZonedDateTime

class RoutineSchedulerTest {
    private val now = ZonedDateTime.of(2026, 12, 23, 10, 0, 0, 0, ZoneOffset.UTC) // Wednesday
    @Test fun passedTimeMovesToNextDay() = assertEquals(24, nextTrigger(now, 540, (1..7).toSet()).dayOfMonth)
    @Test fun laterTimeStaysToday() = assertEquals(23, nextTrigger(now, 660, setOf(3)).dayOfMonth)
    @Test fun weeklyTaskWaitsSevenDays() = assertEquals(30, nextTrigger(now, 540, setOf(3)).dayOfMonth)
}
