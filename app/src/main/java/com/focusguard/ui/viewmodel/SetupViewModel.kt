package com.focusguard.ui.viewmodel

import android.app.Application
import android.app.NotificationManager
import androidx.compose.runtime.Composable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.focusguard.blocker.blockerEnabled
import com.focusguard.usage.hasUsageAccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SetupState(val step: Int = 1, val granted: Boolean = false)

class SetupViewModel(private val app: Application) : AndroidViewModel(app) {
    private val mutable = MutableStateFlow(SetupState())
    val state = mutable.asStateFlow()

    fun go(step: Int) {
        mutable.value = SetupState(step.coerceIn(1, 4))
        refresh()
    }
    /** A step counts as done only when Android reports the permission. */
    fun refresh() {
        val granted = runCatching {
            when (mutable.value.step) {
                2 -> blockerEnabled(app)
                3 -> hasUsageAccess(app)
                4 -> app.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
                else -> false
            }
        }.getOrDefault(false)
        mutable.value = mutable.value.copy(granted = granted)
    }
}

@Composable fun setupViewModel(): SetupViewModel = viewModel()
