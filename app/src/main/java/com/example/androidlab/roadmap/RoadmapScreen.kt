package com.example.androidlab.roadmap

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import com.example.androidlab.core.ui.LabMotion
import com.example.androidlab.core.ui.LocalMotionEnabled
import com.example.androidlab.core.ui.IdleLearningEmblem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.androidlab.R
import com.example.androidlab.model.Lesson

@Composable
fun RoadmapScreen(learnedIds: Set<String>, padding: PaddingValues, onOpenLesson: (String) -> Unit) {
    val next = remember(learnedIds) { LearningRoadmap.nextLesson(learnedIds) }
    val initialStage = next?.let { LearningRoadmap.stageFor(it.id)?.id } ?: LearningRoadmap.stages.first().id
    var expandedStages by rememberSaveable { mutableStateOf(listOf(initialStage)) }
    var pendingTopicId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCoverage by rememberSaveable { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val listState = rememberLazyListState()
    val motion = LocalMotionEnabled.current
    LazyColumn(
        state = listState,
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize().consumeWindowInsets(padding).testTag("roadmap-tree"),
        contentPadding = PaddingValues(16.dp, padding.calculateTopPadding() + 12.dp, 16.dp, padding.calculateBottomPadding() + 24.dp),
    ) {
        item(key = "intro", contentType = "intro") {
            Column(Modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.roadmap_headline), style = MaterialTheme.typography.headlineSmall)
                if (next != null) {
                    NextLessonCard(next, learnedIds.isNotEmpty(), { listState.isScrollInProgress }, onOpenLesson)
                } else {
                    Text(stringResource(R.string.available_completed), style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = { showCoverage = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Info, null, Modifier.size(20.dp))
                    Text(stringResource(R.string.coverage_short, LearningRoadmap.topics.count { it.lessonId != null }, LearningRoadmap.topics.size),
                        Modifier.weight(1f).padding(horizontal = 12.dp), style = MaterialTheme.typography.bodyMedium)
                    Icon(Icons.Outlined.ExpandMore, null, Modifier.size(20.dp))
                }
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { expandedStages = LearningRoadmap.stages.map { it.id } }) { Text(stringResource(R.string.expand_all)) }
                    TextButton(onClick = { expandedStages = emptyList() }) { Text(stringResource(R.string.collapse_all)) }
                }
            }
        }
        LearningRoadmap.stages.forEachIndexed { index, stage ->
            val expanded = stage.id in expandedStages
            item(key = "stage-${stage.id}", contentType = "stage") {
                val expandedDescription = stringResource(if (expanded) R.string.expanded else R.string.collapsed)
                val arrow by animateFloatAsState(if (expanded) 180f else 0f, LabMotion.spec(motion), label = "stage-arrow")
                OutlinedCard(
                    onClick = { expandedStages = if (expanded) expandedStages - stage.id else expandedStages + stage.id },
                    modifier = Modifier.animateItem(fadeInSpec = LabMotion.spec(motion), placementSpec = LabMotion.spec(motion),
                        fadeOutSpec = LabMotion.spec(motion, LabMotion.Exit)).fillMaxWidth().padding(top = 8.dp).testTag("stage-${stage.id}")
                        .semantics { stateDescription = expandedDescription },
                    shape = MaterialTheme.shapes.large,
                ) {
                    ListItem(
                        supportingContent = {
                            Text(stringResource(R.string.stage_counts,
                                stage.topics.count { it.lessonId in learnedIds },
                                stage.topics.count { it.lessonId != null }, stage.topics.size))
                        },
                        leadingContent = { Text("%02d".format(index + 1), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium) },
                        trailingContent = { Icon(Icons.Outlined.ExpandMore, null, Modifier.graphicsLayer { rotationZ = arrow }) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) { Text(stage.title, style = MaterialTheme.typography.titleMedium) }
                }
            }
            if (expanded) {
                item(key = "outcome-${stage.id}", contentType = "outcome") {
                    Column(Modifier.animateItem(fadeInSpec = LabMotion.spec(motion), placementSpec = LabMotion.spec(motion),
                        fadeOutSpec = LabMotion.spec(motion, LabMotion.Exit)).padding(start = 24.dp, top = 16.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        modifier = Modifier.animateItem(fadeInSpec = LabMotion.spec(motion), placementSpec = LabMotion.spec(motion),
                            fadeOutSpec = LabMotion.spec(motion, LabMotion.Exit)).fillMaxWidth().testTag("topic-${topic.id}").drawBehind {
                            val x = if (layoutDirection == LayoutDirection.Ltr) 24.dp.toPx() else size.width - 24.dp.toPx()
                            drawLine(line, Offset(x, 0f), Offset(x, if (topicIndex == stage.topics.lastIndex) size.height / 2 else size.height), 1.dp.toPx())
                            val end = if (layoutDirection == LayoutDirection.Ltr) x + 16.dp.toPx() else x - 16.dp.toPx()
                            drawLine(line, Offset(x, size.height / 2), Offset(end, size.height / 2), 1.dp.toPx())
                        },
                        contentPadding = PaddingValues(start = 48.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
                        shape = MaterialTheme.shapes.medium,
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
                    TextButton(onClick = { uriHandler.openUri(stage.referenceUrl) }, modifier = Modifier.animateItem(
                        fadeInSpec = LabMotion.spec(motion), placementSpec = LabMotion.spec(motion), fadeOutSpec = LabMotion.spec(motion, LabMotion.Exit))
                        .padding(start = 36.dp, bottom = 12.dp)) {
                        Text(stringResource(R.string.official_reference))
                    }
                }
            }
        }
    }
    if (showCoverage) {
        AlertDialog(onDismissRequest = { showCoverage = false },
            title = { Text(stringResource(R.string.coverage_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(stringResource(R.string.coverage_counts, LearningRoadmap.stages.size, LearningRoadmap.topics.size,
                        LearningRoadmap.topics.count { it.lessonId != null }, LearningRoadmap.topics.count { it.lessonId == null }))
                    Text(stringResource(R.string.coverage_note))
                    Text(stringResource(R.string.roadmap_intro))
                }
            }, confirmButton = { TextButton(onClick = { showCoverage = false }) { Text(stringResource(R.string.done)) } })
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

@Composable
private fun NextLessonCard(lesson: Lesson, started: Boolean, isScrolling: () -> Boolean, onOpenLesson: (String) -> Unit) {
    val compactHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    Card(shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(if (compactHeight) 16.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary) {
                    IdleLearningEmblem(isScrolling, Modifier.padding(12.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.next_lesson), style = MaterialTheme.typography.labelLarge)
                    if (compactHeight) Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.lesson_meta, lesson.difficulty.label, lesson.estimatedMinutes),
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            if (!compactHeight) Text(lesson.title, style = MaterialTheme.typography.titleLarge)
            Button(onClick = { onOpenLesson(lesson.id) }, modifier = Modifier.testTag("next-lesson")) {
                Text(stringResource(if (started) R.string.continue_learning else R.string.start_learning))
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(20.dp))
            }
        }
    }
}

