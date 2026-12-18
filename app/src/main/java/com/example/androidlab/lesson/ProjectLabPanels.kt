package com.example.androidlab.lesson

import android.os.CancellationSignal
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.ui.Alignment
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import com.example.androidlab.core.ui.*
import com.example.androidlab.home.QuickChip
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.*

@Composable
fun ProjectLabPanel(id: String) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (id) {
            "project-filter" -> CatalogFilterLab()
            "project-state" -> RestorationLab()
            "project-keys" -> KeysLab()
            "project-sql" -> SqlLab()
            "project-navigation" -> NavigationLab()
            "project-search" -> SearchCancellationLab()
            "project-cache" -> CacheLab()
        }
    }
    }
}

@Composable
private fun CatalogFilterLab() {
    var query by rememberSaveable { mutableStateOf("") }
    var interactive by rememberSaveable { mutableStateOf(false) }
    var unlearned by rememberSaveable { mutableStateOf(false) }
    var learned by rememberSaveable { mutableStateOf(listOf<String>()) }
    val results = remember(query, interactive, unlearned, learned) {
        LessonCatalog.all.filter { (it.title.contains(query.trim(), true) || it.summary.contains(query.trim(), true)) &&
            (!interactive || it.isInteractive) && (!unlearned || it.id !in learned) }
    }
    Text("正式目录，临时标记：不会改变你的个人已学记录。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    PracticeTextField(query, { query = it }, label = "搜索真实课程", imeAction = androidx.compose.ui.text.input.ImeAction.Search)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuickChip("交互实验", interactive) { interactive = !interactive }
        QuickChip("未学习", unlearned) { unlearned = !unlearned }
    }
    Text("命中 ${results.size} / ${LessonCatalog.all.size} 节；展示前 5 节。")
    val haptic = rememberToggleHaptic()
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        results.take(5).forEach { lesson -> key(lesson.id) {
            val marked = lesson.id in learned
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.fillMaxWidth().toggleable(marked, role = Role.Checkbox) {
                    learned = if (marked) learned - lesson.id else learned + lesson.id
                    haptic(!marked)
                }) {
                ListItem(content = { Text(lesson.title) }, supportingContent = { Text(if (marked) "已标记" else "未标记") },
                    trailingContent = { Icon(if (marked) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle, null,
                        tint = if (marked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest))
            }
        } }
    }
}

@Composable
private fun RestorationLab() {
    var temporary by remember { mutableIntStateOf(0) }
    var restored by rememberSaveable { mutableIntStateOf(0) }
    val activity = LocalActivity.current
    Text("先给两个计数加值，再真正重建当前 Activity。临时计数会清零；可保存计数应恢复。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    ExperimentCounter("remember", temporary, { temporary = it })
    ExperimentCounter("rememberSaveable", restored, { restored = it })
    Button({ activity?.recreate() }, enabled = activity != null) { Text("重建当前 Activity") }
}

@Composable
private fun ExperimentCounter(label: String, value: Int, onChange: (Int) -> Unit) {
    val haptic = rememberToggleHaptic()
    Text(label, style = MaterialTheme.typography.labelLarge)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LabTooltip("减少计数") { FilledTonalIconButton(onClick = { haptic(false); onChange(value - 1) }) { Icon(Icons.Outlined.Remove, "减少计数") } }
        AnimatedNumber(value, Modifier.widthIn(min = 48.dp), MaterialTheme.typography.titleLarge)
        LabTooltip("增加计数") { FilledTonalIconButton(onClick = { haptic(true); onChange(value + 1) }) { Icon(Icons.Outlined.Add, "增加计数") } }
    }
}

@Composable
private fun KeysLab() {
    var stable by rememberSaveable { mutableStateOf(false) }
    var reverse by rememberSaveable { mutableStateOf(false) }
    val lessons = listOf("Kotlin", "Compose", "Room").let { if (reverse) it.reversed() else it }
    Text("给课程写不同备注，再反转列表。切换 key 模式会重建实验区。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuickChip("稳定课程 key", stable) { stable = !stable }
        OutlinedButton({ reverse = !reverse }) { Text("反转列表") }
    }
    key(stable) { lessons.forEachIndexed { index, lesson -> key(if (stable) lesson else index) {
        var draft by rememberSaveable { mutableStateOf("") }
        PracticeTextField(draft, { draft = it }, label = "$lesson 的备注")
    } } }
}

@Composable
private fun NavigationLab() {
    var entries by rememberSaveable { mutableStateOf(listOf("catalog")) }
    val names = mapOf("catalog" to "目录", "list" to "列表", "detail" to "详情")
    Text("这是本页独立的 NavDisplay；实验返回只操作下方栈。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = androidx.compose.foundation.shape.CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text("栈深 ${entries.size}", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge)
                }
                TextButton(onClick = { entries = entries.dropLast(1) }, enabled = entries.size > 1) { Text("实验返回") }
            }
            Text("栈底 → ${entries.joinToString(" → ") { names[it].orEmpty() }} ← 栈顶", Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodySmall, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            HorizontalDivider()
            NavDisplay(backStack = entries, modifier = Modifier.fillMaxWidth().height(200.dp),
                onBack = { if (entries.size > 1) entries = entries.dropLast(1) },
                entryProvider = { entry -> NavEntry(entry) {
                    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("实验${names[entry].orEmpty()}", style = MaterialTheme.typography.titleLarge)
                        if (entry != "detail") Button(onClick = { entries = entries + if (entry == "catalog") "list" else "detail" }) { Text("进入下一级") }
                        else Text("已到详情；返回将显示列表。")
                    }
                } })
        }
    }
}

private enum class SearchPhase { STARTED, FINISHED, CANCELLED }
private data class SearchLog(val phase: SearchPhase, val query: String, val count: Int = 0)

@Composable
private fun SearchCancellationLab() {
    var query by rememberSaveable { mutableStateOf("") }
    var results by remember { mutableStateOf<List<String>>(emptyList()) }
    var logs by remember { mutableStateOf(listOf<SearchLog>()) }
    fun log(phase: SearchPhase, query: String, count: Int = 0) { logs = (listOf(SearchLog(phase, query, count)) + logs).take(8) }
    LaunchedEffect(query) {
        val snapshot = query
        log(SearchPhase.STARTED, snapshot)
        try {
            delay(350)
            delay(500) // Controllable local latency; there is no HTTP request.
            results = LessonCatalog.all.filter { it.title.contains(snapshot, true) }.map { it.title }
            log(SearchPhase.FINISHED, snapshot, results.size)
        } catch (cancelled: CancellationException) { log(SearchPhase.CANCELLED, snapshot); throw cancelled }
    }
    Text("350ms 等待 + 500ms 本地延迟。快速输入，观察取消日志；没有发送网络请求。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    PracticeTextField(query, { query = it }, label = "尝试 Room / Compose", imeAction = androidx.compose.ui.text.input.ImeAction.Search)
    Text("最近一次完成的结果；新查询完成后替换：")
    results.take(3).forEach { Text(it) }
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            logs.forEach { log ->
                val text = when (log.phase) {
                    SearchPhase.STARTED -> "开始：[${log.query}]"
                    SearchPhase.FINISHED -> "完成：[${log.query}]，${log.count} 条"
                    SearchPhase.CANCELLED -> "取消：[${log.query}]"
                }
                Text(text, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, style = MaterialTheme.typography.bodySmall,
                    color = when (log.phase) {
                        SearchPhase.STARTED -> MaterialTheme.colorScheme.primary
                        SearchPhase.FINISHED -> MaterialTheme.colorScheme.tertiary
                        SearchPhase.CANCELLED -> MaterialTheme.colorScheme.onSurfaceVariant
                    })
            }
        }
    }
}

@Composable
private fun CacheLab() {
    var body by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf("尚未加载") }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val haptic = rememberToggleHaptic()
    Text("本地可控响应模型，不发送 HTTP 请求。先模拟断网，再接收 200 并再次断网。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(200, 304, 401, 500, 0).forEach { status ->
            QuickChip(if (status == 0) "断网" else "$status", selected == status) {
                val next = OfflineCache(body, message).receive(status)
                body = next.body; message = next.message; selected = status
            }
        }
    }
    Surface(shape = MaterialTheme.shapes.large, color = when { selected == null -> MaterialTheme.colorScheme.surfaceContainerLowest; selected == 200 || selected == 304 && body != null -> MaterialTheme.colorScheme.primaryContainer; else -> MaterialTheme.colorScheme.errorContainer }) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(body ?: "没有缓存内容", style = MaterialTheme.typography.titleMedium)
            Text(message)
        }
    }
    TextButton({ haptic(false); body = null; message = "缓存已清空"; selected = null }) { Text("清空实验缓存") }
}
