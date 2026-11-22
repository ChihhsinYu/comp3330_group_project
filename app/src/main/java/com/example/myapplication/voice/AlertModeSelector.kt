package com.example.myapplication.voice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.myapplication.R

/** 3-way picker for [AlertMode], used on the Settings screen. */
@Composable
fun AlertModeSelector(
    selected: AlertMode,
    onModeSelected: (AlertMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val voiceLabel = stringResource(R.string.sos_mode_voice)
    val vibrationLabel = stringResource(R.string.sos_mode_vibration)
    val bothLabel = stringResource(R.string.sos_mode_both)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AlertMode.entries.forEach { mode ->
            val isSelected = mode == selected
            val label = when (mode) {
                AlertMode.VOICE_ONLY -> voiceLabel
                AlertMode.VIBRATION_ONLY -> vibrationLabel
                AlertMode.BOTH -> bothLabel
            }
            val content = @Composable {
                Text(label)
            }
            val buttonModifier = Modifier
                .weight(1f)
                .heightIn(min = 56.dp)
                .semantics {
                    contentDescription = if (isSelected) "$label, selected" else label
                }

            if (isSelected) {
                Button(onClick = { onModeSelected(mode) }, modifier = buttonModifier, content = { content() })
            } else {
                OutlinedButton(onClick = { onModeSelected(mode) }, modifier = buttonModifier, content = { content() })
            }
        }
    }
}
