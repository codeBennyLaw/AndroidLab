package com.example.androidlab.curriculum

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.lesson.CodeBlock

/** Inspect an isolated test viewport, never the surrounding app or another application's tree. */
@SuppressLint("VisibleForTests")
@Composable
internal fun SemanticsViewport() {
    var viewport by remember { mutableStateOf<ComposeView?>(null) }
    var merged by remember { mutableStateOf(true) }
    var output by remember { mutableStateOf("点按检查，读取下方测试视口的真实 Semantics 节点。") }
    val dark = rememberUpdatedState(MaterialTheme.colorScheme.background.luminance() < .5f)
    val density = rememberUpdatedState(androidx.compose.ui.platform.LocalDensity.current)
    val direction = rememberUpdatedState(androidx.compose.ui.platform.LocalLayoutDirection.current)
    var grid by remember { mutableStateOf(false) }
    val gridColor = MaterialTheme.colorScheme.primary.copy(alpha = .4f)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Semantics 测试视口", style = MaterialTheme.typography.titleMedium)
        AndroidView(factory = { context -> ComposeView(context).also { view ->
            view.setContent { AndroidLabTheme(darkTheme = dark.value, dynamicColor = false) {
                CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides density.value,
                    androidx.compose.ui.platform.LocalLayoutDirection provides direction.value) {
                Surface {
                    Column(Modifier.padding(12.dp).semantics { contentDescription = "课程测试分组" }) {
                        Text("示例课程", Modifier.semantics { heading() })
                        Button({}, Modifier.heightIn(min = 48.dp).semantics { contentDescription = "开始测试课程" }) { Text("开始") }
                    }
                }
                }
            } }
            viewport = view
        } }, modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp).drawWithContent {
            drawContent()
            if (grid) {
                val cell = 48.dp.toPx()
                var x = 0f; while (x < size.width) { drawLine(gridColor,Offset(x,0f),Offset(x,size.height)); x += cell }
                var y = 0f; while (y < size.height) { drawLine(gridColor,Offset(0f,y),Offset(size.width,y)); y += cell }
            }
        })
        FilterChip(grid, { grid = !grid }, { Text("48 dp 热区网格") })
        FilterChip(merged, { merged = !merged }, { Text("合并子节点语义") })
        OutlinedButton({
            val owner = (viewport?.getChildAt(0) as? ViewRootForTest)?.semanticsOwner
            output = owner?.getAllSemanticsNodes(mergingEnabled = merged, skipDeactivatedNodes = true)?.take(40)?.joinToString("\n") { node ->
                val config = node.config
                val text = config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty()
                val description = config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString().orEmpty()
                "#${node.id} parent=${node.parent?.id} role=${config.getOrNull(SemanticsProperties.Role)} click=${config.contains(SemanticsActions.OnClick)}\n$text $description\n${node.touchBoundsInRoot}"
            } ?: "视口尚未就绪，请等待布局完成后重试。"
        }) { Text("检查真实 Semantics 树") }
        CodeBlock(output)
        Text("这里使用 Compose 的测试观察接口读取课程内独立视口；它不等同于系统无障碍服务。", style = MaterialTheme.typography.bodySmall)
    }
}
