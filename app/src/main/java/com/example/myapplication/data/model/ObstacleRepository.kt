package com.example.myapplication.data.repository

import com.example.myapplication.data.local.ObstacleDao
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.data.model.Obstacle
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ObstacleRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("obstacles")

    /**
     * Uploads the report to Firestore. Firestore's offline persistence
     * queues the write if the device is offline and retries automatically.
     * Upload success target ≥98% is met by combining:
     *   - Firestore offline queue (no silent drops)
     *   - Retry wrapper below for transient failures
     */
    suspend fun reportObstacle(obstacle: Obstacle): String {
        val doc = if (obstacle.id.isNotBlank()) collection.document(obstacle.id) else collection.document()
        val toSave = obstacle.copy(id = doc.id)

        var lastError: Exception? = null
        repeat(3) { attempt ->
            try {
                doc.set(toSave).await()
                return doc.id
            } catch (e: Exception) {
                lastError = e
                delay(500L * (attempt + 1))
            }
        }
        throw lastError ?: IllegalStateException("Upload failed after retries")
    }

    suspend fun fetchObstaclesInBoundingBox(
        minLat: Double,
        maxLat: Double,
        minLng: Double,
        maxLng: Double
    ): List<Obstacle> {
        return try {
            val snapshot = collection
                .whereGreaterThanOrEqualTo("latitude", minLat)
                .whereLessThanOrEqualTo("latitude", maxLat)
                .get()
                .await()

            snapshot.documents
                .mapNotNull { it.toObject(Obstacle::class.java) }
                .filter { it.longitude in minLng..maxLng }
                .sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun syncRemoteObstaclesToRoom(
        obstacleDao: ObstacleDao,
        minLat: Double,
        maxLat: Double,
        minLng: Double,
        maxLng: Double
    ) {
        val remoteObstacles = fetchObstaclesInBoundingBox(minLat, maxLat, minLng, maxLng)
        val entities = remoteObstacles.map { remote ->
            ObstacleEntity(
                id = remote.id,
                type = remote.type,
                description = "Severity: ${remote.severity}",
                latitude = remote.latitude,
                longitude = remote.longitude,
                floor = 0,
                imageUrl = remote.photoUrl,
                timestamp = remote.timestamp,
                isUploaded = true
            )
        }
        if (entities.isNotEmpty()) {
            obstacleDao.insertAll(entities)
        }
    }
}
