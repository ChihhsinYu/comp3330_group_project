package com.example.myapplication.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.R

@Composable
fun DemographicScreen(
    onContinueClick: (Demographic) -> Unit,
    modifier: Modifier = Modifier
) {
    var selected by remember { mutableStateOf(Demographic.NONE) }

    val options = listOf(
        Demographic.VISION_IMPAIRED to stringResource(R.string.demographic_vision),
        Demographic.HEARING_IMPAIRED to stringResource(R.string.demographic_hearing),
        Demographic.MOBILITY_IMPAIRED to stringResource(R.string.demographic_mobility),
        Demographic.ELDERLY to stringResource(R.string.demographic_elderly),
        Demographic.NONE to stringResource(R.string.demographic_none)
    )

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

        options.forEach { (demographic, label) ->
            FilterChip(
                selected = selected == demographic,
                onClick = { selected = demographic },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            )
        }

        Button(
            onClick = { onContinueClick(selected) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text(stringResource(R.string.demographic_continue))
        }
    }
}
