package com.example.androidlab.home

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidlab.R
import com.example.androidlab.core.ui.*
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.lesson.LessonCatalog

@Composable
internal fun LearningProfile(state: HomeUiState, padding: PaddingValues, buildLabel: String,
    onTheme: (ThemeMode) -> Unit, onDynamic: (Boolean) -> Unit) {
    val resources = LocalResources.current
    val haptic = rememberToggleHaptic()
    LazyColumn(Modifier.widthIn(max = 840.dp).fillMaxSize().consumeWindowInsets(padding),
        contentPadding = PaddingValues(16.dp, padding.calculateTopPadding() + 16.dp, 16.dp, padding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item(key = "progress", contentType = "progress") {
            Card(shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(stringResource(R.string.learning_progress), modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                    AnimatedNumber(state.learnedCount) { "$it / ${state.totalCount}" }
                    Text(stringResource(R.string.total_completion, if (state.totalCount == 0) 0 else state.learnedCount * 100 / state.totalCount), style = MaterialTheme.typography.labelLarge)
                    val experiments = LessonCatalog.all.filter { it.isInteractive }
                    val guides = LessonCatalog.all.filterNot { it.isInteractive }
                    ProgressTrack(stringResource(R.string.interactive), experiments.count { it.id in state.learnedLessonIds }, experiments.size)
                    ProgressTrack(stringResource(R.string.reading), guides.count { it.id in state.learnedLessonIds }, guides.size)
                }
            }
        }
        item(key = "training-progress", contentType = "progress") {
            Card(shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(resources.getString(R.string.training_profile_title), modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                    val solved = state.trainingSolved
                    if (solved == null) Text(resources.getString(R.string.training_profile_loading))
                    else {
                        AnimatedNumber(solved, style = MaterialTheme.typography.headlineSmall) { resources.getString(R.string.training_profile_count, it, state.trainingTotal) }
                        val progress = animateFloatAsState(solved.toFloat() / state.trainingTotal.coerceAtLeast(1), LabMotion.spatial(LocalMotionEnabled.current), label = "training-progress")
                        LinearProgressIndicator(progress = { progress.value.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceContainerHighest)
                    }
                }
            }
        }
        item(key = "preferences", contentType = "settings") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.preferences), Modifier.padding(start = 16.dp, bottom = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                Surface(shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f))) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.appearance), modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleSmall)
                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                            val icons = listOf(Icons.Outlined.BrightnessAuto, Icons.Outlined.LightMode, Icons.Outlined.DarkMode)
                            val labels = listOf(stringResource(R.string.theme_system), stringResource(R.string.theme_light), stringResource(R.string.theme_dark))
                            ThemeMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(state.themeMode == mode, { haptic(true); onTheme(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index, 3), icon = { Icon(icons[index], null, Modifier.size(18.dp)) }) {
                                    Text(labels[index], style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
                Surface(shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f))) {
                    ListItem(modifier = Modifier.toggleable(state.dynamicColor, enabled = Build.VERSION.SDK_INT >= 31, role = Role.Switch,
                            onValueChange = { haptic(it); onDynamic(it) }), content = { Text(stringResource(R.string.dynamic_color)) },
                        supportingContent = { Text(stringResource(if (Build.VERSION.SDK_INT >= 31) R.string.dynamic_color_note else R.string.dynamic_color_unavailable)) },
                        trailingContent = { Switch(state.dynamicColor, onCheckedChange = null, enabled = Build.VERSION.SDK_INT >= 31) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer))
                }
            }
        }
        item(key = "about", contentType = "settings") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.data_about), Modifier.padding(start = 16.dp, bottom = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                Surface(shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f))) {
                    ListItem(content = { Text(stringResource(R.string.app_version_label, buildLabel)) },
                        supportingContent = { Text(stringResource(R.string.app_scope, LessonCatalog.all.count { it.isInteractive }, LessonCatalog.all.count { !it.isInteractive })) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer))
                }
                Surface(shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f))) {
                    ListItem(content = { Text(stringResource(R.string.local_data)) }, supportingContent = { Text(stringResource(R.string.local_data_note)) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer))
                }
            }
        }
    }
}

@Composable
private fun ProgressTrack(label: String, completed: Int, total: Int) {
    val fraction = if (total == 0) 0f else completed.toFloat() / total
    val animated = animateFloatAsState(fraction, LabMotion.spatial(LocalMotionEnabled.current), label = "progress")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(stringResource(R.string.progress_fraction, completed, total, (fraction * 100).toInt()), style = MaterialTheme.typography.labelLarge)
        }
        LinearProgressIndicator(progress = { animated.value.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(8.dp),
            color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .14f),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
}
