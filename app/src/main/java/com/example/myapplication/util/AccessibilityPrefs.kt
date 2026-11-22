package com.example.myapplication.util

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AccessibilityPrefs {
    private const val PREFS_NAME = "navease_accessibility_prefs"
    private const val KEY_ALERT_MODE = "alert_mode"       // "voice", "vibration", "both"
    private const val KEY_TTS_ENABLED = "tts_enabled"     // Boolean
    private const val KEY_TTS_RATE = "tts_rate"           // 0.75f, 1.0f, 1.35f
    private const val KEY_FONT_SCALE = "font_scale"       // 0.85f, 1.0f, 1.25f

    private val _fontScaleFlow = MutableStateFlow(1.0f)
    val fontScaleFlow: StateFlow<Float> = _fontScaleFlow.asStateFlow()

    private val _ttsEnabledFlow = MutableStateFlow(true)
    val ttsEnabledFlow: StateFlow<Boolean> = _ttsEnabledFlow.asStateFlow()

    private val _ttsRateFlow = MutableStateFlow(1.0f)
    val ttsRateFlow: StateFlow<Float> = _ttsRateFlow.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _fontScaleFlow.value = prefs.getFloat(KEY_FONT_SCALE, 1.0f)
        _ttsEnabledFlow.value = prefs.getBoolean(KEY_TTS_ENABLED, true)
        _ttsRateFlow.value = prefs.getFloat(KEY_TTS_RATE, 1.0f)
    }

    fun getAlertMode(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ALERT_MODE, "both") ?: "both"

    fun setAlertMode(context: Context, mode: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_ALERT_MODE, mode).apply()
    }

    fun isTtsEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_TTS_ENABLED, true)

    fun setTtsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_TTS_ENABLED, enabled).apply()
        _ttsEnabledFlow.value = enabled
    }

    fun getTtsRate(context: Context): Float =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getFloat(KEY_TTS_RATE, 1.0f)

    fun setTtsRate(context: Context, rate: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putFloat(KEY_TTS_RATE, rate).apply()
        _ttsRateFlow.value = rate
    }

    fun getFontScale(context: Context): Float =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getFloat(KEY_FONT_SCALE, 1.0f)

    fun setFontScale(context: Context, scale: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putFloat(KEY_FONT_SCALE, scale).apply()
        _fontScaleFlow.value = scale
    }
}
