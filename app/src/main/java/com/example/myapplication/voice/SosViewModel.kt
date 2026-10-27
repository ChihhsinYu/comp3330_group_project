package com.example.myapplication.voice

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class SosStatus {
    data object Idle : SosStatus()
    data object Sending : SosStatus()
    data object Sent : SosStatus()
    data class Error(val message: String) : SosStatus()
}

data class SosUiState(
    val contact: String = "",
    val alertMode: AlertMode = AlertMode.BOTH,
    val status: SosStatus = SosStatus.Idle
)

/**
 * Plain ViewModel (no Hilt) — matches the manual-instantiation pattern MapNavigationFragment
 * already uses elsewhere in this project, since Hilt isn't actually wired up (no
 * @HiltAndroidApp Application class registered yet) even though @HiltViewModel is used
 * in a couple of other screens.
 */
class SosViewModel(
    private val contactStore: EmergencyContactStore,
    private val locationTracker: LocationTracker,
    private val alertModeSettings: AlertModeSettings
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SosUiState(contact = contactStore.getContact(), alertMode = alertModeSettings.getMode())
    )
    val uiState: StateFlow<SosUiState> = _uiState.asStateFlow()

    fun onContactChanged(phoneNumber: String) {
        contactStore.setContact(phoneNumber)
        _uiState.update { it.copy(contact = phoneNumber) }
    }

    fun onAlertModeSelected(mode: AlertMode) {
        alertModeSettings.setMode(mode)
        _uiState.update { it.copy(alertMode = mode) }
    }

    fun sendSos(context: Context) {
        val contact = _uiState.value.contact
        if (contact.isBlank()) {
            _uiState.update { it.copy(status = SosStatus.Error("Add an emergency contact number first")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(status = SosStatus.Sending) }
            val location = locationTracker.getLastLocation(context)
            if (location == null) {
                _uiState.update {
                    it.copy(status = SosStatus.Error("Location unavailable. Check location permission is granted and try again."))
                }
                return@launch
            }
            SosHelper.launchSosMessage(context, contact, location)
            _uiState.update { it.copy(status = SosStatus.Sent) }
        }
    }
}

class SosViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val appContext = context.applicationContext
        @Suppress("UNCHECKED_CAST")
        return SosViewModel(
            EmergencyContactStore(appContext),
            LocationTracker(appContext),
            AlertModeSettings(appContext)
        ) as T
    }
}
