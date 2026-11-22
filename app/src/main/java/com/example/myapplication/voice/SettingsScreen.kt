package com.example.myapplication.voice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.R

/** Alert-mode preference, moved out of the SOS screen since it isn't an SOS-specific setting. */
@Composable
fun SettingsScreen(
    alertMode: AlertMode,
    onAlertModeSelected: (AlertMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = stringResource(R.string.sos_alert_mode),
            style = MaterialTheme.typography.titleMedium
        )
        AlertModeSelector(
            selected = alertMode,
            onModeSelected = onAlertModeSelected
        )
        Text(
            text = stringResource(R.string.settings_alert_mode_description),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
