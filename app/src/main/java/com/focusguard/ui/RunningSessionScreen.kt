package com.focusguard.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.R
import com.focusguard.session.State
import com.focusguard.ui.components.*
import com.focusguard.ui.viewmodel.runningSessionViewModel
import kotlinx.coroutines.delay

@Composable fun RunningSessionScreen(onBack: () -> Unit) {
    val model = runningSessionViewModel()
    val ui by model.state.collectAsStateWithLifecycle()
    var ask by remember { mutableStateOf(false) }
    var wait by remember { mutableIntStateOf(10) }
    LaunchedEffect(Unit) { while (true) { model.refresh(); delay(250) } }
    LaunchedEffect(ask) {
        if (ask) { wait = 10; while (wait > 0) { delay(1000); wait-- } }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
        FocusScreenHeader("Focus Session", onBack)
        ui.error?.let { Text(it, color = FocusColors.Danger) }
        val info = ui.info
        if (info == null) {
            CircularProgressIndicator()
            return@Column
        }
        val s = info.session
        FocusTimerRing(if (s.total > 0) info.left.toFloat() / s.total else 0f) {
            Icon(painterResource(R.drawable.ic_clock), null, tint = FocusColors.Cyan)
            Text(clock(info.left), style = MaterialTheme.typography.displayLarge)
            Text("of ${clock(s.total)}", color = FocusColors.TextSecondary)
        }
        if (s.state == State.RUNNING) {
            FocusPrimaryButton("Ⅱ  Pause") { model.pause() }
            FocusOutlinedButton("Emergency Unlock", R.drawable.ic_lock) { ask = true }
        }
        if (s.state == State.PAUSED) FocusPrimaryButton("▶  Resume") { model.resume() }
        if (s.state == State.FINISHED || s.state == State.IDLE) FocusPrimaryButton("Done") {
            model.dismiss()
            onBack()
        } else TextButton({ model.finish() }) { Text("End session", color = FocusColors.Danger) }
        FocusCard(Modifier.fillMaxWidth()) {
            Icon(painterResource(R.drawable.ic_info), null, tint = FocusColors.TextSecondary)
            Text(when (s.state) {
                State.RUNNING -> "Selected apps are blocked until the session ends."
                State.PAUSED -> if (info.blockerOn) "Paused. Apps are not blocked."
                    else "Paused. Turn Accessibility on to resume."
                State.UNLOCKED -> "Apps are unlocked for ${clock(info.unlockLeft)}."
                else -> "Session complete."
            })
        }
    }
    if (ask) AlertDialog(onDismissRequest = { ask = false }, title = { Text("Emergency unlock?") },
        text = { Text("Blocking stops for 5 minutes. The countdown continues.") },
        confirmButton = {
            TextButton({ model.unlock(); ask = false }, enabled = wait == 0) {
                Text(if (wait > 0) "Wait $wait s" else "Unlock")
            }
        },
        dismissButton = { TextButton({ ask = false }) { Text("Cancel") } })
}
