package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.ObstacleEntity
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun MapScreen(
    obstacles: List<ObstacleEntity>,
    routePoints: List<LatLng>,
    onAddObstacle: (LatLng) -> Unit,
    onRerouteRequested: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Default camera center set to Central, Hong Kong
    val defaultLocation = LatLng(22.2819, 114.1581)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, 16f)
    }

    Box(modifier = modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = true
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = true
            ),
            // Captures user long-press on map to add an obstacle pin
            onMapLongClick = { latLng ->
                onAddObstacle(latLng)
            }
        ) {
            // Render all obstacle pins currently in the database
            obstacles.forEach { obstacle ->
                Marker(
                    state = MarkerState(
                        position = LatLng(obstacle.latitude, obstacle.longitude)
                    ),
                    title = obstacle.type,
                    snippet = obstacle.description ?: "Floor: ${obstacle.floor}",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                )
            }

            // Draw current active step-free polyline
            if (routePoints.isNotEmpty()) {
                Polyline(
                    points = routePoints,
                    color = Color(0xFF0066CC), // High-contrast accessible blue
                    width = 12f
                )
            }
        }

        // Action button to trigger manual route recalculation
        FloatingActionButton(
            onClick = { onRerouteRequested() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text(text = "Recalculate Route")
        }
    }
}
