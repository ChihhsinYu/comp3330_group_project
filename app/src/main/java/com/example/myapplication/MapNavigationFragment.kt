package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.example.myapplication.data.local.dao.ObstacleDao
import com.example.myapplication.data.local.entity.ObstacleEntity
import com.example.myapplication.ui.screens.MapScreen
import com.example.myapplication.ui.screens.MapViewModel
import com.example.myapplication.util.RoutingEngine
import com.google.android.gms.maps.model.LatLng

class MapNavigationFragment : Fragment() {

    // ViewModel initialization with an inline Dao stub until Room DB DI is attached
    private val viewModel: MapViewModel by lazy {
        val mockDao = object : ObstacleDao {
            private val obstacleList = mutableListOf<ObstacleEntity>()

            override suspend fun getAllObstacles(): List<ObstacleEntity> = obstacleList

            override suspend fun insertObstacle(obstacle: ObstacleEntity) {
                obstacleList.add(obstacle)
            }
        }
        MapViewModel(obstacleDao = mockDao, routingEngine = RoutingEngine())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                val obstacles by viewModel.obstacles.collectAsState()
                val routePoints by viewModel.routePoints.collectAsState()

                MapScreen(
                    obstacles = obstacles,
                    routePoints = routePoints,
                    onAddObstacle = { latLng ->
                        viewModel.addObstaclePin(latLng)
                    },
                    onRerouteRequested = {
                        // Sample route recalculation request
                        viewModel.recalculateRoute(
                            origin = LatLng(22.2819, 114.1581),
                            destination = LatLng(22.2850, 114.1600),
                            rawPoints = listOf(
                                LatLng(22.2819, 114.1581),
                                LatLng(22.2830, 114.1590),
                                LatLng(22.2850, 114.1600)
                            )
                        )
                    }
                )
            }
        }
    }
}
