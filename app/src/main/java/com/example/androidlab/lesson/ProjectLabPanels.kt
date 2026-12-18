package com.example.androidlab.lesson

import com.example.androidlab.R

import android.os.CancellationSignal
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.ui.Alignment
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import com.example.androidlab.core.ui.*
import com.example.androidlab.home.QuickChip
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.*

@Composable
fun ProjectLabPanel(id: String) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (id) {
            "project-filter" -> CatalogFilterLab()
            "project-state" -> RestorationLab()
            "project-keys" -> KeysLab()
            "project-sql" -> SqlLab()
            "project-navigation" -> NavigationLab()
            "project-search" -> SearchCancellationLab()
            "project-cache" -> CacheLab()
        }
    }
    }
}

@Composable
private fun CatalogFilterLab() {
    val resources = LocalResources.current
    var query by rememberSaveable { mutableStateOf("") }
    var interactive by rememberSaveable { mutableStateOf(false) }
    var unlearned by rememberSaveable { mutableStateOf(false) }
    var learned by rememberSaveable { mutableStateOf(listOf<String>()) }
    val results = remember(query, interactive, unlearned, learned) {
        LessonCatalog.all.filter { (it.title.contains(query.trim(), true) || it.summary.contains(query.trim(), true)) &&
            (!interactive || it.isInteractive) && (!unlearned || it.id !in learned) }
    }
    Text(resources.getString(R.string.practice_filter_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    PracticeTextField(query, { query = it }, label = resources.getString(R.string.practice_filter_hint), imeAction = androidx.compose.ui.text.input.ImeAction.Search)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuickChip(resources.getString(R.string.practice_interactive), interactive) { interactive = !interactive }
        QuickChip(resources.getString(R.string.practice_unlearned), unlearned) { unlearned = !unlearned }
    }
    Text(resources.getString(R.string.practice_filter_count, results.size))
    val haptic = rememberToggleHaptic()
    val visible = results.take(5)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        visible.forEachIndexed { index, lesson -> key(lesson.id) {
            val marked = lesson.id in learned
            val outerTop = if (index == 0) 20.dp else 4.dp
            val outerBottom = if (index == visible.lastIndex) 20.dp else 4.dp
            Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(outerTop, outerTop, outerBottom, outerBottom),
                color = MaterialTheme.colorScheme.surfaceContainerLowest, modifier = Modifier.fillMaxWidth()) {
                ListItem(content = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(lesson.title)
                        Text(resources.getString(if (marked) R.string.practice_marked else R.string.practice_unmarked),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }, modifier = Modifier.toggleable(marked, role = Role.Checkbox) {
                    learned = if (marked) learned - lesson.id else learned + lesson.id
                    haptic(!marked)
                }, trailingContent = {
                    Icon(if (marked) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle, null,
                        tint = if (marked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }, colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest))
            }
        } }
    }
}

@Composable
private fun RestorationLab() {
    val resources = LocalResources.current
    var temporary by remember { mutableIntStateOf(0) }
    var restored by rememberSaveable { mutableIntStateOf(0) }
    val activity = LocalActivity.current
    Text(resources.getString(R.string.practice_restore_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    ExperimentCounter("remember", temporary, { temporary = it })
    ExperimentCounter("rememberSaveable", restored, { restored = it })
    Button({ activity?.recreate() }, enabled = activity != null) { Text(resources.getString(R.string.practice_recreate)) }
}

@Composable
private fun ExperimentCounter(label: String, value: Int, onChange: (Int) -> Unit) {
    val resources = LocalResources.current
    val haptic = rememberToggleHaptic()
    Text(label, style = MaterialTheme.typography.labelLarge)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LabTooltip(resources.getString(R.string.practice_decrease_count)) { FilledTonalIconButton(onClick = { haptic(false); onChange(value - 1) }) { Icon(Icons.Outlined.Remove, resources.getString(R.string.practice_decrease_count)) } }
        AnimatedNumber(value, Modifier.widthIn(min = 48.dp), MaterialTheme.typography.titleLarge)
        LabTooltip(resources.getString(R.string.practice_increase_count)) { FilledTonalIconButton(onClick = { haptic(true); onChange(value + 1) }) { Icon(Icons.Outlined.Add, resources.getString(R.string.practice_increase_count)) } }
    }
}

@Composable
private fun KeysLab() {
    val resources = LocalResources.current
    var stable by rememberSaveable { mutableStateOf(false) }
    var reverse by rememberSaveable { mutableStateOf(false) }
    val lessons = listOf("Kotlin", "Compose", "Room").let { if (reverse) it.reversed() else it }
    Text(resources.getString(R.string.practice_keys_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuickChip(resources.getString(R.string.practice_stable_keys), stable) { stable = !stable }
        OutlinedButton({ reverse = !reverse }) { Text(resources.getString(R.string.practice_reverse)) }
    }
    key(stable) { lessons.forEachIndexed { index, lesson -> key(if (stable) lesson else index) {
        var draft by rememberSaveable { mutableStateOf("") }
        PracticeTextField(draft, { draft = it }, label = resources.getString(R.string.practice_note_hint, lesson))
    } } }
}

@Composable
private fun NavigationLab() {
    val resources = LocalResources.current
    var entries by rememberSaveable { mutableStateOf(listOf("catalog")) }
    val names = mapOf("catalog" to resources.getString(R.string.practice_nav_catalog), "list" to resources.getString(R.string.practice_nav_list), "detail" to resources.getString(R.string.practice_nav_detail))
    val decorated = rememberDecoratedNavEntries(entries, listOf(rememberSaveableStateHolderNavEntryDecorator())) { entry ->
        NavEntry(entry) {
            Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(resources.getString(R.string.practice_scene_name, names[entry].orEmpty()), style = MaterialTheme.typography.titleLarge)
                if (entry != "detail") Button(onClick = { entries = entries + if (entry == "catalog") "list" else "detail" }) { Text(resources.getString(R.string.practice_nav_forward)) }
                else Text(resources.getString(R.string.practice_nav_end))
            }
        }
    }
    val scenes = rememberSceneState(decorated, sceneStrategies = emptyList(), onBack = { if (entries.size > 1) entries = entries.dropLast(1) })
    val navigation = rememberNavigationEventState(scenes)
    Text(resources.getString(R.string.practice_nav_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = androidx.compose.foundation.shape.CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(resources.getString(R.string.practice_stack_depth, entries.size), Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge)
                }
                TextButton(onClick = { entries = entries.dropLast(1) }, enabled = entries.size > 1) { Text(resources.getString(R.string.practice_nav_back)) }
            }
            Text(resources.getString(R.string.practice_stack_path, entries.joinToString(" → ") { names[it].orEmpty() }), Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodySmall, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            HorizontalDivider()
            // Deliberately omit NavigationBackHandler: only the toolbar operates this teaching stack.
            NavDisplay(sceneState = scenes, navigationEventState = navigation, modifier = Modifier.fillMaxWidth().height(200.dp))
        }
    }
}

private enum class SearchPhase { STARTED, FINISHED, CANCELLED }
private data class SearchLog(val phase: SearchPhase, val query: String, val count: Int = 0)

@Composable
private fun SearchCancellationLab() {
    val resources = LocalResources.current
    var query by rememberSaveable { mutableStateOf("") }
    var results by remember { mutableStateOf<List<String>>(emptyList()) }
    var logs by remember { mutableStateOf(listOf<SearchLog>()) }
    fun log(phase: SearchPhase, query: String, count: Int = 0) { logs = (listOf(SearchLog(phase, query, count)) + logs).take(8) }
    LaunchedEffect(query) {
        val snapshot = query
        log(SearchPhase.STARTED, snapshot)
        try {
            delay(350)
            delay(500) // Controllable local latency; there is no HTTP request.
            results = LessonCatalog.all.filter { it.title.contains(snapshot, true) }.map { it.title }
            log(SearchPhase.FINISHED, snapshot, results.size)
        } catch (cancelled: CancellationException) { log(SearchPhase.CANCELLED, snapshot); throw cancelled }
    }
    Text(resources.getString(R.string.practice_search_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    PracticeTextField(query, { query = it }, label = resources.getString(R.string.practice_search_hint), imeAction = androidx.compose.ui.text.input.ImeAction.Search)
    Text(resources.getString(R.string.practice_search_latest))
    results.take(3).forEach { Text(it) }
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            logs.forEach { log ->
                val text = when (log.phase) {
                    SearchPhase.STARTED -> resources.getString(R.string.practice_log_start, log.query)
                    SearchPhase.FINISHED -> resources.getString(R.string.practice_log_finish, log.query, log.count)
                    SearchPhase.CANCELLED -> resources.getString(R.string.practice_log_cancel, log.query)
                }
                Text(text, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, style = MaterialTheme.typography.bodySmall,
                    color = when (log.phase) {
                        SearchPhase.STARTED -> MaterialTheme.colorScheme.primary
                        SearchPhase.FINISHED -> MaterialTheme.colorScheme.tertiary
                        SearchPhase.CANCELLED -> MaterialTheme.colorScheme.onSurfaceVariant
                    })
            }
        }
    }
}

@Composable
private fun CacheLab() {
    val resources = LocalResources.current
    var body by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf(resources.getString(R.string.practice_cache_waiting)) }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val haptic = rememberToggleHaptic()
    Text(resources.getString(R.string.practice_cache_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(200, 304, 401, 500, 0).forEach { status ->
            QuickChip(if (status == 0) resources.getString(R.string.practice_offline) else "$status", selected == status) {
                val next = OfflineCache(body, message).receive(status)
                body = next.body; message = next.message; selected = status
            }
        }
    }
    Surface(shape = MaterialTheme.shapes.large, color = when { selected == null -> MaterialTheme.colorScheme.surfaceContainerLowest; selected == 200 || selected == 304 && body != null -> MaterialTheme.colorScheme.primaryContainer; else -> MaterialTheme.colorScheme.errorContainer }) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(body ?: resources.getString(R.string.practice_cache_empty), style = MaterialTheme.typography.titleMedium)
            Text(message)
        }
    }
    TextButton({ haptic(false); body = null; message = resources.getString(R.string.practice_cache_cleared); selected = null }) { Text(resources.getString(R.string.practice_cache_clear)) }
}
