package com.example.androidlab.lesson

import androidx.compose.foundation.layout.*
import androidx.compose.animation.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.ui.semantics.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidlab.data.local.TrainingAttempt
import com.example.androidlab.data.local.TrainingDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LessonTrainingPanel(lessonId: String, dao: TrainingDao?, onCopied: () -> Unit = {}) {
    val questions = TrainingCatalog.byLesson[lessonId].orEmpty()
    if (questions.isEmpty()) return
    val flow = remember(lessonId, dao) { dao?.observe(lessonId) ?: flowOf(emptyList()) }
    val attempts by flow.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    val haptic = com.example.androidlab.core.ui.rememberToggleHaptic()
    val motion = com.example.androidlab.core.ui.LocalMotionEnabled.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("课内训练 · ${questions.size} 题", style = MaterialTheme.typography.titleLarge)
        Text("已通过 ${attempts.count { it.solved && questions.any { q -> q.id == it.exerciseId } }} / ${questions.size}。训练结果独立于手动已学标记，提交后保存到本机 SQLite。")
        Text("这里检查给定场景的行为判断和代码填空，不编译任意 Kotlin 工程。", style = MaterialTheme.typography.bodySmall)
        questions.forEachIndexed { index, question -> key(question.id) {
            val previous = attempts.firstOrNull { it.exerciseId == question.id }
            var draft by rememberSaveable(lessonId, question.id) { mutableStateOf<String?>(null) }
            var revealed by rememberSaveable(lessonId, question.id) { mutableStateOf(false) }
            var busy by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }
            val answer = draft ?: previous?.answer.orEmpty()
            val submit: () -> Unit = {
                if (dao != null && answer.isNotBlank() && !busy) {
                    busy = true; error = null
                    scope.launch {
                        try {
                            val correct = question.check(answer)
                            dao.record(lessonId, question.id, answer, correct)
                            haptic(correct); draft = null
                        } catch (e: android.database.sqlite.SQLiteException) { error = "记录未保存，请重试。${e.message.orEmpty()}" }
                        finally { busy = false }
                    }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${index + 1}. ${question.prompt}", style = MaterialTheme.typography.titleMedium)
                    CodeBlock(question.code, onCopied = onCopied)
                    if (question.options.isEmpty()) PracticeTextField(answer, { draft = it.take(200) },
                        label = "填写 ___ 处所需的代码", code = true, onSubmit = submit, modifier = Modifier.testTag("training-answer-${question.id}"))
                    else TrainingChoiceGroup(question.options, answer) { draft = it; haptic(true) }
                    Button(onClick = submit, enabled = dao != null && answer.isNotBlank() && !busy,
                        modifier = Modifier.testTag("training-submit-${question.id}")) { Text(if (busy) "保存中…" else "检查并保存答案") }
                    if (dao == null) Text("预览模式不保存训练记录。")
                    previous?.let { TrainingFeedback(it, question.explanation) }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
                    TextButton(onClick = { revealed = !revealed }) { Text(if (revealed) "收起参考答案" else "查看参考答案") }
                    AnimatedVisibility(revealed, enter = fadeIn(com.example.androidlab.core.ui.LabMotion.effects(motion)) + expandVertically(com.example.androidlab.core.ui.LabMotion.spatial(motion)),
                        exit = fadeOut(com.example.androidlab.core.ui.LabMotion.effects(motion)) + shrinkVertically(com.example.androidlab.core.ui.LabMotion.spatial(motion))) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (question.options.isEmpty()) question.accepted.joinToString(" / ") else question.options[question.accepted.first().toInt()])
                            if (previous == null) Text(question.explanation)
                        }
                    }
                }
            }
        } }
    }
}

@Composable
internal fun TrainingChoiceGroup(options: List<String>, answer: String, onSelect: (String) -> Unit) {
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        options.forEachIndexed { index, text ->
            val selected = answer == index.toString()
            val color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
            Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(
                topStart = if (index == 0) 20.dp else 4.dp, topEnd = if (index == 0) 20.dp else 4.dp,
                bottomStart = if (index == options.lastIndex) 20.dp else 4.dp, bottomEnd = if (index == options.lastIndex) 20.dp else 4.dp),
                color = color, modifier = Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton, onClick = { onSelect(index.toString()) })) {
                ListItem(content = { Text(text) }, leadingContent = { RadioButton(selected, onClick = null) },
                    colors = ListItemDefaults.colors(containerColor = color))
            }
        }
    }
}

@Composable
internal fun TrainingFeedback(attempt: TrainingAttempt, explanation: String) {
    Surface(color = if (attempt.lastCorrect) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
        contentColor = if (attempt.lastCorrect) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(if (attempt.lastCorrect) Icons.Filled.CheckCircle else Icons.Outlined.ErrorOutline, null)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${if (attempt.solved) "已通过" else "尚未通过"} · 尝试 ${attempt.attempts} 次 · 最近${if (attempt.lastCorrect) "答对" else "答错"}", modifier = Modifier.testTag("training-status-${attempt.exerciseId}"))
                Text(explanation)
            }
        }
    }
}

/** Exact files from this APK's build, not a link to mutable remote main. */
object LearningSources {
    val paths = mapOf(
        "project-filter" to "home/HomeViewModel.kt", "project-state" to "lesson/ProjectLabPanels.kt",
        "project-keys" to "home/LessonLibrary.kt", "project-sql" to "lesson/SqlWorkspace.kt",
        "project-navigation" to "navigation/AppNavGraph.kt", "project-search" to "lesson/ProjectLabPanels.kt",
        "project-cache" to "lesson/OfflineCache.kt", "project-room" to "data/local/TrainingDao.kt",
        "room-sqlite" to "data/LearningRepository.kt", "room-migrations" to "data/local/AndroidLabDatabase.kt",
        "mvvm-data-flow" to "home/HomeViewModel.kt", "viewmodel-stateflow" to "home/HomeViewModel.kt",
        "compose-navigation-adaptive" to "navigation/AppNavGraph.kt", "navigation-state" to "navigation/AppNavGraph.kt",
        "compose-state-effects" to "home/HomeScreen.kt", "compose-lazy-performance" to "home/LessonLibrary.kt",
        "activity-lifecycle" to "MainActivity.kt", "datastore-preferences" to "data/StartupAppearanceCache.kt",
    )
}

@Composable
fun LearningSourcePanel(lessonId: String) {
    val path = LearningSources.paths[lessonId] ?: return
    var expanded by rememberSaveable(lessonId) { mutableStateOf(false) }
    var page by rememberSaveable(lessonId) { mutableIntStateOf(0) }
    var search by rememberSaveable(lessonId) { mutableStateOf("") }
    var location by rememberSaveable(lessonId) { mutableStateOf("") }
    val context = LocalContext.current
    val lines by produceState<List<String>?>(null, expanded, path) {
        if (expanded) value = withContext(Dispatchers.IO) {
            context.assets.open("com/example/androidlab/$path").bufferedReader().use { it.readLines() }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { expanded = !expanded }) { Text(if (expanded) "收起本 App 源码" else "阅读本 App 源码（离线）") }
        if (expanded) {
            Text(path, style = MaterialTheme.typography.titleSmall)
            Text("本安装包构建时的原文件，每页 24 行；不是精简伪代码。", style = MaterialTheme.typography.bodySmall)
            lines?.let { source ->
                val pages = ((source.size + 23) / 24).coerceAtLeast(1)
                val safePage = page.coerceIn(0, pages - 1)
                PracticeTextField(search, { search = it }, label = "在此文件搜索函数或关键字", imeAction = androidx.compose.ui.text.input.ImeAction.Search)
                TextButton(onClick = {
                    val index = source.indexOfFirst { it.contains(search.trim(), ignoreCase = true) }
                    if (index >= 0) { page = index / 24; location = "定位到第 ${index + 1} 行" } else location = "此文件没有匹配项"
                }, enabled = search.isNotBlank()) { Text("定位源码") }
                if (location.isNotBlank()) Text(location)
                Text("第 ${safePage + 1} / $pages 页 · 从第 ${safePage * 24 + 1} 行开始")
                CodeBlock(source.drop(safePage * 24).take(24).joinToString("\n")) {}
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { page = safePage - 1 }, enabled = safePage > 0) { Text("上一段") }
                    OutlinedButton(onClick = { page = safePage + 1 }, enabled = safePage < pages - 1) { Text("下一段") }
                }
            } ?: CircularProgressIndicator()
        }
    }
}
