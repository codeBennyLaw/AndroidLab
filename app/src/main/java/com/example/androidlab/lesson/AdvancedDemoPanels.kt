package com.example.androidlab.lesson

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidlab.core.ui.LabSwitch
import com.example.androidlab.core.ui.LabMotion
import com.example.androidlab.core.ui.LocalMotionEnabled
import com.example.androidlab.demo.compose.FlowCombineViewModel

@Composable
fun MaterialMotionPanel() {
    var rounded by rememberSaveable { mutableStateOf(true) }
    val motion = LocalMotionEnabled.current
    val radius by animateDpAsState(if (rounded) 28.dp else 0.dp, LabMotion.spatial(motion), label = "sample-radius")
    val color by animateColorAsState(
        if (rounded) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
        LabMotion.effects(motion), label = "sample-color")
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("原生圆角与弹簧过渡", Modifier.weight(1f))
            LabSwitch(checked = rounded, onCheckedChange = { rounded = it }, modifier = Modifier.testTag("motion-switch"))
        }
        Box(Modifier.fillMaxWidth().height(128.dp), contentAlignment = Alignment.Center) {
            Surface(shape = RoundedCornerShape(radius.coerceAtLeast(0.dp)), color = color, modifier = Modifier.size(104.dp).testTag("motion-sample")) {
                Box(contentAlignment = Alignment.Center) { Text(if (rounded) "圆角" else "直角") }
            }
        }
        Text("快速切换可中断并反向接续。动画只改变示例表面，控件和布局位置固定。",
            style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun FlowCombinePanel(model: FlowCombineViewModel = viewModel()) {
    val query by model.query.collectAsStateWithLifecycle()
    val shortOnly by model.shortOnly.collectAsStateWithLifecycle()
    val matches by model.matches.collectAsStateWithLifecycle()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(value = query, onValueChange = model::setQuery,
            label = { Text("筛选颜色（例如 re）") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("flow-query"))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("只显示不超过 4 个字母的名称", Modifier.weight(1f))
            LabSwitch(checked = shortOnly, onCheckedChange = model::setShortOnly)
        }
        Text("query + shortOnly → combine → UI", style = MaterialTheme.typography.labelLarge)
        Text(if (matches.isEmpty()) "没有匹配结果" else matches.joinToString(" · "), modifier = Modifier.testTag("flow-results"))
        Text("旋转时由 ViewModel 保留输入；此实验未把临时输入写入数据库。", style = MaterialTheme.typography.bodySmall)
    }
}
