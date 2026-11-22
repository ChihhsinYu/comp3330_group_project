package com.example.myapplication.domain

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class ScoutBadge(val title: String, val minPoints: Int) {
    EXPLORER("Accessibility Scout (Level 1)", 0),
    PATHFINDER("Pathfinder Scout (Level 2)", 50),
    CHAMPION("Accessibility Champion (Level 3)", 150)
}

@Singleton
class UserScoutManager @Inject constructor(@ApplicationContext context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("navease_scout_prefs", Context.MODE_PRIVATE)

    fun getPoints(): Int = prefs.getInt("key_points", 0)

    fun getBadge(): ScoutBadge {
        val points = getPoints()
        return when {
            points >= ScoutBadge.CHAMPION.minPoints -> ScoutBadge.CHAMPION
            points >= ScoutBadge.PATHFINDER.minPoints -> ScoutBadge.PATHFINDER
            else -> ScoutBadge.EXPLORER
        }
    }

    fun addPoints(added: Int): Int {
        val current = getPoints()
        val updated = current + added
        prefs.edit().putInt("key_points", updated).apply()
        return updated
    }
}
