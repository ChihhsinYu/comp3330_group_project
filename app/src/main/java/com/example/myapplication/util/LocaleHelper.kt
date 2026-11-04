package com.example.myapplication.util

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

object LocaleHelper {

    private const val SELECTED_LANGUAGE = "Locale.Helper.Selected.Language"

    // Retrieve current language setting, defaulting to English ("en")
    fun getLanguage(context: Context): String {
        return getPersistedData(context, "en")
    }

    // Applies language change globally
    fun setLocale(context: Context, language: String): Context {
        persist(context, language)

        val locale = if (language == "zh") Locale.TRADITIONAL_CHINESE else Locale("en")
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)

        return context.createConfigurationContext(config)
    }

    private fun getPersistedData(context: Context, defaultLanguage: String): String {
        val preferences: SharedPreferences =
            context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        return preferences.getString(SELECTED_LANGUAGE, defaultLanguage) ?: defaultLanguage
    }

    private fun persist(context: Context, language: String) {
        val preferences: SharedPreferences =
            context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        preferences.edit().putString(SELECTED_LANGUAGE, language).apply()
    }
}
