package com.example.androidlab.curriculum

import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidlab.data.LearningRepository
import com.example.androidlab.data.local.TrainingAttempt
import com.example.androidlab.data.local.TrainingDao
import com.example.androidlab.lesson.CodeBlock
import com.example.androidlab.lesson.PracticeTextField
import com.example.androidlab.model.Lesson
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImmersiveLessonScreen(lesson: Lesson, dao: TrainingDao?, repository: LearningRepository,
    onBack: () -> Unit, onToggleLearned: () -> Unit, isLearned: Boolean, showBack: Boolean = true,
    initialStep: Int = 0, sourceLine: Int? = null) {
    val context = LocalContext.current
    var failure by remember(lesson.id) { mutableStateOf<String?>(null) }
    val content by produceState<DeepLesson?>(null, lesson.id) {
        try { value = Curriculum.load(context.assets, lesson.id) }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { failure = "课程加载失败：${e.message}" }
    }
    var step by rememberSaveable(lesson.id) { mutableIntStateOf(initialStep.coerceIn(0,4)) }
    val labels = listOf("场景", "拆解", "手操", "闯关", "总结")
    val listStates = List(5) { rememberLazyListState() }
    val attemptsFlow = remember(lesson.id, dao) { dao?.observe(lesson.id) ?: flowOf(emptyList()) }
    val attempts by attemptsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing.union(WindowInsets.ime),
        topBar = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                TopAppBar(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 4.dp), title = { Text(lesson.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    navigationIcon = { if (showBack) IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "返回") } })
                Row(Modifier.widthIn(max = 840.dp).fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    labels.forEachIndexed { index, title ->
                        FilterChip(step == index, { step = index }, { Text("${index + 1} $title") }, modifier = Modifier.testTag("learning-step-$index"))
                    }
                }
                LinearProgressIndicator(progress = { (step + 1) / 5f }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            }
        },
        bottomBar = {
            Surface(tonalElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f))) {
                Row(Modifier.navigationBarsPadding().imePadding().fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton({ step-- }, enabled = step > 0) { Text("上一步") }
                    Text("${step + 1} / 5", modifier = Modifier.align(Alignment.CenterVertically), style = MaterialTheme.typography.labelLarge)
                    Button({ step++ }, enabled = step < 4 && content != null) { Text("下一步") }
                }
            }
        }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding), contentAlignment = Alignment.TopCenter) {
            val unit = content
            if (unit == null) {
                if (failure == null) CircularProgressIndicator(Modifier.padding(32.dp)) else Text(failure!!, Modifier.padding(20.dp))
            } else LazyColumn(state = listStates[step], modifier = Modifier.widthIn(max = 840.dp).fillMaxSize().testTag("immersive-lesson"),
                contentPadding = PaddingValues(20.dp, 20.dp, 20.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                when (step) {
                    0 -> {
                        item("why", "text") { LearningSection("带着问题开始", unit.why) }
                        item("goal", "text") { LearningSection("学习目标", lesson.objective) }
                        item("try", "action") {
                            OutlinedButton({ step = 2 }) { Text("先动手观察，再回来拆解") }
                        }
                        item("path", "text") { LearningSection("本课操作路径", unit.mechanism.joinToString(" → ") { it.title }) }
                    }
                    1 -> {
                        item("mechanism", "mechanism") { MechanismDiagram(unit) }
                        item("wrong", "code") { ComparisonCard("容易出错的写法", unit.wrong, true) }
                        item("right", "code") { ComparisonCard("满足本课约束的写法", unit.right, false) }
                        item("consequence", "text") { LearningSection("为什么结果会不同", unit.consequence) }
                        item("code", "annotated-code") { AnnotatedContext(unit) }
                        itemsIndexed(unit.debugging, key = { index, _ -> "debug-$index" }, contentType = { _, _ -> "debug" }) { _, debug ->
                            LearningSection("排错：${debug.symptom}", "线索：${debug.clue}\n根因：${debug.cause}\n处理：${debug.fix}")
                        }
                    }
                    2 -> {
                        item("engine", "engine") { LearningEngine(unit, isLearned, onToggleLearned) }
                        item("source", "source") { AnchoredSourceReader(unit, repository, sourceLine) }
                        item("notes", "notes") { CourseNotes(unit.id, repository) }
                    }
                    3 -> {
                        item("progress", "text") {
                            val passed = attempts.count { it.solved && it.exerciseId in CoreIndex.questionIds(unit.id) }
                            com.example.androidlab.lesson.TrainingProgressHeader(passed, unit.challenges.size)
                        }
                        items(unit.challenges, key = { it.id }, contentType = { it.kind }) { challenge ->
                            ChallengeCard(unit.id, challenge, dao, attempts.firstOrNull { it.exerciseId == challenge.id })
                        }
                    }
                    4 -> {
                        item("result", "text") {
                            val completed = CoreIndex.questionIds(unit.id).all { id -> attempts.any { it.exerciseId == id && it.solved } }
                            LearningSection(if (completed) "本课闯关已通过" else "回顾并完成闯关", "${unit.challenges.size} 个验收任务按实际提交统计；手动已学习标记单独保存。")
                            OutlinedButton({ step = 3 }) { Text(if (completed) "复练本课" else "继续闯关") }
                        }
                        itemsIndexed(unit.takeaway, key = { index, _ -> "takeaway-$index" }, contentType = { _, _ -> "text" }) { _, text -> LearningSection("要点卡片", text) }
                        item("learned", "action") { Button(onToggleLearned) { Text(if (isLearned) "取消已学习标记" else "标记已学习") } }
                        item("notes", "notes") { CourseNotes(unit.id, repository) }
                        item("reading", "reading") {
                            val uri = androidx.compose.ui.platform.LocalUriHandler.current
                            TextButton({ uri.openUri(unit.reading) }) { Text("可选延伸阅读：官方课程") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LearningSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        Text(body, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun MechanismDiagram(lesson: DeepLesson) {
    var selected by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("点按节点观察机制", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        lesson.mechanism.forEachIndexed { index, node ->
            Surface(onClick = { selected = index }, shape = MaterialTheme.shapes.medium,
                color = if (selected == index) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth().semantics { this.selected = selected == index }) {
                Text("${index + 1}  ${node.title}${if (index < lesson.mechanism.lastIndex) "  ↓" else ""}", Modifier.padding(16.dp))
            }
        }
        Text(lesson.mechanism[selected].detail)
        CodeBlock(lesson.mechanism[selected].state)
    }
}

@Composable
private fun ComparisonCard(label: String, code: String, error: Boolean) {
    Surface(color = if (error) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.large) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall); CodeBlock(code)
        }
    }
}

@Composable
private fun AnnotatedContext(lesson: DeepLesson) {
    var line by rememberSaveable(lesson.id) { mutableIntStateOf(lesson.annotations.keys.first()) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("工程上下文 · 点按批注行", style = MaterialTheme.typography.titleMedium)
        CodeBlock(lesson.code.joinToString("\n"), startLineNumber = 1, highlightedLine = line)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            lesson.annotations.keys.forEach { number -> FilterChip(line == number, { line = number }, { Text("第 $number 行") }) }
        }
        Text(lesson.annotations.getValue(line))
    }
}

@Composable
private fun AnchoredSourceReader(lesson: DeepLesson, repository: LearningRepository, initialLine: Int?) {
    val anchor = lesson.source
    val context = LocalContext.current
    var selected by rememberSaveable(lesson.id) { mutableIntStateOf(initialLine ?: anchor.annotations.keys.first()) }
    val lines by produceState<List<String>?>(null, anchor.filePath) {
        value = withContext(Dispatchers.IO) {
            context.assets.open("com/example/androidlab/${anchor.filePath}").bufferedReader().use { it.readLines() }
        }
    }
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf<String?>(null) }
    var writing by rememberSaveable(lesson.id) { mutableStateOf(false) }
    var lineNote by rememberSaveable(lesson.id) { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("解剖 AndroidLab · ${anchor.symbolName}", style = MaterialTheme.typography.titleMedium)
        Text("${anchor.filePath} · ${anchor.startLine}–${anchor.endLine}", style = MaterialTheme.typography.labelSmall)
        lines?.let { source ->
            CodeBlock(source.subList(anchor.startLine - 1, minOf(anchor.endLine, source.size)).joinToString("\n"), anchor.startLine, selected)
            anchor.annotations.forEach { (number, text) ->
                TextButton({ selected = number }) { Text("L$number · $text") }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton({ selected-- }, enabled = selected > anchor.startLine) { Text("上一行") }
                Text("L$selected", style = MaterialTheme.typography.labelLarge)
                TextButton({ selected++ }, enabled = selected < anchor.endLine) { Text("下一行") }
                TextButton({ writing = !writing }) { Text("记这行") }
            }
            if (writing) PracticeTextField(lineNote, { lineNote = it.take(2000) }, "当前源码行的观察", singleLine = false)
            OutlinedButton({ scope.launch {
                try {
                    repository.addLearningNote(lineNote.trim().ifEmpty { "源码书签：${anchor.symbolName}" }, lesson.id, anchor.filePath, selected)
                    saved = "已保存 L$selected 书签"; lineNote = ""; writing = false
                }
                catch (e: Exception) { if (e is CancellationException) throw e; saved = "保存失败：${e.message}" }
            } }) { Text("收藏当前批注行 L$selected") }
        } ?: CircularProgressIndicator()
        saved?.let { Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
    }
}

@Composable
internal fun CourseNotes(lessonId: String, repository: LearningRepository) {
    val notes by repository.labNotes.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var draft by rememberSaveable(lessonId) { mutableStateOf("") }
    var failure by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("课内随手记", style = MaterialTheme.typography.titleMedium)
        PracticeTextField(draft, { draft = it.take(2000) }, "记录观察、错因或下一次实验", singleLine = false)
        OutlinedButton({ scope.launch {
            try { repository.addLearningNote(draft.trim(), lessonId); draft = ""; failure = null }
            catch (e: Exception) { if (e is CancellationException) throw e; failure = "保存失败：${e.message}" }
        } }, enabled = draft.isNotBlank()) { Text("保存到本课") }
        notes.filter { it.lessonId == lessonId }.take(20).forEach { note ->
            ListItem(content = { Text(note.text) }, supportingContent = { note.sourceLine?.let { Text("${note.sourcePath} L$it") } })
        }
        failure?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
internal fun ChallengeCard(lessonId: String, challenge: Challenge, dao: TrainingDao?, previous: TrainingAttempt?) {
    var answer by rememberSaveable(lessonId, challenge.id) { mutableStateOf("") }
    var line by rememberSaveable(lessonId, challenge.id) { mutableIntStateOf(0) }
    var selected by rememberSaveable(lessonId, challenge.id) { mutableStateOf("") }
    var revealed by rememberSaveable(lessonId, challenge.id) { mutableStateOf(false) }
    var feedback by rememberSaveable(lessonId, challenge.id) { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(previous?.answer) {
        if (answer.isBlank() && previous != null) {
            answer = previous.answer
            if (challenge.kind == "bug") {
                line = answer.substringBefore(':').toIntOrNull() ?: 0
                selected = answer.substringAfter(':', "")
            }
        }
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(when (challenge.kind) { "bug" -> "点行抓 Bug"; "assembly" -> "积木拼装"; "trace" -> "执行顺序推演"; "spec" -> "多用例规格验收"; else -> "工程决策" }, style = MaterialTheme.typography.labelLarge)
            Text(challenge.prompt, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            when (challenge.kind) {
                "bug" -> {
                    challenge.code.lines().forEachIndexed { index, text ->
                        Surface(onClick = { line = index + 1; answer = "$line:$selected" },
                            color = if (line == index + 1) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth().testTag("deep-bug-line-${index+1}").semantics { this.selected = line == index + 1 }) {
                            Text("${index + 1} $text", Modifier.padding(12.dp), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    challenge.options.forEachIndexed { index, option ->
                        FilterChip(selected == "$index", { selected = "$index"; answer = "$line:$index" }, { Text(option) }, modifier = Modifier.testTag("deep-option-$index"))
                    }
                }
                "assembly", "trace" -> {
                    val sequence = answer.split(',').mapNotNull(String::toIntOrNull)
                    sequence.forEachIndexed { position, index ->
                        OutlinedButton({ answer = sequence.filterIndexed { at, _ -> at != position }.joinToString(",") }, Modifier.fillMaxWidth()) {
                            Text("${position + 1}. ${challenge.options[index]}")
                        }
                    }
                    challenge.options.forEachIndexed { index, option ->
                        if (index !in sequence) OutlinedButton({ answer = (sequence + index).joinToString(",") }, Modifier.fillMaxWidth()) { Text(option) }
                    }
                    TextButton({ answer = "" }) { Text("重新拼装") }
                }
                "spec" -> PracticeTextField(answer, { answer = it.take(2000) }, if (challenge.spec == "sql") "SQL 查询" else "管道程序", code = true, singleLine = false, modifier = Modifier.testTag("deep-answer"))
                else -> challenge.options.forEachIndexed { index, option ->
                    FilterChip(answer == "$index", { answer = "$index" }, { Text(option) })
                }
            }
            Button({
                busy = true
                scope.launch {
                    try {
                        val checks = if (challenge.kind != "spec") listOf("本课契约" to (answer == challenge.answer))
                        else if (challenge.spec == "sql") RelationalWorkspace.verify(answer)
                        else withContext(Dispatchers.Default) { LogicSandbox.verify(answer, challenge.spec) }
                        val correct = checks.all { it.second }
                        dao?.record(lessonId, challenge.id, answer, correct)
                        feedback = checks.joinToString("\n") { (name, ok) -> "$name：${if (ok) "通过" else "未通过"}" } + "\n${challenge.explanation}"
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) { feedback = "验收未完成：${e.message}" }
                    finally { busy = false }
                }
            }, enabled = !busy && answer.isNotBlank() && dao != null, modifier = Modifier.testTag("deep-submit-${challenge.id}")) { Text(if (busy) "验收中" else "提交验收") }
            previous?.let { Text("已尝试 ${it.attempts} 次 · ${if (it.solved) "曾通过" else "待巩固"} · 最近${if (it.lastCorrect) "正确" else "错误"}") }
            feedback?.let { Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
            TextButton({ revealed = !revealed }) { Text(if (revealed) "收起参考" else "查看参考与解析") }
            if (revealed) { CodeBlock(challenge.answer); Text(challenge.explanation) }
        }
    }
}
