package com.focusguard

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences

@Composable
fun Glass(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom = 4.dp).animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.07f), contentColor = Color(0xFFE8E9F5)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = MaterialTheme.colorScheme.secondary)
            content()
        }
    }
}

@Composable
private fun Toggle(label: String, key: Preferences.Key<Boolean>, default: Boolean = true, enabled: Boolean = true) {
    val c = LocalContext.current
    var on by remember { mutableStateOf(Prefs.get(c, key, default)) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(on, { on = it; Prefs.set(c, key, it) }, enabled = enabled)
    }
}

@Composable
private fun Number(label: String, key: Preferences.Key<Int>, default: Int, range: IntRange, after: () -> Unit = {}) {
    val c = LocalContext.current
    var text by remember { mutableStateOf(Prefs.get(c, key, default).toString()) }
    OutlinedTextField(text, {
        text = it.filter(Char::isDigit).take(3)
        text.toIntOrNull()?.takeIf { n -> n in range }?.let { n -> Prefs.set(c, key, n); after() }
    }, label = { Text("$label (${range.first}-${range.last})") })
}

/** Add and delete entries of a saved text list. */
@Composable
private fun TextList(hint: String, key: Preferences.Key<Set<String>>) {
    val c = LocalContext.current
    var items by remember { mutableStateOf(Prefs.get(c, key, emptySet<String>())) }
    var text by remember { mutableStateOf("") }
    fun save(new: Set<String>) { items = new; Prefs.set(c, key, new) }
    items.sorted().forEach { item ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item, Modifier.weight(1f))
            TextButton({ save(items - item) }) { Text("Delete") }
        }
    }
    OutlinedTextField(text, { text = it }, label = { Text(hint) })
    TextButton({ if (text.isNotBlank()) { save(items + text.trim()); text = "" } }) { Text("Add") }
}

@Composable
fun DailyGoals() {
    val c = LocalContext.current
    val goals = Prefs.get(c, Prefs.goals, emptySet<String>())
    var done by remember { mutableStateOf(Store.p(c).getStringSet(Store.today("goals"), emptySet())!!.toSet()) }
    Glass("My goals today: ${goals.count { it in done }}/${goals.size}") {
        if (goals.isEmpty()) Text("Add your goals in Settings.")
        goals.sorted().forEach { goal ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(goal in done, {
                    done = if (it) done + goal else done - goal
                    Store.p(c).edit().putStringSet(Store.today("goals"), done).apply()
                })
                Text(goal)
            }
        }
    }
}

@Composable
fun SettingsScreen(goTo: (Int) -> Unit) {
    val c = LocalContext.current
    val open = { action: String -> c.startActivity(android.content.Intent(action)) }
    val locked = Store.active(c) || Store.paused(c) > 0
    Column {
        Glass("Focus") {
            TextButton({ goTo(1) }) { Text("Manage blocked apps") }
            Number("Default focus minutes", Prefs.duration, 25, 1..600)
            Number("Daily focus goal, minutes", Prefs.goal, 120, 1..960)
            Number("Daily limit per blocked app, 0 = off", Prefs.limit, 0, 0..600)
        }
        Glass("My daily goals") { TextList("New goal", Prefs.goals) }
        Glass("My motivational messages") { TextList("New message", Prefs.custom) }
        Glass("Strict mode and emergency unlock") {
            if (locked) Text("Locked during a session")
            else {
                Toggle("Strict mode: no pause, unlock wait at least 5 min", Prefs.strict, false)
                Number("Emergency unlock wait, seconds", Prefs.unlock, 30, 10..900)
            }
        }
        Glass("Notifications") {
            Toggle("All notifications", Prefs.notify)
            Toggle("Daily reminder", Prefs.reminder)
            Number("Reminder hour, 24h", Prefs.hour, 9, 0..23) { Store.daily(c) }
            Toggle("Session complete", Prefs.done)
            Toggle("Limit and repeated attempts", Prefs.alerts)
            Toggle("9 pm summary", Prefs.summary)
        }
        Glass("Permissions and privacy") {
            Text("Accessibility: sees which app opens, so blocked apps can be covered. It cannot read your screen or passwords.")
            TextButton({ open(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS) }) { Text("Enable or disable blocker") }
            Text("Usage Access: reads how long apps were used, for screen time and limits.")
            TextButton({ open(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS) }) { Text("Manage Usage Access") }
            Text("Notifications: reminders and alerts. Your data stays on this phone.")
        }
        Glass("About") { Text("FOCUS GUARD: take back your time.") }
    }
}
