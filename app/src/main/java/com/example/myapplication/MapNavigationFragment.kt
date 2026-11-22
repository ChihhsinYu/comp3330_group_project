package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.ui.map.MapViewModel
import com.example.myapplication.ui.screens.MapScreen
import com.example.myapplication.voice.WalkingGuidanceViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MapNavigationFragment : Fragment() {

    private val viewModel: MapViewModel by lazy {
        ViewModelProvider(this)[MapViewModel::class.java]
    }

    private val walkingGuidanceViewModel: WalkingGuidanceViewModel by lazy {
        ViewModelProvider(this)[WalkingGuidanceViewModel::class.java]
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
                val uiState by viewModel.uiState.collectAsState()

                LaunchedEffect(Unit) {
                    walkingGuidanceViewModel.runGuidance(viewModel.routeSteps, viewModel.obstacles)
                }

                MapScreen(
                    obstacles = obstacles,
                    routePoints = routePoints,
                    activeFilters = uiState.activeTagFilters,
                    onPlaceSelected = { place ->
                        viewModel.selectPlace(place)
                        walkingGuidanceViewModel.resetGuidance()
                    },
                    onToggleFilter = { tag ->
                        viewModel.toggleFilterAndRecalculate(tag)
                        walkingGuidanceViewModel.resetGuidance()
                    },
                    onAddObstacle = { point ->
                        viewModel.addObstaclePin(point)
                        walkingGuidanceViewModel.resetGuidance()
                    },
                    onRerouteRequested = {
                        viewModel.recalculateRoute()
                        walkingGuidanceViewModel.resetGuidance()
                    }
                )
            }
        }
    }
}
