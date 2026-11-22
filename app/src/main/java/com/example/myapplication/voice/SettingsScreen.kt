package com.example.myapplication.voice

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.util.LocaleHelper
import java.util.Locale

@Composable
fun SettingsScreen(
    alertMode: AlertMode,
    onAlertModeSelected: (AlertMode) -> Unit,
    ttsEnabled: Boolean = true,
    onTtsEnabledChanged: (Boolean) -> Unit = {},
    ttsRate: Float = 1.0f,
    onTtsRateSelected: (Float) -> Unit = {},
    fontScale: Float = 1.0f,
    onFontScaleSelected: (Float) -> Unit = {},
    userEmail: String? = null,
    onEditPreferencesClick: () -> Unit = {},
    onLogOutClick: () -> Unit = {},
    onLogInClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        lateinit var engine: TextToSpeech
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                if (LocaleHelper.getLanguage(context) == "zh") {
                    val res = engine.setLanguage(Locale.forLanguageTag("yue-HK"))
                    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(Locale("zh", "HK"))
                    }
                } else {
                    engine.setLanguage(Locale.US)
                }
                ttsReady = true
            }
        }
        ttsEngine = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    val sampleSpeech = stringResource(R.string.settings_tts_test_sample)
    val currentDensity = LocalDensity.current

    CompositionLocalProvider(
        LocalDensity provides Density(density = currentDensity.density, fontScale = fontScale)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                // 0. Account Section
                Text(
                    text = stringResource(R.string.settings_account_section),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                if (userEmail != null) {
                    Text(
                        text = stringResource(R.string.settings_account_logged_in_as, userEmail),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(
                        onClick = onEditPreferencesClick,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.settings_account_edit_preferences))
                    }
                    TextButton(onClick = onLogOutClick, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.settings_account_log_out))
                    }
                } else {
                    Text(
                        text = stringResource(R.string.settings_account_guest),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = onLogInClick,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.settings_account_log_in))
                    }
                }

                HorizontalDivider()

                // 1. Alert Mode Section
                Text(
                    text = "Alert mode",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AlertMode.entries.forEach { mode ->
                        val label = when (mode.name) {
                            "VOICE_ONLY", "VOICE" -> "Voice"
                            "VIBRATION_ONLY", "VIBRATION" -> "Vibration"
                            "BOTH" -> "Both"
                            else -> mode.name.replace("_ONLY", "").lowercase()
                                .replaceFirstChar { it.uppercase() }
                        }
                        SettingsPillButton(
                            label = label,
                            selected = alertMode == mode,
                            onClick = { onAlertModeSelected(mode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "Choose how NavEase should get your attention during walking guidance: spoken directions, vibration patterns, or both.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                // 2. Text-to-Speech Section
                Text(
                    text = stringResource(R.string.settings_tts_section),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.settings_tts_enable),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                    )
                    Switch(
                        checked = ttsEnabled,
                        onCheckedChange = onTtsEnabledChanged
                    )
                }

                if (ttsEnabled) {
                    Text(
                        text = stringResource(R.string.settings_tts_speed),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val speeds = listOf(
                            0.75f to stringResource(R.string.settings_tts_speed_slow),
                            1.0f to stringResource(R.string.settings_tts_speed_normal),
                            1.35f to stringResource(R.string.settings_tts_speed_fast)
                        )
                        speeds.forEach { (rateVal, label) ->
                            SettingsPillButton(
                                label = label,
                                selected = ttsRate == rateVal,
                                onClick = { onTtsRateSelected(rateVal) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (ttsReady) {
                                ttsEngine?.setSpeechRate(ttsRate)
                                ttsEngine?.speak(sampleSpeech, TextToSpeech.QUEUE_FLUSH, null, "tts_test")
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_tts_test_btn),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider()

                // 3. Font Size Section
                Text(
                    text = stringResource(R.string.settings_font_section),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val sizes = listOf(
                        0.85f to stringResource(R.string.settings_font_small),
                        1.0f to stringResource(R.string.settings_font_medium),
                        1.25f to stringResource(R.string.settings_font_large)
                    )
                    sizes.forEach { (scaleVal, label) ->
                        SettingsPillButton(
                            label = label,
                            selected = fontScale == scaleVal,
                            onClick = { onFontScaleSelected(scaleVal) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.settings_font_preview),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsPillButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        ),
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
