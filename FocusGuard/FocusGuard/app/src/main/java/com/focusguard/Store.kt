package com.focusguard

import android.app.*
import android.app.usage.*
import android.content.*
import java.time.*

object Store {
    fun p(c: Context): SharedPreferences = c.getSharedPreferences("fg", Context.MODE_PRIVATE)
    fun today(key: String) = key + LocalDate.now()
    fun blocked(c: Context): Set<String> = p(c).getStringSet("blocked", emptySet())!!.toSet()
    fun end(c: Context) = p(c).getLong("end", 0)
    fun paused(c: Context) = p(c).getLong("paused", 0)
    fun left(c: Context) = if (paused(c) > 0) paused(c) else (end(c) - System.currentTimeMillis()).coerceAtLeast(0)
    fun active(c: Context) = end(c) > System.currentTimeMillis()

    private fun alarm(c: Context) = PendingIntent.getBroadcast(c, 0, Intent(c, DoneReceiver::class.java), PendingIntent.FLAG_IMMUTABLE)

    private fun run(c: Context, ms: Long) {
        val end = System.currentTimeMillis() + ms
        p(c).edit().putLong("end", end).remove("paused").apply()
        exact(c, end, alarm(c))
        ongoing(c, end)
    }
    private fun channel(c: Context, id: String, name: String, importance: Int): NotificationManager {
        val n = c.getSystemService(NotificationManager::class.java)
        n.createNotificationChannel(NotificationChannel(id, name, importance))
        return n
    }
    private fun open(c: Context) = PendingIntent.getActivity(c, 10,
        Intent(c, MainActivity::class.java).putExtra("tab", 2).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    private fun ongoing(c: Context, end: Long) {
        if (!Prefs.get(c, Prefs.notify, true)) return
        channel(c, "fgrun", "Running session", NotificationManager.IMPORTANCE_LOW).notify(10,
            Notification.Builder(c, "fgrun").setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Focus session running").setContentIntent(open(c)).setOngoing(true)
                .setWhen(end).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
                .setTimeoutAfter(end - System.currentTimeMillis()).build())
    }
    private fun cancelOngoing(c: Context) = c.getSystemService(NotificationManager::class.java).cancel(10)
    fun start(c: Context, minutes: Int) { p(c).edit().putInt("length", minutes).apply(); run(c, minutes * 60_000L) }
    fun resume(c: Context) = run(c, paused(c))
    fun pause(c: Context) { p(c).edit().putLong("paused", left(c)).remove("end").apply(); c.getSystemService(AlarmManager::class.java).cancel(alarm(c)); cancelOngoing(c) }
    fun stop(c: Context) { p(c).edit().remove("end").remove("paused").apply(); c.getSystemService(AlarmManager::class.java).cancel(alarm(c)); cancelOngoing(c) }

    /** Records a finished session exactly once. */
    @Synchronized fun settle(c: Context) {
        if (end(c) == 0L || active(c)) return
        val s = p(c)
        val day = Instant.ofEpochMilli(end(c)).atZone(ZoneId.systemDefault()).toLocalDate()
        cancelOngoing(c)
        Db.dao(c).add(Event(type = "session", time = end(c), detail = s.getInt("length", 0).toString()))
        s.edit().remove("end")
            .putInt("focus$day", s.getInt("focus$day", 0) + s.getInt("length", 0))
            .putInt("done$day", s.getInt("done$day", 0) + 1).apply()
        notify(c, 1, "Focus session complete", "Great work. Take a short break.")
    }

    fun notify(c: Context, id: Int, title: String, text: String) {
        val kind = when (id) { 1 -> Prefs.done; 3 -> Prefs.summary; 4 -> Prefs.reminder; else -> Prefs.alerts }
        if (!Prefs.get(c, Prefs.notify, true) || !Prefs.get(c, kind, true)) return
        val n = channel(c, "fg", "Focus Guard", NotificationManager.IMPORTANCE_DEFAULT)
        n.notify(id, Notification.Builder(c, "fg").setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title).setContentText(text).setContentIntent(open(c)).setAutoCancel(true).build())
    }

    fun usageAllowed(c: Context): Boolean {
        @Suppress("DEPRECATION")
        val mode = c.getSystemService(AppOpsManager::class.java)
            .checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), c.packageName)
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun blockerEnabled(c: Context) = android.provider.Settings.Secure
        .getString(c.contentResolver, android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        ?.contains(c.packageName + "/") == true

    /** Home screen apps, left out of screen time. */
    fun launchers(c: Context): Set<String> = c.packageManager
        .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)
        .map { it.activityInfo.packageName }.toSet()

    fun goal(c: Context) = Prefs.get(c, Prefs.goal, 120)

    fun checkLimits(c: Context) {
        val limit = Prefs.get(c, Prefs.limit, 0)
        if (limit == 0) return
        val used = usage(c)
        blocked(c).filter { (used[it] ?: 0) >= limit * 60_000L && p(c).getString("warned$it", "") != today("") }.forEach {
            p(c).edit().putString("warned$it", today("")).apply()
            val name = c.packageManager.getApplicationLabel(c.packageManager.getApplicationInfo(it, 0))
            notify(c, it.hashCode(), "Usage limit reached", "$name passed $limit minutes today.")
        }
    }

    fun exact(c: Context, at: Long, intent: PendingIntent) {
        val m = c.getSystemService(AlarmManager::class.java)
        if (android.os.Build.VERSION.SDK_INT < 31 || m.canScheduleExactAlarms()) m.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, intent)
        else m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, intent)
    }

    /** Reminder at the chosen hour, summary at 9 pm. */
    fun daily(c: Context) {
        listOf(Prefs.get(c, Prefs.hour, 9), 21).forEachIndexed { i, hour ->
            var at = LocalDate.now().atTime(hour, 0).atZone(ZoneId.systemDefault())
            if (at.toInstant().toEpochMilli() <= System.currentTimeMillis()) at = at.plusDays(1)
            val intent = Intent(c, DailyReceiver::class.java).putExtra("summary", i == 1)
            exact(c, at.toInstant().toEpochMilli(), PendingIntent.getBroadcast(c, i + 1, intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
        }
    }

    fun reschedule(c: Context) { if (active(c)) exact(c, end(c), alarm(c)) else settle(c); daily(c) }

    private val defaults = listOf(
        "Why are you opening this? Get back to your goals!", "Stop scrolling. Your future is waiting.",
        "You promised yourself to focus.", "Your goals are bigger than your distractions.",
        "Instagram can wait. Your dreams cannot.", "Don't waste your valuable time.",
        "Stay focused. You are making progress.", "One distraction can break your momentum. Keep going!")

    fun message(c: Context): String {
        val all = defaults + Prefs.get(c, Prefs.custom, emptySet<String>())
        val next = all.filter { it != p(c).getString("last", "") }.random()
        p(c).edit().putString("last", next).apply()
        return next
    }

    /** Foreground milliseconds per app since midnight. Empty without Usage Access. */
    fun usage(c: Context, day: LocalDate = LocalDate.now()): Map<String, Long> {
        val from = day.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val now = minOf(System.currentTimeMillis(), day.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli())
        val events = c.getSystemService(UsageStatsManager::class.java).queryEvents(from - 43_200_000, now)
        val e = UsageEvents.Event()
        val total = mutableMapOf<String, Long>()
        var app: String? = null
        var since = 0L
        fun close(t: Long) { app?.let { if (t > from) total[it] = (total[it] ?: 0) + t - maxOf(since, from) }; app = null }
        while (events.getNextEvent(e)) {
            if (e.eventType == UsageEvents.Event.ACTIVITY_RESUMED) { close(e.timeStamp); app = e.packageName; since = e.timeStamp }
            else if ((e.eventType == UsageEvents.Event.ACTIVITY_PAUSED && e.packageName == app) ||
                e.eventType == UsageEvents.Event.SCREEN_NON_INTERACTIVE) close(e.timeStamp)
        }
        close(now)
        return total
    }
}
