package com.focusguard.routine

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.focusguard.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.time.ZonedDateTime

data class Task(val id: Long, val name: String, val start: Int, val minutes: Int, val done: Set<String>,
    val days: Set<Int> = (1..7).toSet(), val remind: Boolean = false, val block: Boolean = false)

private fun parse(json: String): List<Task> {
    val a = JSONArray(json)
    return List(a.length()) { i ->
        val o = a.getJSONObject(i)
        val done = o.getJSONArray("done")
        val days = o.optJSONArray("days")
        Task(o.getLong("id"), o.getString("name"), o.getInt("start"), o.getInt("minutes"),
            List(done.length()) { done.getString(it) }.toSet(),
            if (days == null) (1..7).toSet() else List(days.length()) { days.getInt(it) }.toSet(),
            o.optBoolean("remind"), o.optBoolean("block"))
    }
}

fun tasksJson(tasks: List<Task>) = JSONArray(tasks.map {
    JSONObject().put("id", it.id).put("name", it.name).put("start", it.start).put("minutes", it.minutes)
        .put("done", JSONArray(it.done.toList())).put("days", JSONArray(it.days.toList()))
        .put("remind", it.remind).put("block", it.block)
})

private suspend fun TaskDao.write(list: List<Task>) = replace(
    list.map { TaskEntity(it.id, it.name, it.start, it.minutes, it.days.joinToString(","), it.remind, it.block) },
    list.flatMap { t -> t.done.map { TaskCompletion(t.id, it) } })

/** JSON left in preferences (old data or an import) moves into Room, and is removed only after the write. */
fun loadTasks(c: Context): List<Task> = runBlocking(Dispatchers.IO) {
    val dao = FocusDatabase.get(c).tasks()
    val prefs = c.getSharedPreferences("routine", 0)
    prefs.getString("tasks", null)?.let {
        dao.write(parse(it))
        prefs.edit().remove("tasks").commit()
    }
    val done = dao.completions().groupBy({ it.taskId }, { it.date })
    dao.tasks().map { e ->
        Task(e.id, e.name, e.start, e.minutes, done[e.id].orEmpty().toSet(),
            e.days.split(",").filter { it.isNotEmpty() }.map { it.toInt() }.toSet(), e.remind, e.block)
    }
}

fun saveTasks(c: Context, tasks: List<Task>) {
    runBlocking(Dispatchers.IO) { FocusDatabase.get(c).tasks().write(tasks) }
    scheduleAll(c)
}

fun nextTrigger(now: ZonedDateTime, start: Int, days: Set<Int>): ZonedDateTime =
    (0L..7L).map { now.toLocalDate().plusDays(it).atTime(start / 60, start % 60).atZone(now.zone) }
        .first { it.isAfter(now) && it.dayOfWeek.value in days }

/** Cancels every earlier alarm, then schedules the next one for each task with a reminder. */
fun scheduleAll(c: Context) {
    val alarms = c.getSystemService(AlarmManager::class.java)
    val prefs = c.getSharedPreferences("alarms", 0)
    fun pending(id: String) = PendingIntent.getBroadcast(c, 0,
        Intent(c, ReminderReceiver::class.java).setData(Uri.parse("task:$id")),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    prefs.getStringSet("ids", emptySet())!!.forEach { alarms.cancel(pending(it)) }
    val tasks = loadTasks(c).filter { it.remind && it.days.isNotEmpty() }
    tasks.forEach {
        val at = nextTrigger(ZonedDateTime.now(), it.start, it.days).toInstant().toEpochMilli()
        val intent = pending(it.id.toString())
        if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms())
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, intent)
        else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, intent)
    }
    prefs.edit().putStringSet("ids", tasks.map { it.id.toString() }.toSet()).apply()
}
