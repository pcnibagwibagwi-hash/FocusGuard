package com.focusguard.data

import com.focusguard.blocker.blockerEnabled
import com.focusguard.routine.Task
import com.focusguard.session.Session
import com.focusguard.session.SessionManager
import com.focusguard.session.TimerService
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.focusguard.routine.scheduleAll
import com.focusguard.session.State
import androidx.compose.ui.graphics.ImageBitmap
import com.focusguard.blocker.protectedApps
import com.focusguard.ui.appIcon
import com.focusguard.routine.loadTasks
import com.focusguard.session.Store
import com.focusguard.usage.screenTimeToday
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

data class Stats(val today: LocalDate, val goal: Int, val week: List<Pair<LocalDate, Int>>, val streak: Int,
    val attempts: Map<String, Int>, val attemptsToday: Int, val sessions: Int, val completedSessions: Int,
    val completedTasks: Int, val screenMs: Long?)

data class UserPreferences(val goal: Int = 120, val minutes: Int = 25, val message: String = "Your goals cannot.",
    val alerts: Boolean = true, val reminders: Boolean = true)

data class SessionInfo(val session: Session, val left: Long, val unlockLeft: Long, val blockerOn: Boolean)

data class AppEntry(val pkg: String, val name: String, val icon: ImageBitmap)

class FocusRepository(private val context: Context, private val store: Store) {
    fun apps(): List<AppEntry> {
        val pm = context.packageManager
        val hidden = protectedApps(context)
        return pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.applicationInfo }.distinctBy { it.packageName }
            .filter { it.packageName !in hidden }
            .map { AppEntry(it.packageName, it.loadLabel(pm).toString(), appIcon(it, pm)) }
            .sortedBy { it.name.lowercase() }
    }

    /** Also forgets selections for apps that are no longer installed. */
    fun selectedApps(): Set<String> {
        val saved = store.blocked
        val present = saved.filter { runCatching { context.packageManager.getApplicationInfo(it, 0) }.isSuccess }.toSet()
        if (present != saved) store.blocked = present
        return present
    }

    fun select(apps: Set<String>) { store.blocked = apps }

    private val sessions = SessionManager(store)

    fun session(): SessionInfo {
        val s = sessions.current()
        return SessionInfo(s, s.left(store.now()), (s.until - store.now()).coerceAtLeast(0), blockerEnabled(context))
    }
    fun start(minutes: Int) {
        check(blockerEnabled(context) && sessions.start(minutes))
        context.startForegroundService(Intent(context, TimerService::class.java))
    }
    fun pause() = sessions.pause()
    fun resume() { check(blockerEnabled(context)); sessions.resume() }
    fun unlock() = sessions.unlock()
    fun finish() = sessions.finish()
    fun dismiss() = sessions.dismiss()
    fun tasks() = loadTasks(context)
    fun saveTasks(list: List<Task>) = com.focusguard.routine.saveTasks(context, list)

    fun preferences() = UserPreferences(store.goal, store.defaultMinutes, store.message, store.notifications, store.reminders)

    fun save(p: UserPreferences) {
        require(p.goal in 15..720 && p.minutes in 1..1440)
        store.goal = p.goal
        store.defaultMinutes = p.minutes
        store.message = p.message.take(80)
        store.notifications = p.alerts
        store.reminders = p.reminders
    }

    private fun requireNoSession() = require(store.load().state.let { it == State.IDLE || it == State.FINISHED })

    fun export(uri: Uri): Unit = context.contentResolver.openOutputStream(uri, "wt")!!.use {
        it.write(com.focusguard.data.export(context, store).toByteArray())
    }

    fun import(uri: Uri) {
        requireNoSession()
        val text = context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
        restore(context, store, text)
    }

    fun deleteAll() {
        requireNoSession()
        store.replaceData(emptySet(), emptyMap(), emptyList())
        routinePrefs(context).edit().putString("tasks", "[]").apply()
        save(UserPreferences())
        scheduleAll(context)
    }

    fun stats(): Flow<Stats> = flow {
        while (true) {
            emit(read())
            delay(2_000)
        }
    }.retryWhen { error, _ ->
        // A failed database read is retried; the screen keeps its last good values meanwhile.
        (error is android.database.SQLException).also { if (it) delay(5_000) }
    }.flowOn(Dispatchers.IO)

    private fun read(): Stats {
        val zone = ZoneId.systemDefault()
        fun start(d: LocalDate) = d.atStartOfDay(zone).toInstant().toEpochMilli()
        val today = LocalDate.now()
        val first = today.minusDays(6)
        val dates = (0L..6L).map { first.plusDays(it) }
        val days = store.days()
        val goal = store.goal
        val events = store.attempts().filter { it.time >= start(first) }
        val sessions = store.sessions().filter { it.startedAt >= start(first) }
        val names = dates.map { it.toString() }.toSet()
        return Stats(today, goal, dates.map { it to ((days[it.toString()] ?: 0) / 60_000).toInt() },
            focusStreak(days, goal, today), events.groupingBy { it.pkg }.eachCount(),
            events.count { it.time >= start(today) }, sessions.size, sessions.count { it.completed },
            loadTasks(context).sumOf { t -> t.done.count { it in names } }, screenTimeToday(context))
    }
}
