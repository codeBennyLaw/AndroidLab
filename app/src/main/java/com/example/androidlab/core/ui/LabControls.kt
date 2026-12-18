package com.example.androidlab.core.ui

import androidx.compose.animation.*
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabTooltip(label: String, content: @Composable () -> Unit) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(label) } }, state = rememberTooltipState(), content = content,
    )
}

@Composable
fun LabIconButton(icon: ImageVector, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    LabTooltip(label) {
        IconButton(onClick, modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).labFocusRing(MaterialTheme.colorScheme.primary), enabled = enabled) { Icon(icon, label) }
    }
}

@Composable
fun rememberToggleHaptic(): (Boolean) -> Unit {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) { { enabled ->
        feedback.performHapticFeedback(if (enabled) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
    } }
}

@Composable
fun AnimatedNumber(value: Int, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.headlineLarge,
    text: (Int) -> String = { it.toString() }) {
    val motion = LocalMotionEnabled.current
    AnimatedContent(value, modifier, transitionSpec = {
        val direction = if (targetState > initialState) 1 else -1
        ((slideInVertically(LabMotion.spatial(motion)) { direction * it / 2 } + fadeIn(LabMotion.effects(motion))) togetherWith
            (slideOutVertically(LabMotion.spatial(motion)) { -direction * it / 2 } + fadeOut(LabMotion.effects(motion))))
            .using(SizeTransform(clip = false))
    }, label = "number") { Text(text(it), style = style) }
}

@Composable
fun LabSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, label: String) {
    val haptic = rememberToggleHaptic()
    Switch(checked, { haptic(it); onCheckedChange(it) }, modifier.semantics { contentDescription = label })
}
