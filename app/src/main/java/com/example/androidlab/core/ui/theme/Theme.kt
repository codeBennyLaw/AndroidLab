package com.example.androidlab.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = LabNavy,
    onPrimary = Color.White,
    secondary = LabMint,
    onSecondary = Color.White,
    tertiary = LabAmber,
    background = LabCanvas,
    surface = Color.White,
    onBackground = LabInk,
    onSurface = LabInk,
)

private val DarkColors = darkColorScheme(
    primary = LabGreen,
    onPrimary = LabNavy,
    secondary = Color(0xFF70E1B1),
    onSecondary = LabNavy,
    tertiary = Color(0xFFFFC66D),
    background = Color(0xFF0B1725),
    surface = Color(0xFF13253A),
    onBackground = Color(0xFFE8EEF5),
    onSurface = Color(0xFFE8EEF5),
)

@Composable
fun AndroidLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = LabTypography,
        content = content,
    )
}

private val LabTypography = androidx.compose.material3.Typography().run {
    copy(
        headlineLarge = headlineLarge.copy(fontFeatureSettings = "kern"),
        titleLarge = titleLarge.copy(fontFeatureSettings = "kern"),
        bodyLarge = bodyLarge.copy(lineHeight = bodyLarge.fontSize * 1.45f),
    )
}
