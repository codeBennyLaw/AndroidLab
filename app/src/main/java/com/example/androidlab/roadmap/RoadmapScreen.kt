package com.example.androidlab.roadmap

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.example.androidlab.R
import com.example.androidlab.core.ui.*
import com.example.androidlab.model.Lesson
import com.example.androidlab.home.TabActivation

class RoadmapUiState(val expanded: MutableState<List<String>>, val sheet: MutableState<String?>) {
    fun expandAll() { expanded.value = (LearningRoadmap.stages + com.example.androidlab.curriculum.CoreRoadmap.stages).map { it.id }.distinct() }
    fun toggle(id: String) { expanded.value = if (id in expanded.value) expanded.value - id else expanded.value + id }
}

@Composable
fun rememberRoadmapState(learnedIds: Set<String>): RoadmapUiState {
    val initial = LearningRoadmap.nextLesson(learnedIds)?.let { com.example.androidlab.curriculum.CoreIndex.stageById[it.id] ?: LearningRoadmap.stageFor(it.id)?.id } ?: "language"
    val expanded = rememberSaveable { mutableStateOf(listOf(initial)) }
    val sheet = rememberSaveable { mutableStateOf<String?>(null) }
    return remember(expanded, sheet) { RoadmapUiState(expanded, sheet) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadmapScreen(learnedIds: Set<String>, padding: PaddingValues, onOpenLesson: (String) -> Unit,
    state: RoadmapUiState = rememberRoadmapState(learnedIds), selectedLessonId: String? = null,
    onOpenLearningEntry: (String, Int, Int?) -> Unit = { id, _, _ -> onOpenLesson(id) }, isActive: () -> Boolean = { true }) {
    val next = remember(learnedIds) { LearningRoadmap.nextLesson(learnedIds) }
    val motion = LocalMotionEnabled.current
    val uri = LocalUriHandler.current
    var extensions by rememberSaveable { mutableStateOf(false) }
    val stages = remember(extensions) {
        if (!extensions) com.example.androidlab.curriculum.CoreRoadmap.stages
        else LearningRoadmap.stages.map { stage -> stage.copy(topics = stage.topics.filter { it.lessonId !in com.example.androidlab.curriculum.CoreIndex.ids }) }.filter { it.topics.isNotEmpty() }
    }
    LazyColumn(Modifier.widthIn(max = 840.dp).fillMaxSize().consumeWindowInsets(padding).testTag("roadmap-tree"),
        contentPadding = PaddingValues(16.dp, padding.calculateTopPadding() + 12.dp, 16.dp, padding.calculateBottomPadding() + 24.dp)) {
        item(key = "intro", contentType = "intro") {
            Column(Modifier.animateItem(LabMotion.effects(motion), LabMotion.spatial(motion), LabMotion.effects(motion)), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.roadmap_headline), style = MaterialTheme.typography.headlineSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(!extensions, { extensions = false }, { Text("核心主线 54") })
                    FilterChip(extensions, { extensions = true }, { Text("拓展专题 36") })
                }
                Text(if (extensions) "专题导读与独立环境任务按实际能力标注。" else "第一次学 Android，先完成开发起步，再学 Kotlin 基础、界面、架构和数据。每课按场景、拆解、手操、闯关和总结连续学习。", style = MaterialTheme.typography.bodyMedium)
                if (!extensions) Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f)),
                    modifier = Modifier.fillMaxWidth().testTag("beginner-start-card")) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("零基础起点", style = MaterialTheme.typography.titleMedium)
                        Text("先认识 Android Studio、SDK、模拟器、adb、项目目录和 Logcat，再进入 Kotlin 变量、函数与集合。没有 Android 经验也可以从这里开始。",
                            style = MaterialTheme.typography.bodyMedium)
                        TextButton({ onOpenLesson("studio-first-app") }, contentPadding = PaddingValues(0.dp)) { Text("开始开发起步") }
                    }
                }
                com.example.androidlab.curriculum.LearningHubEntry(onOpenLearningEntry)
                if (next != null) NextLessonCard(next, learnedIds.isNotEmpty(), onOpenLesson)
                else Text(stringResource(R.string.available_completed))
                Surface(onClick = { onOpenLesson("project-filter") }, shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f)),
                    modifier = Modifier.fillMaxWidth().testTag("project-practice-entry")) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Outlined.Code, null)
                        Text(stringResource(R.string.project_practice), Modifier.weight(1f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null)
                    }
                }
            }
        }
        stages.forEachIndexed { index, stage ->
            val expanded = stage.id in state.expanded.value
            item(key = "stage-${stage.id}", contentType = "stage") {
                val arrow = animateFloatAsState(if (expanded) 180f else 0f, LabMotion.spatial(motion), label = "stage-arrow")
                val bottom = animateDpAsState(if (expanded) 4.dp else 20.dp, LabMotion.spatial(motion), label = "group-corner")
                val description = stringResource(if (expanded) R.string.expanded else R.string.collapsed)
                Surface(onClick = { state.toggle(stage.id) },
                    modifier = Modifier.fillMaxWidth().animateItem(LabMotion.effects(motion), LabMotion.spatial(motion), LabMotion.effects(motion))
                        .padding(top = 16.dp, bottom = 2.dp).testTag("stage-${stage.id}").semantics { stateDescription = description }
                        .graphicsLayer { shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp,
                            bottomStart = bottom.value.coerceAtLeast(0.dp), bottomEnd = bottom.value.coerceAtLeast(0.dp)); clip = true },
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f))) {
                    ListItem(content = { Text(stage.title, style = MaterialTheme.typography.titleMedium) },
                        supportingContent = { Text(stringResource(R.string.stage_counts, stage.topics.count { it.lessonId in learnedIds }, stage.topics.count { it.lessonId != null }, stage.topics.size)) },
                        leadingContent = { Text(stringResource(R.string.stage_number, index + 1), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium) },
                        trailingContent = { Icon(Icons.Outlined.ExpandMore, null, Modifier.graphicsLayer { rotationZ = arrow.value }) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer))
                }
            }
            if (expanded) {
                item(key = "outcome-${stage.id}", contentType = "outcome") {
                    Surface(Modifier.fillMaxWidth().animateItem(LabMotion.effects(motion), LabMotion.spatial(motion), LabMotion.effects(motion)).padding(bottom = 2.dp),
                        shape = RoundedCornerShape(4.dp), color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .62f))) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stage.outcome, style = MaterialTheme.typography.bodyMedium)
                            if (stage.prerequisites.isNotEmpty()) Text(stringResource(R.string.prerequisite_stages,
                                stage.prerequisites.joinToString("、") { id -> (stages + LearningRoadmap.stages).first { it.id == id }.title }),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                itemsIndexed(stage.topics, key = { _, topic -> "topic-${topic.id}" }, contentType = { _, _ -> "topic" }) { index, topic ->
                    val lesson = LearningRoadmap.lessonFor(topic)
                    val learned = topic.lessonId in learnedIds
                    val status = stringResource(when { learned -> R.string.learned; lesson == null -> R.string.planning; lesson.isInteractive -> R.string.interactive; else -> R.string.reading })
                    val track = if (learned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    Surface(onClick = { if (lesson != null) onOpenLesson(lesson.id) else state.sheet.value = topic.id },
                        modifier = Modifier.fillMaxWidth().animateItem(LabMotion.effects(motion), LabMotion.spatial(motion), LabMotion.effects(motion)).padding(bottom = 2.dp).testTag("topic-${topic.id}"),
                        shape = RoundedCornerShape(4.dp), color = if (topic.lessonId == selectedLessonId) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow) {
                        ListItem(content = { Text(topic.title) },
                            supportingContent = { Text(if (lesson != null) stringResource(R.string.lesson_topic_meta, lesson.difficulty.label, lesson.estimatedMinutes, status) else status) },
                            leadingContent = { Box(Modifier.width(20.dp).heightIn(min = 56.dp).drawBehind {
                                val x = size.width / 2
                                if (stage.topics.size > 1) drawLine(track.copy(alpha = .5f),
                                    Offset(x, if (index == 0) size.height / 2 else 0f),
                                    Offset(x, if (index == stage.topics.lastIndex) size.height / 2 else size.height), 2.dp.toPx())
                                drawCircle(track, 4.dp.toPx(), Offset(x, size.height / 2))
                            }) },
                            trailingContent = { if (lesson == null) Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) { Text(stringResource(R.string.planning), Modifier.padding(4.dp)) }
                                else Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null) },
                            colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent))
                    }
                }
                item(key = "reference-${stage.id}", contentType = "reference") {
                    Surface(Modifier.fillMaxWidth().animateItem(LabMotion.effects(motion), LabMotion.spatial(motion), LabMotion.effects(motion)),
                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        TextButton(onClick = { uri.openUri(stage.referenceUrl) }) { Text(stringResource(R.string.official_reference)) }
                    }
                }
            }
        }
    }
    TabActivation(isActive) { active ->
        val sheet = state.sheet.value
        if (!active && sheet != null) SideEffect { state.sheet.value = null }
        if (active && sheet != null) ModalBottomSheet(onDismissRequest = { state.sheet.value = null }) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (sheet == "coverage") {
                    Text(stringResource(R.string.coverage_title), style = MaterialTheme.typography.headlineSmall)
                    Text(stringResource(R.string.coverage_counts, LearningRoadmap.stages.size, LearningRoadmap.topics.size,
                        LearningRoadmap.topics.count { it.lessonId != null }, LearningRoadmap.topics.count { it.lessonId == null }))
                } else LearningRoadmap.topics.firstOrNull { it.id == sheet }?.let {
                    Text(it.title, style = MaterialTheme.typography.headlineSmall)
                    Text(stringResource(R.string.topic_scope), style = MaterialTheme.typography.titleMedium); Text(it.scope)
                    Text(stringResource(R.string.checkpoint), style = MaterialTheme.typography.titleMedium); Text(it.checkpoint)
                }
                Button(onClick = { state.sheet.value = null }, modifier = Modifier.align(Alignment.End)) { Text(stringResource(R.string.done)) }
            }
        }
    }
}

@Composable
private fun NextLessonCard(lesson: Lesson, started: Boolean, onOpenLesson: (String) -> Unit) {
    val compactHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    Card(shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(if (compactHeight) 16.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary) {
                    Icon(Icons.Outlined.School, null, Modifier.padding(12.dp).size(24.dp))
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

