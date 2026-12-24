package com.focusguard.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.focusguard.routine.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoutineViewModel(private val app: Application) : AndroidViewModel(app) {
    private val repository = (app as com.focusguard.FocusApp).container.repository

    @OptIn(ExperimentalCoroutinesApi::class)
    private val storage = Dispatchers.IO.limitedParallelism(1) // keeps saves in order
    private val state = MutableStateFlow<List<Task>>(emptyList())
    val tasks = state.asStateFlow()
    private val failure = MutableStateFlow<String?>(null)
    val error = failure.asStateFlow()

    /** Called each time the screen opens, so an import or delete elsewhere is never overwritten by old data. */
    fun reload() {
        viewModelScope.launch(storage) {
            runCatching { repository.tasks() }.onSuccess { state.value = it; failure.value = null }
                .onFailure { failure.value = "Could not load tasks" }
        }
    }
    fun update(list: List<Task>) {
        state.value = list.sortedBy { it.start }
        val saved = state.value
        viewModelScope.launch(storage) {
            runCatching { repository.saveTasks(saved) }.onSuccess { failure.value = null }.onFailure {
                runCatching { repository.tasks() }.onSuccess { stored -> state.value = stored }
                failure.value = "Could not save your change"
            }
        }
    }
}

@Composable fun routineViewModel(): RoutineViewModel = viewModel()
