package com.example.myapplication.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.ObstacleDao
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.util.RouteStep
import com.example.myapplication.util.RoutingEngine
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val obstacleDao: ObstacleDao,
    private val routingEngine: RoutingEngine
) : ViewModel() {

    // Automatically observes Room database updates in real time
    val obstacles: StateFlow<List<ObstacleEntity>> = obstacleDao.getAllObstacles()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _routePoints = MutableStateFlow<List<LatLng>>(emptyList())
    val routePoints: StateFlow<List<LatLng>> = _routePoints.asStateFlow()

    // Turn-by-turn navigation steps for walking guidance
    private val _routeSteps = MutableStateFlow<List<RouteStep>>(emptyList())
    val routeSteps: StateFlow<List<RouteStep>> = _routeSteps.asStateFlow()

    /**
     * Records an obstacle pin directly into the Room database.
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
        }
    }

    /**
     * Executes the step-free routing algorithm and generates turn-by-turn instructions.
     */
    fun recalculateRoute(origin: LatLng, destination: LatLng, rawPoints: List<LatLng>) {
        viewModelScope.launch {
            val safeRoute = routingEngine.calculateStepFreeRoute(
                origin = origin,
                destination = destination,
                rawRoutePoints = rawPoints,
                obstacles = obstacles.value
            )
            _routePoints.value = safeRoute

            // Generate turn-by-turn steps for Navya's walking guidance module
            val steps = routingEngine.generateTurnByTurnSteps(safeRoute)
            _routeSteps.value = steps
        }
    }
}
