package com.example.myapplication.util

import com.google.android.gms.maps.model.LatLng

/**
 * Data model for turn-by-turn navigation steps passed to walking guidance.
 */
data class RouteStep(
    val instruction: String,       // e.g., "Turn left onto Nathan Road in 50 meters"
    val location: LatLng,          // Coordinate where this maneuver occurs
    val distanceMeters: Double,    // Distance to the next maneuver
    val isStepFree: Boolean = true // Flag indicating obstacle-free segment
)
