package com.focusguard.data

import android.content.Context
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.settings by preferencesDataStore("settings", produceMigrations = {
    listOf(SharedPreferencesMigration(it, "focus", setOf("goal", "default", "message")))
})

val GOAL = intPreferencesKey("goal")
val DEFAULT_TIMER = intPreferencesKey("default")
val SETUP_DONE = booleanPreferencesKey("setup_done")
val ALERTS = booleanPreferencesKey("alerts")
val REMINDERS = booleanPreferencesKey("reminders")
val MESSAGE = stringPreferencesKey("message")

fun <T> Context.setting(key: Preferences.Key<T>, fallback: T): T =
    runBlocking { applicationContext.settings.data.first()[key] ?: fallback }

fun <T> Context.putSetting(key: Preferences.Key<T>, value: T) {
    runBlocking { applicationContext.settings.edit { it[key] = value } }
}
