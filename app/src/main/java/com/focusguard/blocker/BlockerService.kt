package com.focusguard.blocker

import android.accessibilityservice.AccessibilityService
import android.content.*
import android.provider.Settings
import android.telecom.TelecomManager
import android.view.accessibility.AccessibilityEvent
import com.focusguard.session.*

fun blockerEnabled(c: Context): Boolean {
    val me = ComponentName(c, BlockerService::class.java)
    return Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        ?.split(':')?.any { ComponentName.unflattenFromString(it) == me } == true
}

class BlockerService : AccessibilityService() {
    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        runCatching { handle(e) }.onFailure { android.util.Log.w("FocusGuard", "Blocking check failed", it) }
    }
    private fun handle(e: AccessibilityEvent) {
        val pkg = e.packageName?.toString() ?: return
        val store = Store(this)
        if (store.load().state != State.RUNNING || pkg !in store.blocked || pkg in protectedApps(this)) return
        store.recordAttempt(pkg)
        startActivity(Intent(this, BlockActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("pkg", pkg))
    }
    override fun onInterrupt() = Unit
    override fun onUnbind(intent: Intent?): Boolean {
        pauseForLostAccess(this)
        return false
    }
}
