package com.focusguard.routine

import android.content.*

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, intent: Intent) {
        runCatching { scheduleAll(c) }.onFailure { android.util.Log.w("FocusGuard", "Rescheduling failed", it) }
    }
}
