package com.focusguard.usage

import android.app.AppOpsManager
import android.content.Context
import android.os.Process

@Suppress("DEPRECATION")
fun hasUsageAccess(c: Context) = c.getSystemService(AppOpsManager::class.java)
    .checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), c.packageName) == AppOpsManager.MODE_ALLOWED

/** Null means unavailable: no access, or Android returned no screen events. */
fun screenTimeToday(c: Context): Long? {
    if (!hasUsageAccess(c)) return null
    val from = java.time.LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    val now = System.currentTimeMillis()
    val query = c.getSystemService(android.app.usage.UsageStatsManager::class.java)
        .queryEvents(from - 86_400_000, now) ?: return null
    val event = android.app.usage.UsageEvents.Event()
    val list = mutableListOf<Pair<Long, Boolean>>()
    while (query.getNextEvent(event)) {
        if (event.eventType == android.app.usage.UsageEvents.Event.SCREEN_INTERACTIVE) list += event.timeStamp to true
        if (event.eventType == android.app.usage.UsageEvents.Event.SCREEN_NON_INTERACTIVE) list += event.timeStamp to false
    }
    return if (list.isEmpty()) null else com.focusguard.data.screenOnMillis(list, from, now)
}
