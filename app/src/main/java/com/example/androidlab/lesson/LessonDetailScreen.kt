package com.example.androidlab.lesson

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import java.util.Locale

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
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text(lesson.title, maxLines = 1) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(lesson.category.label, color = MaterialTheme.colorScheme.secondary)
                    Text(
                        lesson.summary,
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
                        Text(if (isLearned) "已学会，可再次练习" else "标记为已学习")
                    }
                }
            }
            item { SectionTitle(if (lesson.isInteractive) "交互实验" else "代码导读") }
            item {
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
                        notes = labNotes,
                        onAdd = onAddLabNote,
                        onDelete = onDeleteLabNote,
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
            item { DetailSection("学习目标", lesson.objective) }
            item { DetailSection("前置知识", lesson.prerequisites) }
            item { BulletSection("涉及的 Android API", lesson.apis) }
            item { NumberedSection("运行步骤", lesson.steps) }
            lesson.codeExample?.let { example -> item { CodeExampleSection(example) } }
            item { BulletSection("关键代码说明", lesson.codeNotes) }
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("源码提示", fontWeight = FontWeight.Bold)
                        Text(lesson.sourceHint)
                    }
                }
            }
            item { FaqSection(lesson.faq) }
            item { BulletSection("可以尝试的练习", lesson.exercises) }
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
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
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
                            formatTime(event.recordedAt),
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("可操作的状态实验", fontWeight = FontWeight.Bold)
            var count by rememberSaveable { mutableIntStateOf(0) }
            var input by rememberSaveable { mutableStateOf("") }
            var items by rememberSaveable { mutableStateOf(listOf("观察一次重组")) }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { count-- }) { Text("−") }
                Text("$count", modifier = Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleLarge)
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
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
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
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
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
                    Text("本页的 Compose 版本直接复用上面的状态实验。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text("XML 用布局文件描述 View 层级，事件在 Activity 中绑定。")
                    Button(onClick = onOpenXml) { Text("打开 XML 实现") }
                }
            }
        }
    }
}

private fun formatTime(timestamp: Long): String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
