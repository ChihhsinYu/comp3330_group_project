package com.example.myapplication.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ObstacleEntity
import com.example.myapplication.data.local.dao.ObstacleDao
import com.example.myapplication.util.RoutingEngine
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class MapViewModel(
    private val obstacleDao: ObstacleDao,
    private val routingEngine: RoutingEngine
) : ViewModel() {

    private val _obstacles = MutableStateFlow<List<ObstacleEntity>>(emptyList())
    val obstacles: StateFlow<List<ObstacleEntity>> = _obstacles.asStateFlow()

    private val _routePoints = MutableStateFlow<List<LatLng>>(emptyList())
    val routePoints: StateFlow<List<LatLng>> = _routePoints.asStateFlow()

    init {
        loadObstacles()
    }

    private fun loadObstacles() {
        viewModelScope.launch {
            _obstacles.value = obstacleDao.getAllObstacles()
        }
    }

    /**
     * Records an obstacle pin directly into the database and refreshes map markers.
     */
    fun addObstaclePin(latLng: LatLng) {
        viewModelScope.launch {
            val newObstacle = ObstacleEntity(
                id = UUID.randomUUID().toString(),
                type = "User Recorded Obstacle",
                description = "Reported via long-press on Map",
                latitude = latLng.latitude,
                longitude = latLng.longitude,
                floor = 0,
                imageUrl = null,
                timestamp = System.currentTimeMillis(),
                isUploaded = false
            )
            obstacleDao.insertObstacle(newObstacle)
            loadObstacles() // Refresh map markers instantly
        }
    }

    /**
     * Executes the step-free routing algorithm to filter raw routes around obstacles.
     */
    fun recalculateRoute(origin: LatLng, destination: LatLng, rawPoints: List<LatLng>) {
        viewModelScope.launch {
            val safeRoute = routingEngine.calculateStepFreeRoute(
                origin = origin,
                destination = destination,
                rawRoutePoints = rawPoints,
                obstacles = _obstacles.value
            )
            _routePoints.value = safeRoute
        }
    }
}
