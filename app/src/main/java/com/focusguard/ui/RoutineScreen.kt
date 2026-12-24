package com.focusguard.ui

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.ui.viewmodel.routineViewModel
import com.focusguard.ui.components.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.focusguard.routine.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private fun time(m: Int) = LocalTime.of(m / 60, m % 60).format(DateTimeFormatter.ofPattern("hh:mm a"))

@Composable fun RoutineScreen(onEditing: (Boolean) -> Unit) {
    val c = LocalContext.current
    val model = routineViewModel()
    val tasks by model.tasks.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { model.reload() }
    val error by model.error.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Task?>(null) }
    val today = ticking { LocalDate.now() }
    fun update(list: List<Task>) = model.update(list)

    LaunchedEffect(editing != null) { onEditing(editing != null) }
    editing?.let { task ->
        val others = tasks.filter { it.id != task.id }
        TaskEditScreen(task, tasks.any { it.id == task.id }, { update(others + it); editing = null },
            { update(others); editing = null }, { editing = null })
        return
    }

    Column(Modifier.fillMaxSize().padding(20.dp), Arrangement.spacedBy(12.dp)) {
        Text("My Daily Routine", style = MaterialTheme.typography.titleLarge)
        Text("Today • ${today.format(DateTimeFormatter.ofPattern("EEE, MMM d"))}", color = FocusColors.TextSecondary)
        error?.let { Text(it, color = FocusColors.Danger) }
        val (now, later) = tasks.partition { today.dayOfWeek.value in it.days }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (now.isEmpty()) item { Text("No tasks today.", color = FocusColors.TextSecondary) }
            items(now + later, key = { it.id }) { t ->
                val date = today.toString()
                val due = today.dayOfWeek.value in t.days
                FocusTaskItem(t.name, "${time(t.start)} • ${t.minutes} min" + if (due) "" else " • another day",
                    date in t.done, due, { on ->
                        update(tasks.map { if (it.id == t.id) t.copy(done = if (on) t.done + date else t.done - date) else it })
                    }) { editing = t }
            }
        }
        FocusOutlinedButton("+ Add Task") { editing = Task(System.currentTimeMillis(), "", 9 * 60, 30, emptySet()) }
    }

}
