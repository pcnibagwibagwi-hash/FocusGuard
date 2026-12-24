package com.focusguard.session

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import androidx.room.withTransaction
import com.focusguard.blocker.isNewAttempt
import com.focusguard.data.*
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class Store(private val c: Context) {
    private val db get() = FocusDatabase.get(c)
    private fun boot() = Settings.Global.getInt(c.contentResolver, Settings.Global.BOOT_COUNT, 0)
    fun now() = SystemClock.elapsedRealtime()

    private fun <T> io(block: suspend (FocusDao) -> T): T = runBlocking(Dispatchers.IO) {
        migrate()
        block(db.focus())
    }

    /** Copies preference data into Room in one transaction; keys are removed only after it commits. */
    private suspend fun migrate() {
        val p = c.getSharedPreferences("focus", Context.MODE_PRIVATE)
        val keys = p.all.keys.filter {
            it in setOf("state", "total", "remaining", "since", "until", "boot", "blocked") || it.startsWith("day_")
        }
        if (keys.isEmpty()) return
        db.withTransaction {
            val dao = db.focus()
            p.getString("state", null)?.let {
                dao.put(SessionRow(state = it, total = p.getLong("total", 0), remaining = p.getLong("remaining", 0),
                    since = p.getLong("since", 0), until = p.getLong("until", 0), boot = p.getInt("boot", 0)))
            }
            p.getStringSet("blocked", null)?.let { set -> dao.block(set.map { BlockedApp(it) }) }
            keys.filter { it.startsWith("day_") }.forEach { dao.put(FocusDay(it.removePrefix("day_"), p.getLong(it, 0))) }
        }
        p.edit().apply { keys.forEach { remove(it) } }.commit()
    }

    private fun SessionRow.toSession() = Session(State.valueOf(state), total, remaining, since, until)

    fun load(): Session {
        val row = io { it.session() } ?: return Session()
        val s = row.toSession()
        val sameBoot = row.boot == boot()
        // A reboot ends an unlock first (to RUNNING), then pauses, so only listed transitions occur.
        if (!sameBoot && s.state == State.UNLOCKED) save(s.copy(state = State.RUNNING, since = now()))
        val next = s.recover(sameBoot, now())
        if (next != s) save(next)
        return next
    }

    /** Crediting focus time and replacing the session happen together, so time is never counted twice. */
    fun save(s: Session) = io { dao ->
        db.withTransaction {
            val row = dao.session()
            val old = row?.toSession()
            if (old != s) {
                val from = old?.state ?: State.IDLE
                require(from == s.state || allowed(from, s.state)) { "Invalid transition $from to ${s.state}" }
                if (old?.state == State.RUNNING && row?.boot == boot()) {
                    val today = LocalDate.now().toString()
                    val ran = old.remaining - old.left(now())
                    dao.put(FocusDay(today, (dao.day(today) ?: 0) + ran))
                    dao.credit(ran)
                }
                if (old?.state == State.RUNNING && s.state == State.UNLOCKED)
                    dao.add(UnlockEvent(System.currentTimeMillis()))
                val wall = System.currentTimeMillis()
                if ((old == null || old.state == State.IDLE) && s.state == State.RUNNING) dao.add(FocusSession(wall, s.total))
                if (s.state == State.FINISHED) dao.end(wall, s.remaining == 0L)
                dao.put(SessionRow(state = s.state.name, total = s.total, remaining = s.remaining,
                    since = s.since, until = s.until, boot = boot()))
            }
        }
    }

    var blocked: Set<String>
        get() = io { it.blocked().toSet() }
        set(v) = io { dao -> db.withTransaction { dao.clearBlocked(); dao.block(v.map { BlockedApp(it) }) } }

    fun focused(day: LocalDate): Long = io { it.day(day.toString()) ?: 0 }
    fun days(): Map<String, Long> = io { dao -> dao.days().associate { it.date to it.ms } }
    fun sessions(): List<FocusSession> = io { it.sessions() }
    var notifications: Boolean
        get() = c.setting(ALERTS, true)
        set(v) = c.putSetting(ALERTS, v)
    var reminders: Boolean
        get() = c.setting(REMINDERS, true)
        set(v) = c.putSetting(REMINDERS, v)
    var setupDone: Boolean
        get() = c.setting(SETUP_DONE, false)
        set(v) = c.putSetting(SETUP_DONE, v)
    fun unlocks(): List<Long> = io { dao -> dao.unlocks().map { it.time } }
    fun attempts(): List<BlockEvent> = io { it.events() }

    fun recordAttempt(pkg: String) = io { dao ->
        db.withTransaction {
            val now = System.currentTimeMillis()
            if (isNewAttempt(dao.lastEvent(pkg), now)) dao.add(BlockEvent(pkg, now))
        }
    }

    fun replaceData(apps: Set<String>, days: Map<String, Long>, events: List<BlockEvent>,
        sessions: List<FocusSession> = emptyList(),
        unlocks: List<Long> = emptyList()) = io { dao ->
        db.withTransaction {
            dao.clearBlocked(); dao.clearDays(); dao.clearEvents(); dao.clearUnlocks(); dao.clearSessions()
            sessions.forEach { dao.add(it) }
            unlocks.forEach { dao.add(UnlockEvent(it)) }
            dao.block(apps.map { BlockedApp(it) })
            days.forEach { dao.put(FocusDay(it.key, it.value)) }
            events.forEach { dao.add(it) }
        }
    }

    var goal: Int
        get() = c.setting(GOAL, 120)
        set(v) = c.putSetting(GOAL, v)
    var defaultMinutes: Int
        get() = c.setting(DEFAULT_TIMER, 25)
        set(v) = c.putSetting(DEFAULT_TIMER, v)
    var message: String
        get() = c.setting(MESSAGE, "Your goals cannot.")
        set(v) = c.putSetting(MESSAGE, v)
}
