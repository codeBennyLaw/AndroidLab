package com.example.androidlab.lesson

import android.Manifest
import com.example.androidlab.R
import com.example.androidlab.core.ui.*
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Switch
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.ui.platform.LocalDensity
import com.example.androidlab.data.LabNote
import com.example.androidlab.demo.compose.StateFlowCounterViewModel
import com.example.androidlab.model.DemoType
import com.example.androidlab.model.Lesson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import com.example.androidlab.core.ui.LabMotion
import com.example.androidlab.core.ui.LocalMotionEnabled

@Composable
fun KotlinPlaygroundPanel(lesson: Lesson) {
    var input by rememberSaveable(lesson.id) { mutableStateOf("") }
    val isNullSafety = lesson.id == "kotlin-null-safety"
    val content = if (isNullSafety) {
        val name: String? = input.trim().takeIf { it.isNotEmpty() }
        name?.let { "你好，$it" } ?: "你好，Android 学习者"
    } else {
        val scores = input.split(',').mapNotNull { it.trim().toIntOrNull() }
        val passed = scores.filter { it >= 60 }
        if (scores.isEmpty()) {
            "输入分数后，这里会显示及格项和平均值。"
        } else {
            "有效分数：${scores.size} 项\n及格分数：${passed.joinToString().ifEmpty { "无" }}\n及格平均：${passed.average().takeIf { it.isFinite() }?.toInt() ?: "暂无"}"
        }
    }

    DemoSurface {
        Text(if (isNullSafety) "输入可以为空，也可以是一个名字" else "输入逗号分隔的分数")
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(if (isNullSafety) "名字（可留空）" else "例如：55, 72, 91") },
        )
        Text(content, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            if (isNullSafety) "体验 String?、?.、let 和 ?: 的空值分支。"
            else "体验 split、mapNotNull、filter 和 average 的集合处理链。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun CodeGuidePanel(lesson: Lesson) {
    DemoSurface {
        Text(
            "本课用代码导读、核心概念和练习建立知识地图；可交互实验会按学习路线逐步补充。",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("约 ${lesson.estimatedMinutes} 分钟")
            Text(stringResource(R.string.metadata_separator))
            Text(lesson.difficulty.label)
            Text(stringResource(R.string.metadata_separator))
            Text("${lesson.apis.size} 个核心概念")
        }
        Text("可以从这一步开始：${lesson.exercises.first()}", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun AndroidComponentsPanel(onOpenXml: () -> Unit) {
    DemoSurface {
        Text(stringResource(R.string.intent_explicit_note), fontWeight = FontWeight.SemiBold)
        Text(stringResource(R.string.intent_manifest_note))
        Button(onClick = onOpenXml) { Text(stringResource(R.string.launch_xml_activity)) }
    }
}

@Composable
fun ViewModelLessonPanel() {
    val motion = LocalMotionEnabled.current
    val haptic = rememberToggleHaptic()
    val viewModel: StateFlowCounterViewModel = viewModel()
    val count by viewModel.count.collectAsStateWithLifecycle()
    DemoSurface {
        Text(stringResource(R.string.viewmodel_counter_note))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            LabTooltip(stringResource(R.string.decrease)) { FilledTonalIconButton(onClick = { haptic(false); viewModel.decrement() }) { Icon(Icons.Rounded.Remove, stringResource(R.string.decrease)) } }
            AnimatedNumber(count, style = MaterialTheme.typography.titleLarge)
            LabTooltip(stringResource(R.string.add)) { FilledTonalIconButton(onClick = { haptic(true); viewModel.increment() }) { Icon(Icons.Rounded.Add, stringResource(R.string.add)) } }
            OutlinedButton(onClick = viewModel::reset) { Text(stringResource(R.string.reset)) }
        }
    }
}

@Composable
fun MvvmDataFlowPanel(isLearned: Boolean, onToggleLearned: () -> Unit) {
    DemoSurface {
        listOf("界面事件", "HomeViewModel", "LearningRepository", "Room → Flow 更新界面")
            .forEachIndexed { index, step ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${index + 1}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Text(step)
                }
            }
        Text(
            if (isLearned) "当前课程状态：已学习，Room Flow 已同步。"
            else "当前课程状态：未学习，点击按钮发出一次状态变更。",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onToggleLearned) {
            Text(if (isLearned) "撤销学习状态" else "标记为已学习并观察数据流")
        }
    }
}

@Composable
fun RoomNotesPanel(noteCount: Int, onAdd: (String) -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    val save = {
        if (input.isNotBlank()) {
            onAdd(input.trim())
            input = ""
        }
    }
    DemoSurface {
        PracticeTextField(
            value = input,
            onValueChange = { input = it },
            label = stringResource(R.string.note_input_hint),
            onSubmit = save,
        )
        Button(
            onClick = save,
            enabled = input.isNotBlank(),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.save_to_room))
        }
        if (noteCount == 0) {
            Text(stringResource(R.string.notes_empty))
        } else {
            Text("已保存 $noteCount 条笔记，可在下方滚动查看。")
        }
    }
}

@Composable
fun LabNoteRow(note: LabNote, onDelete: (Long) -> Unit, modifier: Modifier = Modifier) {
    androidx.compose.material3.ListItem(
        modifier = modifier,
        trailingContent = {
            LabIconButton(Icons.Outlined.DeleteOutline, stringResource(R.string.delete_note_text, note.text)) { onDelete(note.id) }
        },
    ) { Text(note.text) }
}

@Composable
fun CoroutineCancellationPanel() {
    val motion = LocalMotionEnabled.current
    val scope = rememberCoroutineScope()
    var progress by rememberSaveable { mutableIntStateOf(0) }
    var status by rememberSaveable { mutableStateOf("任务尚未启动") }
    var job by remember { mutableStateOf<Job?>(null) }
    val running = job?.isActive == true
    val displayedProgress by animateFloatAsState(progress / 5f, LabMotion.effects(motion), label = "coroutine-progress")

    DemoSurface {
        Text(if (!running && status == "任务运行中") "上次任务已随页面关闭而停止" else status, fontWeight = FontWeight.SemiBold)
        LinearProgressIndicator(
            progress = { displayedProgress },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("已完成 $progress / 5 步")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    progress = 0
                    status = "任务运行中"
                    job = scope.launch {
                        try {
                            repeat(5) { step ->
                                delay(450)
                                progress = step + 1
                            }
                            status = "任务完成"
                        } catch (cancelled: CancellationException) {
                            status = "收到取消信号，任务已停止"
                            throw cancelled
                        } finally {
                            job = null
                        }
                    }
                },
                enabled = !running,
            ) { Text(stringResource(R.string.start_task)) }
            OutlinedButton(
                onClick = { job?.cancel() },
                enabled = running,
            ) { Text(stringResource(R.string.cancel_action)) }
        }
        Text(stringResource(R.string.coroutine_steps_note), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun EdgeToEdgeLessonPanel(onOpen: () -> Unit) {
    DemoSurface {
        Text(stringResource(R.string.insets_intro_note))
        Button(onClick = onOpen) { Text(stringResource(R.string.open_insets_lab)) }
    }
}

@Composable
fun NotificationLessonPanel() {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(canPostNotifications(context)) }
    var message by rememberSaveable { mutableStateOf("先检查授权，再创建通知渠道。") }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        allowed = granted || canPostNotifications(context)
        message = if (allowed) "通知权限已允许。" else "权限未允许；你仍可继续学习渠道和权限状态。"
    }

    DemoSurface {
        Text(if (allowed) "通知状态：可以发送" else "通知状态：需要授权")
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= 33) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        allowed = canPostNotifications(context)
                        message = if (allowed) "此 Android 版本无需运行时通知权限。" else "请在系统设置中允许应用通知。"
                    }
                },
                enabled = !allowed,
            ) { Text(stringResource(R.string.request_permission)) }
            Button(
                onClick = {
                    if (canPostNotifications(context)) {
                        sendLearningNotification(context)
                        allowed = true
                        message = "通知已发送；可在系统通知设置中查看本课程渠道。"
                    } else {
                        allowed = false
                        message = "请先允许通知权限。"
                    }
                },
                enabled = allowed,
            ) { Text(stringResource(R.string.send_test_notification)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EdgeToEdgeDemoScreen(onBack: () -> Unit) {
    var safeDrawing by rememberSaveable { mutableStateOf(true) }
    val density = LocalDensity.current
    val topInset = with(density) { WindowInsets.safeDrawing.getTop(this).toDp() }
    val bottomInset = with(density) { WindowInsets.safeDrawing.getBottom(this).toDp() }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.insets_lab_title)) }, navigationIcon = {
                LabIconButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back), onClick = onBack)
            }, actions = {
                Text(stringResource(R.string.safe_padding), style = MaterialTheme.typography.labelMedium)
                LabSwitch(checked = safeDrawing, onCheckedChange = { safeDrawing = it }, modifier = Modifier.padding(horizontal = 12.dp), label = stringResource(R.string.safe_padding))
            })
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (safeDrawing) Modifier.padding(padding).consumeWindowInsets(padding) else Modifier)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.system_safe_area), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("顶部约 ${topInset.value.toInt()} dp · 底部约 ${bottomInset.value.toInt()} dp")
                    Text(stringResource(R.string.insets_observe_note))
                }
            }
            Text(
                if (safeDrawing) "当前：交互内容避开系统栏，背景仍覆盖整屏。"
                else "当前：内容允许绘制到系统栏区域，顶部控件可能被遮挡。",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun DemoSurface(content: @Composable ColumnScope.() -> Unit) {
    val motion = LocalMotionEnabled.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

private fun canPostNotifications(context: Context): Boolean {
    val runtimePermissionGranted = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    return runtimePermissionGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
}

private fun sendLearningNotification(context: Context) {
    val channelId = "android_lab_learning"
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(
        NotificationChannel(channelId, context.getString(R.string.notification_channel), NotificationManager.IMPORTANCE_DEFAULT),
    )
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(com.example.androidlab.R.drawable.ic_stat_androidlab)
        .setContentTitle(context.getString(R.string.notification_title))
        .setContentText(context.getString(R.string.notification_sent))
        .setAutoCancel(true)
        .build()
    manager.notify(1001, notification)
}
