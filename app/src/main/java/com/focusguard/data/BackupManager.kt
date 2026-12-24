package com.focusguard.data

import android.content.Context
import com.focusguard.routine.*
import com.focusguard.session.Store
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

fun routinePrefs(c: Context) = c.getSharedPreferences("routine", 0)

fun export(c: Context, s: Store): String {
    val days = JSONObject()
    s.days().forEach { days.put(it.key, it.value) }
    val attempts = JSONArray(s.attempts().map { JSONObject().put("pkg", it.pkg).put("time", it.time) })
    val sessions = JSONArray(s.sessions().filter { it.endedAt != null }.map {
        JSONObject().put("start", it.startedAt).put("planned", it.plannedMs).put("focused", it.focusedMs)
            .put("end", it.endedAt).put("completed", it.completed)
    })
    return JSONObject().put("version", 1).put("goal", s.goal).put("default", s.defaultMinutes)
        .put("message", s.message).put("alerts", s.notifications).put("reminders", s.reminders).put("blocked", JSONArray(s.blocked.toList())).put("days", days).put("attempts", attempts).put("sessions", sessions).put("unlocks", JSONArray(s.unlocks()))
        .put("tasks", tasksJson(loadTasks(c))).toString(2)
}

/** Validates the whole file before changing anything, then replaces current data. */
fun restore(c: Context, s: Store, text: String) {
    val o = validateBackup(text)
    val unlocks = o.optJSONArray("unlocks")?.let { a -> List(a.length()) { a.getLong(it) } }.orEmpty()
    val goal = o.getInt("goal"); require(goal in 15..720)
    val minutes = o.getInt("default"); require(minutes in 1..1440)
    val message = o.getString("message")
    val blocked = o.getJSONArray("blocked").let { a -> List(a.length()) { a.getString(it) }.toSet() }
    val days = o.getJSONObject("days").let { d ->
        d.keys().asSequence().associate { LocalDate.parse(it) to d.getLong(it).also { v -> require(v >= 0) } }
    }
    val tasks = o.getJSONArray("tasks")
    val ids = List(tasks.length()) { i ->
        val t = tasks.getJSONObject(i)
        require(t.getInt("start") in 0..1439 && t.getInt("minutes") in 1..1440 && t.getString("name").isNotBlank())
        val done = t.getJSONArray("done")
        repeat(done.length()) { LocalDate.parse(done.getString(it)) }
        t.optJSONArray("days")?.let { d -> require(d.length() > 0); repeat(d.length()) { require(d.getInt(it) in 1..7) } }
        t.getLong("id")
    }
    require(ids.size == ids.toSet().size)

    val events = o.optJSONArray("attempts")?.let { list ->
        List(list.length()) { i -> list.getJSONObject(i).let { BlockEvent(it.getString("pkg"), it.getLong("time")) } }
    }.orEmpty()
    val sessions = o.optJSONArray("sessions")?.let { list ->
        List(list.length()) { i -> list.getJSONObject(i).let {
            require(it.getLong("planned") > 0 && it.getLong("focused") >= 0)
            FocusSession(it.getLong("start"), it.getLong("planned"), it.getLong("focused"),
                it.getLong("end"), it.getBoolean("completed"))
        } }
    }.orEmpty()
    s.replaceData(blocked, days.mapKeys { it.key.toString() }, events, sessions, unlocks)
    s.goal = goal
    s.defaultMinutes = minutes
    s.message = message
    s.notifications = o.optBoolean("alerts", true)
    s.reminders = o.optBoolean("reminders", true)
    routinePrefs(c).edit().putString("tasks", tasks.toString()).apply()
    scheduleAll(c)
}

