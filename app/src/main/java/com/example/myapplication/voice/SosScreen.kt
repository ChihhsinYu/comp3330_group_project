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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R

@Composable
fun SosScreen(
    uiState: SosUiState,
    onContactChanged: (String) -> Unit,
    onAlertModeSelected: (AlertMode) -> Unit,
    onSosClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contactCd = stringResource(R.string.sos_contact_cd)
    val sosButtonCd = stringResource(R.string.sos_button_cd)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = stringResource(R.string.sos_title),
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = stringResource(R.string.sos_alert_mode),
            style = MaterialTheme.typography.titleMedium
        )
        AlertModeSelector(
            selected = uiState.alertMode,
            onModeSelected = onAlertModeSelected
        )

        OutlinedTextField(
            value = uiState.contact,
            onValueChange = onContactChanged,
            label = { Text(stringResource(R.string.sos_emergency_contact_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = contactCd }
        )

        Button(
            onClick = onSosClick,
            enabled = uiState.status != SosStatus.Sending,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp)
                .semantics { contentDescription = sosButtonCd }
        ) {
            Text(
                text = stringResource(R.string.sos_button_label),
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
                Text(stringResource(R.string.sos_getting_location))
            }
            SosStatus.Sent -> Text(
                text = stringResource(R.string.sos_sms_opened),
                color = MaterialTheme.colorScheme.primary
            )
            SosStatus.Idle -> {}
        }
    }
}
