package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "obstacles")
data class ObstacleEntity(
    @PrimaryKey
    val id: String,
    val type: String,
    val description: String?,
    val latitude: Double,
    val longitude: Double,
    val floor: Int,
    val imageUrl: String?,
    val timestamp: Long,
    val isUploaded: Boolean
)