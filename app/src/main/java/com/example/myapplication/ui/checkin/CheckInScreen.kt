package com.example.myapplication.ui.checkin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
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
        Text(placeName, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))

        val summary = state.summary
        if (summary != null) {
            if (summary.count > 0) {
                Text(
                    "${summary.count} check-ins · last updated " +
                            android.text.format.DateUtils.getRelativeTimeSpanString(summary.latestTimestamp),
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Text(
                    "No check-ins yet — be the first!",
                    style = MaterialTheme.typography.bodySmall
                )
            }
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
            modifier = Modifier.fillMaxWidth()
        )

        val err = state.error
        if (err != null) {
            Spacer(Modifier.height(8.dp))
            Text(err, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = { viewModel.submit(placeName, latitude, longitude, userId) },
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isSubmitting) "Submitting…" else "Submit Check-In")
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = { onChange() })
    }
}