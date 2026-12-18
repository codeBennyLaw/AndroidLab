package com.example.androidlab.curriculum

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.androidlab.lesson.CodeBlock
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Deterministic local transport; delay, cancellation and competing coroutines execute for real. */
@Composable
internal fun FaultEngine(mode: String) {
    var status by rememberSaveable { mutableIntStateOf(200) }
    var retry by rememberSaveable { mutableStateOf(true) }
    var deduplicate by rememberSaveable { mutableStateOf(true) }
    var constraintsMet by rememberSaveable { mutableStateOf(true) }
    var cache by rememberSaveable { mutableStateOf<String?>(null) }
    var log by remember { mutableStateOf(listOf<String>()) }
    var running by remember { mutableStateOf(false) }
    val mutex = remember { Mutex() }
    val scope = rememberCoroutineScope()
    var job by remember { mutableStateOf<Job?>(null) }
    fun event(message: String) { log = (log + message).takeLast(30) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("本地故障仿真 · $mode · 真实协程时间轴", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(200,304,401,503,0).forEach { code -> FilterChip(status == code, { status = code }, { Text(if (code == 0) "断网" else "$code") }) }
            FilterChip(retry, { retry = !retry }, { Text("指数退避") })
            FilterChip(deduplicate, { deduplicate = !deduplicate }, { Text("并发去重") })
            FilterChip(constraintsMet, { constraintsMet = !constraintsMet }, { Text("充电/Wi-Fi 条件") })
        }
        Text(cache ?: "暂无缓存")
        Button({
            val chosen = status; val backoff = retry; val protected = deduplicate; val allowed = constraintsMet
            running = true; log = emptyList()
            job = scope.launch {
                var generation = 0
                suspend fun request(worker: Int) {
                    if (mode == "background" && !allowed) { event("任务 $worker 等待约束，未发起请求"); return }
                    if (protected && generation > 0) { event("任务 $worker 复用本轮已完成结果"); return }
                    var attempt = 0
                    while (attempt < if (backoff && chosen == 503) 3 else 1) {
                        event("任务 $worker 第 ${attempt + 1} 次请求：等待 ${300L shl attempt} ms")
                        delay(300L shl attempt)
                        when (chosen) {
                            200 -> { cache = "公开课程目录 v${++generation}"; event("200 → 写入缓存，再由数据流展示") }
                            304 -> event(if (cache == null) "304 无实体缓存 → 需要完整请求" else "304 → 复用匹配实体")
                            401 -> { generation++; event("401 → 本轮一次认证处理；不自动重试受保护请求") }
                            503 -> event("503 → ${if (backoff && attempt < 2) "退避后重试" else "重试预算耗尽"}")
                            else -> event("断网 → ${if (cache == null) "错误空态" else "读取已有缓存并标明过期"}")
                        }
                        attempt++
                    }
                }
                try {
                    coroutineScope { (1..2).map { worker -> launch {
                        if (protected) mutex.withLock { request(worker) } else request(worker)
                    } }.joinAll() }
                } finally { running = false; event("finally → 清理本轮任务") }
            }
        }, enabled = !running) { Text(if (running) "运行中" else "并发发起两次请求") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton({ job?.cancel() }, enabled = running) { Text("取消") }
            TextButton({ cache = null; log = emptyList() }, enabled = !running) { Text("清空缓存") }
        }
        CodeBlock(log.joinToString("\n").ifEmpty { "选择响应与策略，注入故障观察行为。" })
        Text("响应来自本地模型；约束开关模拟工作调度条件，未注册 WorkManager 任务。401 示例使用公开课程缓存，不存账户令牌。", style = MaterialTheme.typography.bodySmall)
    }
}
