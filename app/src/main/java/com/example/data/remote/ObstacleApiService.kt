package com.example.data.remote

import com.example.data.local.ObstacleEntity
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ObstacleApiService {

    @GET("obstacles")
    suspend fun getLatestObstacles(): List<ObstacleEntity>

    @POST("obstacles")
    suspend fun uploadObstacle(@Body obstacle: ObstacleEntity): Response<Unit>

    @DELETE("obstacles/{id}")
    suspend fun deleteObstacle(@Path("id") obstacleId: String): Response<Unit>
}
