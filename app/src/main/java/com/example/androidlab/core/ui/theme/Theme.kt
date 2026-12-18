package com.example.androidlab.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.androidlab.core.ui.LabMotion

private val LightColors = lightColorScheme(
    primary = Color(0xFF415F91),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF001B3E),
    secondary = Color(0xFF565F71),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDAE2F9),
    onSecondaryContainer = Color(0xFF131C2B),
    tertiary = Color(0xFF705575),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFAD8FD),
    onTertiaryContainer = Color(0xFF28132E),
    surface = Color(0xFFFBFCFF),
    background = Color(0xFFFBFCFF),
    onBackground = Color(0xFF191C20),
    onSurface = Color(0xFF191C20),
    onSurfaceVariant = Color(0xFF44474F),
    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC4C6D0),
    surfaceContainerLow = Color(0xFFF1F3F8),
    surfaceContainer = Color(0xFFE9ECF2),
    surfaceContainerHigh = Color(0xFFE1E5EC),
    surfaceContainerHighest = Color(0xFFD9DEE6),
    surfaceContainerLowest = Color.White,
    surfaceDim = Color(0xFFD9D9E0),
    surfaceBright = Color(0xFFF9F9FF),
    surfaceVariant = Color(0xFFE0E2EC),
    inverseSurface = Color(0xFF2E3036),
    inverseOnSurface = Color(0xFFF0F0F7),
    inversePrimary = Color(0xFFAAC7FF),
    surfaceTint = Color(0xFF415F91),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFAAC7FF),
    onPrimary = Color(0xFF0A305F),
    primaryContainer = Color(0xFF284777),
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary = Color(0xFFBEC6DC),
    onSecondary = Color(0xFF283141),
    secondaryContainer = Color(0xFF3E4759),
    onSecondaryContainer = Color(0xFFDAE2F9),
    tertiary = Color(0xFFDDBCE0),
    onTertiary = Color(0xFF3F2845),
    tertiaryContainer = Color(0xFF573E5D),
    onTertiaryContainer = Color(0xFFFAD8FD),
    surface = Color(0xFF101318),
    background = Color(0xFF101318),
    onBackground = Color(0xFFE2E2E9),
    onSurface = Color(0xFFE2E2E9),
    onSurfaceVariant = Color(0xFFC4C6D0),
    outline = Color(0xFF8E9099),
    outlineVariant = Color(0xFF44474F),
    surfaceContainerLow = Color(0xFF191D23),
    surfaceContainer = Color(0xFF20242B),
    surfaceContainerHigh = Color(0xFF292E36),
    surfaceContainerHighest = Color(0xFF333943),
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceDim = Color(0xFF111318),
    surfaceBright = Color(0xFF37393E),
    surfaceVariant = Color(0xFF44474F),
    inverseSurface = Color(0xFFE2E2E9),
    inverseOnSurface = Color(0xFF2E3036),
    inversePrimary = Color(0xFF415F91),
    surfaceTint = Color(0xFFAAC7FF),
)

private val LabShapes = Shapes(extraSmall = RoundedCornerShape(4.dp), small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp), large = RoundedCornerShape(20.dp), extraLarge = RoundedCornerShape(24.dp))
private val LabTypography = androidx.compose.material3.Typography().let { base ->
    base.copy(
        bodyLarge = base.bodyLarge.copy(lineHeight = 24.sp, fontFeatureSettings = "tnum"),
        bodyMedium = base.bodyMedium.copy(lineHeight = 21.sp, fontFeatureSettings = "tnum"),
        bodySmall = base.bodySmall.copy(lineHeight = 18.sp, fontFeatureSettings = "tnum"),
        headlineLarge = base.headlineLarge.copy(fontFeatureSettings = "tnum"),
        headlineMedium = base.headlineMedium.copy(fontFeatureSettings = "tnum"),
        headlineSmall = base.headlineSmall.copy(fontFeatureSettings = "tnum"),
        titleLarge = base.titleLarge.copy(fontFeatureSettings = "tnum"),
        titleMedium = base.titleMedium.copy(fontFeatureSettings = "tnum"),
        titleSmall = base.titleSmall.copy(fontFeatureSettings = "tnum"),
        labelLarge = base.labelLarge.copy(fontFeatureSettings = "tnum"),
        labelMedium = base.labelMedium.copy(fontFeatureSettings = "tnum"),
        labelSmall = base.labelSmall.copy(fontFeatureSettings = "tnum"),
    )
}

@Composable
fun AndroidLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val dynamicLight = remember(context) {
        if (Build.VERSION.SDK_INT >= 31) dynamicLightColorScheme(context) else null
    }
    val dynamicDark = remember(context) {
        if (Build.VERSION.SDK_INT >= 31) dynamicDarkColorScheme(context) else null
    }
    val targetColors = remember(context, darkTheme, dynamicColor, dynamicLight, dynamicDark) {
        when {
            dynamicColor && darkTheme -> dynamicDark ?: DarkColors
            dynamicColor -> dynamicLight ?: LightColors
            darkTheme -> DarkColors
            else -> LightColors
        }
    }
    val colors = animateColorScheme(targetColors)
    MaterialTheme(
        colorScheme = colors,
        typography = LabTypography,
        shapes = LabShapes,
        motionScheme = LabMotion.scheme,
        content = content,
    )
}

/**
 * Drives the complete scheme with one progress value so every Material component
 * crosses the same visual boundary on the same frame. Individual color animations
 * make a large screen schedule many independent state updates and can stagger them.
 */
@Composable
private fun animateColorScheme(target: ColorScheme): ColorScheme {
    val transition = updateTransition(targetState = target, label = "theme-color-scheme")
    val progress by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 260, easing = FastOutSlowInEasing) },
        label = "theme-color-progress",
    ) { state -> if (state === target) 1f else 0f }
    val from = transition.currentState
    val to = transition.targetState
    return from.lerpTo(to, progress)
}

private fun ColorScheme.lerpTo(target: ColorScheme, fraction: Float): ColorScheme {
    val t = fraction.coerceIn(0f, 1f)
    return copy(
        primary = lerp(primary, target.primary, t),
        onPrimary = lerp(onPrimary, target.onPrimary, t),
        primaryContainer = lerp(primaryContainer, target.primaryContainer, t),
        onPrimaryContainer = lerp(onPrimaryContainer, target.onPrimaryContainer, t),
        inversePrimary = lerp(inversePrimary, target.inversePrimary, t),
        secondary = lerp(secondary, target.secondary, t),
        onSecondary = lerp(onSecondary, target.onSecondary, t),
        secondaryContainer = lerp(secondaryContainer, target.secondaryContainer, t),
        onSecondaryContainer = lerp(onSecondaryContainer, target.onSecondaryContainer, t),
        tertiary = lerp(tertiary, target.tertiary, t),
        onTertiary = lerp(onTertiary, target.onTertiary, t),
        tertiaryContainer = lerp(tertiaryContainer, target.tertiaryContainer, t),
        onTertiaryContainer = lerp(onTertiaryContainer, target.onTertiaryContainer, t),
        background = lerp(background, target.background, t),
        onBackground = lerp(onBackground, target.onBackground, t),
        surface = lerp(surface, target.surface, t),
        onSurface = lerp(onSurface, target.onSurface, t),
        surfaceVariant = lerp(surfaceVariant, target.surfaceVariant, t),
        onSurfaceVariant = lerp(onSurfaceVariant, target.onSurfaceVariant, t),
        surfaceTint = lerp(surfaceTint, target.surfaceTint, t),
        inverseSurface = lerp(inverseSurface, target.inverseSurface, t),
        inverseOnSurface = lerp(inverseOnSurface, target.inverseOnSurface, t),
        error = lerp(error, target.error, t),
        onError = lerp(onError, target.onError, t),
        errorContainer = lerp(errorContainer, target.errorContainer, t),
        onErrorContainer = lerp(onErrorContainer, target.onErrorContainer, t),
        outline = lerp(outline, target.outline, t),
        outlineVariant = lerp(outlineVariant, target.outlineVariant, t),
        scrim = lerp(scrim, target.scrim, t),
        surfaceBright = lerp(surfaceBright, target.surfaceBright, t),
        surfaceDim = lerp(surfaceDim, target.surfaceDim, t),
        surfaceContainer = lerp(surfaceContainer, target.surfaceContainer, t),
        surfaceContainerHigh = lerp(surfaceContainerHigh, target.surfaceContainerHigh, t),
        surfaceContainerHighest = lerp(surfaceContainerHighest, target.surfaceContainerHighest, t),
        surfaceContainerLow = lerp(surfaceContainerLow, target.surfaceContainerLow, t),
        surfaceContainerLowest = lerp(surfaceContainerLowest, target.surfaceContainerLowest, t),
        primaryFixed = lerp(primaryFixed, target.primaryFixed, t),
        primaryFixedDim = lerp(primaryFixedDim, target.primaryFixedDim, t),
        onPrimaryFixed = lerp(onPrimaryFixed, target.onPrimaryFixed, t),
        onPrimaryFixedVariant = lerp(onPrimaryFixedVariant, target.onPrimaryFixedVariant, t),
        secondaryFixed = lerp(secondaryFixed, target.secondaryFixed, t),
        secondaryFixedDim = lerp(secondaryFixedDim, target.secondaryFixedDim, t),
        onSecondaryFixed = lerp(onSecondaryFixed, target.onSecondaryFixed, t),
        onSecondaryFixedVariant = lerp(onSecondaryFixedVariant, target.onSecondaryFixedVariant, t),
        tertiaryFixed = lerp(tertiaryFixed, target.tertiaryFixed, t),
        tertiaryFixedDim = lerp(tertiaryFixedDim, target.tertiaryFixedDim, t),
        onTertiaryFixed = lerp(onTertiaryFixed, target.onTertiaryFixed, t),
        onTertiaryFixedVariant = lerp(onTertiaryFixedVariant, target.onTertiaryFixedVariant, t),
    )
}
