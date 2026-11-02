package com.example.myapplication.ui.report

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.ObstacleDao
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.data.model.Obstacle
import com.example.myapplication.data.repository.ObstacleRepository
import com.example.myapplication.data.sync.UploadObstaclesWorker
import com.example.myapplication.domain.TagSuggestionEngine
import com.example.myapplication.domain.UserScoutManager
import com.example.myapplication.ml.MlKitAnalyzer
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ReportUiState(
    val photoUri: Uri? = null,
    val suggestedTags: List<String> = emptyList(),
    val selectedTags: List<String> = emptyList(),
    val severity: String = "blocks_route",
    val isAnalyzing: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitted: Boolean = false,
    val scoutPoints: Int = 0,
    val scoutBadgeTitle: String = "",
    val error: String? = null
)

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val obstacleRepo: ObstacleRepository,
    private val obstacleDao: ObstacleDao,
    private val mlKitAnalyzer: MlKitAnalyzer,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val scoutManager = UserScoutManager(context)

    private val _state = MutableStateFlow(
        ReportUiState(
            scoutPoints = scoutManager.getPoints(),
            scoutBadgeTitle = scoutManager.getBadge().title
        )
    )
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
            val id = UUID.randomUUID().toString()
            val entity = ObstacleEntity(
                id = id,
                type = s.selectedTags.firstOrNull() ?: "other",
                description = "Severity: ${s.severity}",
                latitude = lat,
                longitude = lon,
                floor = 0,
                imageUrl = s.photoUri.toString(),
                timestamp = System.currentTimeMillis(),
                isUploaded = false
            )

            // 1. Immediately persist locally to Room DB
            obstacleDao.insertObstacle(entity)

            // 2. Try online upload
            try {
                val obstacle = Obstacle(
                    id = id,
                    latitude = lat,
                    longitude = lon,
                    type = entity.type,
                    tags = s.selectedTags,
                    photoUrl = s.photoUri.toString(),
                    severity = s.severity,
                    reporterId = reporterId
                )
                obstacleRepo.reportObstacle(obstacle)
                obstacleDao.updateUploadStatus(id, true)
            } catch (e: Exception) {
                // If offline or upload fails, enqueue WorkManager for background retry
                UploadObstaclesWorker.enqueue(context)
            }

            val newPoints = scoutManager.addPoints(20)
            _state.value = _state.value.copy(
                isSubmitting = false,
                submitted = true,
                scoutPoints = newPoints,
                scoutBadgeTitle = scoutManager.getBadge().title
            )
        }
    }
}
