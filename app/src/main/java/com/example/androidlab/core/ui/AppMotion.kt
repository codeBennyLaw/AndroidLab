package com.example.androidlab.core.ui

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.staticCompositionLocalOf

/** Only leaf state changes use this scheme; pages use Navigation 3's own transitions. */
object LabMotion {
    val scheme = MotionScheme.expressive()
    fun <T> effects(enabled: Boolean): FiniteAnimationSpec<T> =
        if (enabled) scheme.fastEffectsSpec() else snap()
    fun <T> spatial(enabled: Boolean): FiniteAnimationSpec<T> =
        if (enabled) scheme.fastSpatialSpec() else snap()
    fun content(enabled: Boolean): ContentTransform = fadeIn(effects(enabled)) togetherWith fadeOut(effects(enabled))
}

// Test/preview override. Production animations respect Compose's system MotionDurationScale.
val LocalMotionEnabled = staticCompositionLocalOf { true }
