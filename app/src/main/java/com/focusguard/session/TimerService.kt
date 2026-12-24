package com.focusguard.session

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.*
import android.content.Context
import com.focusguard.MainActivity
import com.focusguard.blocker.blockerEnabled

class TimerService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var shown: State? = null
    private val tick = object : Runnable {
        override fun run() {
            runCatching { update() }.onFailure { android.util.Log.w("FocusGuard", "Timer update failed", it) }
            handler.postDelayed(this, 1000)
        }
        private fun update() {
            val s = Store(this@TimerService).load()
            if (s.state == State.IDLE || s.state == State.FINISHED) {
                if (s.state == State.FINISHED) alert(this@TimerService, "Focus session complete")
                stopForeground(STOP_FOREGROUND_REMOVE); stopSelf(); return
            }
            if (s.state == State.RUNNING && !blockerEnabled(this@TimerService)) pauseForLostAccess(this@TimerService)
            if (s.state != shown) getSystemService(NotificationManager::class.java).notify(1, build(s))
            shown = s.state
        }
    }

    private fun build(s: Session): Notification {
        val running = s.state != State.PAUSED
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this, "timer")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(when (s.state) { State.PAUSED -> "Focus paused"; State.UNLOCKED -> "Apps unlocked"; else -> "Focus session" })
            .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true)
            .setUsesChronometer(running).setChronometerCountDown(true).setShowWhen(running)
            .setWhen(System.currentTimeMillis() + s.left(SystemClock.elapsedRealtime()))
            .apply {
                val action = when (s.state) { State.RUNNING -> "Pause"; State.PAUSED -> "Resume"; else -> null }
                if (action != null) addAction(Notification.Action.Builder(null, action, PendingIntent.getService(
                    this@TimerService, 1, Intent(this@TimerService, TimerService::class.java).setAction(action),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)).build())
            }
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("timer", "Focus timer", NotificationManager.IMPORTANCE_LOW))
        val store = Store(this)
        val current = store.load()
        if (intent?.action == "Pause" && current.state == State.RUNNING) store.save(current.pause(store.now()))
        if (intent?.action == "Resume" && current.state == State.PAUSED && blockerEnabled(this))
            store.save(current.resume(store.now()))
        shown = null
        val n = build(store.load())
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1, n)
        handler.removeCallbacks(tick)
        handler.post(tick)
        return START_STICKY
    }

    override fun onDestroy() = handler.removeCallbacks(tick)
    override fun onBind(intent: Intent?): IBinder? = null
}

private fun alert(c: Context, text: String) {
    if (!Store(c).notifications) return
    val manager = c.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(NotificationChannel("alerts", "Session alerts", NotificationManager.IMPORTANCE_HIGH))
    manager.notify(2, Notification.Builder(c, "alerts").setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        .setContentTitle(text).setAutoCancel(true).build())
}

fun pauseForLostAccess(c: Context) {
    val store = Store(c)
    val s = store.load()
    if (s.state != State.RUNNING) return
    store.save(s.pause(store.now()))
    alert(c, "Accessibility is off. Focus session paused.")
}
