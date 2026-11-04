package com.example.myapplication.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.myapplication.R
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.util.LocaleHelper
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
    val context = LocalContext.current
    val hasLocationPermission = remember(context) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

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
                isMyLocationEnabled = hasLocationPermission
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = hasLocationPermission
            ),
            // Captures user long-press on map to add an obstacle pin
            onMapLongClick = { latLng ->
                onAddObstacle(latLng)
            }
        ) {
            // Render all obstacle pins currently in the database
            obstacles.forEach { obstacle ->
                val markerState = remember(obstacle.id, obstacle.latitude, obstacle.longitude) {
                    MarkerState(position = LatLng(obstacle.latitude, obstacle.longitude))
                }
                Marker(
                    state = markerState,
                    title = obstacle.type,
                    snippet = obstacle.description ?: "Floor: ${obstacle.floor}",
                    draggable = true,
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

        // Top-End Cantonese/English Language Selector Toggle
        LanguageToggleHeader(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )

        // Action button to trigger manual route recalculation
        FloatingActionButton(
            onClick = { onRerouteRequested() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text(text = stringResource(R.string.recalculate_route))
        }
    }
}

/**
 * High-contrast, elderly-friendly language selector toggle for MapScreen.
 */
@Composable
fun LanguageToggleHeader(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var currentLanguage by remember { mutableStateOf(LocaleHelper.getLanguage(context)) }

    Row(
        modifier = modifier
            .background(Color.White, shape = RoundedCornerShape(24.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cantonese Toggle Button
        Button(
            onClick = {
                if (currentLanguage != "zh") {
                    currentLanguage = "zh"
                    LocaleHelper.setLocale(context, "zh")
                    activity?.recreate()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (currentLanguage == "zh") Color(0xFF0066CC) else Color.LightGray
            )
        ) {
            Text("廣東話", fontSize = 16.sp, color = Color.White)
        }

        Spacer(modifier = Modifier.width(8.dp))

        // English Toggle Button
        Button(
            onClick = {
                if (currentLanguage != "en") {
                    currentLanguage = "en"
                    LocaleHelper.setLocale(context, "en")
                    activity?.recreate()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (currentLanguage == "en") Color(0xFF0066CC) else Color.LightGray
            )
        ) {
            Text("English", fontSize = 16.sp, color = Color.White)
        }
    }
}
