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
import com.example.myapplication.util.GeoPoint
import com.example.myapplication.util.HkPlace
import com.example.myapplication.util.HongKongLocationSearchEngine
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng as MapLibreLatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolylineOptions
import java.util.Locale

@Composable
fun MapScreen(
    obstacles: List<ObstacleEntity>,
    routePoints: List<GeoPoint>,
    onAddObstacle: (GeoPoint) -> Unit,
    onRerouteRequested: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var ttsReady by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        val tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) ttsReady = true
        }
        tts.language = Locale.getDefault()
        ttsEngine = tts
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakForBlind(text: String) {
        if (ttsReady) ttsEngine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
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
        speakForBlind("Selected destination ${place.nameEn}. ${place.accessibilityNoteEn}")
        activeRouteSteps = listOf(
            "Start step-free navigation from Central MTR to ${place.nameEn}.",
            "Proceed 40 meters straight along step-free tactile pathway.",
            "Accessibility info: ${place.accessibilityNoteEn}",
            "Arrived at ${place.nameEn}."
        )
        onRerouteRequested()
    }

    var mapRef by remember { mutableStateOf<MapLibreMap?>(null) }
    var styleRef by remember { mutableStateOf<Style?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapLibre.getInstance(ctx)
                MapView(ctx).apply {
                    onCreate(null)
                    getMapAsync { map ->
                        mapRef = map
                        val styleUrl = "https://api.maptiler.com/maps/streets-v2/style.json?key=${BuildConfig.MAPTILER_API_KEY}"
                        android.util.Log.d("NavEaseTile", "MapLibre style URL: $styleUrl")
                        android.util.Log.d("NavEaseTile", "Key length: ${BuildConfig.MAPTILER_API_KEY.length}")
                        map.setStyle(styleUrl) { style ->
                            styleRef = style
                            android.util.Log.d("NavEaseTile", "MapLibre style loaded OK")
                        }
                        map.cameraPosition = CameraPosition.Builder()
                            .target(MapLibreLatLng(22.2819, 114.1581))
                            .zoom(16.5)
                            .build()
                        map.addOnMapLongClickListener { latLng ->
                            onAddObstacle(GeoPoint(latLng.latitude, latLng.longitude))
                            speakForBlind("Dropped new obstacle pin.")
                            true
                        }
                    }
                }
            },
            update = { mapView ->
                mapView.onResume()
                val map = mapRef ?: return@AndroidView
                val style = styleRef ?: return@AndroidView

                val points: List<MapLibreLatLng> = if (selectedPlace != null) {
                    val dest = selectedPlace!!.location
                    listOf(
                        MapLibreLatLng(22.2819, 114.1581),
                        MapLibreLatLng(
                            (22.2819 + dest.latitude) / 2.0,
                            (114.1581 + dest.longitude) / 2.0
                        ),
                        MapLibreLatLng(dest.latitude, dest.longitude)
                    )
                } else {
                    routePoints.map { MapLibreLatLng(it.latitude, it.longitude) }
                }

                if (points.size >= 2) {
                    map.addPolyline(
                        PolylineOptions()
                            .addAll(points)
                            .color(AndroidColor.parseColor("#0066CC"))
                            .width(6f)
                    )
                }

                obstacles.forEach { obstacle ->
                    map.addMarker(
                        MarkerOptions()
                            .position(MapLibreLatLng(obstacle.latitude, obstacle.longitude))
                            .title(obstacle.type.replace("_", " ").uppercase())
                    )
                }

                selectedPlace?.let { place ->
                    map.addMarker(
                        MarkerOptions()
                            .position(MapLibreLatLng(place.location.latitude, place.location.longitude))
                            .title(place.nameEn)
                    )
                    map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            MapLibreLatLng(place.location.latitude, place.location.longitude),
                            15.0
                        )
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .align(Alignment.TopCenter)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { performSearch(it) },
                label = { Text("Search Hong Kong Destination") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                    .semantics { contentDescription = "Hong Kong route search input" }
            )
            if (searchQuery.isNotBlank() && searchResults.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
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
                                    Text("${place.nameEn} (${place.nameZh})", fontWeight = FontWeight.Bold)
                                    Text(place.accessibilityNoteEn, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                val tags = listOf("stairs", "ramp", "elevator", "wheelchair_access", "construction")
                items(tags) { tag ->
                    AssistChip(
                        onClick = { speakForBlind("Filtering for ${tag.replace("_", " ")}") },
                        label = { Text(tag.replace("_", " ").uppercase()) }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            if (activeRouteSteps.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Accessible HK Route Guidance", color = Color(0xFFBB86FC))
                        activeRouteSteps.forEach { step ->
                            Text("• $step", color = Color.White)
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = {
                    onRerouteRequested()
                    speakForBlind("Recalculating step-free route.")
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(text = stringResource(R.string.recalculate_route))
            }
        }
    }
}