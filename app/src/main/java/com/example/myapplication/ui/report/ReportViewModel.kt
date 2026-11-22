package com.example.myapplication.ui.report

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.R
import com.example.myapplication.data.local.ObstacleDao
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.data.model.Obstacle
import com.example.myapplication.data.repository.ObstacleRepository
import com.example.myapplication.data.sync.UploadObstaclesWorker
import com.example.myapplication.domain.TagSuggestionEngine
import com.example.myapplication.domain.UserScoutManager
import com.example.myapplication.ml.MlKitAnalyzer
import com.example.myapplication.util.LocaleHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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
    private val scoutManager: UserScoutManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private fun localizedContext(): Context =
        LocaleHelper.setLocale(context, LocaleHelper.getLanguage(context))

    private val _state = MutableStateFlow(
        ReportUiState(
            scoutPoints = scoutManager.getPoints(),
            scoutBadgeTitle = scoutManager.getBadge().title
        )
    )
    val state: StateFlow<ReportUiState> = _state

    fun onPhotoSelected(uri: Uri) {
        _state.value = _state.value.copy(
            photoUri = uri,
            isAnalyzing = true,
            error = null,
            submitted = false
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
                val resCtx = localizedContext()
                _state.value = _state.value.copy(
                    isAnalyzing = false,
                    error = resCtx.getString(R.string.report_error_analysis, e.message ?: "")
                )
            }
        }
    }

    fun retakePhoto() {
        _state.value = _state.value.copy(
            photoUri = null,
            suggestedTags = emptyList(),
            selectedTags = emptyList(),
            isAnalyzing = false,
            isSubmitting = false,
            submitted = false,
            error = null
        )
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
        val resCtx = localizedContext()
        if (s.photoUri == null) {
            _state.value = s.copy(error = resCtx.getString(R.string.report_error_no_photo))
            return
        }
        if (s.isSubmitting) return

        _state.value = s.copy(isSubmitting = true, error = null)
        viewModelScope.launch {
            try {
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

                withContext(Dispatchers.IO) {
                    obstacleDao.insertObstacle(entity)
                }

                withTimeoutOrNull(3000L) {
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
                        withContext(Dispatchers.IO) {
                            obstacleDao.updateUploadStatus(id, true)
                        }
                    } catch (_: Exception) {
                        // Upload failed, offline, or timed out -- the entity is already in
                        // Room with isUploaded = false, so queue a WorkManager job to retry
                        // once connectivity returns rather than losing the report silently.
                        UploadObstaclesWorker.enqueue(context)
                    }
                }

                val updatedPoints = scoutManager.addPoints(20)
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    submitted = true,
                    scoutPoints = updatedPoints,
                    scoutBadgeTitle = scoutManager.getBadge().title
                )
            } catch (t: Throwable) {
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    error = t.message ?: "Failed to save obstacle report"
                )
            }
        }
    }
}
