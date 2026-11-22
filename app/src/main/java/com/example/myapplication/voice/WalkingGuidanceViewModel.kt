package com.example.myapplication.voice

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.util.RouteStep
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

@HiltViewModel
class WalkingGuidanceViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val voiceGuidanceManager = VoiceGuidanceManager(appContext)
    private val hapticManager = HapticManager(appContext)
    private val alertModeSettings = AlertModeSettings(appContext)
    private val locationTracker = LocationTracker(appContext)
    private val controller = WalkingGuideController(
        appContext,
        voiceGuidanceManager,
        hapticManager,
        alertModeSettings
    )

    suspend fun runGuidance(
        steps: StateFlow<List<RouteStep>>,
        obstacles: StateFlow<List<ObstacleEntity>>
    ) {
        combine(
            locationTracker.observeLocationUpdates(appContext),
            steps,
            obstacles
        ) { location, stepList, obstacleList -> Triple(location, stepList, obstacleList) }
            .collect { (location, stepList, obstacleList) ->
                controller.onLocationUpdate(location, stepList, obstacleList)
            }
    }

    fun resetGuidance() {
        controller.reset()
    }

    override fun onCleared() {
        super.onCleared()
        voiceGuidanceManager.shutdown()
    }
}
