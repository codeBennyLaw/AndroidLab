package com.example.androidlab.lesson

import com.example.androidlab.R

import android.os.CancellationSignal
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.androidlab.core.ui.LabIconButton
import kotlinx.coroutines.*

@Suppress("UNCHECKED_CAST")
private val resultSaver = listSaver<SqlWorkspace.Result?, Any>(
    save = { if (it == null) emptyList() else listOf(it.error.orEmpty(), ArrayList(it.columns), ArrayList(it.rows.map { row -> ArrayList(row) })) },
    restore = { if (it.isEmpty()) null else SqlWorkspace.Result(it[1] as List<String>, it[2] as List<List<String>>, (it[0] as String).ifEmpty { null }) })

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun SqlLab() {
    val resources = LocalResources.current
    var query by rememberSaveable { mutableStateOf(SqlWorkspace.DEFAULT_QUERY) }
    var result by rememberSaveable(stateSaver = resultSaver) { mutableStateOf<SqlWorkspace.Result?>(null) }
    var running by remember { mutableStateOf(false) }
    var sampleVisible by rememberSaveable { mutableStateOf(false) }
    var activeSignal by remember { mutableStateOf<CancellationSignal?>(null) }
    DisposableEffect(Unit) { onDispose { activeSignal?.cancel() } }
    val scope = rememberCoroutineScope()
    val run: () -> Unit = {
        if (!running) {
            running = true
            scope.launch {
                val cancellation = CancellationSignal()
                activeSignal = cancellation
                val timeout = launch { delay(2000); cancellation.cancel() }
                try { result = withContext(Dispatchers.IO) { SqlWorkspace.execute(query, cancellation) } }
                finally { timeout.cancel(); cancellation.cancel(); activeSignal = null; running = false }
            }
        }
    }
    val angle = animateFloatAsState(if (sampleVisible) 180f else 0f, com.example.androidlab.core.ui.LabMotion.spatial(com.example.androidlab.core.ui.LocalMotionEnabled.current), label = "sql-sample-chevron")
    Surface(onClick = { sampleVisible = !sampleVisible }, shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f)),
        modifier = Modifier.fillMaxWidth().semantics { heading(); stateDescription = resources.getString(if (sampleVisible) R.string.expanded else R.string.collapsed) }) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(resources.getString(R.string.sql_sample_open), Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Icon(Icons.Outlined.ExpandMore, null, Modifier.graphicsLayer { rotationZ = angle.value })
        }
    }
    AnimatedVisibility(sampleVisible) { SqlResultTable(SqlWorkspace.sample) }
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(resources.getString(R.string.sql_preset_unlearned) to SqlWorkspace.DEFAULT_QUERY,
                resources.getString(R.string.sql_preset_duration) to "SELECT title, minutes FROM courses ORDER BY minutes DESC",
                resources.getString(R.string.sql_preset_kind) to "SELECT kind, COUNT(*) AS count FROM courses GROUP BY kind").forEach { (label, sql) ->
                AssistChip(onClick = { query = sql }, label = { Text(label) })
            }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        PracticeTextField(query, { query = it.take(2000) }, label = resources.getString(R.string.sql_query_hint), code = true, singleLine = false,
            imeAction = ImeAction.Go, onSubmit = run, modifier = Modifier.testTag("sql-query"))
    }
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(enabled = !running, onClick = run) { Text(if (running) resources.getString(R.string.sql_running) else resources.getString(R.string.sql_run)) }
        if (running) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            TextButton(onClick = { activeSignal?.cancel() }) { Text(resources.getString(R.string.sql_cancel)) }
        }
      }
      Row {
        LabIconButton(Icons.Outlined.Close, resources.getString(R.string.practice_clear_input), enabled = query.isNotEmpty()) { query = "" }
        LabIconButton(Icons.Outlined.Refresh, resources.getString(R.string.sql_restore_query)) { query = SqlWorkspace.DEFAULT_QUERY }
      }
    }
    result?.let { SqlResultTable(it, Modifier.testTag("sql-result")) }
}

@Composable
internal fun SqlResultTable(result: SqlWorkspace.Result, modifier: Modifier = Modifier) {
    val resources = LocalResources.current
    Surface(shape = MaterialTheme.shapes.large,
        color = if (result.error == null) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.errorContainer,
        contentColor = if (result.error == null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f)),
        modifier = modifier.fillMaxWidth().clearAndSetSemantics { liveRegion = LiveRegionMode.Polite; contentDescription = result.asText() }) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (result.error != null) Text(result.error, fontFamily = FontFamily.Monospace)
            else {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(Modifier.horizontalScroll(rememberScrollState())) {
                        result.columns.forEachIndexed { index, title ->
                            Column(Modifier.width(IntrinsicSize.Max)) {
                                Text(title, Modifier.fillMaxWidth().padding(8.dp), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelLarge)
                                HorizontalDivider()
                                result.rows.forEach { row -> Text(row[index], Modifier.fillMaxWidth().padding(8.dp), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelLarge, softWrap = false) }
                            }
                        }
                    }
                }
                Text(resources.getString(R.string.sql_rows_count, result.rows.size), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
