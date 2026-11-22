package com.example.myapplication.voice

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
    onSosClick: () -> Unit,
    onSaveContactClick: () -> Unit,
    onContactSelected: (String) -> Unit,
    onRemoveContact: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val contactCd = stringResource(R.string.sos_contact_cd)
    val sosButtonCd = stringResource(R.string.sos_button_cd)
    val saveContactCd = stringResource(R.string.sos_save_contact_cd)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.sos_title),
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = stringResource(R.string.sos_explanation),
            style = MaterialTheme.typography.bodyMedium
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
                .heightIn(min = 72.dp)
                .semantics { contentDescription = sosButtonCd }
        ) {
            Text(
                text = stringResource(R.string.sos_button_label),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedButton(
            onClick = onSaveContactClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics { contentDescription = saveContactCd }
        ) {
            Text(
                text = stringResource(R.string.sos_save_contact_label),
                fontSize = 18.sp,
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
            SosStatus.ContactSaved -> Text(
                text = stringResource(R.string.sos_contact_saved),
                color = MaterialTheme.colorScheme.primary
            )
            SosStatus.Idle -> {}
        }

        if (uiState.savedContacts.isNotEmpty()) {
            Text(
                text = stringResource(R.string.sos_saved_contacts_label),
                style = MaterialTheme.typography.titleMedium
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 160.dp)
            ) {
                items(uiState.savedContacts) { contact ->
                    val removeCd = stringResource(R.string.sos_remove_contact_cd, contact)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onContactSelected(contact) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = contact,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.semantics { contentDescription = contact }
                        )
                        Text(
                            text = "✕",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .clickable { onRemoveContact(contact) }
                                .padding(8.dp)
                                .semantics { contentDescription = removeCd }
                        )
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}
