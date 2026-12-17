package com.example.androidlab.roadmap

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.androidlab.R

@Composable
fun RoadmapScreen(learnedIds: Set<String>, padding: PaddingValues, onOpenLesson: (String) -> Unit) {
    val next = remember(learnedIds) { LearningRoadmap.nextLesson(learnedIds) }
    val initialStage = next?.let { LearningRoadmap.stageFor(it.id)?.id } ?: LearningRoadmap.stages.first().id
    var expandedStages by rememberSaveable { mutableStateOf(listOf(initialStage)) }
    var pendingTopicId by rememberSaveable { mutableStateOf<String?>(null) }
    val uriHandler = LocalUriHandler.current
    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize().consumeWindowInsets(padding).testTag("roadmap-tree"),
        contentPadding = PaddingValues(16.dp, padding.calculateTopPadding() + 12.dp, 16.dp, padding.calculateBottomPadding() + 24.dp),
    ) {
        item(key = "intro", contentType = "intro") {
            Column(Modifier.padding(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.roadmap_headline), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.roadmap_intro), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.coverage_title), style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(R.string.coverage_counts, LearningRoadmap.stages.size,
                            LearningRoadmap.topics.size, LearningRoadmap.topics.count { it.lessonId != null },
                            LearningRoadmap.topics.count { it.lessonId == null }), style = MaterialTheme.typography.bodyMedium)
                        Text(stringResource(R.string.coverage_note), style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (next != null) {
                    Card(onClick = { onOpenLesson(next.id) },
                        modifier = Modifier.fillMaxWidth().testTag("next-lesson"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.next_lesson), style = MaterialTheme.typography.labelLarge)
                            Text(next.title, style = MaterialTheme.typography.titleLarge)
                            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null)
                        }
                    }
                } else {
                    Text(stringResource(R.string.available_completed), style = MaterialTheme.typography.titleMedium)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { expandedStages = LearningRoadmap.stages.map { it.id } }) { Text(stringResource(R.string.expand_all)) }
                    TextButton(onClick = { expandedStages = emptyList() }) { Text(stringResource(R.string.collapse_all)) }
                }
            }
        }
        LearningRoadmap.stages.forEachIndexed { index, stage ->
            val expanded = stage.id in expandedStages
            item(key = "stage-${stage.id}", contentType = "stage") {
                val expandedDescription = stringResource(if (expanded) R.string.expanded else R.string.collapsed)
                OutlinedCard(
                    onClick = { expandedStages = if (expanded) expandedStages - stage.id else expandedStages + stage.id },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("stage-${stage.id}")
                        .semantics { stateDescription = expandedDescription },
                ) {
                    ListItem(
                        supportingContent = {
                            Text(stringResource(R.string.stage_counts,
                                stage.topics.count { it.lessonId in learnedIds },
                                stage.topics.count { it.lessonId != null }, stage.topics.size))
                        },
                        leadingContent = { Text("%02d".format(index + 1), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium) },
                        trailingContent = { Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) { Text(stage.title, style = MaterialTheme.typography.titleMedium) }
                }
            }
            if (expanded) {
                item(key = "outcome-${stage.id}", contentType = "outcome") {
                    Column(Modifier.padding(start = 24.dp, top = 16.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stage.outcome, style = MaterialTheme.typography.bodyMedium)
                        if (stage.prerequisites.isNotEmpty()) {
                            val names = stage.prerequisites.map { id -> LearningRoadmap.stages.first { it.id == id }.title }
                            Text(stringResource(R.string.prerequisite_stages, names.joinToString("、")), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                itemsIndexed(stage.topics, key = { _, topic -> "topic-${topic.id}" }, contentType = { _, _ -> "topic" }) { topicIndex, topic ->
                    val lesson = LearningRoadmap.lessonFor(topic)
                    val learned = lesson?.id in learnedIds
                    val status = stringResource(when {
                        learned -> R.string.learned
                        lesson == null -> R.string.planned
                        lesson.isInteractive -> R.string.interactive
                        else -> R.string.reading
                    })
                    val line = MaterialTheme.colorScheme.outlineVariant
                    val label = if (lesson != null) "${lesson.difficulty.label} · ${lesson.estimatedMinutes} min · $status" else status
                    TextButton(
                        onClick = { if (lesson != null) onOpenLesson(lesson.id) else pendingTopicId = topic.id },
                        modifier = Modifier.fillMaxWidth().testTag("topic-${topic.id}").drawBehind {
                            val x = if (layoutDirection == LayoutDirection.Ltr) 24.dp.toPx() else size.width - 24.dp.toPx()
                            drawLine(line, Offset(x, 0f), Offset(x, if (topicIndex == stage.topics.lastIndex) size.height / 2 else size.height), 1.dp.toPx())
                            val end = if (layoutDirection == LayoutDirection.Ltr) x + 16.dp.toPx() else x - 16.dp.toPx()
                            drawLine(line, Offset(x, size.height / 2), Offset(end, size.height / 2), 1.dp.toPx())
                        },
                        contentPadding = PaddingValues(start = 48.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
                    ) {
                        Icon(when {
                            learned -> Icons.Outlined.CheckCircle
                            lesson == null -> Icons.Outlined.Schedule
                            lesson.isInteractive -> Icons.Outlined.Science
                            else -> Icons.AutoMirrored.Outlined.MenuBook
                        }, null, Modifier.size(20.dp), tint = if (learned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(topic.title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
                            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                item(key = "reference-${stage.id}", contentType = "reference") {
                    TextButton(onClick = { uriHandler.openUri(stage.referenceUrl) }, modifier = Modifier.padding(start = 36.dp, bottom = 12.dp)) {
                        Text(stringResource(R.string.official_reference))
                    }
                }
            }
        }
    }
    val topic = pendingTopicId?.let { id -> LearningRoadmap.topics.firstOrNull { it.id == id } }
    if (topic != null) {
        AlertDialog(onDismissRequest = { pendingTopicId = null },
            icon = { Icon(Icons.Outlined.Schedule, null) }, title = { Text(topic.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.planned_explanation))
                    Text(stringResource(R.string.topic_scope), style = MaterialTheme.typography.titleSmall); Text(topic.scope)
                    Text(stringResource(R.string.checkpoint), style = MaterialTheme.typography.titleSmall); Text(topic.checkpoint)
                }
            },
            confirmButton = { TextButton(onClick = { pendingTopicId = null }) { Text(stringResource(R.string.done)) } })
    }
}

