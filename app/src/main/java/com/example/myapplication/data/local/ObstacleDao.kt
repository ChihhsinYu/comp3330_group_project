package com.example.myapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ObstacleDao {

    @Query("SELECT * FROM obstacles")
    fun getAllObstacles(): Flow<List<ObstacleEntity>>

    @Query("SELECT * FROM obstacles WHERE isUploaded = 0")
    suspend fun getPendingUploads(): List<ObstacleEntity>

    @Query("SELECT * FROM obstacles WHERE floor = :floor")
    fun getObstaclesByFloor(floor: Int): Flow<List<ObstacleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObstacle(obstacle: ObstacleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(obstacles: List<ObstacleEntity>)

    @Query("DELETE FROM obstacles WHERE id = :obstacleId")
    suspend fun deleteObstacleById(obstacleId: String)

    @Query("UPDATE obstacles SET isUploaded = :isUploaded WHERE id = :id")
    suspend fun updateUploadStatus(id: String, isUploaded: Boolean)
}
