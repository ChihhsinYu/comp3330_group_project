package com.example.myapplication.ui.report

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.R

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

    val confirmTitle = stringResource(R.string.report_confirm_title)
    val submitLabel = stringResource(R.string.report_submit)

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = confirmTitle,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { contentDescription = confirmTitle }
        )

        if (state.scoutBadgeTitle.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            val pointsText = stringResource(
                R.string.report_scout_points,
                state.scoutBadgeTitle,
                state.scoutPoints
            )
            Text(
                text = pointsText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { contentDescription = pointsText }
            )
        }

        if (state.isAnalyzing) {
            val analysingText = stringResource(R.string.report_analysing)
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(
                modifier = Modifier.semantics { contentDescription = analysingText }
            )
            Text(analysingText)
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.report_suggested_tags),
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
                        contentDescription = "$tag, " + if (isSelected) "selected" else "not selected"
                    }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.report_severity),
            style = MaterialTheme.typography.titleMedium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("blocks_route", "passable_with_difficulty").forEach { sev ->
                val isSelected = state.severity == sev
                val labelText = when (sev) {
                    "blocks_route" -> stringResource(R.string.report_sev_blocks)
                    "passable_with_difficulty" -> stringResource(R.string.report_sev_passable)
                    else -> sev.replace("_", " ")
                }
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setSeverity(sev) },
                    label = { Text(labelText) },
                    modifier = Modifier.semantics {
                        contentDescription = "$labelText, " + if (isSelected) "selected" else "not selected"
                    }
                )
            }
        }

        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { contentDescription = it }
            )
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = { viewModel.submit(latitude, longitude, reporterId) },
            enabled = !state.isSubmitting && state.photoUri != null,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics { contentDescription = submitLabel }
        ) {
            Text(
                if (state.isSubmitting) stringResource(R.string.report_submitting)
                else submitLabel
            )
        }
    }
}
