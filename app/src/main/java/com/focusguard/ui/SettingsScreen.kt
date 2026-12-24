package com.focusguard.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.ui.components.*
import com.focusguard.ui.viewmodel.settingsViewModel

@Composable fun SettingsScreen(onBack: () -> Unit) {
    val model = settingsViewModel()
    val ui by model.state.collectAsStateWithLifecycle()
    val c = LocalContext.current
    LaunchedEffect(Unit) { model.load() }
    LaunchedEffect(ui.notice) {
        ui.notice?.let { Toast.makeText(c, it, Toast.LENGTH_LONG).show(); model.clearNotice() }
    }
    BackHandler(onBack = onBack)
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) {
        if (it != null) model.export(it)
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it != null) model.import(it)
    }
    var dialog by remember { mutableStateOf("") }
    val values = ui.values

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(8.dp)) {
        FocusScreenHeader("Settings", onBack)
        if (values == null) {
            CircularProgressIndicator()
            return@Column
        }
        FocusSettingsRow("Daily Focus Goal", "${values.goal} minutes", onClick = { dialog = "goal" })
        FocusSettingsRow("Default Timer", "${values.minutes} minutes", onClick = { dialog = "timer" })
        FocusSettingsRow("Notifications", if (values.alerts) "On" else "Off") {
            FocusToggle(values.alerts) { model.save(values.copy(alerts = it)) }
        }
        FocusSettingsRow("Task reminders", if (values.reminders) "On" else "Off") {
            FocusToggle(values.reminders) { model.save(values.copy(reminders = it)) }
        }
        FocusSettingsRow("Custom Block Message", values.message, onClick = { dialog = "message" })
        FocusSettingsRow("Export Data (JSON)", onClick = { export.launch("focusguard-backup.json") })
        FocusSettingsRow("Import Data (JSON)", onClick = { dialog = "import" })
        FocusSettingsRow("Delete All Data", color = FocusColors.Danger, onClick = { dialog = "delete" })
        FocusSettingsRow("About", "Version 1.0.0 • Offline") {}
    }

    if (values != null && dialog.isNotEmpty()) {
        val kind = dialog
        var text by remember(kind) {
            mutableStateOf(when (kind) { "goal" -> "${values.goal}"; "timer" -> "${values.minutes}"; else -> values.message })
        }
        val number = text.toIntOrNull()
        val valid = when (kind) { "goal" -> number in 15..720; "timer" -> number in 1..1440; else -> true }
        AlertDialog(
            onDismissRequest = { dialog = "" },
            title = { Text(when (kind) {
                "goal" -> "Daily goal (15 to 720 minutes)"
                "timer" -> "Default timer (1 to 1440 minutes)"
                "message" -> "Block message"
                "import" -> "Replace current data?"
                else -> "Delete all data?"
            }) },
            text = {
                if (kind == "import") Text("Importing replaces your tasks, history, selections and settings.")
                else if (kind == "delete") Text("This cannot be undone.")
                else FocusTextField(text, { text = it.take(80) }, "")
            },
            confirmButton = {
                TextButton({
                    when (kind) {
                        "goal" -> model.save(values.copy(goal = number!!))
                        "timer" -> model.save(values.copy(minutes = number!!))
                        "message" -> model.save(values.copy(message = text))
                        "import" -> import.launch(arrayOf("application/json"))
                        else -> model.deleteAll()
                    }
                    dialog = ""
                }, enabled = valid) { Text("Confirm") }
            },
            dismissButton = { TextButton({ dialog = "" }) { Text("Cancel") } })
    }
}
