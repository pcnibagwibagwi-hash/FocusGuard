package com.focusguard.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.focusguard.routine.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TaskDraft(val task: Task, val minutes: String = task.minutes.toString()) {
    val valid get() = task.name.isNotBlank() && task.days.isNotEmpty() && (minutes.toIntOrNull() ?: 0) in 1..1440
}

class TaskEditViewModel : ViewModel() {
    private val mutable = MutableStateFlow<TaskDraft?>(null)
    val draft = mutable.asStateFlow()
    fun open(task: Task) { mutable.value = TaskDraft(task) }
    fun edit(task: Task) { mutable.value = mutable.value?.copy(task = task) }
    fun minutes(text: String) { mutable.value = mutable.value?.copy(minutes = text) }
    fun close() { mutable.value = null }
}
