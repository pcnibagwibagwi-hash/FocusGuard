package com.focusguard

import android.accessibilityservice.AccessibilityService
import android.content.*
import android.view.accessibility.AccessibilityEvent

class BlockerService : AccessibilityService() {
    private var lastHit = 0L
    private var lastApp = ""
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val check = object : Runnable {
        override fun run() {
            Store.checkLimits(this@BlockerService)
            handler.postDelayed(this, 60_000)
        }
    }
    override fun onServiceConnected() { handler.post(check) }
    override fun onDestroy() { handler.removeCallbacks(check); super.onDestroy() }
    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val app = event.packageName?.toString() ?: return
        if (!Store.active(this) || app !in Store.blocked(this)) return
        val now = System.currentTimeMillis()
        val fresh = app != lastApp || now - lastHit >= 2000
        if (fresh) {
            lastHit = now
            lastApp = app
            Db.dao(this).add(Event(type = "attempt", time = now, detail = app))
            val key = Store.today("attempts")
            Store.p(this).edit().putInt(key, Store.p(this).getInt(key, 0) + 1).apply()
            if (Store.p(this).getInt(key, 0) == 3) Store.notify(this, 2, "Stay strong", "3 distraction attempts today.")
        }
        startActivity(Intent(this, BlockActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra("app", app).putExtra("fresh", fresh))
    }
    override fun onInterrupt() {}
}

class DailyReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val s = Store.p(c)
        if (i.getBooleanExtra("summary", false)) Store.notify(c, 3, "Daily summary",
            "Focused ${s.getInt(Store.today("focus"), 0)} of ${Store.goal(c)} min. ${s.getInt(Store.today("attempts"), 0)} blocked attempts.")
        else Store.notify(c, 4, "Time to focus", "Your goal today: ${Store.goal(c)} minutes.")
        Store.daily(c)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) { if (i.action == Intent.ACTION_BOOT_COMPLETED) Store.reschedule(c) }
}

class DoneReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) = Store.settle(c)
}
