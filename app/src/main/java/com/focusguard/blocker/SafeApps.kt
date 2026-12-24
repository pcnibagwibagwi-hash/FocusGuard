package com.focusguard.blocker

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.telecom.TelecomManager

fun protectedApps(c: Context): Set<String> {
    fun handler(i: Intent) = c.packageManager.resolveActivity(i, 0)?.activityInfo?.packageName
    return setOfNotNull(c.packageName, "com.android.settings", "com.android.systemui",
        "com.android.phone", "com.android.permissioncontroller", "com.google.android.permissioncontroller",
        "com.android.packageinstaller", "com.google.android.packageinstaller",
        c.getSystemService(TelecomManager::class.java)?.defaultDialerPackage,
        handler(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)),
        handler(Intent(Settings.ACTION_SETTINGS)))
}

