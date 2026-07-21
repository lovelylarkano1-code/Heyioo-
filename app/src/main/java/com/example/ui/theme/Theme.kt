package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    secondary = CyanSecondary,
    onSecondary = CyanOnSecondary,
    tertiary = BlueAccent,
    background = NavyDarkBackground,
    onBackground = TextWhitePrimary,
    surface = NavySurface,
    onSurface = TextWhitePrimary,
    surfaceVariant = NavyCardContainer,
    onSurfaceVariant = TextGraySecondary,
    error = ErrorRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to sleek user-friendly Dark Mode as requested
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
