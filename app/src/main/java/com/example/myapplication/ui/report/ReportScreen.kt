package com.example.myapplication.ui.report

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
        Text(
            text = "Confirm Obstacle Tags",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { contentDescription = "Confirm Obstacle Tags screen title" }
        )

        if (state.scoutBadgeTitle.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${state.scoutBadgeTitle} · ${state.scoutPoints} Scout Points",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics {
                    contentDescription = "User level: ${state.scoutBadgeTitle}, ${state.scoutPoints} Scout Points"
                }
            )
        }

        if (state.isAnalyzing) {
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(
                modifier = Modifier.semantics { contentDescription = "Analyzing image with ML Kit" }
            )
            Text("Analysing with ML Kit…")
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "Suggested tags (tap to toggle)",
            style = MaterialTheme.typography.titleMedium
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.suggestedTags.size) { i ->
                val tag = state.suggestedTags[i]
                val isSelected = state.selectedTags.contains(tag)
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.toggleTag(tag) },
                    label = { Text(tag) },
                    modifier = Modifier.semantics {
                        contentDescription = "Tag $tag, " + if (isSelected) "selected" else "not selected"
                    }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "Severity",
            style = MaterialTheme.typography.titleMedium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("blocks_route", "passable_with_difficulty").forEach { sev ->
                val isSelected = state.severity == sev
                val labelText = sev.replace("_", " ")
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setSeverity(sev) },
                    label = { Text(labelText) },
                    modifier = Modifier.semantics {
                        contentDescription = "Severity option $labelText, " + if (isSelected) "selected" else "not selected"
                    }
                )
            }
        }

        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { contentDescription = "Error message: $it" }
            )
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = { viewModel.submit(latitude, longitude, reporterId) },
            enabled = !state.isSubmitting && state.photoUri != null,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics { contentDescription = "Submit obstacle report" }
        ) {
            Text(if (state.isSubmitting) "Submitting…" else "Submit Report")
        }
    }
}
