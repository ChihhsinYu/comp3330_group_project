package com.example.myapplication.voice

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

enum class HapticEvent {
    TURN_APPROACHING,
    ARRIVAL,
    OBSTACLE_NEARBY
}

/**
 * Plays one distinct vibration waveform per [HapticEvent].
 * minSdk is 26, so VibrationEffect is always available; VibratorManager only exists from API 31.
 */
class HapticManager(context: Context) {

    private val vibrator: Vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.applicationContext
                .getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.applicationContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

    fun play(event: HapticEvent) {
        if (!vibrator.hasVibrator()) return
        vibrator.vibrate(effectFor(event))
    }

    private fun effectFor(event: HapticEvent): VibrationEffect = when (event) {
        // Single short pulse: a turn is coming up soon.
        HapticEvent.TURN_APPROACHING ->
            VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE)

        // Two quick pulses: you've arrived at the destination/waypoint.
        HapticEvent.ARRIVAL ->
            VibrationEffect.createWaveform(longArrayOf(0, 120, 100, 120), -1)

        // Three sharp pulses: an obstacle pin is nearby, needs more attention.
        HapticEvent.OBSTACLE_NEARBY ->
            VibrationEffect.createWaveform(longArrayOf(0, 80, 80, 80, 80, 80), -1)
    }
}
