package com.focusguard.ui

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.ui.viewmodel.appsViewModel
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.focusguard.blocker.protectedApps
import com.focusguard.session.Store
import com.focusguard.ui.components.*

@Composable fun AppsScreen(store: Store) {
    val model = appsViewModel()
    val ui by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { model.load() }
    val apps = ui.apps
    val selected = ui.selected
    var query by remember { mutableStateOf("") }
    var onlySelected by remember { mutableStateOf(false) }
    val shown = apps.filter { it.name.contains(query, true) }
    val (on, off) = shown.partition { it.pkg in selected }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp), Arrangement.spacedBy(8.dp)) {
        FocusScreenHeader("Apps to Block")
        FocusTextField(query, { query = it }, "Search apps")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FocusDurationChip("Selected (${apps.count { it.pkg in selected }})", onlySelected) { onlySelected = true }
            FocusDurationChip("All Apps", !onlySelected) { onlySelected = false }
        }
        if (ui.loading) CircularProgressIndicator()
        ui.error?.let { Text(it, color = FocusColors.Danger) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            fun section(title: String, list: List<com.focusguard.data.AppEntry>) {
                if (list.isEmpty()) return
                item(key = title) { Text(title, style = MaterialTheme.typography.labelLarge) }
                items(list, key = { it.pkg }) { (pkg, name, icon) ->
                    FocusAppItem(name, icon, pkg in selected) { model.toggle(pkg, it) }
                }
            }
            section("Selected Apps", on)
            if (!onlySelected) section("Other Apps", off)
            if (shown.isEmpty() || (onlySelected && on.isEmpty())) item { Text("No apps to show.") }
        }
    }
}
