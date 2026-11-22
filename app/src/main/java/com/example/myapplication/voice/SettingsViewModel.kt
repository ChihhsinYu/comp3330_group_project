package com.example.myapplication.voice

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Plain ViewModel (no Hilt), matching the rest of this project's manual-DI fragments. */
class SettingsViewModel(
    private val alertModeSettings: AlertModeSettings
) : ViewModel() {

    private val _alertMode = MutableStateFlow(alertModeSettings.getMode())
    val alertMode: StateFlow<AlertMode> = _alertMode.asStateFlow()

    fun onAlertModeSelected(mode: AlertMode) {
        alertModeSettings.setMode(mode)
        _alertMode.update { mode }
    }
}

class SettingsViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val appContext = context.applicationContext
        @Suppress("UNCHECKED_CAST")
        return SettingsViewModel(AlertModeSettings(appContext)) as T
    }
}
