package com.example.myapplication.data.model

import com.google.firebase.firestore.DocumentId

data class Obstacle(
    @DocumentId val id: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val type: String = "",                    // Top-1 tag
    val tags: List<String> = emptyList(),
    val photoUrl: String = "",
    val severity: String = "blocks_route",    // or passable_with_difficulty
    val timestamp: Long = System.currentTimeMillis(),
    val reporterId: String = "",
    val verified: Boolean = false,
    val upvotes: Int = 0
)