package com.example.myapplication.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.R

@Composable
fun PreferencesScreen(
    initial: AccessibilityPreferences,
    isEditMode: Boolean,
    onSaveClick: (AccessibilityPreferences) -> Unit,
    modifier: Modifier = Modifier
) {
    var visionImpaired by remember { mutableStateOf(initial.visionImpaired) }
    var hearingImpaired by remember { mutableStateOf(initial.hearingImpaired) }
    var mobilityImpaired by remember { mutableStateOf(initial.mobilityImpaired) }
    var elderly by remember { mutableStateOf(initial.elderly) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.demographic_title),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = stringResource(R.string.demographic_description),
            style = MaterialTheme.typography.bodyMedium
        )

        PreferenceQuestionRow(
            label = stringResource(R.string.demographic_vision),
            checked = visionImpaired,
            onCheckedChange = { visionImpaired = it }
        )
        PreferenceQuestionRow(
            label = stringResource(R.string.demographic_hearing),
            checked = hearingImpaired,
            onCheckedChange = { hearingImpaired = it }
        )
        PreferenceQuestionRow(
            label = stringResource(R.string.demographic_mobility),
            checked = mobilityImpaired,
            onCheckedChange = { mobilityImpaired = it }
        )
        PreferenceQuestionRow(
            label = stringResource(R.string.demographic_elderly),
            checked = elderly,
            onCheckedChange = { elderly = it }
        )

        Button(
            onClick = {
                onSaveClick(
                    AccessibilityPreferences(visionImpaired, hearingImpaired, mobilityImpaired, elderly)
                )
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text(
                stringResource(
                    if (isEditMode) R.string.demographic_save else R.string.demographic_continue
                )
            )
        }
    }
}

@Composable
private fun PreferenceQuestionRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
