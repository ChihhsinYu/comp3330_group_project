package com.example.myapplication.voice

import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.util.GeoPoint
import com.example.myapplication.util.RouteStep
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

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

    fun onLocationUpdate(current: GeoPoint, steps: List<RouteStep>, obstacles: List<ObstacleEntity>) {
        val mode = settings.getMode()

        steps.forEachIndexed { index, step ->
            if (index in firedStepIndices) return@forEachIndexed
            val distance = distanceMeters(current, step.location)
            if (distance <= STEP_TRIGGER_RADIUS_METERS) {
                firedStepIndices.add(index)
                val event = if (index == steps.lastIndex) HapticEvent.ARRIVAL else HapticEvent.TURN_APPROACHING
                emit(mode, event, step.instruction)
            }
        }

        obstacles.forEach { obstacle ->
            if (obstacle.id in firedObstacleIds) return@forEach
            val obstaclePoint = GeoPoint(obstacle.latitude, obstacle.longitude)
            val distance = distanceMeters(current, obstaclePoint)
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

    /** Haversine distance in meters between two lat/lng points. */
    private fun distanceMeters(a: GeoPoint, b: GeoPoint): Double {
        val earthRadius = 6_371_000.0
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLng = Math.toRadians(b.longitude - a.longitude)
        val h = sin(dLat / 2) * sin(dLat / 2) +
                cos(lat1) * cos(lat2) * sin(dLng / 2) * sin(dLng / 2)
        return 2 * earthRadius * atan2(sqrt(h), sqrt(1 - h))
    }

    companion object {
        private const val STEP_TRIGGER_RADIUS_METERS = 15.0
        private const val OBSTACLE_WARNING_RADIUS_METERS = 20.0
    }
}