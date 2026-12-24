package com.focusguard.ui.viewmodel

import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.focusguard.FocusApp
import com.focusguard.data.FocusRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

data class StatsUi(val data: com.focusguard.data.Stats? = null, val error: String? = null)

class StatsViewModel(repository: FocusRepository) : ViewModel() {
    val state = repository.stats().map { StatsUi(it) }.catch { emit(StatsUi(error = "Could not load statistics")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUi())
}

@Composable fun statsViewModel(): StatsViewModel {
    val app = LocalContext.current.applicationContext as FocusApp
    return viewModel(factory = viewModelFactory { initializer { StatsViewModel(app.container.repository) } })
}
