package com.example.myapplication.ui.map

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.ObstacleDao
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.data.model.Obstacle
import com.example.myapplication.data.repository.ObstacleRepository
import com.example.myapplication.util.GeoPoint
import com.example.myapplication.util.HkPlace
import com.example.myapplication.util.HongKongLocationSearchEngine
import com.example.myapplication.util.RouteStep
import com.example.myapplication.voice.LocationTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

data class MapUiState(
    val originName: String = "Central MTR Station",
    val originLocation: GeoPoint = GeoPoint(22.2819, 114.1581),
    val originSearchQuery: String = "",
    val originSearchResults: List<HkPlace> = HongKongLocationSearchEngine.hkPlaces,
    val isLocatingUser: Boolean = false,

    val searchQuery: String = "",
    val searchResults: List<HkPlace> = HongKongLocationSearchEngine.hkPlaces,
    val selectedPlace: HkPlace? = null,

    val routePoints: List<GeoPoint> = emptyList(),
    val activeTagFilters: Set<String> = emptySet(),
    val isRerouting: Boolean = false
)

@HiltViewModel
class MapViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val obstacleRepo: ObstacleRepository,
    private val obstacleDao: ObstacleDao
) : ViewModel() {

    private val locationTracker = LocationTracker(context)

    private val _remoteObstacles = MutableStateFlow<List<ObstacleEntity>>(emptyList())

    val obstacles: StateFlow<List<ObstacleEntity>> = combine(
        obstacleDao.getAllObstacles(),
        _remoteObstacles
    ) { localList, remoteList ->
        val merged = LinkedHashMap<String, ObstacleEntity>()
        localList.forEach { merged[it.id] = it }
        remoteList.forEach { merged.putIfAbsent(it.id, it) }
        merged.values.toList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _routePoints = MutableStateFlow<List<GeoPoint>>(emptyList())
    val routePoints: StateFlow<List<GeoPoint>> = _routePoints.asStateFlow()

    private val _routeSteps = MutableStateFlow<List<RouteStep>>(emptyList())
    val routeSteps: StateFlow<List<RouteStep>> = _routeSteps.asStateFlow()

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        loadHongKongObstacles()
        recalculateRoute()
    }

    fun fetchAndSetCurrentLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocatingUser = true) }
            val currentLoc = locationTracker.getLastLocation(context)
            if (currentLoc != null) {
                _uiState.update { state ->
                    state.copy(
                        originName = "Current GPS Location",
                        originLocation = currentLoc,
                        originSearchQuery = "",
                        isLocatingUser = false
                    )
                }
                recalculateRoute()
            } else {
                _uiState.update { it.copy(isLocatingUser = false) }
            }
        }
    }

    fun loadHongKongObstacles() {
        viewModelScope.launch {
            runCatching {
                obstacleRepo.fetchObstaclesInBoundingBox(
                    minLat = 22.15,
                    maxLat = 22.56,
                    minLng = 113.83,
                    maxLng = 114.41
                )
            }.onSuccess { remoteList ->
                _remoteObstacles.value = remoteList.map { remote ->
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
    }

    fun onOriginQueryChanged(query: String) {
        val results = HongKongLocationSearchEngine.searchPlaces(query, context)
        _uiState.update { state ->
            state.copy(
                originSearchQuery = query,
                originSearchResults = results
            )
        }
    }

    fun selectOrigin(place: HkPlace) {
        _uiState.update { state ->
            state.copy(
                originName = place.nameEn,
                originLocation = place.location,
                originSearchQuery = ""
            )
        }
        recalculateRoute(_uiState.value.activeTagFilters)
    }

    fun onSearchQueryChanged(query: String) {
        val results = HongKongLocationSearchEngine.searchPlaces(query, context)
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                searchResults = results
            )
        }
    }

    fun selectPlace(place: HkPlace) {
        _uiState.update { state ->
            state.copy(
                selectedPlace = place,
                searchQuery = place.nameEn
            )
        }
        recalculateRoute(_uiState.value.activeTagFilters)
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

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                obstacleDao.insertObstacle(newEntity)
            }
            recalculateRoute(_uiState.value.activeTagFilters)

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
                withContext(Dispatchers.IO) {
                    obstacleDao.updateUploadStatus(tempId, true)
                }
            }
        }
    }

    fun removeObstacle(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                obstacleDao.deleteObstacleById(id)
            }
            _remoteObstacles.update { list -> list.filterNot { it.id == id } }
            recalculateRoute(_uiState.value.activeTagFilters)
        }
    }

    fun toggleFilterAndRecalculate(tag: String) {
        val current = _uiState.value.activeTagFilters
        val updated = if (tag in current) current - tag else current + tag
        _uiState.update { it.copy(activeTagFilters = updated) }
        recalculateRoute(updated)
    }

    fun recalculateRoute(filters: Set<String> = _uiState.value.activeTagFilters) {
        _uiState.update { it.copy(isRerouting = true, activeTagFilters = filters) }

        val startPoint = _uiState.value.originLocation
        val destination = _uiState.value.selectedPlace
        val endPoint = if (destination != null) {
            GeoPoint(destination.location.latitude, destination.location.longitude)
        } else {
            GeoPoint(22.2855, 114.1588) // Fallback: IFC Mall
        }

        var latOffset = 0.0
        var lngOffset = 0.0
        if ("stairs" in filters) {
            latOffset += 0.00030
            lngOffset -= 0.00025
        }
        if ("ramp" in filters || "wheelchair_access" in filters) {
            latOffset -= 0.00035
            lngOffset += 0.00030
        }
        if ("elevator" in filters) {
            latOffset += 0.00045
            lngOffset += 0.00020
        }
        if ("construction" in filters || obstacles.value.isNotEmpty()) {
            latOffset += 0.00015
        }

        val midPoint = GeoPoint(
            (startPoint.latitude + endPoint.latitude) / 2.0 + latOffset,
            (startPoint.longitude + endPoint.longitude) / 2.0 + lngOffset
        )

        val points = listOf(startPoint, midPoint, endPoint)
        val steps = mutableListOf<RouteStep>()

        val startName = _uiState.value.originName
        val destName = destination?.nameEn ?: "Selected Destination"
        steps.add(
            RouteStep(
                instruction = "Head from $startName towards $destName and proceed for 40 meters",
                location = startPoint,
                distanceMeters = 40.0,
                isStepFree = true
            )
        )

        if ("stairs" in filters) {
            steps.add(
                RouteStep(
                    instruction = "Turn right to avoid stairs and continue straight for 30 meters",
                    location = midPoint,
                    distanceMeters = 30.0,
                    isStepFree = true
                )
            )
        }
        if ("ramp" in filters || "wheelchair_access" in filters) {
            steps.add(
                RouteStep(
                    instruction = "Continue straight along wheelchair ramp for 35 meters",
                    location = midPoint,
                    distanceMeters = 35.0,
                    isStepFree = true
                )
            )
        }
        if ("elevator" in filters) {
            steps.add(
                RouteStep(
                    instruction = "Turn left towards accessible footbridge elevator",
                    location = midPoint,
                    distanceMeters = 25.0,
                    isStepFree = true
                )
            )
        }

        if (destination != null) {
            steps.add(
                RouteStep(
                    instruction = "Accessibility info: ${destination.accessibilityNoteEn}",
                    location = midPoint,
                    distanceMeters = 20.0,
                    isStepFree = true
                )
            )
        }

        steps.add(
            RouteStep(
                instruction = "You have arrived at your step-free destination: $destName",
                location = endPoint,
                distanceMeters = 0.0,
                isStepFree = true
            )
        )

        _routePoints.value = points
        _routeSteps.value = steps
        _uiState.update { state ->
            state.copy(
                routePoints = points,
                isRerouting = false
            )
        }
    }
}
