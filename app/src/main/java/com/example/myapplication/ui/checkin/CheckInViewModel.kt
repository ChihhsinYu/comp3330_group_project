package com.example.myapplication.ui.checkin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.CheckIn
import com.example.myapplication.data.repository.CheckInRepository
import com.example.myapplication.data.repository.CheckInSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CheckInUiState(
    val entranceOk: Boolean = false,
    val bathroomOk: Boolean = false,
    val liftOk: Boolean = false,
    val notes: String = "",
    val isSubmitting: Boolean = false,
    val submitted: Boolean = false,
    val summary: CheckInSummary? = null,
    val error: String? = null
)

@HiltViewModel
class CheckInViewModel @Inject constructor(
    private val repo: CheckInRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CheckInUiState())
    val state: StateFlow<CheckInUiState> = _state

    fun toggleEntrance() {
        _state.value = _state.value.copy(entranceOk = !_state.value.entranceOk)
    }

    fun toggleBathroom() {
        _state.value = _state.value.copy(bathroomOk = !_state.value.bathroomOk)
    }

    fun toggleLift() {
        _state.value = _state.value.copy(liftOk = !_state.value.liftOk)
    }

    fun setNotes(s: String) {
        _state.value = _state.value.copy(notes = s)
    }

    fun loadSummary(placeName: String) {
        viewModelScope.launch {
            runCatching { repo.getSummary(placeName) }
                .onSuccess { _state.value = _state.value.copy(summary = it) }
        }
    }

    fun submit(placeName: String, lat: Double, lon: Double, userId: String) {
        _state.value = _state.value.copy(isSubmitting = true, error = null)
        viewModelScope.launch {
            try {
                repo.submitCheckIn(
                    CheckIn(
                        placeName = placeName,
                        latitude = lat,
                        longitude = lon,
                        accessibleEntrance = _state.value.entranceOk,
                        accessibleBathroom = _state.value.bathroomOk,
                        liftAvailable = _state.value.liftOk,
                        notes = _state.value.notes,
                        userId = userId
                    )
                )
                _state.value = _state.value.copy(isSubmitting = false, submitted = true)
                loadSummary(placeName)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    error = "Submit failed: ${e.message}"
                )
            }
        }
    }
}