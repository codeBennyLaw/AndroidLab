package com.example.androidlab.core.ui

import android.animation.ValueAnimator
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlinx.coroutines.delay

/** Shared timings follow the distance and purpose of the transition. */
object LabMotion {
    const val Feedback = 120
    const val Exit = 100
    const val Enter = 220
    const val Page = 300
    const val IdleDelay = 6_000L
    const val IdleCycles = 2
    fun <T> spec(enabled: Boolean, duration: Int = Enter): FiniteAnimationSpec<T> =
        if (enabled) tween(duration, easing = FastOutSlowInEasing) else snap()

    fun content(enabled: Boolean): ContentTransform =
        fadeIn(spec(enabled)) togetherWith fadeOut(spec(enabled, Exit))
}

val LocalMotionEnabled = staticCompositionLocalOf { true }
val LocalAmbientMotionEnabled = staticCompositionLocalOf { false }
private val LocalUserActivity = staticCompositionLocalOf<UserActivity?> { null }

private class UserActivity {
    var lastInput by mutableLongStateOf(SystemClock.uptimeMillis())
    var touching by mutableStateOf(false)
    fun record() { lastInput = SystemClock.uptimeMillis() }
}

/** Observe system changes once. Decoration also stops when touch exploration is active. */
@Composable
fun ProvideAppMotion(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val inspection = LocalInspectionMode.current
    val owner = LocalLifecycleOwner.current
    val accessibility = remember(context) { context.getSystemService(AccessibilityManager::class.java) }
    var enabled by remember { mutableStateOf(if (inspection) false else ValueAnimator.areAnimatorsEnabled()) }
    var exploring by remember { mutableStateOf(accessibility?.isTouchExplorationEnabled == true) }
    val activity = remember { UserActivity() }
    if (!inspection) {
        DisposableEffect(context, owner, accessibility) {
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) { enabled = ValueAnimator.areAnimatorsEnabled() }
            }
            val listener = AccessibilityManager.TouchExplorationStateChangeListener { exploring = it }
            val lifecycleObserver = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    enabled = ValueAnimator.areAnimatorsEnabled()
                    exploring = accessibility?.isTouchExplorationEnabled == true
                }
            }
            context.contentResolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer)
            accessibility?.addTouchExplorationStateChangeListener(listener)
            owner.lifecycle.addObserver(lifecycleObserver)
            onDispose {
                context.contentResolver.unregisterContentObserver(observer)
                accessibility?.removeTouchExplorationStateChangeListener(listener)
                owner.lifecycle.removeObserver(lifecycleObserver)
            }
        }
    }
    CompositionLocalProvider(LocalMotionEnabled provides enabled,
        LocalAmbientMotionEnabled provides (enabled && !exploring && !inspection),
        LocalUserActivity provides activity, content = content)
}

/** Watches without consuming input, preserving scrolling, clicks and platform back gestures. */
@Composable
fun Modifier.trackUserActivity(): Modifier {
    val activity = LocalUserActivity.current ?: return this
    return this.onPreviewKeyEvent { activity.record(); false }.pointerInput(activity) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.changes.any { it.pressed || it.previousPressed }) {
                    activity.touching = event.changes.any { it.pressed }
                    activity.record()
                }
            }
        }
    }
}

/** Two small pulses after a quiet pause, then static; never a perpetual loading indicator. */
@Composable
fun IdleLearningEmblem(isScrolling: () -> Boolean, modifier: Modifier = Modifier) {
    val activity = LocalUserActivity.current
    val motion = LocalMotionEnabled.current && LocalAmbientMotionEnabled.current
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val focused = LocalWindowInfo.current.isWindowFocused
    var visible by remember { mutableStateOf(false) }
    val pulse = remember { Animatable(1f) }
    val lastInput = activity?.lastInput
    val permitted = motion && visible && focused && lifecycle == Lifecycle.State.RESUMED &&
        !isScrolling() && activity?.touching != true
    LaunchedEffect(permitted, lastInput) {
        pulse.snapTo(1f)
        if (permitted) {
            delay(LabMotion.IdleDelay)
            repeat(LabMotion.IdleCycles) {
                pulse.animateTo(1.06f, tween(900, easing = FastOutSlowInEasing))
                pulse.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
            }
        }
    }
    Box(modifier.onVisibilityChanged(minFractionVisible = 0.8f) { visible = it }
        .testTag("idle-emblem").graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }) {
        Icon(Icons.Outlined.School, contentDescription = null, modifier = Modifier.size(24.dp))
    }
}
