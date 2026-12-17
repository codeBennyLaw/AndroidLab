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
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    val stateHolder = rememberSaveableStateHolder()
    val motion = LocalMotionEnabled.current
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    },
                    title = { Text(lesson.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
                PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
                    listOf(stringResource(R.string.overview), stringResource(if (lesson.isInteractive) R.string.interactive else R.string.reading),
                        stringResource(R.string.practice)).forEachIndexed { index, label ->
                        Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(label, maxLines = 1) })
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            AnimatedContent(targetState = selectedTab, modifier = Modifier.fillMaxSize(),
                transitionSpec = { LabMotion.content(motion) }, label = "lesson-tab") { targetTab ->
                stateHolder.SaveableStateProvider("${lesson.id}-$targetTab") {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxSize()
                            .consumeWindowInsets(padding),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp,
                            top = padding.calculateTopPadding() + 16.dp, bottom = padding.calculateBottomPadding() + 32.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        if (targetTab == 0) {
                            item(key = "intro", contentType = "intro") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(lesson.category.label, color = MaterialTheme.colorScheme.secondary)
                                    Text(
                                        lesson.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        "${lesson.difficulty.label} · 约 ${lesson.estimatedMinutes} 分钟",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        lesson.technologies.joinToString(" · "),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    OutlinedButton(onClick = onToggleLearned) {
                                        Icon(Icons.Outlined.Check, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        AnimatedContent(targetState = isLearned, transitionSpec = { LabMotion.content(motion) }, label = "lesson-completion") { completed ->
                                            Text(stringResource(if (completed) R.string.unmark_learned else R.string.mark_learned))
                                        }
                                    }
                                }
                            }
                            item(key = "objective", contentType = "text") { DetailSection("学习目标", lesson.objective) }
                            item(key = "prerequisites", contentType = "text") { DetailSection("前置知识", lesson.prerequisites) }
                            item(key = "apis", contentType = "bullets") { BulletSection("涉及的 Android API", lesson.apis) }
                            item(key = "steps", contentType = "numbered") { NumberedSection(if (lesson.isInteractive) "运行步骤" else "独立练习步骤", lesson.steps) }
                        }
                        if (targetTab == 1) {
                            item(key = "demo-title", contentType = "heading") { SectionTitle(if (lesson.isInteractive) "交互实验" else "代码导读") }
                            item(key = "demo", contentType = "demo") {
                                when (lesson.demoType) {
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
                                }
                            }
                            if (lesson.demoType == DemoType.ROOM_SQLITE) {
                                items(labNotes, key = { "note-${it.id}" }, contentType = { "lab-note" }) { note ->
                                    LabNoteRow(note, onDeleteLabNote, Modifier.animateItem(
                                        fadeInSpec = LabMotion.spec(motion), placementSpec = LabMotion.spec(motion), fadeOutSpec = LabMotion.spec(motion, LabMotion.Exit)))
                                }
                            }
                            lesson.codeExample?.let { example -> item(key = "code", contentType = "code") { CodeExampleSection(example) } }
                            item(key = "notes", contentType = "bullets") { BulletSection("关键代码说明", lesson.codeNotes) }
                            item(key = "source", contentType = "source") {
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("源码提示", fontWeight = FontWeight.Bold)
                                        Text(lesson.sourceHint)
                                    }
                                }
                            }
                        }
                        if (targetTab == 2) {
                            item(key = "faq", contentType = "faq") { FaqSection(lesson.faq) }
                            item(key = "exercises", contentType = "bullets") { BulletSection("可以尝试的练习", lesson.exercises) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun CodeExampleSection(example: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("关键代码", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Text(
                text = example,
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(14.dp),
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DetailSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun BulletSection(title: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        items.forEach { item ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("•", color = MaterialTheme.colorScheme.secondary)
                Text(item, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun NumberedSection(title: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
        Text("常见问题", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        faq.forEach { (question, answer) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(question, fontWeight = FontWeight.SemiBold)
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
                    Text("最近的回调", fontWeight = FontWeight.Bold)
                    Text("日志保存在本机 SQLite", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onClear) {
                    Icon(Icons.Outlined.DeleteSweep, contentDescription = "清空生命周期日志")
                }
            }
            if (events.isEmpty()) {
                Text("暂时没有日志，旋转屏幕或切换后台试试。")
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
    val motion = LocalMotionEnabled.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("可操作的状态实验", fontWeight = FontWeight.Bold)
            var count by rememberSaveable { mutableIntStateOf(0) }
            var input by rememberSaveable { mutableStateOf("") }
            var items by rememberSaveable { mutableStateOf(listOf("观察一次重组")) }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { count-- }) { Text("−") }
                AnimatedContent(targetState = count, transitionSpec = { LabMotion.content(motion) }, label = "compose-counter") { value ->
                    Text("$value", modifier = Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleLarge)
                }
                Button(onClick = { count++ }) { Text("+") }
            }
            androidx.compose.material3.OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("添加练习") },
            )
            Button(
                onClick = {
                    if (input.isNotBlank()) {
                        items = items + input.trim()
                        input = ""
                    }
                },
                enabled = input.isNotBlank(),
            ) { Text("加入清单") }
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
            Text("这个实验使用 XML 布局和 RecyclerView", fontWeight = FontWeight.Bold)
            Text("打开独立页面，实际添加、删除并点击列表项。")
            Button(onClick = onOpen) {
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("打开 XML 列表实验")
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
                    Text("Compose 用 Kotlin 函数描述 UI，状态变化会触发受影响部分重组。")
                    ComposeBasicsPanel()
                } else {
                    Text("XML 用布局文件描述 View 层级，事件在 Activity 中绑定。")
                    Button(onClick = onOpenXml) { Text("打开 XML 实现") }
                }
            }
        }
    }
}
