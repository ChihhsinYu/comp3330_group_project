package com.example.myapplication.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.ObstacleDao
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.data.repository.ObstacleRepository
import com.example.myapplication.util.HkPlace
import com.example.myapplication.util.HongKongLocationSearchEngine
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
import org.osmdroid.util.GeoPoint
import java.util.UUID
import javax.inject.Inject

data class MapUiState(
    val searchQuery: String = "",
    val searchResults: List<HkPlace> = emptyList(),
    val selectedPlace: HkPlace? = null,
    val geoRoutePoints: List<GeoPoint> = emptyList(),
    val isSearching: Boolean = false
)

@HiltViewModel
class MapViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val obstacleDao: ObstacleDao,
    private val obstacleRepo: ObstacleRepository,
    private val routingEngine: RoutingEngine
) : ViewModel() {

    val obstacles: StateFlow<List<ObstacleEntity>> = obstacleDao.getAllObstacles()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(MapUiState(searchResults = HongKongLocationSearchEngine.hkPlaces))
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private val _routePoints = MutableStateFlow<List<LatLng>>(emptyList())
    val routePoints: StateFlow<List<LatLng>> = _routePoints.asStateFlow()

    private val _routeSteps = MutableStateFlow<List<RouteStep>>(emptyList())
    val routeSteps: StateFlow<List<RouteStep>> = _routeSteps.asStateFlow()

    private var activeOriginGeo: GeoPoint = GeoPoint(22.2819, 114.1581) // Central MTR

    init {
        obstacles.onEach { updatedObstacles ->
            val place = _uiState.value.selectedPlace
            if (place != null) {
                calculateStepFreeRouteToPlace(place, updatedObstacles)
            }
        }.launchIn(viewModelScope)
    }

    fun onSearchQueryChanged(query: String) {
        val matches = HongKongLocationSearchEngine.searchPlaces(query)
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            searchResults = matches
        )
    }

    fun selectPlace(place: HkPlace) {
        _uiState.value = _uiState.value.copy(
            selectedPlace = place,
            searchQuery = place.nameEn
        )
        viewModelScope.launch {
            calculateStepFreeRouteToPlace(place, obstacles.value)
        }
    }

    private suspend fun calculateStepFreeRouteToPlace(place: HkPlace, currentObstacles: List<ObstacleEntity>) {
        val rawGeo = listOf(
            activeOriginGeo,
            GeoPoint((activeOriginGeo.latitude + place.location.latitude) / 2.0, (activeOriginGeo.longitude + place.location.longitude) / 2.0),
            place.location
        )
        val safeGeo = routingEngine.calculateStepFreeRouteGeo(
            origin = activeOriginGeo,
            destination = place.location,
            rawRoutePoints = rawGeo,
            obstacles = currentObstacles
        )
        _uiState.value = _uiState.value.copy(geoRoutePoints = safeGeo)
        _routePoints.value = safeGeo.map { LatLng(it.latitude, it.longitude) }

        val steps = routingEngine.generateTurnByTurnStepsGeo(context, safeGeo)
        _routeSteps.value = steps
    }

    fun addObstaclePinGeo(geoPoint: GeoPoint, type: String = "stairs") {
        viewModelScope.launch {
            val newObstacle = ObstacleEntity(
                id = UUID.randomUUID().toString(),
                type = type,
                description = "Obstacle tag: $type",
                latitude = geoPoint.latitude,
                longitude = geoPoint.longitude,
                floor = 0,
                imageUrl = null,
                timestamp = System.currentTimeMillis(),
                isUploaded = false
            )
            obstacleDao.insertObstacle(newObstacle)
        }
    }

    fun addObstaclePin(latLng: LatLng, id: String = UUID.randomUUID().toString()) {
        addObstaclePinGeo(GeoPoint(latLng.latitude, latLng.longitude), "stairs")
    }

    fun recalculateRoute(origin: LatLng, destination: LatLng, rawPoints: List<LatLng>) {
        val originGeo = GeoPoint(origin.latitude, origin.longitude)
        val destGeo = GeoPoint(destination.latitude, destination.longitude)
        val rawGeo = rawPoints.map { GeoPoint(it.latitude, it.longitude) }

        viewModelScope.launch {
            val safeGeo = routingEngine.calculateStepFreeRouteGeo(
                origin = originGeo,
                destination = destGeo,
                rawRoutePoints = rawGeo,
                obstacles = obstacles.value
            )
            _uiState.value = _uiState.value.copy(geoRoutePoints = safeGeo)
            _routePoints.value = safeGeo.map { LatLng(it.latitude, it.longitude) }
            _routeSteps.value = routingEngine.generateTurnByTurnStepsGeo(context, safeGeo)
        }
    }
}
