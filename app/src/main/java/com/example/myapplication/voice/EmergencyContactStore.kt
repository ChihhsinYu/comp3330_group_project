package com.example.myapplication.voice

import android.content.Context
import android.content.SharedPreferences

/**
 * Persists the emergency contact the SOS button will text (the "selected" contact,
 * whatever is currently typed into the field), plus a separate list of saved contacts
 * the user can pick from again later. A plain delimited string rather than Room/Gson —
 * this is a handful of short phone numbers, not data that needs a database.
 */
class EmergencyContactStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSelectedContact(): String = prefs.getString(KEY_SELECTED, "") ?: ""

    fun setSelectedContact(phoneNumber: String) {
        prefs.edit().putString(KEY_SELECTED, phoneNumber).apply()
    }

    fun getSavedContacts(): List<String> {
        val raw = prefs.getString(KEY_SAVED, "") ?: ""
        return if (raw.isBlank()) emptyList() else raw.split(DELIMITER).filter { it.isNotBlank() }
    }

    /** Adds [phoneNumber] to the saved list if it isn't blank and isn't already saved. */
    fun addContact(phoneNumber: String) {
        val trimmed = phoneNumber.trim()
        if (trimmed.isBlank()) return
        val current = getSavedContacts()
        if (trimmed in current) return
        saveList(current + trimmed)
    }

    fun removeContact(phoneNumber: String) {
        saveList(getSavedContacts() - phoneNumber)
    }

    private fun saveList(contacts: List<String>) {
        prefs.edit().putString(KEY_SAVED, contacts.joinToString(DELIMITER)).apply()
    }

    companion object {
        private const val PREFS_NAME = "navease_sos_prefs"
        private const val KEY_SELECTED = "selected_contact"
        private const val KEY_SAVED = "saved_contacts"
        private const val DELIMITER = "|||"
    }
}
