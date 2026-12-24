package com.focusguard.data

import java.time.LocalDate

/** Consecutive days meeting the goal; an unfinished today does not break the run. */
fun focusStreak(days: Map<String, Long>, goalMinutes: Int, today: LocalDate): Int {
    fun met(d: LocalDate) = (days[d.toString()] ?: 0) >= goalMinutes * 60_000L
    var day = if (met(today)) today else today.minusDays(1)
    var count = 0
    while (met(day)) { count++; day = day.minusDays(1) }
    return count
}

/** Screen-on time inside [from, to], from (time, turnedOn) pairs in time order. */
fun screenOnMillis(events: List<Pair<Long, Boolean>>, from: Long, to: Long): Long {
    var onSince: Long? = null
    var total = 0L
    for ((time, on) in events) {
        if (on) onSince = onSince ?: time
        else {
            onSince?.let { total += maxOf(0, time - maxOf(it, from)) }
            onSince = null
        }
    }
    onSince?.let { total += maxOf(0, to - maxOf(it, from)) }
    return total
}
