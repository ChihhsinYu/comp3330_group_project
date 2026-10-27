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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Reusable 3-way picker for [AlertMode]. Not wired into a screen yet — there's no
 * Settings slot in the bottom nav currently (only Map / Obstacle / SOS), so needs a
 * decision on where this lives: a section on the SOS screen, or a new nav tab.
 */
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
            val isSelected = mode == selected
            val label = mode.label()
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

private fun AlertMode.label(): String = when (this) {
    AlertMode.VOICE_ONLY -> "Voice"
    AlertMode.VIBRATION_ONLY -> "Vibration"
    AlertMode.BOTH -> "Both"
}
