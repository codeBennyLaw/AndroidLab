package com.example.androidlab.lesson

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.androidlab.R
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.androidlab.data.LifecycleEvent
import com.example.androidlab.data.LabNote
import com.example.androidlab.demo.xmlviews.RecyclerViewDemoActivity
import com.example.androidlab.demo.platform.EdgeToEdgeDemoActivity
import com.example.androidlab.model.DemoType
import com.example.androidlab.model.Lesson
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.animation.AnimatedContent
import com.example.androidlab.core.ui.LabMotion
import com.example.androidlab.core.ui.LocalMotionEnabled

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import com.example.androidlab.core.ui.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lesson: Lesson,
    isLearned: Boolean,
    lifecycleEvents: List<LifecycleEvent>,
    labNotes: List<LabNote>,
    onBack: () -> Unit,
    onToggleLearned: () -> Unit,
    onClearLifecycle: () -> Unit,
    onAddLabNote: (String) -> Unit,
    onDeleteLabNote: (Long) -> Unit,
    showBack: Boolean = true,
    trainingDao: com.example.androidlab.data.local.TrainingDao? = null,
) {
    val context = LocalContext.current
    val motion = LocalMotionEnabled.current
    val pager = rememberPagerState(pageCount = { 3 })
    val listStates = List(3) { rememberLazyListState() }
    val direction = androidx.compose.ui.platform.LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val haptic = rememberToggleHaptic()
    val currentToggle by rememberUpdatedState(onToggleLearned)
    var feedbackJob by remember { mutableStateOf<Job?>(null) }
    val undo = stringResource(R.string.undo)
    val markedMessage = stringResource(if (isLearned) R.string.unmarked_feedback else R.string.marked_feedback)
    val copiedMessage = stringResource(R.string.code_copied)
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val labels = listOf(stringResource(R.string.overview), stringResource(if (lesson.isInteractive) R.string.interactive else R.string.reading), stringResource(R.string.practice))
    Scaffold(modifier = Modifier.onPreviewKeyEvent {
            if (it.type == KeyEventType.KeyDown && it.nativeKeyEvent.repeatCount == 0 && it.isCtrlPressed && it.key == Key.Tab) {
                val next = (pager.currentPage + if (it.isShiftPressed) 2 else 1) % 3
                scope.launch { pager.animateScrollToPage(next) }; true
            } else false
        }.nestedScroll(scroll.nestedScrollConnection), contentWindowInsets = WindowInsets.safeDrawing.union(WindowInsets.ime),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                LargeTopAppBar(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 4.dp), scrollBehavior = scroll,
                    navigationIcon = { if (showBack) LabIconButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back), onClick = onBack) },
                    title = { Text(lesson.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    actions = {
                        val label = stringResource(if (isLearned) R.string.unmark_learned else R.string.mark_learned)
                        LabTooltip(label) {
                            val completionColor by animateColorAsState(if (isLearned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer, LabMotion.effects(motion), label = "completion-color")
                            FilledTonalButton(onClick = {
                                val it = !isLearned
                                haptic(it); currentToggle()
                                feedbackJob?.cancel(); snackbar.currentSnackbarData?.dismiss()
                                feedbackJob = scope.launch {
                                    if (snackbar.showSnackbar(markedMessage, undo) == SnackbarResult.ActionPerformed) { haptic(!it); currentToggle() }
                                }
                            }, modifier = Modifier.semantics { contentDescription = label }.padding(end = 8.dp).animateContentSize(LabMotion.spatial(motion))) {
                                AnimatedContent(isLearned, transitionSpec = { LabMotion.content(motion) }, label = "detail-completed") {
                                    Icon(if (it) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle, null, tint = completionColor)
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(if (isLearned) R.string.learned_state else R.string.mark_learned_short))
                            }
                        }
                    })
                PrimaryScrollableTabRow(selectedTabIndex = pager.currentPage, edgePadding = 4.dp, minTabWidth = 0.dp, modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(), indicator = {
                    TabRowDefaults.PrimaryIndicator(width = androidx.compose.ui.unit.Dp.Unspecified, modifier = Modifier.tabIndicatorLayout { measurable, constraints, positions ->
                        val current = pager.currentPage
                        val fraction = pager.currentPageOffsetFraction
                        val next = (current + if (fraction >= 0) 1 else -1).coerceIn(0, 2)
                        val currentWidth = positions[current].contentWidth.coerceIn(36.dp, 64.dp)
                        val nextWidth = positions[next].contentWidth.coerceIn(36.dp, 64.dp)
                        val width = androidx.compose.ui.unit.lerp(currentWidth, nextWidth, abs(fraction))
                        val x = androidx.compose.ui.unit.lerp(positions[current].left + (positions[current].width - currentWidth) / 2,
                            positions[next].left + (positions[next].width - nextWidth) / 2, abs(fraction))
                        val indicatorWidth = width.roundToPx()
                        val placeable = measurable.measure(constraints.copy(minWidth = indicatorWidth, maxWidth = indicatorWidth))
                        layout(constraints.maxWidth, placeable.height) {
                            placeable.placeRelative(x.roundToPx(), 0)
                        }
                    })
                }) {
                    labels.forEachIndexed { index, label ->
                        Tab(pager.currentPage == index, onClick = { scope.launch { pager.animateScrollToPage(index) } },
                            text = { Text(label, maxLines = 2, textAlign = TextAlign.Center) })
                    }
                }
            }
        }) { padding ->
        HorizontalPager(pager, modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding(), start = padding.calculateStartPadding(direction), end = padding.calculateEndPadding(direction)).consumeWindowInsets(padding).testTag("lesson-pager"), key = { it },
            verticalAlignment = Alignment.Top) { page ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(state = listStates[page], modifier = Modifier.widthIn(max = 840.dp).fillMaxSize().testTag("lesson-page-$page"),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = padding.calculateBottomPadding() + 32.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        if (page == 0) {
                            item(key = "intro", contentType = "intro") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(lesson.category.label, color = MaterialTheme.colorScheme.secondary)
                                    Text(
                                        stringResource(R.string.lesson_time, lesson.difficulty.label, lesson.estimatedMinutes),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        lesson.technologies.joinToString(" · "),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            item(key = "objective", contentType = "text") { DetailSection(stringResource(R.string.lesson_objective), lesson.objective) }
                            item(key = "prerequisites", contentType = "text") { DetailSection(stringResource(R.string.lesson_prerequisites), lesson.prerequisites) }
                            item(key = "apis", contentType = "bullets") { BulletSection(stringResource(R.string.lesson_apis), lesson.apis) }
                            item(key = "steps", contentType = "numbered") { NumberedSection(if (lesson.isInteractive) stringResource(R.string.run_steps) else stringResource(R.string.guide_steps), lesson.steps) }
                        }
                        if (page == 1) {
                            item(key = "demo-title", contentType = "heading") { SectionTitle(if (lesson.isInteractive) "交互实验" else "代码导读") }
                            item(key = "demo", contentType = "demo") {
                                when (lesson.demoType) {
                                    DemoType.PROJECT_LAB -> ProjectLabPanel(lesson.id)
                                    DemoType.CODE_GUIDE -> CodeGuidePanel(lesson = lesson)
                                    DemoType.LIFECYCLE -> LifecycleDemoPanel(
                                        events = lifecycleEvents,
                                        onClear = onClearLifecycle,
                                    )
                                    DemoType.KOTLIN_BASICS -> KotlinPlaygroundPanel(lesson = lesson)
                                    DemoType.ANDROID_COMPONENTS -> AndroidComponentsPanel(
                                        onOpenXml = {
                                            context.startActivity(Intent(context, RecyclerViewDemoActivity::class.java))
                                        },
                                    )
                                    DemoType.COMPOSE_BASICS -> ComposeBasicsPanel()
                                    DemoType.XML_RECYCLERVIEW -> XmlRecyclerViewPanel(
                                        onOpen = { context.startActivity(Intent(context, RecyclerViewDemoActivity::class.java)) },
                                    )
                                    DemoType.XML_COMPOSE_COMPARISON -> XmlComposeComparisonPanel(
                                        onOpenXml = { context.startActivity(Intent(context, RecyclerViewDemoActivity::class.java)) },
                                    )
                                    DemoType.VIEWMODEL_STATEFLOW -> ViewModelLessonPanel()
                                    DemoType.MVVM_DATA_FLOW -> MvvmDataFlowPanel(
                                        isLearned = isLearned,
                                        onToggleLearned = onToggleLearned,
                                    )
                                    DemoType.ROOM_SQLITE -> RoomNotesPanel(
                                        noteCount = labNotes.size,
                                        onAdd = onAddLabNote,
                                    )
                                    DemoType.COROUTINE_CANCELLATION -> CoroutineCancellationPanel()
                                    DemoType.EDGE_TO_EDGE -> EdgeToEdgeLessonPanel(
                                        onOpen = {
                                            context.startActivity(Intent(context, EdgeToEdgeDemoActivity::class.java))
                                        },
                                    )
                                    DemoType.NOTIFICATION -> NotificationLessonPanel()
                                    DemoType.MATERIAL_MOTION -> MaterialMotionPanel()
                                    DemoType.FLOW_COMBINE -> FlowCombinePanel()
                                }
                            }
                            if (lesson.demoType == DemoType.ROOM_SQLITE) {
                                items(labNotes, key = { "note-${it.id}" }, contentType = { "lab-note" }) { note ->
                                    LabNoteRow(note, onDeleteLabNote, Modifier.animateItem(
                                        fadeInSpec = LabMotion.effects(motion), placementSpec = LabMotion.effects(motion), fadeOutSpec = LabMotion.effects(motion)))
                                }
                            }
                            item(key = "app-source", contentType = "source-reader") { LearningSourcePanel(lesson.id) { scope.launch { snackbar.showSnackbar(copiedMessage) } } }
                            lesson.codeExample?.let { example -> item(key = "code", contentType = "code") { CodeExampleSection(example) { scope.launch { snackbar.showSnackbar(copiedMessage) } } } }
                            item(key = "notes", contentType = "bullets") { BulletSection(stringResource(R.string.code_notes), lesson.codeNotes) }
                            item(key = "source", contentType = "source") {
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(stringResource(R.string.source_hint), modifier = Modifier.semantics { heading() }, fontWeight = FontWeight.Bold)
                                        Text(lesson.sourceHint)
                                    }
                                }
                            }
                        }
                        if (page == 2) {
                            item(key = "training", contentType = "training") { LessonTrainingPanel(lesson.id, trainingDao) { scope.launch { snackbar.showSnackbar(copiedMessage) } } }
                            item(key = "faq", contentType = "faq") { FaqSection(lesson.faq) }
                            item(key = "exercises", contentType = "bullets") { BulletSection(stringResource(R.string.lesson_exercises), lesson.exercises) }
                        }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun CodeExampleSection(example: String, onCopied: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.key_code), modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        CodeBlock(example, onCopied = onCopied)
    }
}

@Composable
private fun DetailSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun BulletSection(title: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        items.forEach { item ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.bullet_symbol), color = MaterialTheme.colorScheme.secondary)
                Text(item, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun NumberedSection(title: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        items.forEachIndexed { index, item ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${index + 1}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(item, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun FaqSection(faq: List<Pair<String, String>>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.faq_title), modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        faq.forEach { (question, answer) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(question, modifier = Modifier.semantics { heading() }, fontWeight = FontWeight.SemiBold)
                Text(answer, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun LifecycleDemoPanel(events: List<LifecycleEvent>, onClear: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val timeFormatter = remember(locale) { SimpleDateFormat("HH:mm:ss", locale) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(stringResource(R.string.recent_callbacks), fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.lifecycle_sqlite_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val feedback = rememberToggleHaptic()
                LabIconButton(Icons.Outlined.DeleteSweep, stringResource(R.string.clear_lifecycle)) { feedback(false); onClear() }
            }
            if (events.isEmpty()) {
                Text(stringResource(R.string.lifecycle_empty))
            } else {
                events.take(12).forEach { event ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(event.name, fontWeight = FontWeight.Medium)
                        Text(
                            timeFormatter.format(Date(event.recordedAt)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposeBasicsPanel() {
    val haptic = rememberToggleHaptic()
    val motion = LocalMotionEnabled.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(stringResource(R.string.state_lab_title), fontWeight = FontWeight.Bold)
            var count by rememberSaveable { mutableIntStateOf(0) }
            var input by rememberSaveable { mutableStateOf("") }
            var items by rememberSaveable { mutableStateOf(listOf("观察一次重组")) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                LabTooltip(stringResource(R.string.decrease)) { FilledTonalIconButton(onClick = { haptic(false); count-- }) { Icon(Icons.Rounded.Remove, stringResource(R.string.decrease)) } }
                AnimatedNumber(count, Modifier.widthIn(min = 48.dp), MaterialTheme.typography.titleLarge)
                LabTooltip(stringResource(R.string.add)) { FilledTonalIconButton(onClick = { haptic(true); count++ }) { Icon(Icons.Rounded.Add, stringResource(R.string.add)) } }
            }
            androidx.compose.material3.OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(stringResource(R.string.add_exercise)) },
            )
            Button(
                onClick = {
                    if (input.isNotBlank()) {
                        items = items + input.trim()
                        input = ""
                    }
                },
                enabled = input.isNotBlank(),
            ) { Text(stringResource(R.string.add_to_list)) }
            items.forEach { item -> Text("• $item") }
        }
    }
}

@Composable
private fun XmlRecyclerViewPanel(onOpen: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.xml_lab_title), fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.xml_lab_actions_note))
            Button(onClick = onOpen) {
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.open_xml_list))
            }
        }
    }
}

@Composable
private fun XmlComposeComparisonPanel(onOpenXml: () -> Unit) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                listOf("Compose", "XML View").forEachIndexed { index, label ->
                    Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(label) })
                }
            }
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (selectedTab == 0) {
                    Text(stringResource(R.string.compose_model_note))
                    ComposeBasicsPanel()
                } else {
                    Text(stringResource(R.string.xml_model_note))
                    Button(onClick = onOpenXml) { Text(stringResource(R.string.open_xml_implementation)) }
                }
            }
        }
    }
}
