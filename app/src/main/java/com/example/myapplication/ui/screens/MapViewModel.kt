package com.example.myapplication.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.ObstacleDao
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.data.repository.ObstacleRepository
import com.example.myapplication.util.RouteStep
import com.example.myapplication.util.RoutingEngine
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val obstacleDao: ObstacleDao,
    private val obstacleRepo: ObstacleRepository,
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

    private var activeOrigin: LatLng? = null
    private var activeDestination: LatLng? = null
    private var activeRawPoints: List<LatLng> = emptyList()

    init {
        // Dynamic automatic rerouting whenever Room DB obstacle pins update
        obstacles.onEach { updatedObstacles ->
            val origin = activeOrigin
            val dest = activeDestination
            if (origin != null && dest != null && activeRawPoints.isNotEmpty()) {
                val safeRoute = routingEngine.calculateStepFreeRoute(
                    origin = origin,
                    destination = dest,
                    rawRoutePoints = activeRawPoints,
                    obstacles = updatedObstacles
                )
                _routePoints.value = safeRoute
                _routeSteps.value = routingEngine.generateTurnByTurnSteps(context, safeRoute)
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Records or updates an obstacle pin directly into the Room database.
     */
    fun addObstaclePin(latLng: LatLng, id: String = UUID.randomUUID().toString()) {
        viewModelScope.launch {
            val newObstacle = ObstacleEntity(
                id = id,
                type = "User Recorded Obstacle",
                description = "Reported on Map",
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
     * Syncs remote obstacles from Firestore in the specified bounding box into Room DB.
     */
    fun syncRemoteObstacles(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double) {
        viewModelScope.launch {
            obstacleRepo.syncRemoteObstaclesToRoom(
                obstacleDao = obstacleDao,
                minLat = minLat,
                maxLat = maxLat,
                minLng = minLng,
                maxLng = maxLng
            )
        }
    }

    /**
     * Executes the step-free routing algorithm and generates localized turn-by-turn instructions.
     */
    fun recalculateRoute(origin: LatLng, destination: LatLng, rawPoints: List<LatLng>) {
        activeOrigin = origin
        activeDestination = destination
        activeRawPoints = rawPoints

        viewModelScope.launch {
            val safeRoute = routingEngine.calculateStepFreeRoute(
                origin = origin,
                destination = destination,
                rawRoutePoints = rawPoints,
                obstacles = obstacles.value
            )
            _routePoints.value = safeRoute

            // Generate localized turn-by-turn steps (Cantonese / English) for walking guidance
            val steps = routingEngine.generateTurnByTurnSteps(context, safeRoute)
            _routeSteps.value = steps
        }
    }
}
