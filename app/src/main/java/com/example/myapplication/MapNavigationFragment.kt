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
import com.example.myapplication.ui.screens.MapScreen
import com.example.myapplication.ui.screens.MapViewModel
import com.example.myapplication.voice.WalkingGuidanceViewModel
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MapNavigationFragment : Fragment() {

    private val viewModel: MapViewModel by lazy {
        ViewModelProvider(this)[MapViewModel::class.java]
    }

    // Narrates route steps and plays haptic alerts as the user walks (Navya's module)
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

                // Runs until this screen leaves composition (navigating away cancels it)
                LaunchedEffect(Unit) {
                    walkingGuidanceViewModel.runGuidance(viewModel.routeSteps, viewModel.obstacles)
                }

                MapScreen(
                    obstacles = obstacles,
                    routePoints = routePoints,
                    onAddObstacle = { latLng ->
                        viewModel.addObstaclePin(latLng)
                    },
                    onRerouteRequested = {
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
