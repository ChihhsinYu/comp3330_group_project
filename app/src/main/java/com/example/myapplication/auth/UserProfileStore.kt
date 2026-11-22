package com.example.myapplication.auth

import android.content.Context
import android.content.SharedPreferences

/** Persists onboarding state: guest vs. signed-in, and the chosen accessibility demographic. */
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

    fun getDemographic(): Demographic {
        val name = prefs.getString(KEY_DEMOGRAPHIC, Demographic.NONE.name) ?: Demographic.NONE.name
        return runCatching { Demographic.valueOf(name) }.getOrDefault(Demographic.NONE)
    }

    fun setDemographic(demographic: Demographic) {
        prefs.edit().putString(KEY_DEMOGRAPHIC, demographic.name).apply()
    }

    companion object {
        private const val PREFS_NAME = "navease_user_profile_prefs"
        private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        private const val KEY_IS_GUEST = "is_guest"
        private const val KEY_DEMOGRAPHIC = "demographic"
    }
}
