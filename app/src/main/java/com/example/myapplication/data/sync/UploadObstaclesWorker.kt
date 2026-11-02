package com.example.myapplication.data.sync

import android.content.Context
import androidx.room.Room
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.model.Obstacle
import com.example.myapplication.data.repository.ObstacleRepository
import com.google.firebase.firestore.FirebaseFirestore

class UploadObstaclesWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "navease.db"
        ).build()

        val dao = db.obstacleDao()
        val repo = ObstacleRepository(FirebaseFirestore.getInstance())

        val pending = dao.getPendingUploads()
        if (pending.isEmpty()) return Result.success()

        var hasFailure = false
        for (entity in pending) {
            try {
                val obstacle = Obstacle(
                    id = entity.id,
                    latitude = entity.latitude,
                    longitude = entity.longitude,
                    type = entity.type,
                    photoUrl = entity.imageUrl ?: "",
                    timestamp = entity.timestamp
                )
                repo.reportObstacle(obstacle)
                dao.updateUploadStatus(entity.id, true)
            } catch (e: Exception) {
                hasFailure = true
            }
        }

        return if (hasFailure) Result.retry() else Result.success()
    }

    companion object {
        fun enqueue(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<UploadObstaclesWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
