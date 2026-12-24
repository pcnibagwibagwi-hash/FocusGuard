package com.focusguard.ui.viewmodel

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.focusguard.FocusApp
import com.focusguard.data.FocusRepository
import com.focusguard.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsState(val values: UserPreferences? = null, val notice: String? = null, val busy: Boolean = false)

class SettingsViewModel(private val repository: FocusRepository) : ViewModel() {
    private val mutable = MutableStateFlow(SettingsState())
    val state = mutable.asStateFlow()

    fun load() = run("Could not read settings") { null }
    fun save(values: UserPreferences) = run("Could not save the setting") { repository.save(values); null }
    fun export(uri: Uri) = run("Export failed") { repository.export(uri); "Exported" }
    fun import(uri: Uri) = run("Import failed; check the file and end any session") { repository.import(uri); "Imported" }
    fun deleteAll() = run("Could not delete; end any session first") { repository.deleteAll(); "All data deleted" }
    fun clearNotice() { mutable.value = mutable.value.copy(notice = null) }

    private fun run(failure: String, block: suspend () -> String?) {
        viewModelScope.launch {
            mutable.value = mutable.value.copy(busy = true)
            val notice = runCatching { block() }.getOrElse { failure }
            val values = runCatching { repository.preferences() }.getOrNull()
            mutable.value = SettingsState(values ?: mutable.value.values, notice)
        }
    }
}

@Composable fun settingsViewModel(): SettingsViewModel {
    val app = LocalContext.current.applicationContext as FocusApp
    return viewModel(factory = viewModelFactory { initializer { SettingsViewModel(app.container.repository) } })
}
