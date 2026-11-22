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

@Composable
fun AlertModeSelector(
    selected: AlertMode,
    onModeSelected: (AlertMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AlertMode.entries.forEach { mode ->
            val label = when (mode) {
                AlertMode.VOICE_ONLY -> stringResource(R.string.sos_mode_voice)
                AlertMode.VIBRATION_ONLY -> stringResource(R.string.sos_mode_vibration)
                AlertMode.BOTH -> stringResource(R.string.sos_mode_both)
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
