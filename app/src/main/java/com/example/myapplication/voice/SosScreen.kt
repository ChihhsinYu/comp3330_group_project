package com.example.myapplication.voice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SosScreen(
    uiState: SosUiState,
    onContactChanged: (String) -> Unit,
    onAlertModeSelected: (AlertMode) -> Unit,
    onSosClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Alerts & SOS",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Alert mode",
            style = MaterialTheme.typography.titleMedium
        )
        AlertModeSelector(
            selected = uiState.alertMode,
            onModeSelected = onAlertModeSelected
        )

        OutlinedTextField(
            value = uiState.contact,
            onValueChange = onContactChanged,
            label = { Text("Emergency contact number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Emergency contact phone number input" }
        )

        Button(
            onClick = onSosClick,
            enabled = uiState.status != SosStatus.Sending,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp)
                .semantics { contentDescription = "Send SOS message with my current location" }
        ) {
            Text(
                text = "SOS",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        }

        when (val status = uiState.status) {
            is SosStatus.Error -> Text(
                text = status.message,
                color = MaterialTheme.colorScheme.error
            )
            SosStatus.Sending -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                Text("Getting your location…")
            }
            SosStatus.Sent -> Text(
                text = "SMS app opened with your location. Review and send.",
                color = MaterialTheme.colorScheme.primary
            )
            SosStatus.Idle -> {}
        }
    }
}
