package com.virtualgamepad.parsec.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GamepadColorScheme = darkColorScheme(
    primary = Color(0xFF00BCF2),
    onPrimary = Color(0xFF00131A),
    primaryContainer = Color(0xFF004A5C),
    onPrimaryContainer = Color(0xFFC9F0FF),
    secondary = Color(0xFF107C10),
    onSecondary = Color(0xFF00120A),
    tertiary = Color(0xFFF2C200),
    background = Color(0xFF0B0C10),
    onBackground = Color(0xFFE8EAED),
    surface = Color(0xFF17191F),
    onSurface = Color(0xFFE8EAED),
    surfaceVariant = Color(0xFF262A32),
    onSurfaceVariant = Color(0xFFBFC5CE),
    outline = Color(0xFF3A4049),
    error = Color(0xFFD93025),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun VirtualGamepadTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GamepadColorScheme,
        content = content
    )
}