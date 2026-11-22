package com.example.myapplication.ui.screens

import android.content.Context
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
import com.example.myapplication.util.LocaleHelper
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng as MapLibreLatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.util.Locale

@Composable
fun MapScreen(
    obstacles: List<ObstacleEntity>,
    routePoints: List<GeoPoint>,
    activeFilters: Set<String> = emptySet(),
    onPlaceSelected: (HkPlace) -> Unit = {},
    onToggleFilter: (String) -> Unit = {},
    onAddObstacle: (GeoPoint) -> Unit,
    onRerouteRequested: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isCantonese = remember(context) { LocaleHelper.getLanguage(context) == "zh" }

    var ttsReady by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    fun applyTtsLanguage(engine: TextToSpeech) {
        if (LocaleHelper.getLanguage(context) == "zh") {
            val yueResult = engine.setLanguage(Locale.forLanguageTag("yue-HK"))
            if (yueResult == TextToSpeech.LANG_MISSING_DATA ||
                yueResult == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                val zhHkResult = engine.setLanguage(Locale("zh", "HK"))
                if (zhHkResult == TextToSpeech.LANG_MISSING_DATA ||
                    zhHkResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    engine.setLanguage(Locale.TRADITIONAL_CHINESE)
                }
            }
        } else {
            engine.setLanguage(Locale.US)
        }
    }

    DisposableEffect(context) {
        lateinit var tts: TextToSpeech
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                applyTtsLanguage(tts)
                ttsReady = true
            }
        }
        ttsEngine = tts
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakForBlind(text: String) {
        val engine = ttsEngine ?: return
        if (ttsReady) {
            applyTtsLanguage(engine)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedPlace by remember { mutableStateOf<HkPlace?>(null) }
    var searchResults by remember { mutableStateOf<List<HkPlace>>(HongKongLocationSearchEngine.hkPlaces) }
    var activeRouteSteps by remember { mutableStateOf<List<String>>(emptyList()) }

    val droppedPinSpeech = stringResource(R.string.map_speak_dropped_pin)
    val reroutingSpeech = stringResource(R.string.map_speak_rerouting)

    fun rebuildRouteSteps(place: HkPlace?, filters: Set<String>) {
        val steps = mutableListOf<String>()
        if (filters.isNotEmpty()) {
            val filterNames = filters.joinToString(", ") { localizedMapTag(context, it) }
            steps.add(context.getString(R.string.map_filter_active_guidance, filterNames))
            if ("stairs" in filters) {
                steps.add(context.getString(R.string.map_filter_avoid_stairs))
            }
            if ("ramp" in filters || "wheelchair_access" in filters) {
                steps.add(context.getString(R.string.map_filter_prefer_ramp))
            }
            if ("elevator" in filters) {
                steps.add(context.getString(R.string.map_filter_prefer_elevator))
            }
        }

        if (place != null) {
            val displayName = if (isCantonese && place.nameZh.isNotBlank()) place.nameZh else place.nameEn
            steps.add(context.getString(R.string.map_step_start, displayName))
            steps.add(context.getString(R.string.map_step_tactile))
            steps.add(context.getString(R.string.map_step_access_info, place.accessibilityNoteEn))
            steps.add(context.getString(R.string.map_step_arrived, displayName))
        }
        activeRouteSteps = steps
    }

    LaunchedEffect(selectedPlace, activeFilters) {
        rebuildRouteSteps(selectedPlace, activeFilters)
    }

    fun handleFilterClick(tag: String) {
        val predictedFilters = if (tag in activeFilters) activeFilters - tag else activeFilters + tag
        onToggleFilter(tag)
        if (predictedFilters.isEmpty()) {
            speakForBlind(context.getString(R.string.map_filter_cleared_speech))
        } else {
            val filterNames = predictedFilters.joinToString(", ") { localizedMapTag(context, it) }
            speakForBlind(context.getString(R.string.map_filter_recalculated_speech, filterNames))
        }
    }

    fun performSearch(query: String) {
        searchQuery = query
        searchResults = HongKongLocationSearchEngine.searchPlaces(query)
    }

    fun selectDestination(place: HkPlace) {
        selectedPlace = place
        val displayName = if (isCantonese && place.nameZh.isNotBlank()) place.nameZh else place.nameEn
        searchQuery = displayName
        val note = place.accessibilityNoteEn
        speakForBlind(context.getString(R.string.map_speak_selected_dest, displayName, note))
        onPlaceSelected(place)
        rebuildRouteSteps(place, activeFilters)
    }

    val visibleObstacles = remember(obstacles, activeFilters) {
        if (activeFilters.isEmpty()) {
            obstacles
        } else {
            obstacles.filter { obs ->
                val normalized = obs.type.lowercase().trim()
                activeFilters.any { filter -> normalized.contains(filter) || filter.contains(normalized) }
            }
        }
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
                        map.setStyle(styleUrl) { style ->
                            styleRef = style
                        }
                        map.cameraPosition = CameraPosition.Builder()
                            .target(MapLibreLatLng(22.2819, 114.1581))
                            .zoom(16.5)
                            .build()
                        map.addOnMapLongClickListener { latLng ->
                            onAddObstacle(GeoPoint(latLng.latitude, latLng.longitude))
                            speakForBlind(droppedPinSpeech)
                            true
                        }
                    }
                }
            },
            update = { mapView ->
                mapView.onResume()
                val map = mapRef ?: return@AndroidView
                if (styleRef == null) return@AndroidView

                map.clear()

                val points: List<MapLibreLatLng> = if (routePoints.size >= 2) {
                    routePoints.map { MapLibreLatLng(it.latitude, it.longitude) }
                } else if (selectedPlace != null) {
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
                    emptyList()
                }

                if (points.size >= 2) {
                    val routeColor = if (activeFilters.isNotEmpty()) "#00897B" else "#0066CC"
                    map.addPolyline(
                        PolylineOptions()
                            .addAll(points)
                            .color(AndroidColor.parseColor(routeColor))
                            .width(7f)
                    )
                }

                visibleObstacles.forEach { obstacle ->
                    val markerTitle = localizedMapTag(context, obstacle.type)
                    map.addMarker(
                        MarkerOptions()
                            .position(MapLibreLatLng(obstacle.latitude, obstacle.longitude))
                            .title(markerTitle)
                    )
                }

                selectedPlace?.let { place ->
                    val markerName = if (isCantonese && place.nameZh.isNotBlank()) place.nameZh else place.nameEn
                    map.addMarker(
                        MarkerOptions()
                            .position(MapLibreLatLng(place.location.latitude, place.location.longitude))
                            .title(markerName)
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

        val searchCd = stringResource(R.string.map_search_cd)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .align(Alignment.TopCenter)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { performSearch(it) },
                label = { Text(stringResource(R.string.map_search_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                    .semantics { contentDescription = searchCd }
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
                    val label = localizedMapTagComposable(tag)
                    val isSelected = tag in activeFilters
                    FilterChip(
                        selected = isSelected,
                        onClick = { handleFilterClick(tag) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        label = { Text(label) }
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
                        Text(
                            text = stringResource(R.string.map_guidance_title),
                            color = Color(0xFFBB86FC),
                            fontWeight = FontWeight.Bold
                        )
                        activeRouteSteps.forEach { step ->
                            Text("• $step", color = Color.White)
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = {
                    onRerouteRequested()
                    rebuildRouteSteps(selectedPlace, activeFilters)
                    speakForBlind(reroutingSpeech)
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(text = stringResource(R.string.recalculate_route))
            }
        }
    }
}

@Composable
private fun localizedMapTagComposable(tag: String): String {
    return when (tag.lowercase().trim()) {
        "stairs" -> stringResource(R.string.map_stairs)
        "ramp" -> stringResource(R.string.map_ramp)
        "elevator" -> stringResource(R.string.map_elevator)
        "wheelchair_access" -> stringResource(R.string.map_wheelchair_access)
        "construction" -> stringResource(R.string.tag_construction)
        else -> tag.replace("_", " ").uppercase()
    }
}

private fun localizedMapTag(context: Context, tag: String): String {
    return when (tag.lowercase().trim()) {
        "stairs" -> context.getString(R.string.map_stairs)
        "ramp" -> context.getString(R.string.map_ramp)
        "elevator" -> context.getString(R.string.map_elevator)
        "wheelchair_access" -> context.getString(R.string.map_wheelchair_access)
        "construction" -> context.getString(R.string.tag_construction)
        else -> tag.replace("_", " ").uppercase()
    }
}
