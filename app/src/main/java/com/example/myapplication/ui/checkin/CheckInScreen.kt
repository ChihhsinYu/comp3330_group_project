package com.example.myapplication.ui.checkin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

        state.summary?.let { s ->
            if (s.count > 0) {
                Text(
                    "${s.count} check-ins · last updated " +
                            android.text.format.DateUtils.getRelativeTimeSpanString(s.latestTimestamp),
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Text("No check-ins yet — be the first!",
                    style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(16.dp))

        ToggleRow("Step-free entrance", state.entranceOk) { viewModel.toggleEntrance() }
        ToggleRow("Accessible bathroom", state.bathroomOk) { viewModel.toggleBathroom() }
        ToggleRow("Lift available",      state.liftOk)     { viewModel.toggleLift() }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = state.notes,
            onValueChange = viewModel::setNotes,
            label = { Text("Notes (optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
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
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = { onChange() })
    }
}