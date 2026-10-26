package com.example.myapplication.ui.report

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ReportScreen(
    latitude: Double,
    longitude: Double,
    reporterId: String,
    onSubmitted: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showCamera by remember { mutableStateOf(true) }

    LaunchedEffect(state.submitted) { if (state.submitted) onSubmitted() }

    if (showCamera && state.photoUri == null) {
        CameraCaptureScreen { uri ->
            showCamera = false
            viewModel.onPhotoSelected(uri)
        }
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Confirm Obstacle Tags", style = MaterialTheme.typography.headlineSmall)

        if (state.isAnalyzing) {
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator()
            Text("Analysing with ML Kit…")
        }

        Spacer(Modifier.height(16.dp))
        Text("Suggested tags (tap to toggle)", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.suggestedTags.size) { i ->
                val tag = state.suggestedTags[i]
                FilterChip(
                    selected = state.selectedTags.contains(tag),
                    onClick = { viewModel.toggleTag(tag) },
                    label = { Text(tag) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Severity", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("blocks_route", "passable_with_difficulty").forEach { sev ->
                FilterChip(
                    selected = state.severity == sev,
                    onClick = { viewModel.setSeverity(sev) },
                    label = { Text(sev.replace("_", " ")) }
                )
            }
        }

        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = { viewModel.submit(latitude, longitude, reporterId) },
            enabled = !state.isSubmitting && state.photoUri != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isSubmitting) "Submitting…" else "Submit Report")
        }
    }
}