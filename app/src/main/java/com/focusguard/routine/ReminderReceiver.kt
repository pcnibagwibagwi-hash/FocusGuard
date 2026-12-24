package com.focusguard.routine

import android.app.*
import android.content.*
import android.os.Bundle
import android.widget.Toast
import com.focusguard.MainActivity
import com.focusguard.blocker.blockerEnabled
import com.focusguard.session.*

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, intent: Intent) {
        runCatching { deliver(c, intent) }.onFailure { android.util.Log.w("FocusGuard", "Reminder failed", it) }
    }
    private fun deliver(c: Context, intent: Intent) {
        val task = loadTasks(c).find { it.id.toString() == intent.data?.schemeSpecificPart }
        if (task != null && task.remind && Store(c).reminders) {
            val manager = c.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel("reminder", "Task reminders", NotificationManager.IMPORTANCE_DEFAULT))
            val id = task.id.hashCode()
            val note = Notification.Builder(c, "reminder")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(task.name).setContentText("${task.minutes} minutes").setAutoCancel(true)
                .setContentIntent(PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE))
            if (task.block) {
                val start = PendingIntent.getActivity(c, id,
                    Intent(c, StartFocusActivity::class.java).putExtra("minutes", task.minutes),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                note.addAction(Notification.Action.Builder(null, "Start Focus", start).build())
            }
            manager.notify(id, note.build())
        }
        scheduleAll(c)
    }
}

/** Not exported: only the reminder's button can start a session this way. */
class StartFocusActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val store = Store(this)
        val minutes = intent.getIntExtra("minutes", 0)
        store.load().let { if (it.state == State.FINISHED) store.save(it.reset()) }
        if (store.load().state == State.IDLE && minutes > 0 && blockerEnabled(this)) {
            store.save(Session().start(minutes * 60_000L, store.now()))
            startForegroundService(Intent(this, TimerService::class.java))
        } else Toast.makeText(this, "Check Accessibility or the current session", Toast.LENGTH_LONG).show()
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
