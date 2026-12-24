package com.focusguard.ui

import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.ui.components.*
import com.focusguard.ui.viewmodel.statsViewModel
import java.time.format.DateTimeFormatter

@Composable fun HomeStats() {
    val state by statsViewModel().state.collectAsStateWithLifecycle()
    val s = state.data ?: return
    val minutes = s.week.last().second
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FocusStatCard("Today’s Focus", "$minutes min", Modifier.weight(1f))
            FocusStatCard("Blocked", "${s.attemptsToday} attempts", Modifier.weight(1f))
        }
        FocusCard(Modifier.fillMaxWidth()) {
            Text("Daily Goal   $minutes / ${s.goal} min")
            FocusProgressBar(minutes.toFloat() / s.goal)
        }
        FocusStatCard("Focus Streak", "${s.streak} days", Modifier.fillMaxWidth())
    }
}

@Composable fun StatsScreen() {
    val state by statsViewModel().state.collectAsStateWithLifecycle()
    val s = state.data ?: return Box(Modifier.fillMaxSize(), Alignment.Center) {
        state.error?.let { Text(it, color = FocusColors.Danger) } ?: CircularProgressIndicator()
    }
    val pm = LocalContext.current.packageManager
    val values = s.week.map { it.second }
    val max = maxOf(values.max(), 1)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(12.dp)) {
        Text("Last 7 Days", style = MaterialTheme.typography.titleLarge)
        FocusCard(Modifier.fillMaxWidth()) {
            Row {
                Box(Modifier.height(140.dp).width(36.dp)) {
                    listOf(max to 12, max / 2 to 72, 0 to 128).forEach { (label, y) ->
                        Text("${label}m", Modifier.offset(y = y.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
                s.week.forEach { (date, value) ->
                    val day = date.format(DateTimeFormatter.ofPattern("EEE"))
                    Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = "$day: $value focused minutes" },
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.height(140.dp).fillMaxWidth().drawBehind {
                            listOf(0, 60, 120).forEach {
                                val y = size.height - it.dp.toPx()
                                drawLine(FocusColors.Border, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                            }
                        }, Alignment.BottomCenter) {
                            Box(Modifier.width(18.dp).height((120f * value / max).dp).background(FocusColors.PrimaryGradient))
                        }
                        Text(day, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        Text("${value}m", style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                }
            }
        }
        listOf("Total Focus" to "${values.sum()} min", "Daily Goal" to "${s.goal} min",
            "Blocked Attempts" to "${s.attempts.values.sum()}", "Completed Tasks" to "${s.completedTasks}",
            "Streak" to "${s.streak} days", "Focus Score" to "${minOf(100, values.last() * 100 / s.goal)}%",
            "Sessions completed" to "${s.completedSessions} of ${s.sessions}",
            "Screen time today" to (s.screenMs?.let { "${it / 60_000} min" } ?: "Unavailable"))
            .chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { FocusStatCard(it.first, it.second, Modifier.weight(1f)) }
                }
            }
        s.attempts.forEach { (pkg, count) ->
            val name = runCatching { pm.getApplicationInfo(pkg, 0).loadLabel(pm).toString() }.getOrDefault("Removed app")
            Text("$name: $count", color = FocusColors.TextSecondary)
        }
    }
}
