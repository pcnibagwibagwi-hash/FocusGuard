package com.focusguard

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.settings by preferencesDataStore("settings")

/** User settings. Blocking reads are cheap once DataStore has cached the file. */
object Prefs {
    val goal = intPreferencesKey("goal")
    val limit = intPreferencesKey("limit")
    val strict = booleanPreferencesKey("strict")
    val notify = booleanPreferencesKey("notify")
    val custom = stringSetPreferencesKey("custom")

    val hour = intPreferencesKey("hour")
    val unlock = intPreferencesKey("unlock")
    val duration = intPreferencesKey("duration")
    val reminder = booleanPreferencesKey("reminder")
    val done = booleanPreferencesKey("done")
    val alerts = booleanPreferencesKey("alerts")
    val summary = booleanPreferencesKey("summary")
    val goals = stringSetPreferencesKey("goals")

    fun <T> get(c: Context, key: Preferences.Key<T>, default: T): T =
        runBlocking { c.applicationContext.settings.data.first()[key] ?: default }

    fun <T> set(c: Context, key: Preferences.Key<T>, value: T) {
        runBlocking { c.applicationContext.settings.edit { it[key] = value } }
    }
}
