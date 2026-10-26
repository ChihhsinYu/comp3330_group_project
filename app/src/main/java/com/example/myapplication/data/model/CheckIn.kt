package com.example.myapplication.data.model

import com.google.firebase.firestore.DocumentId

data class CheckIn(
    @DocumentId val id: String = "",
    val placeName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accessibleEntrance: Boolean = false,
    val accessibleBathroom: Boolean = false,
    val liftAvailable: Boolean = false,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String = ""
)