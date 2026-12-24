package com.focusguard.ui

import com.focusguard.session.State
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.focusguard.ui.viewmodel.homeViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.ui.components.*
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.focusguard.blocker.blockerEnabled
import com.focusguard.session.*
import com.focusguard.ui.components.FocusTimerRing

@Composable fun HomeScreen(onSettings: () -> Unit, onSession: () -> Unit) {
    val c = LocalContext.current
    val model = homeViewModel()
    val minutes by model.minutes.collectAsStateWithLifecycle()
    val ui by model.state.collectAsStateWithLifecycle()
    var custom by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { while (true) { model.refresh(); kotlinx.coroutines.delay(500) } }
    val enabled = ui.info?.blockerOn ?: false
    val state = ui.info?.session?.state ?: State.IDLE
    val active = state != State.IDLE && state != State.FINISHED
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(com.focusguard.R.drawable.ic_logo), null,
                Modifier.padding(end = 8.dp).size(28.dp))
            Text("Focus Guard", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            TextButton(onSettings, Modifier.semantics { contentDescription = "Settings" }) { Text("⚙") }
        }
        FocusTimerRing(1f) {
            Text(clock(minutes * 60_000L), style = MaterialTheme.typography.displayLarge)
            Text(if (active) "Session in progress" else "Ready to focus", color = FocusColors.TextSecondary)
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
            listOf(25, 45, 60).forEach { m -> FocusDurationChip("$m min", minutes == m) { model.choose(m) } }
            val other = minutes !in listOf(25, 45, 60)
            FocusDurationChip(if (other) "$minutes min" else "Custom", other) { custom = minutes.toString() }
        }
        when {
            active -> FocusPrimaryButton("Open Session", onSession)
            !enabled -> {
                Text("Accessibility is needed to block apps.", color = FocusColors.TextSecondary)
                FocusPrimaryButton("Open Accessibility") { c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
            }
            else -> FocusPrimaryButton("Start Focus  ▶") {
                if (model.start()) onSession()
            }
        }
        ui.error?.let { Text(it, color = FocusColors.Danger) }
        HomeStats()
    }
    custom?.let { text ->
        val value = text.toIntOrNull()?.takeIf { it in 1..1440 }
        AlertDialog(onDismissRequest = { custom = null }, title = { Text("Custom timer") },
            text = { OutlinedTextField(text, { custom = it.take(4) }, label = { Text("Minutes (1 to 1440)") }) },
            confirmButton = { TextButton({ model.choose(value!!); custom = null }, enabled = value != null) { Text("Set") } },
            dismissButton = { TextButton({ custom = null }) { Text("Cancel") } })
    }
}
