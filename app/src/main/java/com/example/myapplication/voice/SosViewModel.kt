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
    data object ContactSaved : SosStatus()
    data class Error(val message: String) : SosStatus()
}

data class SosUiState(
    val contact: String = "",
    val savedContacts: List<String> = emptyList(),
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
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SosUiState(
            contact = contactStore.getSelectedContact(),
            savedContacts = contactStore.getSavedContacts()
        )
    )
    val uiState: StateFlow<SosUiState> = _uiState.asStateFlow()

    fun onContactChanged(phoneNumber: String) {
        contactStore.setSelectedContact(phoneNumber)
        _uiState.update { it.copy(contact = phoneNumber) }
    }

    /** Picks an already-saved contact from the list below the buttons. */
    fun onContactSelected(phoneNumber: String) {
        onContactChanged(phoneNumber)
    }

    fun onSaveContact() {
        val contact = _uiState.value.contact
        if (contact.isBlank()) {
            _uiState.update { it.copy(status = SosStatus.Error("Enter a number first to save it")) }
            return
        }
        contactStore.addContact(contact)
        _uiState.update { it.copy(savedContacts = contactStore.getSavedContacts(), status = SosStatus.ContactSaved) }
    }

    fun onRemoveContact(phoneNumber: String) {
        contactStore.removeContact(phoneNumber)
        _uiState.update { it.copy(savedContacts = contactStore.getSavedContacts()) }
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
            LocationTracker(appContext)
        ) as T
    }
}
