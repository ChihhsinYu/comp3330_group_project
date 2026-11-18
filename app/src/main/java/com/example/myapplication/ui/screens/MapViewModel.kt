package com.example.myapplication.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.data.model.Obstacle
import com.example.myapplication.data.repository.ObstacleRepository
import com.example.myapplication.util.GeoPoint
import com.example.myapplication.util.HkPlace
import com.example.myapplication.util.HongKongLocationSearchEngine
import com.example.myapplication.util.RouteStep
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class MapUiState(
    val searchQuery: String = "",
    val searchResults: List<HkPlace> = HongKongLocationSearchEngine.hkPlaces,
    val selectedPlace: HkPlace? = null,
    val routePoints: List<GeoPoint> = emptyList(),
    val activeTagFilter: String? = null,
    val isRerouting: Boolean = false
)

@HiltViewModel
class MapViewModel @Inject constructor(
    private val obstacleRepo: ObstacleRepository
) : ViewModel() {

    private val _obstacles = MutableStateFlow<List<ObstacleEntity>>(emptyList())
    val obstacles: StateFlow<List<ObstacleEntity>> = _obstacles.asStateFlow()

    private val _routePoints = MutableStateFlow<List<GeoPoint>>(emptyList())
    val routePoints: StateFlow<List<GeoPoint>> = _routePoints.asStateFlow()

    private val _routeSteps = MutableStateFlow<List<RouteStep>>(emptyList())
    val routeSteps: StateFlow<List<RouteStep>> = _routeSteps.asStateFlow()

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        loadHongKongObstacles()
    }

    fun loadHongKongObstacles() {
        viewModelScope.launch {
            val remoteList = obstacleRepo.fetchObstaclesInBoundingBox(
                minLat = 22.15,
                maxLat = 22.56,
                minLng = 113.83,
                maxLng = 114.41
            )
            _obstacles.value = remoteList.map { remote ->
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
        }
    }

    fun onSearchQueryChanged(query: String) {
        val results = HongKongLocationSearchEngine.searchPlaces(query)
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                searchResults = results
            )
        }
    }

    fun selectPlace(place: HkPlace) {
        val startPoint = GeoPoint(22.2819, 114.1581) // Central MTR Station
        val endPoint = GeoPoint(place.location.latitude, place.location.longitude)
        val midPoint = GeoPoint(
            (startPoint.latitude + endPoint.latitude) / 2.0,
            (startPoint.longitude + endPoint.longitude) / 2.0
        )
        val points = listOf(startPoint, midPoint, endPoint)

        _routePoints.value = points
        _routeSteps.value = listOf(
            RouteStep(
                instruction = "Start step-free navigation from Central MTR to ${place.nameEn}.",
                location = startPoint,
                distanceMeters = 40.0,
                isStepFree = true
            ),
            RouteStep(
                instruction = "Accessibility info: ${place.accessibilityNoteEn}",
                location = midPoint,
                distanceMeters = 40.0,
                isStepFree = true
            ),
            RouteStep(
                instruction = "Arrived at ${place.nameEn}.",
                location = endPoint,
                distanceMeters = 0.0,
                isStepFree = true
            )
        )
        _uiState.update { state ->
            state.copy(
                selectedPlace = place,
                searchQuery = place.nameEn,
                routePoints = points
            )
        }
    }

    fun addObstaclePin(point: GeoPoint, type: String = "construction", description: String? = null) {
        addObstacle(point, type, description)
    }

    fun addObstacle(point: GeoPoint, type: String = "construction", description: String? = null) {
        val now = System.currentTimeMillis()
        val tempId = UUID.randomUUID().toString()

        val newEntity = ObstacleEntity(
            id = tempId,
            type = type,
            description = description ?: "Reported via long-press on Map",
            latitude = point.latitude,
            longitude = point.longitude,
            floor = 0,
            imageUrl = null,
            timestamp = now,
            isUploaded = false
        )
        _obstacles.update { it + newEntity }

        viewModelScope.launch {
            runCatching {
                obstacleRepo.reportObstacle(
                    Obstacle(
                        id = tempId,
                        type = type,
                        latitude = point.latitude,
                        longitude = point.longitude,
                        timestamp = now
                    )
                )
            }
        }
    }

    fun removeObstacle(id: String) {
        _obstacles.update { list -> list.filterNot { it.id == id } }
    }

    fun filterByTag(tag: String?) {
        _uiState.update { it.copy(activeTagFilter = tag) }
    }

    fun recalculateRoute() {
        _uiState.update { it.copy(isRerouting = true) }
        val destination = _uiState.value.selectedPlace
        if (destination != null) {
            selectPlace(destination)
        }
        _uiState.update { it.copy(isRerouting = false) }
    }
}