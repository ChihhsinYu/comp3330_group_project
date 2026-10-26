package com.example.myapplication.data.repository

import com.example.navease.data.model.CheckIn
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CheckInRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("checkIns")

    /** Same retry policy as obstacles → upload success ≥98%. */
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

    /** Aggregated venue summary used for the "3 users agree, 2h ago" badge. */
    suspend fun getSummary(placeName: String): CheckInSummary {
        val docs = collection.whereEqualTo("placeName", placeName).get().await()
            .documents.mapNotNull { it.toObject(CheckIn::class.java) }
        if (docs.isEmpty()) return CheckInSummary(0, false, false, false, 0L)

        val entranceOk = docs.count { it.accessibleEntrance } * 2 >= docs.size
        val bathroomOk = docs.count { it.accessibleBathroom } * 2 >= docs.size
        val liftOk = docs.count { it.liftAvailable } * 2 >= docs.size
        return CheckInSummary(
            count = docs.size,
            entranceOk = entranceOk,
            bathroomOk = bathroomOk,
            liftOk = liftOk,
            latestTimestamp = docs.maxOf { it.timestamp }
        )
    }
}

data class CheckInSummary(
    val count: Int,
    val entranceOk: Boolean,
    val bathroomOk: Boolean,
    val liftOk: Boolean,
    val latestTimestamp: Long
)