package com.example.myapplication.ui.report

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Obstacle
import com.example.myapplication.data.repository.ObstacleRepository
import com.example.myapplication.domain.TagSuggestionEngine
import com.example.myapplication.ml.MlKitAnalyzer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReportUiState(
    val photoUri: Uri? = null,
    val suggestedTags: List<String> = emptyList(),
    val selectedTags: List<String> = emptyList(),
    val severity: String = "blocks_route",
    val isAnalyzing: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitted: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val obstacleRepo: ObstacleRepository,
    private val mlKitAnalyzer: MlKitAnalyzer
) : ViewModel() {

    private val _state = MutableStateFlow(ReportUiState())
    val state: StateFlow<ReportUiState> = _state

    fun onPhotoSelected(uri: Uri) {
        _state.value = _state.value.copy(
            photoUri = uri, isAnalyzing = true, error = null, submitted = false
        )
        viewModelScope.launch {
            try {
                val result = mlKitAnalyzer.analyze(uri)
                val tags = TagSuggestionEngine.suggestTags(result.objectLabels, result.texts)
                _state.value = _state.value.copy(
                    suggestedTags = tags,
                    selectedTags = tags.take(1), // default-select Top-1 for one-tap flow
                    isAnalyzing = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isAnalyzing = false,
                    error = "Analysis failed: ${e.message}"
                )
            }
        }
    }

    fun toggleTag(tag: String) {
        val current = _state.value.selectedTags
        val updated = if (current.contains(tag)) current - tag else current + tag
        _state.value = _state.value.copy(selectedTags = updated)
    }

    fun setSeverity(severity: String) {
        _state.value = _state.value.copy(severity = severity)
    }

    fun submit(lat: Double, lon: Double, reporterId: String) {
        val s = _state.value
        if (s.photoUri == null) {
            _state.value = s.copy(error = "Please add a photo")
            return
        }
        _state.value = s.copy(isSubmitting = true, error = null)
        viewModelScope.launch {
            try {
                val obstacle = Obstacle(
                    latitude = lat,
                    longitude = lon,
                    type = s.selectedTags.firstOrNull() ?: "other",
                    tags = s.selectedTags,
                    photoUrl = s.photoUri.toString(),
                    severity = s.severity,
                    reporterId = reporterId
                )
                obstacleRepo.reportObstacle(obstacle)
                _state.value = _state.value.copy(isSubmitting = false, submitted = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    error = "Submit failed: ${e.message}"
                )
            }
        }
    }
}