package com.example.myapplication.voice

import android.content.Context
import android.content.SharedPreferences

/** Persists the user's chosen alert mode (voice / vibration / both). */
class AlertModeSettings(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getMode(): AlertMode {
        val name = prefs.getString(KEY_MODE, AlertMode.BOTH.name) ?: AlertMode.BOTH.name
        return runCatching { AlertMode.valueOf(name) }.getOrDefault(AlertMode.BOTH)
    }

    fun setMode(mode: AlertMode) {
        prefs.edit().putString(KEY_MODE, mode.name).apply()
    }

    companion object {
        private const val PREFS_NAME = "navease_alert_prefs"
        private const val KEY_MODE = "alert_mode"
    }
}
