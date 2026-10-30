package com.example.myapplication.voice

import android.content.Context
import android.content.SharedPreferences

/** Persists the saved emergency contact's phone number between app launches. */
class EmergencyContactStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getContact(): String = prefs.getString(KEY_CONTACT, "") ?: ""

    fun setContact(phoneNumber: String) {
        prefs.edit().putString(KEY_CONTACT, phoneNumber).apply()
    }

    companion object {
        private const val PREFS_NAME = "navease_sos_prefs"
        private const val KEY_CONTACT = "emergency_contact"
    }
}
