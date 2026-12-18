package com.example.androidlab.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import com.example.androidlab.core.ui.LabMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Click feedback is independent of selection, so selecting the current tab also replays it. */
internal class NavigationIconFeedback {
    val scale = Animatable(1f)
    private var animation: Job? = null

    fun play(scope: CoroutineScope, enabled: Boolean) {
        animation?.cancel()
        animation = scope.launch {
            if (enabled) {
                // Retarget from the current size when a new tap interrupts the spring.
                scale.animateTo(.86f, tween(70, easing = FastOutSlowInEasing))
                scale.animateTo(1f, LabMotion.spatial(true))
            } else {
                scale.snapTo(1f)
            }
        }
    }
}
