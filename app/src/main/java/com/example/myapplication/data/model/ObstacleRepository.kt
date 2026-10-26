package com.example.myapplication.data.model

import com.example.myapplication.data.model.ObstacleRepository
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
        val doc = collection.document()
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
}
data class CheckInSummary(
    val count: Int = 0,
    val entranceOk: Boolean = false,
    val bathroomOk: Boolean = false,
    val liftOk: Boolean = false,
    val latestTimestamp: Long = 0L
)