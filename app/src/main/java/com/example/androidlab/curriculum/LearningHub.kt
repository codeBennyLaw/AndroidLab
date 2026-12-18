package com.example.androidlab.curriculum

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidlab.AndroidLabApplication
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.lesson.TrainingCatalog
import kotlinx.coroutines.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningHubEntry(onOpen: (String, Int, Int?) -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as? AndroidLabApplication)?.container ?: return
    val attempts by container.trainingDao.observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val notes by container.repository.labNotes.collectAsStateWithLifecycle(initialValue = emptyList())
    val valid = TrainingCatalog.questionIdsByLesson
    val mistakes = attempts.filter { it.exerciseId in valid[it.lessonId].orEmpty() && (!it.solved || !it.lastCorrect) }
    var open by rememberSaveable { mutableStateOf(false) }
    OutlinedButton({ open = true }, modifier = Modifier.fillMaxWidth()) { Text("错题巩固 ${mistakes.size} · 阶段闯关 · 笔记书签") }
    if (open) ModalBottomSheet(onDismissRequest = { open = false }) {
        var tab by rememberSaveable { mutableIntStateOf(0) }
        var capstone by rememberSaveable { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()
        val assets = context.assets
        var stageQuestions by remember { mutableStateOf<List<Pair<String, Challenge>>>(emptyList()) }
        var loadError by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(capstone) {
            stageQuestions = emptyList(); loadError = null
            val stage = capstone ?: return@LaunchedEffect
            try {
                stageQuestions = CoreRoadmap.capstoneLessonIds(stage).mapIndexed { index, id ->
                    val lesson = Curriculum.load(assets, id)
                    id to lesson.challenges[index % lesson.challenges.size].copy(id = "capstone-$index")
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { loadError = "关卡加载失败：${e.message}" }
        }
        Column(Modifier.fillMaxWidth().fillMaxHeight(.9f).padding(horizontal = 20.dp)) {
            Text("学习工作台", style = MaterialTheme.typography.headlineSmall)
            if (capstone == null) {
                PrimaryTabRow(tab) { listOf("错题", "综合关", "笔记").forEachIndexed { index, label -> Tab(tab == index, { tab = index }, text = { Text(label) }) } }
            } else TextButton({ capstone = null }) { Text("返回阶段列表") }
            LazyColumn(contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val stage = capstone
                if (stage != null) {
                    item("instruction", "text") { Text("综合运用本阶段 ${CoreRoadmap.capstoneLessonIds(stage).size} 节课；每一关独立提交，通过全部关卡后点亮徽章。") }
                    loadError?.let { item("load-error", "text") { Text(it) } }
                    itemsIndexed(stageQuestions, key = { _, item -> item.second.id }, contentType = { _, item -> item.second.kind }) { index, (id, question) ->
                        Column {
                            Text("第 ${index + 1} 关 · ${LessonCatalog.all.first { it.id == id }.title}", style = MaterialTheme.typography.titleSmall)
                            ChallengeCard("stage:$stage", question, container.trainingDao,
                                attempts.firstOrNull { it.lessonId == "stage:$stage" && it.exerciseId == question.id })
                        }
                    }
                } else when (tab) {
                    0 -> {
                        if (mistakes.isEmpty()) item("empty", "text") { Text("当前没有待巩固题目。提交错误答案后会自动收录，复练正确后移出。") }
                        items(mistakes, key = { "${it.lessonId}:${it.exerciseId}" }, contentType = { "mistake" }) { mistake ->
                            val title = LessonCatalog.all.firstOrNull { it.id == mistake.lessonId }?.title.orEmpty()
                            ListItem(content = { Text(title) }, supportingContent = { Text("${mistake.exerciseId} · 尝试 ${mistake.attempts} 次 · 最近错误") },
                                trailingContent = { TextButton({ open = false; onOpen(mistake.lessonId, 3, null) }) { Text("复练") } })
                        }
                    }
                    1 -> items(CoreRoadmap.stages, key = { it.id }, contentType = { "stage" }) { item ->
                        val count = CoreRoadmap.capstoneLessonIds(item.id).size
                        val solved = (0 until count).count { index -> attempts.any { it.lessonId == "stage:${item.id}" && it.exerciseId == "capstone-$index" && it.solved } }
                        ListItem(content = { Text("${item.title}${if (solved == count) " · 已点亮徽章" else ""}") }, supportingContent = { Text("综合关 $solved / $count") },
                            trailingContent = { TextButton({ capstone = item.id }) { Text("闯关") } })
                    }
                    else -> {
                        val linked = notes.filter { it.lessonId != null }
                        if (linked.isEmpty()) item("empty", "text") { Text("课内记录观察或收藏源码批注行后，可在此回到课程。") }
                        items(linked, key = { it.id }, contentType = { "note" }) { note ->
                            ListItem(content = { Text(note.text) }, supportingContent = { Text("${LessonCatalog.all.firstOrNull { it.id == note.lessonId }?.title.orEmpty()} ${note.sourceLine?.let { "· L$it" }.orEmpty()}") },
                                trailingContent = { TextButton({ open = false; onOpen(note.lessonId!!, 2, note.sourceLine) }) { Text("回到课程") } })
                        }
                    }
                }
            }
        }
    }
}
