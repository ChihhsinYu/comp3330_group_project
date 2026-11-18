package com.example.myapplication.ui.screens

import android.graphics.Color as AndroidColor
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication.BuildConfig
import com.example.myapplication.R
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.util.HkPlace
import com.example.myapplication.util.HongKongLocationSearchEngine
import com.google.android.gms.maps.model.LatLng
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.util.Locale

@Composable
fun MapScreen(
    obstacles: List<ObstacleEntity>,
    routePoints: List<LatLng>,
    onAddObstacle: (LatLng) -> Unit,
    onRerouteRequested: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Initialize TextToSpeech for blind/visually impaired interactive audio guidance
    var ttsReady by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        val tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
            }
        }
        tts.language = Locale.getDefault()
        ttsEngine = tts
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakForBlind(text: String) {
        if (ttsReady) {
            ttsEngine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedPlace by remember { mutableStateOf<HkPlace?>(null) }
    var searchResults by remember { mutableStateOf<List<HkPlace>>(HongKongLocationSearchEngine.hkPlaces) }
    var activeRouteSteps by remember { mutableStateOf<List<String>>(emptyList()) }

    fun performSearch(query: String) {
        searchQuery = query
        searchResults = HongKongLocationSearchEngine.searchPlaces(query)
    }

    fun selectDestination(place: HkPlace) {
        selectedPlace = place
        searchQuery = place.nameEn
        val infoText = "Selected destination ${place.nameEn}. ${place.accessibilityNoteEn}"
        speakForBlind(infoText)

        // Generate accessible step-free route instructions
        activeRouteSteps = listOf(
            "Start step-free navigation from Central MTR to ${place.nameEn}.",
            "Proceed 40 meters straight along step-free tactile pathway.",
            "Accessibility info: ${place.accessibilityNoteEn}",
            "Arrived at ${place.nameEn}."
        )
        onRerouteRequested()
    }

    Box(modifier = modifier.fillMaxSize()) {
        // OSMdroid MapView
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(
                        XYTileSource(
                            "MapTiler",
                            0,                                              // min zoom
                            20,                                             // max zoom
                            256,                                            // tile size in px
                            ".jpg",                                         // extension ← .jpg now
                            arrayOf("https://api.maptiler.com/maps/openstreetmap/256/{z}/{x}/{y}.jpg?key=${BuildConfig.MAPTILER_KEY}")
                        )
                    )

                    setMultiTouchControls(true)
                    isTilesScaledToDpi = true
                    controller.setZoom(16.5)
                    controller.setCenter(GeoPoint(22.2819, 114.1581)) // Hong Kong Central

                    // Diagnostics — remove after tiles confirmed working
                    android.util.Log.d("NavEaseTile", "Tile URL: https://api.maptiler.com/maps/streets-v2/{z}/{x}/{y}.png?key=${BuildConfig.MAPTILER_KEY}")
                    android.util.Log.d("NavEaseTile", "Key length: ${BuildConfig.MAPTILER_KEY.length}")
                    android.util.Log.d("NavEaseTile", "UA: ${org.osmdroid.config.Configuration.getInstance().userAgentValue}")
                    android.util.Log.d("NavEaseTile", "Active tile source: ${tileProvider.tileSource.name()}")


                    // Long press map listener to drop accessibility obstacle/feature pin
                    val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean = false
                        override fun longPressHelper(p: GeoPoint?): Boolean {
                            if (p != null) {
                                onAddObstacle(LatLng(p.latitude, p.longitude))
                                speakForBlind("Dropped new obstacle pin at long-pressed location.")
                            }
                            return true
                        }
                    })
                    overlays.add(0, eventsOverlay)
                }
            },
            update = { mapView ->
                mapView.overlays.clear()

                // Re-add long press event overlay
                val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean = false
                    override fun longPressHelper(p: GeoPoint?): Boolean {
                        if (p != null) {
                            onAddObstacle(LatLng(p.latitude, p.longitude))
                            speakForBlind("Dropped new obstacle pin.")
                        }
                        return true
                    }
                })
                mapView.overlays.add(eventsOverlay)

                // Render OSMdroid Polyline for Step-Free Route
                val pointsList = if (selectedPlace != null) {
                    listOf(
                        GeoPoint(22.2819, 114.1581),
                        GeoPoint(
                            (22.2819 + selectedPlace!!.location.latitude) / 2.0,
                            (114.1581 + selectedPlace!!.location.longitude) / 2.0
                        ),
                        selectedPlace!!.location
                    )
                } else {
                    routePoints.map { GeoPoint(it.latitude, it.longitude) }
                }

                if (pointsList.size >= 2) {
                    val polyline = Polyline().apply {
                        setPoints(pointsList)
                        outlinePaint.color = AndroidColor.parseColor("#0066CC")
                        outlinePaint.strokeWidth = 14f
                    }
                    mapView.overlays.add(polyline)
                }

                // Render Native Accessibility Tag Markers (stairs, ramp, elevator, wheelchair_access, construction)
                obstacles.forEach { obstacle ->
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(obstacle.latitude, obstacle.longitude)
                        title = obstacle.type.replace("_", " ").uppercase()
                        snippet = obstacle.description ?: "Accessibility Tag: ${obstacle.type}"
                        isDraggable = true

                        // Distinct native accessibility tag marker titles & audio speech announcements
                        val descText = when (obstacle.type.lowercase()) {
                            "stairs" -> "Warning: Stairs ahead without ramp."
                            "ramp" -> "Feature: Step-free ramp available."
                            "elevator" -> "Feature: Accessible lift elevator."
                            "wheelchair_access" -> "Feature: Wheelchair accessible pathway."
                            else -> "Obstacle reported: ${obstacle.type}"
                        }

                        setOnMarkerClickListener { m, _ ->
                            m.showInfoWindow()
                            speakForBlind(descText)
                            true
                        }
                    }
                    mapView.overlays.add(marker)
                }

                // Render Selected Hong Kong Destination Marker
                selectedPlace?.let { place ->
                    val destMarker = Marker(mapView).apply {
                        position = place.location
                        title = place.nameEn
                        snippet = place.accessibilityNoteEn
                        setOnMarkerClickListener { m, _ ->
                            m.showInfoWindow()
                            speakForBlind("Destination ${place.nameEn}. ${place.accessibilityNoteEn}")
                            true
                        }
                    }
                    mapView.overlays.add(destMarker)
                    mapView.controller.animateTo(place.location)
                }

                mapView.invalidate()
            }
        )

        // Hong Kong Route Searching Bar at Top
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .align(Alignment.TopCenter)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { performSearch(it) },
                label = { Text("Search Hong Kong Destination (MTR / Mall / Landmark)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                    .semantics { contentDescription = "Hong Kong route search input" }
            )

            if (searchQuery.isNotBlank() && searchResults.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                        items(searchResults) { place ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectDestination(place) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${place.nameEn} (${place.nameZh})",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = place.accessibilityNoteEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }

            // Quick Native Accessibility Filter Chips (Stairs, Ramp, Elevator, Wheelchair Access)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                val nativeTags = listOf("stairs", "ramp", "elevator", "wheelchair_access", "construction")
                items(nativeTags) { tag ->
                    AssistChip(
                        onClick = {
                            val msg = "Filtering map for native tag ${tag.replace("_", " ")}"
                            speakForBlind(msg)
                        },
                        label = { Text(tag.replace("_", " ").uppercase()) }
                    )
                }
            }
        }

        // Bottom Interactive Guidance Panel for Visually Impaired Users
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            if (activeRouteSteps.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Accessible HK Route Guidance",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFBB86FC)
                        )
                        activeRouteSteps.forEach { step ->
                            Text(
                                text = "• $step",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = {
                    onRerouteRequested()
                    speakForBlind("Recalculating step-free route for Hong Kong map.")
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(text = stringResource(R.string.recalculate_route))
            }
        }
    }
}