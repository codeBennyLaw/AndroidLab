package com.example.androidlab.curriculum

import android.content.Context
import android.hardware.*
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import com.example.androidlab.lesson.CodeBlock
import com.example.androidlab.lesson.PracticeTextField
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

@Composable
internal fun DeviceEngine(mode: String) {
    val density = LocalDensity.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("当前设备 · 真实 Android API", style = MaterialTheme.typography.labelLarge)
        listOf("statusBars" to WindowInsets.statusBars, "navigationBars" to WindowInsets.navigationBars,
            "displayCutout" to WindowInsets.displayCutout, "ime" to WindowInsets.ime).forEach { (name, inset) ->
            val top = inset.getTop(density); val bottom = inset.getBottom(density)
            Text("$name：上 $top px / ${with(density) { top.toDp() }}，下 $bottom px / ${with(density) { bottom.toDp() }}", style = MaterialTheme.typography.bodySmall)
        }
        when (mode) {
            "files", "photo" -> DocumentSandbox()
            "sensors" -> SensorSandbox()
            "touch" -> TouchSandbox()
            "notification" -> com.example.androidlab.lesson.NotificationLessonPanel()
            "lifecycle" -> {
                val activity = androidx.activity.compose.LocalActivity.current
                Button({ activity?.recreate() }) { Text("重建本页 Activity") }
                val repository = (LocalContext.current.applicationContext as? com.example.androidlab.AndroidLabApplication)?.container?.repository
                val events by (repository?.lifecycleEvents ?: kotlinx.coroutines.flow.flowOf(emptyList<com.example.androidlab.data.LifecycleEvent>()))
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                CodeBlock(events.take(20).joinToString("\n") { "${it.recordedAt}  ${it.name}" }.ifEmpty { "等待当前应用记录生命周期回调。" })
                Text("重建后观察步骤与草稿恢复，并对照本机记录的真实回调；日志时间是实际写入时间。")
            }
            else -> EnvironmentSandbox()
        }
    }
}

@Composable
private fun EnvironmentSandbox() {
    var rtl by rememberSaveable { mutableStateOf(false) }
    var fontScale by rememberSaveable { mutableFloatStateOf(1f) }
    var avoid by rememberSaveable { mutableStateOf(true) }
    val density = LocalDensity.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(rtl, { rtl = !rtl }, { Text("RTL") })
        listOf(1f,1.5f,2f).forEach { scale -> FilterChip(fontScale == scale, { fontScale = scale }, { Text("${scale}× 字体") }) }
        FilterChip(avoid, { avoid = !avoid }, { Text("避让 Insets") })
    }
    CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalDensity provides Density(density.density, density.fontScale * fontScale)) {
        Surface(Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium), shape = MaterialTheme.shapes.medium) {
            Column(Modifier.padding(12.dp).then(if (avoid) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("实验课程 · 开始学习", style = MaterialTheme.typography.titleMedium)
                OutlinedButton({}, modifier = Modifier.heightIn(min = 48.dp).semantics {
                    contentDescription = "开始学习实验课程，按钮，最小触摸高度 48 dp"
                }) { Text("48 dp 触摸目标") }
                Text("使用下方独立测试视口检查声明如何合并为真实 Semantics 节点。", style = MaterialTheme.typography.bodySmall)
            }
        }
        SemanticsViewport()
    }
}

@Composable
private fun DocumentSandbox() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by rememberSaveable { mutableStateOf("AndroidLab 学习笔记\n今天观察了系统选择器。") }
    var message by rememberSaveable { mutableStateOf("系统选择器由当前设备提供，取消不会更改笔记。") }
    var selectedUri by rememberSaveable { mutableStateOf<String?>(null) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) scope.launch {
            message = withContext(Dispatchers.IO) { runCatching {
                requireNotNull(context.contentResolver.openOutputStream(uri)).bufferedWriter().use { it.write(text) }
                "已导出到 $uri"
            }.getOrElse { "导出失败：${it.message}" } }
        }
    }
    val read = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val loaded = withContext(Dispatchers.IO) { runCatching {
                requireNotNull(context.contentResolver.openInputStream(uri)).bufferedReader().use { reader ->
                    val chars = CharArray(16001)
                    var count = 0
                    while (count < chars.size) {
                        val read = reader.read(chars, count, chars.size - count)
                        if (read < 0) break
                        count += read
                    }
                    require(count <= 16000) { "请选择 16000 字以内的文本" }
                    String(chars, 0, count)
                }
            } }
            loaded.onSuccess { text = it; message = "已读回所选文本" }.onFailure { message = "读取失败：${it.message}" }
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        selectedUri = uri?.toString()
        message = if (uri == null) "选图已取消" else "已获得用户所选图片的 URI：$uri；未请求相册全量访问权限。"
    }
    val preview by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, selectedUri) {
        value = null
        val uri = selectedUri?.let(android.net.Uri::parse) ?: return@produceState
        value = withContext(Dispatchers.IO) {
            runCatching {
                val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, bounds) }
                val options = android.graphics.BitmapFactory.Options().apply {
                    inSampleSize = 1
                    while (bounds.outWidth / inSampleSize > 512 || bounds.outHeight / inSampleSize > 512) inSampleSize *= 2
                }
                context.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, options)?.asImageBitmap() }
            }.getOrNull()
        }
    }
    PracticeTextField(text, { text = it.take(16000) }, "可导出笔记", singleLine = false)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button({ export.launch("AndroidLab-note.txt") }) { Text("导出笔记") }
        OutlinedButton({ read.launch(arrayOf("text/plain")) }) { Text("读回文本") }
        OutlinedButton({ picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text("系统选图") }
    }
    Text(message, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    preview?.let { Image(it, "所选图片预览", Modifier.fillMaxWidth().heightIn(max = 240.dp)) }
}

@Composable
private fun SensorSandbox() {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val readings = remember(context, lifecycle) {
        callbackFlow<List<Float>> {
            val manager = context.getSystemService(SensorManager::class.java)
            val sensor = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (sensor == null) { trySend(emptyList()); close(); return@callbackFlow }
            val listener = object : SensorEventListener {
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                override fun onSensorChanged(event: SensorEvent) {
                    trySend(event.values.take(3))
                }
            }
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            awaitClose { manager.unregisterListener(listener) }
        }.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
    }
    val result by readings.collectAsStateWithLifecycle(initialValue = listOf<Float>())
    var history by remember { mutableStateOf(listOf<Float>()) }
    LaunchedEffect(result) { if (result.isNotEmpty()) history = (history + result[0]).takeLast(60) }
    Text(if (result.isEmpty()) "当前设备暂无加速度读数；页面进入后台时注销监听。"
        else result.joinToString(prefix = "加速度 m/s²：") { "%.2f".format(it) })
    val line = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(100.dp).border(1.dp, MaterialTheme.colorScheme.outline)) {
        drawLine(line.copy(alpha = .3f), Offset(0f,size.height/2), Offset(size.width,size.height/2))
        val samples = history
        for (index in 1 until samples.size) {
            val before = size.height * (.5f - samples[index-1].coerceIn(-20f,20f) / 40f)
            val after = size.height * (.5f - samples[index].coerceIn(-20f,20f) / 40f)
            drawLine(line, Offset(size.width * (index-1) / 59f,before), Offset(size.width * index / 59f,after), 2.dp.toPx())
        }
    }
}

@Composable
private fun TouchSandbox() {
    var log by remember { mutableStateOf(listOf<String>()) }
    var intercept by rememberSaveable { mutableStateOf(false) }
    FilterChip(intercept, { intercept = !intercept }, { Text("父容器拦截 MOVE") })
    AndroidView(factory = { context -> TouchGroup(context) { entry -> log = (log + entry).takeLast(16) } },
        update = { it.interceptMoves = intercept }, modifier = Modifier.fillMaxWidth().height(140.dp))
    CodeBlock(log.joinToString("\n").ifEmpty { "在上方 View 区域按下并滑动，观察真实父子分发。" })
    TextButton({ log = emptyList() }) { Text("清空事件") }
}

// This private View is created only by AndroidView, with its required event sink.
@android.annotation.SuppressLint("ViewConstructor")
private class TouchGroup(context: Context, private val event: (String) -> Unit) : FrameLayout(context) {
    var interceptMoves = false
    init {
        setBackgroundColor(0x335B63B7)
        addView(object : View(context) {
            init { setBackgroundColor(0x330C8B72); importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES; contentDescription = "触摸分发实验区域" }
            override fun dispatchTouchEvent(e: MotionEvent): Boolean { event("View.dispatch ${e.actionMasked}"); return super.dispatchTouchEvent(e) }
            override fun onTouchEvent(e: MotionEvent): Boolean { event("View.onTouch ${e.actionMasked}"); if (e.actionMasked == MotionEvent.ACTION_UP) performClick(); return true }
            override fun performClick(): Boolean { super.performClick(); return true }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT).apply { setMargins(24,24,24,24) })
    }
    override fun dispatchTouchEvent(e: MotionEvent): Boolean { event("Group.dispatch ${e.actionMasked}"); return super.dispatchTouchEvent(e) }
    override fun onInterceptTouchEvent(e: MotionEvent): Boolean { event("Group.intercept ${e.actionMasked}"); return interceptMoves && e.actionMasked == MotionEvent.ACTION_MOVE }
    override fun onTouchEvent(e: MotionEvent): Boolean { event("Group.onTouch ${e.actionMasked}"); if (e.actionMasked == MotionEvent.ACTION_UP) performClick(); return true }
    override fun performClick(): Boolean { super.performClick(); return true }
}
