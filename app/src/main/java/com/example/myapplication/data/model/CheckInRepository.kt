package com.example.myapplication.data.repository

import com.example.myapplication.data.model.CheckIn
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class CheckInSummary(
    val count: Int = 0,
    val entranceOk: Boolean = false,
    val bathroomOk: Boolean = false,
    val liftOk: Boolean = false,
    val latestTimestamp: Long = 0L
)

@Singleton
class CheckInRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("checkIns")

    suspend fun submitCheckIn(checkIn: CheckIn): String {
        val doc = collection.document()
        val toSave = checkIn.copy(id = doc.id)
        var lastError: Exception? = null
        repeat(3) { attempt ->
            try {
                doc.set(toSave).await()
                return doc.id
            } catch (e: Exception) {
                lastError = e
                kotlinx.coroutines.delay(500L * (attempt + 1))
            }
        }
        throw lastError ?: IllegalStateException("Check-in upload failed after retries")
    }

    suspend fun getSummary(placeName: String): CheckInSummary {
        val docs = collection.whereEqualTo("placeName", placeName)
            .get().await()
            .documents
            .mapNotNull { it.toObject(CheckIn::class.java) }

        if (docs.isEmpty()) return CheckInSummary()

        return CheckInSummary(
            count = docs.size,
            entranceOk = docs.count { it.accessibleEntrance } * 2 >= docs.size,
            bathroomOk = docs.count { it.accessibleBathroom } * 2 >= docs.size,
            liftOk = docs.count { it.liftAvailable } * 2 >= docs.size,
            latestTimestamp = docs.maxOfOrNull { it.timestamp } ?: 0L
        )
    }
}