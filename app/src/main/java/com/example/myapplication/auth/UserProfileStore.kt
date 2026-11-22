package com.example.myapplication.auth

import android.content.Context
import android.content.SharedPreferences

/** Persists onboarding state: guest vs. signed-in, and the chosen accessibility preferences. */
class UserProfileStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isOnboardingComplete(): Boolean = prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false)

    fun setOnboardingComplete(complete: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETE, complete).apply()
    }

    fun isGuest(): Boolean = prefs.getBoolean(KEY_IS_GUEST, false)

    fun setGuest(guest: Boolean) {
        prefs.edit().putBoolean(KEY_IS_GUEST, guest).apply()
    }

    fun getPreferences(): AccessibilityPreferences = AccessibilityPreferences(
        visionImpaired = prefs.getBoolean(KEY_VISION, false),
        hearingImpaired = prefs.getBoolean(KEY_HEARING, false),
        mobilityImpaired = prefs.getBoolean(KEY_MOBILITY, false),
        elderly = prefs.getBoolean(KEY_ELDERLY, false)
    )

    fun setPreferences(preferences: AccessibilityPreferences) {
        prefs.edit()
            .putBoolean(KEY_VISION, preferences.visionImpaired)
            .putBoolean(KEY_HEARING, preferences.hearingImpaired)
            .putBoolean(KEY_MOBILITY, preferences.mobilityImpaired)
            .putBoolean(KEY_ELDERLY, preferences.elderly)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "navease_user_profile_prefs"
        private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        private const val KEY_IS_GUEST = "is_guest"
        private const val KEY_VISION = "pref_vision_impaired"
        private const val KEY_HEARING = "pref_hearing_impaired"
        private const val KEY_MOBILITY = "pref_mobility_impaired"
        private const val KEY_ELDERLY = "pref_elderly"
    }
}
