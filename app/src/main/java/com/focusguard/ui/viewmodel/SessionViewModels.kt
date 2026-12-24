package com.focusguard.ui.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.focusguard.FocusApp
import com.focusguard.data.*
import kotlinx.coroutines.flow.*

data class SessionUi(val info: SessionInfo? = null, val error: String? = null)

/** Session storage is used on the main thread so actions cannot interleave. */
open class SessionBase(protected val repository: FocusRepository) : ViewModel() {
    protected val mutable = MutableStateFlow(SessionUi())
    val state = mutable.asStateFlow()

    fun refresh() {
        runCatching { repository.session() }.onSuccess { info -> mutable.update { it.copy(info = info) } }
            .onFailure { mutable.update { it.copy(error = "Could not read the session") } }
    }
    protected fun act(action: () -> Unit): Boolean {
        val result = runCatching(action)
        mutable.update { it.copy(error = if (result.isSuccess) null else "That did not work. Please try again.") }
        refresh()
        return result.isSuccess
    }
}

class RunningSessionViewModel(repository: FocusRepository) : SessionBase(repository) {
    fun pause() = act { repository.pause() }
    fun resume() = act { repository.resume() }
    fun unlock() = act { repository.unlock() }
    fun finish() = act { repository.finish() }
    fun dismiss() = act { repository.dismiss() }
}

class HomeViewModel(repository: FocusRepository) : SessionBase(repository) {
    private val chosen = MutableStateFlow(repository.preferences().minutes)
    val minutes = chosen.asStateFlow()
    fun choose(value: Int) { if (value in 1..1440) chosen.value = value }
    fun start() = act { repository.start(chosen.value) }
}

@Composable private inline fun <reified T : ViewModel> fromRepository(crossinline make: (FocusRepository) -> T): T {
    val app = LocalContext.current.applicationContext as FocusApp
    return viewModel(factory = viewModelFactory { initializer { make(app.container.repository) } })
}
@Composable fun homeViewModel(): HomeViewModel = fromRepository { HomeViewModel(it) }
@Composable fun runningSessionViewModel(): RunningSessionViewModel = fromRepository { RunningSessionViewModel(it) }
