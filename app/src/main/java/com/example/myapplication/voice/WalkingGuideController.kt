package com.example.myapplication.voice

import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.util.RouteStep
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.SphericalUtil

/**
 * Ties live location to route steps and obstacle pins: fires voice narration and/or
 * haptic pulses as the user nears the next step or a reported obstacle, respecting
 * the user's chosen [AlertMode]. Each step/obstacle only fires once per walk.
 *
 * RouteStep.isStepFree isn't consumed here yet — current scope is narration + alerts,
 * not a separate "non-step-free segment" warning.
 */
class WalkingGuideController(
    private val voice: VoiceGuidanceManager,
    private val haptics: HapticManager,
    private val settings: AlertModeSettings
) {

    private val firedStepIndices = mutableSetOf<Int>()
    private val firedObstacleIds = mutableSetOf<String>()

    fun onLocationUpdate(current: LatLng, steps: List<RouteStep>, obstacles: List<ObstacleEntity>) {
        val mode = settings.getMode()

        steps.forEachIndexed { index, step ->
            if (index in firedStepIndices) return@forEachIndexed
            val distance = SphericalUtil.computeDistanceBetween(current, step.location)
            if (distance <= STEP_TRIGGER_RADIUS_METERS) {
                firedStepIndices.add(index)
                val event = if (index == steps.lastIndex) HapticEvent.ARRIVAL else HapticEvent.TURN_APPROACHING
                emit(mode, event, step.instruction)
            }
        }

        obstacles.forEach { obstacle ->
            if (obstacle.id in firedObstacleIds) return@forEach
            val obstacleLatLng = LatLng(obstacle.latitude, obstacle.longitude)
            val distance = SphericalUtil.computeDistanceBetween(current, obstacleLatLng)
            if (distance <= OBSTACLE_WARNING_RADIUS_METERS) {
                firedObstacleIds.add(obstacle.id)
                emit(mode, HapticEvent.OBSTACLE_NEARBY, "Obstacle ahead: ${obstacle.type}")
            }
        }
    }

    /** Call when a new walk starts (e.g. after rerouting) so steps/obstacles can alert again. */
    fun reset() {
        firedStepIndices.clear()
        firedObstacleIds.clear()
    }

    private fun emit(mode: AlertMode, event: HapticEvent, message: String) {
        if (mode == AlertMode.VOICE_ONLY || mode == AlertMode.BOTH) voice.speak(message)
        if (mode == AlertMode.VIBRATION_ONLY || mode == AlertMode.BOTH) haptics.play(event)
    }

    companion object {
        private const val STEP_TRIGGER_RADIUS_METERS = 15.0
        private const val OBSTACLE_WARNING_RADIUS_METERS = 20.0
    }
}
