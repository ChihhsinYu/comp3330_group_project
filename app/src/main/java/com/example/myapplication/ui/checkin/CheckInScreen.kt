package com.example.myapplication.ui.checkin

import android.text.format.DateUtils
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun CheckInScreen(
    placeName: String,
    latitude: Double,
    longitude: Double,
    userId: String,
    onDone: () -> Unit,
    viewModel: CheckInViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(placeName) { viewModel.loadSummary(placeName) }
    LaunchedEffect(state.submitted) { if (state.submitted) onDone() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = placeName,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { contentDescription = "Venue $placeName" }
        )
        Spacer(Modifier.height(4.dp))

        if (state.scoutBadgeTitle.isNotBlank()) {
            Text(
                text = "${state.scoutBadgeTitle} · ${state.scoutPoints} Scout Points",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics {
                    contentDescription = "User badge ${state.scoutBadgeTitle}, ${state.scoutPoints} Scout Points"
                }
            )
            Spacer(Modifier.height(4.dp))
        }

        val summary = state.summary
        if (summary != null) {
            val statusText = if (summary.count > 0) {
                "${summary.count} check-ins · last updated " +
                        DateUtils.getRelativeTimeSpanString(summary.latestTimestamp)
            } else {
                "No check-ins yet — be the first!"
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.semantics { contentDescription = "Venue status: $statusText" }
            )
        }

        Spacer(Modifier.height(16.dp))

        ToggleRow("Step-free entrance", state.entranceOk) { viewModel.toggleEntrance() }
        ToggleRow("Accessible bathroom", state.bathroomOk) { viewModel.toggleBathroom() }
        ToggleRow("Lift available", state.liftOk) { viewModel.toggleLift() }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = state.notes,
            onValueChange = viewModel::setNotes,
            label = { Text("Notes (optional)") },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Optional check-in notes text input" }
        )

        val err = state.error
        if (err != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = err,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { contentDescription = "Error: $err" }
            )
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = { viewModel.submit(placeName, latitude, longitude, userId) },
            enabled = !state.isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics { contentDescription = "Submit accessibility check-in" }
        ) {
            Text(if (state.isSubmitting) "Submitting…" else "Submit Check-In")
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp)
            .semantics { contentDescription = "$label toggle, currently " + if (checked) "on" else "off" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = { onChange() })
    }
}
