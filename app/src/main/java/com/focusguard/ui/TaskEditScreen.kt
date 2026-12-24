package com.focusguard.ui

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.focusguard.ui.viewmodel.TaskDraft
import com.focusguard.ui.viewmodel.TaskEditViewModel
import com.focusguard.ui.components.*
import android.app.TimePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.focusguard.routine.Task
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@Composable private fun EditRow(label: String, value: String, onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = { Text("›") }) =
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).background(FocusColors.Input, RoundedCornerShape(14.dp))
        .border(1.dp, FocusColors.Border, RoundedCornerShape(14.dp))
        .clickable(enabled = onClick != null) { onClick?.invoke() }.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.Icon(androidx.compose.ui.res.painterResource(when (label) {
            "Start time" -> com.focusguard.R.drawable.ic_clock
            "Duration" -> com.focusguard.R.drawable.ic_hourglass
            "Repeat" -> com.focusguard.R.drawable.ic_repeat
            "Reminder" -> com.focusguard.R.drawable.ic_bell
            else -> com.focusguard.R.drawable.ic_shield
        }), null, Modifier.padding(end = 12.dp).size(20.dp), tint = FocusColors.TextSecondary)
        Text(label, Modifier.weight(1f))
        Text(value, Modifier.padding(horizontal = 8.dp), color = FocusColors.TextSecondary)
        trailing()
    }

@Composable fun TaskEditScreen(task: Task, existing: Boolean, onSave: (Task) -> Unit,
    onDelete: () -> Unit, onBack: () -> Unit) {
    val c = LocalContext.current
    val model: TaskEditViewModel = viewModel()
    val stored by model.draft.collectAsStateWithLifecycle()
    DisposableEffect(task.id) { model.open(task); onDispose { model.close() } }
    val draft = stored?.takeIf { it.task.id == task.id } ?: TaskDraft(task)
    val t = draft.task
    val minutes = draft.minutes
    var dialog by remember { mutableStateOf("") }
    val valid = draft.valid
    fun dayName(d: Int) = DayOfWeek.of(d).getDisplayName(TextStyle.SHORT, Locale.getDefault())
    BackHandler(onBack = onBack)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onBack) { Text("←") }
            Text(if (existing) "Edit Task" else "Add Task", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            if (existing) TextButton({ dialog = "delete" }) { Text("Delete", color = FocusColors.Danger) }
        }
        OutlinedTextField(t.name, { model.edit(t.copy(name = it)) }, Modifier.fillMaxWidth(), label = { Text("Task name") })
        EditRow("Start time", java.time.LocalTime.of(t.start / 60, t.start % 60)
            .format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a")), {
            TimePickerDialog(c, { _, h, m -> model.edit(t.copy(start = h * 60 + m)) }, t.start / 60, t.start % 60, false).show()
        })
        EditRow("Duration", "$minutes minutes", { dialog = "duration" })
        EditRow("Repeat", if (t.days.size == 7) "Every day" else t.days.sorted().joinToString { dayName(it) },
            { dialog = "repeat" })
        EditRow("Reminder", "") { Switch(t.remind, { model.edit(t.copy(remind = it)) }) }
        EditRow("Block apps during this task", "") { Switch(t.block, { model.edit(t.copy(block = it)) }) }
        Spacer(Modifier.height(24.dp))
        if (valid) FocusPrimaryButton("Save") { onSave(t.copy(minutes = minutes.toInt())) }
        else Text("Enter a name, 1 to 1440 minutes and at least one day.", color = FocusColors.TextSecondary)
    }

    if (dialog.isNotEmpty()) AlertDialog(
        onDismissRequest = { dialog = "" },
        title = { Text(when (dialog) { "delete" -> "Delete this task?"; "duration" -> "Duration"; else -> "Repeat days" }) },
        text = {
            if (dialog == "duration") OutlinedTextField(minutes, { model.minutes(it.take(4)) }, label = { Text("Minutes") })
            if (dialog == "repeat") Column {
                (1..7).forEach { d ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(d in t.days, { model.edit(t.copy(days = if (it) t.days + d else t.days - d)) })
                        Text(dayName(d))
                    }
                }
            }
        },
        confirmButton = {
            TextButton({ if (dialog == "delete") onDelete(); dialog = "" }) {
                Text(if (dialog == "delete") "Delete" else "Done")
            }
        },
        dismissButton = { if (dialog == "delete") TextButton({ dialog = "" }) { Text("Cancel") } })
}
