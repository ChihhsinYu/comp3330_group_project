package com.example.myapplication.ui.report

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportScreen(
    latitude: Double,
    longitude: Double,
    reporterId: String,
    onSubmitted: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showCamera by remember { mutableStateOf(true) }

    LaunchedEffect(state.submitted) {
        if (state.submitted) onSubmitted()
    }

    if (showCamera && state.photoUri == null) {
        CameraCaptureScreen { uri ->
            showCamera = false
            viewModel.onPhotoSelected(uri)
        }
        return
    }

    val confirmTitle = stringResource(R.string.report_confirm_title)
    val submitLabel = stringResource(R.string.report_submit)
    val retakeLabel = stringResource(R.string.report_retake)
    val previewCd = stringResource(R.string.report_photo_preview_cd)

    val previewBitmap = remember(state.photoUri) {
        state.photoUri?.path?.let { path ->
            BitmapFactory.decodeFile(path)?.asImageBitmap()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = confirmTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { contentDescription = confirmTitle }
        )

        if (state.scoutBadgeTitle.isNotBlank()) {
            val pointsText = stringResource(
                R.string.report_scout_points,
                state.scoutBadgeTitle,
                state.scoutPoints
            )
            Text(
                text = pointsText,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { contentDescription = pointsText }
            )
        }

        if (previewBitmap != null) {
            Image(
                bitmap = previewBitmap,
                contentDescription = previewCd,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }

        if (state.isAnalyzing) {
            val analysingText = stringResource(R.string.report_analysing)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(24.dp)
                        .semantics { contentDescription = analysingText }
                )
                Text(
                    text = analysingText,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Text(
            text = stringResource(R.string.report_suggested_tags),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            state.suggestedTags.forEach { tagKey ->
                val isSelected = state.selectedTags.contains(tagKey)
                val localizedTag = localizedTagLabel(tagKey)
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.toggleTag(tagKey) },
                    label = {
                        Text(
                            text = localizedTag,
                            fontSize = 16.sp
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .semantics {
                            contentDescription = "$localizedTag, " + if (isSelected) "selected" else "not selected"
                        }
                )
            }
        }

        Text(
            text = stringResource(R.string.report_severity),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf("blocks_route", "passable_with_difficulty").forEach { sev ->
                val isSelected = state.severity == sev
                val labelText = when (sev) {
                    "blocks_route" -> stringResource(R.string.report_sev_blocks)
                    "passable_with_difficulty" -> stringResource(R.string.report_sev_passable)
                    else -> sev.replace("_", " ")
                }
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setSeverity(sev) },
                    label = {
                        Text(
                            text = labelText,
                            fontSize = 16.sp
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .semantics {
                            contentDescription = "$labelText, " + if (isSelected) "selected" else "not selected"
                        }
                )
            }
        }

        state.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { contentDescription = it }
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    viewModel.retakePhoto()
                    showCamera = true
                },
                enabled = !state.isSubmitting,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .semantics { contentDescription = retakeLabel }
            ) {
                Text(text = retakeLabel, fontSize = 16.sp)
            }

            Button(
                onClick = { viewModel.submit(latitude, longitude, reporterId) },
                enabled = !state.isSubmitting && state.photoUri != null,
                modifier = Modifier
                    .weight(1.4f)
                    .heightIn(min = 52.dp)
                    .semantics { contentDescription = submitLabel }
            ) {
                Text(
                    text = if (state.isSubmitting) stringResource(R.string.report_submitting)
                    else submitLabel,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun localizedTagLabel(tagKey: String): String {
    return when (tagKey) {
        "stairs" -> stringResource(R.string.tag_stairs)
        "construction" -> stringResource(R.string.tag_construction)
        "narrow_path" -> stringResource(R.string.tag_narrow_path)
        "steep_slope" -> stringResource(R.string.tag_steep_slope)
        "uneven_ground" -> stringResource(R.string.tag_uneven_ground)
        else -> tagKey
    }
}
