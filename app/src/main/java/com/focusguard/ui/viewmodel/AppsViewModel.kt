package com.focusguard.ui.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.focusguard.FocusApp
import com.focusguard.data.AppEntry
import com.focusguard.data.FocusRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppsState(val loading: Boolean = true, val apps: List<AppEntry> = emptyList(),
    val selected: Set<String> = emptySet(), val error: String? = null)

class AppsViewModel(private val repository: FocusRepository) : ViewModel() {
    private val mutable = MutableStateFlow(AppsState())
    val state = mutable.asStateFlow()

    fun load() = attempt("Could not load apps") {
        val (apps, selected) = withContext(Dispatchers.IO) { repository.apps() to repository.selectedApps() }
        mutable.value = AppsState(false, apps, selected)
    }

    fun toggle(pkg: String, on: Boolean) = attempt("Could not save your choice") {
        val next = if (on) mutable.value.selected + pkg else mutable.value.selected - pkg
        repository.select(next)
        mutable.update { it.copy(selected = next, error = null) }
    }

    private fun attempt(message: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block() }.onFailure { mutable.update { it.copy(loading = false, error = message) } }
        }
    }
}

@Composable fun appsViewModel(): AppsViewModel {
    val app = LocalContext.current.applicationContext as FocusApp
    return viewModel(factory = viewModelFactory { initializer { AppsViewModel(app.container.repository) } })
}
