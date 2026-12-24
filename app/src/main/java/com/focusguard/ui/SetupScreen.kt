package com.focusguard.ui

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.ui.viewmodel.setupViewModel
import com.focusguard.ui.components.*
import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.focusguard.blocker.blockerEnabled
import com.focusguard.session.Store
import com.focusguard.usage.hasUsageAccess

@Composable fun SetupScreen(store: Store, onDone: () -> Unit) {
    val c = LocalContext.current
    val model = setupViewModel()
    val ui by model.state.collectAsStateWithLifecycle()
    val step = ui.step
    LaunchedEffect(step) { while (true) { model.refresh(); kotlinx.coroutines.delay(500) } }
    fun next() { if (step < 4) model.go(step + 1) else onDone() }
    val appSettings = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${c.packageName}"))
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (!ok) c.startActivity(appSettings)
    }
    BackHandler(step > 1) { model.go(step - 1) }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp), Arrangement.spacedBy(12.dp),
        Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton({ if (step > 1) model.go(step - 1) else (c as? android.app.Activity)?.finish() }) { Text("←") }
            Text("Step $step of 4", color = FocusColors.TextSecondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) { i ->
                Box(Modifier.width(48.dp).height(6.dp).background(
                    if (i < step) FocusColors.Cyan else FocusColors.TimerTrack, RoundedCornerShape(3.dp)))
            }
        }
        if (step == 1) {
            com.focusguard.ui.components.FocusCard(Modifier.fillMaxWidth()) {
                androidx.compose.material3.Icon(androidx.compose.ui.res.painterResource(com.focusguard.R.drawable.ic_shield),
                    null, Modifier.size(40.dp), tint = FocusColors.Cyan)
                Text("Choose the apps that distract you. You can change this later.")
            }
            Box(Modifier.weight(1f)) { AppsScreen(store) }
            FocusPrimaryButton("Continue") { next() }
        } else {
            val (title, why) = when (step) {
                2 -> "Enable Accessibility" to "Allow Focus Guard to see which app you open, so it can block the selected apps during a focus session."
                3 -> "Enable Usage Access" to "Optional. Lets Focus Guard read your screen time on this device."
                else -> "Allow Notifications" to "Shows the session countdown and your task reminders."
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), Arrangement.spacedBy(16.dp),
                Alignment.CenterHorizontally) {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Text(why, color = FocusColors.TextSecondary, textAlign = TextAlign.Center)
                if (step > 2) {
                    androidx.compose.material3.Icon(androidx.compose.ui.res.painterResource(
                        if (step == 3) com.focusguard.R.drawable.ic_clock else com.focusguard.R.drawable.ic_bell),
                        null, Modifier.size(96.dp), tint = FocusColors.Cyan)
                    com.focusguard.ui.components.FocusCard(Modifier.fillMaxWidth()) {
                        Text(if (step == 3) "Shows how long your screen was on today" else "Shows the session countdown")
                        Text(if (step == 3) "Focus sessions work without it" else "Delivers your task reminders")
                        Text("Your data stays on your device")
                    }
                }
                if (step == 2) {
                    com.focusguard.ui.components.SetupIllustration()
                    Column(Modifier.fillMaxWidth().background(FocusColors.Card, RoundedCornerShape(14.dp))
                        .border(1.dp, FocusColors.Border, RoundedCornerShape(14.dp)).padding(16.dp),
                        Arrangement.spacedBy(8.dp)) {
                        Text("✓  Blocks distracting apps")
                        Text("✓  Works only during a focus session")
                        Text("✓  Your data stays on your device")
                    }
                    if (Build.VERSION.SDK_INT >= 33) {
                        Text("Installed from an APK? Android may restrict this setting. Open App info, then allow restricted settings from the menu.",
                            color = FocusColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                        TextButton({ c.startActivity(appSettings) }) { Text("Open App info") }
                    }
                }
            }
            val done = ui.granted
            if (done) FocusPrimaryButton(if (step == 4) "✓ Finish" else "✓ Continue") { next() }
            else {
                FocusPrimaryButton(when (step) { 2 -> "Open Accessibility"; 3 -> "Open Usage Access"; else -> "Allow Notifications" }) {
                    when {
                        step == 2 -> c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        step == 3 -> c.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        Build.VERSION.SDK_INT >= 33 -> ask.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        else -> c.startActivity(appSettings)
                    }
                }
                TextButton({ next() }) { Text("Set up later") }
            }
            Text("This step is marked done only after you enable it.",
                style = MaterialTheme.typography.bodySmall, color = FocusColors.TextSecondary)
        }
    }
}
