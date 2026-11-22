package com.example.myapplication.voice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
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
            val label = when (mode) {
                AlertMode.VOICE_ONLY -> voiceLabel
                AlertMode.VIBRATION_ONLY -> vibrationLabel
                AlertMode.BOTH -> bothLabel
            }
            val isSelected = selected == mode

            FilterChip(
                selected = isSelected,
                onClick = { onModeSelected(mode) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                label = {
                    Text(
                        text = label,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .semantics { contentDescription = label }
            )
        }
    }
}
