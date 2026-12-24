package com.focusguard.ui

import com.focusguard.ui.components.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.focusguard.session.*

@Composable fun FocusNav(store: Store) {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    var editing by remember { mutableStateOf(false) }
    val start = remember { if (store.setupDone) "home" else "setup" }
    Scaffold(bottomBar = {
        if (!editing && route in listOf("home", "routine", "apps", "stats")) FocusBottomNavigation(route) { name ->
            nav.navigate(name) {
                popUpTo("home") { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }) { pad ->
        NavHost(nav, start, Modifier.padding(pad).consumeWindowInsets(pad)) {
            composable("setup") {
                SetupScreen(store) {
                    store.setupDone = true
                    nav.navigate("home") { popUpTo("setup") { inclusive = true } }
                }
            }
            composable("home") {
                HomeScreen({ nav.navigate("settings") }) { nav.navigate("session") { launchSingleTop = true } }
            }
            composable("session") { RunningSessionScreen { nav.popBackStack() } }
            composable("routine") { RoutineScreen { editing = it } }
            composable("apps") { AppsScreen(store) }
            composable("stats") { StatsScreen() }
            composable("settings") { SettingsScreen { nav.popBackStack() } }
        }
    }
}
