package com.example.myapplication.auth

data class AccessibilityPreferences(
    val visionImpaired: Boolean = false,
    val hearingImpaired: Boolean = false,
    val mobilityImpaired: Boolean = false,
    val elderly: Boolean = false
)
