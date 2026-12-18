package com.example.androidlab.curriculum

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import com.example.androidlab.lesson.CodeBlock
import com.example.androidlab.lesson.PracticeTextField
import kotlinx.coroutines.*
import java.util.concurrent.atomic.AtomicInteger

@Composable
fun LearningEngine(lesson: DeepLesson, isLearned: Boolean = false, onToggleLearned: () -> Unit = {}) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (lesson.id in setOf("project-filter", "project-state", "project-search", "project-cache")) {
            com.example.androidlab.lesson.ProjectLabPanel(lesson.id)
            return@Column
        }
        when (lesson.engine) {
            "layout" -> LayoutEngine(lesson.mode)
            "trace" -> {
                TraceEngine(lesson)
                if (lesson.mode == "navigation") com.example.androidlab.lesson.ProjectLabPanel("project-navigation")
                if (lesson.mode == "flow") com.example.androidlab.lesson.FlowCombinePanel()
                if (lesson.id == "viewmodel-stateflow") com.example.androidlab.lesson.ViewModelLessonPanel()
                if (lesson.id == "coroutine-cancellation") com.example.androidlab.lesson.CoroutineCancellationPanel()
                if (lesson.mode == "udf") com.example.androidlab.lesson.MvvmDataFlowPanel(isLearned, onToggleLearned)
            }
            "logic" -> if (lesson.mode == "nullable") NullSafetyEngine() else LogicEngine(lesson.input, lesson.program)
            "sql" -> when (lesson.mode) {
                "migration" -> MigrationSandbox()
                "room-transaction" -> RoomTransactionSandbox()
                else -> RelationalEngine()
            }
            "recompose" -> if (lesson.mode == "keys") StableIdentityEngine() else RecompositionEngine(lesson.mode)
            "system" -> DeviceEngine(lesson.mode)
            "fault" -> if (lesson.mode == "search") com.example.androidlab.lesson.ProjectLabPanel("project-search") else FaultEngine(lesson.mode)
        }
        if (lesson.id == "xml-recyclerview" || lesson.id == "xml-compose-comparison") {
            val context = androidx.compose.ui.platform.LocalContext.current
            OutlinedButton({ context.startActivity(android.content.Intent(context, com.example.androidlab.demo.xmlviews.RecyclerViewDemoActivity::class.java)) }) {
                Text("打开 RecyclerView 实验")
            }
        }
    }
}

@Composable
internal fun NullSafetyEngine() {
    var input by rememberSaveable { mutableStateOf("  ") }
    var missing by rememberSaveable { mutableStateOf(false) }
    PracticeTextField(input, { input = it }, "可空昵称输入")
    FilterChip(missing, { missing = !missing }, { Text("输入为 null") })
    val raw: String? = if (missing) null else input
    val trimmed = raw?.trim()
    val valid = trimmed?.takeIf { it.isNotEmpty() }
    val output = valid ?: "同学"
    CodeBlock("原值 = ${raw?.let { "\"$it\"" } ?: "null"}\ntrim = ${trimmed?.let { "\"$it\"" } ?: "null"}\ntakeIf = ${valid ?: "null"}\nElvis = $output")
}

@Composable
private fun StableIdentityEngine() {
    var reversed by rememberSaveable { mutableStateOf(false) }
    var stable by rememberSaveable { mutableStateOf(true) }
    Text("给每个 ID 填不同草稿，再反转；比较身份和位置的绑定。")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(stable, { stable = !stable }, { Text("使用业务 key") })
        OutlinedButton({ reversed = !reversed }) { Text("反转顺序") }
    }
    val ids = if (reversed) listOf(3,2,1) else listOf(1,2,3)
    ids.forEachIndexed { index, id -> key(stable, if (stable) id else index) {
        var text by rememberSaveable { mutableStateOf("") }
        PracticeTextField(text, { text = it }, "课程 ID $id 的草稿")
    } }
    CodeBlock(if (stable) "items(rows, key = { it.id }, contentType = { \"course\" }) { row -> Draft(row) }" else "items(rows) { row -> Draft(row) } // 状态按位置绑定")
}

@Composable
internal fun LayoutEngine(mode: String) {
    var paddingFirst by rememberSaveable { mutableStateOf(true) }
    var size by rememberSaveable { mutableFloatStateOf(96f) }
    var damping by rememberSaveable { mutableFloatStateOf(.8f) }
    var stiffness by rememberSaveable { mutableFloatStateOf(350f) }
    var centered by rememberSaveable { mutableStateOf(false) }
    var rowLayout by rememberSaveable { mutableStateOf(true) }
    var spread by rememberSaveable { mutableStateOf(false) }
    var measured by remember { mutableStateOf(IntSize.Zero) }
    val position by animateFloatAsState(if (centered) 1f else 0f,
        spring(dampingRatio = damping, stiffness = stiffness), label = "lab-spring")
    val color = MaterialTheme.colorScheme.primaryContainer
    Text("请求 ${size.toInt()} dp · 实测 ${measured.width}×${measured.height} px · $mode")
    Box(Modifier.fillMaxWidth().height(180.dp).border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center) {
        Box((if (paddingFirst) Modifier.padding(16.dp).background(color) else Modifier.background(color).padding(16.dp))
            .size(size.dp).onSizeChanged { measured = it }.graphicsLayer { translationX = position * 36.dp.toPx(); rotationZ = if (mode == "drawing") position * 25 else 0f }
            .border(1.dp, MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                if (rowLayout) Row(Modifier.fillMaxSize(), horizontalArrangement = if (spread) Arrangement.SpaceBetween else Arrangement.Center, verticalAlignment = Alignment.CenterVertically) { Text("A"); Text("B") }
                else Column(Modifier.fillMaxSize(), verticalArrangement = if (spread) Arrangement.SpaceBetween else Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) { Text("A"); Text("B") }
            }
    }
    Text("尺寸约束"); Slider(size, { size = it }, valueRange = 48f..120f)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(paddingFirst, { paddingFirst = !paddingFirst }, { Text("交换 Modifier") })
        FilterChip(centered, { centered = !centered }, { Text("切换目标") })
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(rowLayout, { rowLayout = !rowLayout }, { Text(if (rowLayout) "Row" else "Column") })
        FilterChip(spread, { spread = !spread }, { Text("SpaceBetween") })
    }
    if (mode == "motion") {
        Text("阻尼 ${"%.2f".format(damping)}"); Slider(damping, { damping = it }, valueRange = .2f..1f)
        Text("刚度 ${stiffness.toInt()}"); Slider(stiffness, { stiffness = it }, valueRange = 80f..1000f)
    }
    CodeBlock("Modifier.${if (paddingFirst) "padding(16.dp).background(color)" else "background(color).padding(16.dp)"}\n    .size(${size.toInt()}.dp)\n    .graphicsLayer { translationX = position * 36.dp.toPx() }\n${if (rowLayout) "Row(horizontalArrangement" else "Column(verticalArrangement"} = Arrangement.${if (spread) "SpaceBetween" else "Center"}) { Text(\"A\"); Text(\"B\") }\n// spring(dampingRatio = $damping, stiffness = $stiffness)")
    Text("外框是实验视口；色块是 background 的绘制范围。先 padding 时留白在色块外，先 background 时留白也被着色。", style = MaterialTheme.typography.bodySmall)
}

@Composable
internal fun TraceEngine(lesson: DeepLesson) {
    var step by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var playing by rememberSaveable(lesson.id) { mutableStateOf(false) }
    var terminal by rememberSaveable(lesson.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(playing, lesson.id) {
        while (playing && step < lesson.mechanism.lastIndex) { delay(800); step++ }
        playing = false
    }
    Text("教学模型 · 单步推演", style = MaterialTheme.typography.labelLarge)
    Text("${step + 1}/${lesson.mechanism.size} ${lesson.mechanism[step].title}", style = MaterialTheme.typography.titleMedium)
    Text(lesson.mechanism[step].detail)
    CodeBlock("${lesson.mechanism.take(step + 1).joinToString("\n") { it.state }}${terminal?.let { "\n$it" }.orEmpty()}")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button({ if (step < lesson.mechanism.lastIndex) step++ }, enabled = step < lesson.mechanism.lastIndex && terminal == null) { Text("单步") }
        OutlinedButton({ playing = !playing }, enabled = step < lesson.mechanism.lastIndex && terminal == null) { Text(if (playing) "暂停" else "播放") }
        TextButton({ playing = false; terminal = "Cancelled → finally 清理；不再进入后续正常状态" }) { Text("注入取消") }
        TextButton({ playing = false; terminal = "Error → 定位当前阶段 ${step + 1}，按排错卡检查输入与边界" }) { Text("注入异常") }
        TextButton({ step = 0; playing = false; terminal = null }) { Text("重置") }
    }
}

@Composable
internal fun LogicEngine(initialInput: String, initialProgram: String) {
    var input by rememberSaveable(initialInput) { mutableStateOf(initialInput) }
    var program by rememberSaveable(initialProgram) { mutableStateOf(initialProgram) }
    var output by rememberSaveable { mutableStateOf("修改数据或管道，然后运行。") }
    PracticeTextField(input, { input = it.take(2000) }, "整数数据（逗号分隔）", code = true)
    PracticeTextField(program, { program = it.take(1000) }, "管道：filter >= 60 | map * 2", code = true)
    Button({ output = runCatching { LogicSandbox.execute(input, program).steps.joinToString("\n") }.getOrElse { it.message.orEmpty() } }) { Text("运行管道") }
    Text("支持 filter、map、distinct、sorted、reversed、take、sum；这是受限管道语言。", style = MaterialTheme.typography.bodySmall)
    CodeBlock(output)
}

@Composable
internal fun RelationalEngine() {
    var query by rememberSaveable { mutableStateOf(RelationalWorkspace.REFERENCE) }
    var result by remember { mutableStateOf("先查看三张表，再运行查询；事务保留到离开本实验。") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val workspace = remember { RelationalWorkspace() }
    var job by remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(workspace) {
        try { awaitCancellation() }
        finally { withContext(NonCancellable + Dispatchers.IO) { workspace.close() } }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("stages", "courses", "attempts").forEach { table ->
            SuggestionChip({ query = "SELECT * FROM $table" }, { Text(table) })
        }
        SuggestionChip({ query = "PRAGMA table_info(courses)" }, { Text("表结构") })
        SuggestionChip({ query = "EXPLAIN QUERY PLAN SELECT * FROM courses WHERE stage_id=1" }, { Text("索引计划") })
        listOf("BEGIN", "UPDATE courses SET learned=1 WHERE id=1", "ROLLBACK", "COMMIT").forEach { command ->
            SuggestionChip({ query = command }, { Text(command.substringBefore(' ')) })
        }
    }
    PracticeTextField(query, { query = it.take(2000) }, "SQL", code = true, singleLine = false)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button({ busy = true; job = scope.launch {
            try { result = RelationalWorkspace.timed { workspace.execute(query, it).asText(rowLimit = 100) } }
            catch (e: CancellationException) { result = "查询已取消"; throw e }
            catch (e: Exception) { result = e.message ?: "查询失败" }
            finally { busy = false }
        } }, enabled = !busy) { Text(if (busy) "执行中" else "执行") }
        TextButton({ job?.cancel() }, enabled = busy) { Text("取消") }
    }
    CodeBlock(result)
}

@Composable
internal fun RecompositionEngine(mode: String) {
    val value = remember { mutableFloatStateOf(0f) }
    val eager = remember { AtomicInteger() }
    val deferred = remember { AtomicInteger() }
    var sample by remember { mutableStateOf(0 to 0) }
    LaunchedEffect(value.floatValue) { withFrameNanos { }; sample = eager.get() to deferred.get() }
    Text("真实提交组合次数（包含初次组合）；不是帧率或耗时。", style = MaterialTheme.typography.bodySmall)
    Text("组合读取 ${sample.first} · 图层读取 ${sample.second} · $mode")
    RecompositionProbe(value, eager, false)
    RecompositionProbe(value, deferred, true)
    Slider(value.floatValue, { value.floatValue = it }, valueRange = 0f..80f)
    Text("拖动后比较同一输入的两个读取阶段。图层每次仍可能绘制；较少重组不保证更高帧率。", style = MaterialTheme.typography.bodySmall)
    CodeBlock("// 组合阶段读取\nval offset = state.floatValue\nModifier.graphicsLayer { translationX = offset }\n// 图层阶段读取\nModifier.graphicsLayer { translationX = state.floatValue }")
}

@Composable
private fun RecompositionProbe(state: androidx.compose.runtime.State<Float>, count: AtomicInteger, defer: Boolean) {
    val eagerValue = if (defer) 0f else state.value
    val flash = remember { androidx.compose.animation.core.Animatable(0f) }
    val scope = rememberCoroutineScope()
    val outline = MaterialTheme.colorScheme.primary
    SideEffect { count.incrementAndGet(); scope.launch { flash.snapTo(1f); flash.animateTo(0f, androidx.compose.animation.core.tween(180)) } }
    Surface(Modifier.fillMaxWidth().height(44.dp).graphicsLayer { translationX = if (defer) state.value else eagerValue }
        .drawWithContent { drawContent(); drawRect(outline.copy(alpha = flash.value), style = Stroke(2.dp.toPx())) },
        shape = RoundedCornerShape(12.dp), color = if (defer) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer) {
        Box(contentAlignment = Alignment.Center) { Text(if (defer) "延后到图层读取" else "在组合中读取") }
    }
}
