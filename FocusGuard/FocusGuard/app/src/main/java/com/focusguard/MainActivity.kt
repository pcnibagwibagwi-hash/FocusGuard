package com.focusguard

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import android.os.Bundle
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay

@Composable
fun Theme(content: @Composable () -> Unit) = MaterialTheme(
    darkColorScheme(primary = Color(0xFF9B5CFF), secondary = Color(0xFF38BDF8), background = Color(0xFF070914), surface = Color(0xFF12162A))
) { Surface(color = Color.Transparent, contentColor = Color(0xFFE8E9F5),
    modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17103A), Color(0xFF070914)))), content = content) }

class MainActivity : ComponentActivity() {
    private var tab by mutableIntStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        tab = intent.getIntExtra("tab", tab)
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (android.os.Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        Store.daily(this)
        tab = intent.getIntExtra("tab", 0)
        setContent { Theme { Home() } }
    }

    private fun apps(): List<Pair<String, String>> {
        val skip = setOf(packageName, "com.android.settings", getSystemService(TelecomManager::class.java).defaultDialerPackage)
        return packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName to it.loadLabel(packageManager).toString() }
            .filter { it.first !in skip }.distinct().sortedBy { it.second.lowercase() }
    }

    @Composable
    private fun Home() {
        var tick by remember { mutableIntStateOf(0) }
        var usage by remember { mutableStateOf(emptyMap<String, Long>()) }
        var custom by remember { mutableStateOf("") }
        var minutes by remember { mutableStateOf("") }
        var unlockAt by remember { mutableLongStateOf(0L) }
        val apps = remember { apps() }
        val launchers = remember { Store.launchers(this) + packageName }
        var goalText by remember { mutableStateOf("") }
        var week by remember { mutableStateOf(emptyList<Pair<java.time.LocalDate, Map<String, Long>>>()) }
        LaunchedEffect(tab) {
            if (tab == 3) week = (6 downTo 0).map { java.time.LocalDate.now().minusDays(it.toLong()).let { d -> d to Store.usage(this@MainActivity, d) } }
        }
        LaunchedEffect(Unit) {
            while (true) {
                Store.settle(this@MainActivity)
                if (tick % 5 == 0) usage = Store.usage(this@MainActivity)
                delay(1000); tick++
            }
        }
        tick.let { } // recompose every second
        val c = this
        val s = Store.p(c)
        val left = Store.left(c)
        val running = Store.active(c)
        val paused = Store.paused(c) > 0
        val blocked = Store.blocked(c)
        fun time(ms: Long) = "${ms / 3_600_000}h ${ms / 60_000 % 60}m"

        val focus = s.getInt(Store.today("focus"), 0)
        val goal = Store.goal(c)
        val names = apps.toMap()
        fun screen(u: Map<String, Long>) = u.filterKeys { it !in launchers }.values.sum()
        val progress = when {
            focus >= goal -> "Goal reached. Excellent!"
            focus > 0 -> "Good progress. Keep going!"
            else -> "Start your first session."
        }
        Scaffold(containerColor = Color.Transparent, bottomBar = {
            NavigationBar {
                listOf("🏠" to "Home", "🛡" to "Blocker", "⏱" to "Focus", "📊" to "Stats", "⚙" to "Settings").forEachIndexed { i, (icon, label) ->
                    NavigationBarItem(tab == i, { tab = i }, { Text(icon) }, label = { Text(label) })
                }
            }
        }) { pad ->
        LazyColumn(Modifier.padding(pad).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("FOCUS GUARD", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary) }
            if (tab == 0) {
                if (!Store.blockerEnabled(c) || !Store.usageAllowed(c)) item {
                    Glass("Finish setup") {
                        if (!Store.blockerEnabled(c)) {
                            Text("Blocking is OFF. Turn on Focus Guard in Accessibility. It only checks which app opens.")
                            Button({ startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) { Text("Enable blocker") }
                        }
                        if (!Store.usageAllowed(c)) {
                            Text("Screen time needs Usage Access. It reads how long apps were used.")
                            Button({ startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }) { Text("Allow Usage Access") }
                        }
                    }
                }
                item { DailyGoals() }
                item {
                    Panel("Today: $progress", listOf("Focus $focus of $goal min (${focus * 100 / goal}%)"), focus.toFloat() / goal)
                }
                item {
                    Panel("Activity", listOf(
                        if (Store.usageAllowed(c)) "Screen time: ${time(screen(usage))}" else "Screen time: needs Usage Access",
                        if (Store.usageAllowed(c)) "Instagram: ${time(usage["com.instagram.android"] ?: 0)}" else "Instagram: needs Usage Access",
                        if (Store.usageAllowed(c)) "YouTube: ${time(usage["com.google.android.youtube"] ?: 0)}" else "YouTube: needs Usage Access",
                        "Sessions: ${s.getInt(Store.today("done"), 0)}",
                        "Blocked apps: ${blocked.size}",
                        "Blocked attempts: ${s.getInt(Store.today("attempts"), 0)}",
                        if (running) "Session running" else if (paused) "Session paused" else "No session"))
                }
            }
            if (tab == 1) {
                item { Text(if (running || paused) "Locked during a session" else "Choose apps to block") }
                items(apps) { (id, name) ->
                    fun toggle() { s.edit().putStringSet("blocked", if (id in blocked) blocked - id else blocked + id).apply(); tick++ }
                    Row(Modifier.fillMaxWidth().clickable(enabled = !running && !paused) { toggle() }, verticalAlignment = Alignment.CenterVertically) {
                        val icon = remember(id) { packageManager.getApplicationIcon(id).toBitmap(96, 96).asImageBitmap() }
                        Image(icon, null, Modifier.padding(end = 12.dp).size(36.dp))
                        Text(name, Modifier.weight(1f))
                        Switch(id in blocked, { toggle() }, enabled = !running && !paused)
                    }
                }
            }
            if (tab == 2) {
            item {
                if (running || paused) {
                    Text("%02d:%02d".format(left / 60_000, left / 1000 % 60), fontSize = 56.sp)
                    Text(if (paused) "Paused: apps are unblocked" else "Focus session running")
                    if (!Prefs.get(c, Prefs.strict, false) || paused) Button({ if (paused) Store.resume(c) else Store.pause(c); tick++ }) { Text(if (paused) "Resume" else "Pause") }
                    val wait = (unlockAt - System.currentTimeMillis() + 999) / 1000
                    TextButton({
                        if (unlockAt == 0L) unlockAt = System.currentTimeMillis() + Prefs.get(c, Prefs.unlock, 30).coerceAtLeast(if (Prefs.get(c, Prefs.strict, false)) 300 else 10) * 1000L
                        else if (wait <= 0) { Store.stop(c); unlockAt = 0 }
                        tick++
                    }) { Text(if (unlockAt == 0L) "Emergency unlock" else if (wait > 0) "Think it over: ${wait}s" else "Confirm: end session") }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(25, 45, 60).forEach { m -> Button({ unlockAt = 0; Store.start(c, m); tick++ }) { Text("$m min") } }
                    }
                    OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(3) }, label = { Text("Custom minutes") })
                    val length = minutes.toIntOrNull()?.takeIf { it > 0 } ?: Prefs.get(c, Prefs.duration, 25)
                    TextButton({ unlockAt = 0; Store.start(c, length); tick++ }) { Text("Start $length min") }
                }
            }
            }
            if (tab == 3) {
                item { Text("Last 7 days", fontSize = 20.sp) }
                items(week) { (d, u) ->
                    val f = s.getInt("focus$d", 0)
                    Panel("${d.dayOfWeek.name.take(3)} $d", listOf("Focus $f min, ${s.getInt("attempts$d", 0)} attempts",
                        if (u.isEmpty()) "Screen time: no data" else "Screen time ${time(screen(u))}"), screen(u) / 43_200_000f)
                }
                if (week.size >= 2) item {
                    val diff = screen(week.last().second) - screen(week[week.size - 2].second)
                    Panel("Compared with yesterday", listOf(
                        if (week[week.size - 2].second.isEmpty()) "No data for yesterday"
                        else "${time(kotlin.math.abs(diff))} ${if (diff > 0) "more" else "less"} screen time so far"))
                }
                item {
                    Panel("Top apps today", usage.entries.filter { it.key !in launchers }.sortedByDescending { it.value }.take(5)
                        .map { "${names[it.key] ?: it.key}: ${time(it.value)}" })
                }
                item { Panel("Blocked apps used today", listOf(time(usage.filterKeys { it in blocked }.values.sum()))) }
                item {
                    val f = java.text.DateFormat.getDateTimeInstance()
                    fun at(t: Long) = f.format(java.util.Date(t))
                    val dao = Db.dao(c)
                    Panel("Session history", dao.recent("session").map { "${at(it.time)}: ${it.detail} min" })
                    Panel("Attempt history", dao.recent("attempt").map { "${at(it.time)}: ${names[it.detail] ?: it.detail}" })
                    val n = dao.sessions()
                    val m = dao.minutes()
                    Panel("Achievements", listOf("First session" to (n >= 1), "10 sessions" to (n >= 10),
                        "5 hours focused" to (m >= 300), "25 hours focused" to (m >= 1500))
                        .map { (label, done) -> (if (done) "🏆 " else "🔒 ") + label })
                }
            }
            if (tab == 4) item { SettingsScreen { tab = it } }
        }
        }
    }

    @Composable
    private fun Panel(title: String, lines: List<String>, progress: Float? = null) {
        Glass(title) {
            val shown by animateFloatAsState((progress ?: 0f).coerceIn(0f, 1f), label = "progress")
            if (progress != null) LinearProgressIndicator({ shown }, Modifier.fillMaxWidth().padding(vertical = 8.dp))
            lines.forEach { Text(it) }
        }
    }
}
