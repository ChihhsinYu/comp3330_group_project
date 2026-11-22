package com.example.myapplication.voice

import android.content.Context
import com.example.myapplication.R
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.util.GeoPoint
import com.example.myapplication.util.LocaleHelper
import com.example.myapplication.util.RouteStep
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class WalkingGuideController(
    private val appContext: Context,
    private val voice: VoiceGuidanceManager,
    private val haptics: HapticManager,
    private val settings: AlertModeSettings
) {

    private val firedStepIndices = mutableSetOf<Int>()
    private val firedObstacleIds = mutableSetOf<String>()

    fun onLocationUpdate(current: GeoPoint, steps: List<RouteStep>, obstacles: List<ObstacleEntity>) {
        val mode = settings.getMode()
        val isCantonese = LocaleHelper.getLanguage(appContext) == "zh"
        val resCtx = LocaleHelper.setLocale(appContext, if (isCantonese) "zh" else "en")

        steps.forEachIndexed { index, step ->
            if (index in firedStepIndices) return@forEachIndexed
            val distance = distanceMeters(current, step.location)
            if (distance <= STEP_TRIGGER_RADIUS_METERS) {
                firedStepIndices.add(index)
                val event = if (index == steps.lastIndex) HapticEvent.ARRIVAL else HapticEvent.TURN_APPROACHING
                val spokenText = localizeInstruction(resCtx, step.instruction, isCantonese)
                emit(mode, event, spokenText)
            }
        }

        obstacles.forEach { obstacle ->
            if (obstacle.id in firedObstacleIds) return@forEach
            val obstaclePoint = GeoPoint(obstacle.latitude, obstacle.longitude)
            val distance = distanceMeters(current, obstaclePoint)
            if (distance <= OBSTACLE_WARNING_RADIUS_METERS) {
                firedObstacleIds.add(obstacle.id)
                val localizedType = localizeObstacleType(resCtx, obstacle.type)
                val warningText = resCtx.getString(R.string.voice_obstacle_ahead, localizedType)
                emit(mode, HapticEvent.OBSTACLE_NEARBY, warningText)
            }
        }
    }

    private fun localizeInstruction(resCtx: Context, raw: String, isCantonese: Boolean): String {
        if (!isCantonese) return raw
        if (raw.any { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN }) {
            return raw
        }
        val lower = raw.lowercase()
        val metersMatch = Regex("(\\d+)\\s*(m|meters|meter)").find(lower)
        val metersSuffix = metersMatch?.groupValues?.get(1)?.toIntOrNull()?.let {
            "，" + resCtx.getString(R.string.nav_proceed_for, it)
        } ?: ""

        return when {
            "arrived" in lower || ("destination" in lower && "head" !in lower) ->
                resCtx.getString(R.string.nav_arrived)
            "turn right" in lower || "right" in lower ->
                resCtx.getString(R.string.nav_turn_right) + metersSuffix
            "turn left" in lower || "left" in lower ->
                resCtx.getString(R.string.nav_turn_left) + metersSuffix
            "straight" in lower || "continue" in lower ->
                resCtx.getString(R.string.nav_continue_straight) + metersSuffix
            "head" in lower ->
                resCtx.getString(R.string.nav_head_towards) + metersSuffix
            else -> raw
        }
    }

    private fun localizeObstacleType(resCtx: Context, type: String): String {
        return when (type.lowercase().trim()) {
            "stairs", "step", "steps" -> resCtx.getString(R.string.tag_stairs)
            "construction", "roadwork" -> resCtx.getString(R.string.tag_construction)
            "narrow_path", "narrow path" -> resCtx.getString(R.string.tag_narrow_path)
            "steep_slope", "steep slope", "ramp" -> resCtx.getString(R.string.tag_steep_slope)
            "uneven_ground", "uneven ground" -> resCtx.getString(R.string.tag_uneven_ground)
            else -> type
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
