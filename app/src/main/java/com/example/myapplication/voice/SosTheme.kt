package com.example.myapplication.voice

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * No screen in this app is wrapped in a MaterialTheme, so Compose falls back to its
 * default (light) color scheme while rendering inside a transparent ComposeView over
 * the Activity's dark window background — text ends up near-black on black.
 * This wraps Navya's screens in an explicit dark, high-contrast scheme with a solid
 * Surface background, per the proposal's "high-contrast design" requirement
 * (target contrast ratio >= 4.5:1).
 */
private val NavEaseColorScheme = darkColorScheme(
    primary = Color(0xFFBB86FC),
    onPrimary = Color(0xFF000000),
    background = Color(0xFF121212),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFFFFFFF),
    error = Color(0xFFE53935),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun SosTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NavEaseColorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            content()
        }
    }
}
