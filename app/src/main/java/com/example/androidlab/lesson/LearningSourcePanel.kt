package com.example.androidlab.lesson

import com.example.androidlab.R

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.androidlab.core.ui.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LearningSourcePanel(lessonId: String, onCopied: () -> Unit = {}) {
    val path = LearningSources.paths[lessonId] ?: return
    var expanded by rememberSaveable(lessonId) { mutableStateOf(false) }
    val context = LocalContext.current
    val lines by produceState<List<String>?>(null, expanded, path) {
        if (expanded && value == null) value = withContext(Dispatchers.IO) {
            context.assets.open("com/example/androidlab/$path").bufferedReader().use { it.readLines() }
        }
    }
    SourceReaderCard(path, lines, expanded, { expanded = it }, onCopied)
}

@Composable
internal fun SourceReaderCard(path: String, source: List<String>?, expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit, onCopied: () -> Unit, initialSearch: String = "") {
    val resources = LocalResources.current
    var page by rememberSaveable(path) { mutableIntStateOf(0) }
    var search by rememberSaveable(path) { mutableStateOf(initialSearch) }
    var cursor by rememberSaveable(path) { mutableIntStateOf(0) }
    val matches = remember(source, search) {
        if (search.isBlank() || source == null) emptyList() else source.indices.filter { source[it].contains(search.trim(), ignoreCase = true) }
    }
    val current = if (matches.isEmpty()) 0 else cursor.coerceIn(matches.indices)
    val motion = LocalMotionEnabled.current
    val angle = animateFloatAsState(if (expanded) 180f else 0f, LabMotion.spatial(motion), label = "source-chevron")
    fun locate(index: Int) {
        if (matches.isNotEmpty()) {
            cursor = (index + matches.size) % matches.size
            page = matches[cursor] / 24
        }
    }
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f))) {
        Column {
            ListItem(content = { Text(resources.getString(R.string.source_open)) },
                supportingContent = { Text(path.substringAfterLast('/')) },
                trailingContent = { Icon(Icons.Outlined.ExpandMore, null, Modifier.graphicsLayer { rotationZ = angle.value }) },
                modifier = Modifier.semantics { heading(); stateDescription = resources.getString(if (expanded) R.string.expanded else R.string.collapsed) }.clickable(role = Role.Button) { onExpandedChange(!expanded) },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer))
            AnimatedVisibility(expanded, enter = fadeIn(LabMotion.effects(motion)) + expandVertically(LabMotion.spatial(motion)),
                exit = fadeOut(LabMotion.effects(motion)) + shrinkVertically(LabMotion.spatial(motion))) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PracticeTextField(search, { query ->
                        search = query; cursor = 0
                        val first = if (query.isBlank()) -1 else source?.indexOfFirst { it.contains(query.trim(), ignoreCase = true) } ?: -1
                        if (first >= 0) page = first / 24
                    }, label = resources.getString(R.string.source_search_hint), imeAction = ImeAction.Search, onSubmit = { locate(current) })
                    if (search.isNotBlank()) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(resources.getString(R.string.source_match_count, if (matches.isEmpty()) 0 else current + 1, matches.size),
                            modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.labelMedium)
                        LabIconButton(Icons.Outlined.ArrowUpward, resources.getString(R.string.source_previous_match), enabled = matches.size > 1) { locate(current - 1) }
                        LabIconButton(Icons.Outlined.ArrowDownward, resources.getString(R.string.source_next_match), enabled = matches.size > 1) { locate(current + 1) }
                    }
                    source?.let {
                        val pages = ((it.size + 23) / 24).coerceAtLeast(1)
                        val safePage = page.coerceIn(0, pages - 1)
                        CodeBlock(it.drop(safePage * 24).take(24).joinToString("\n"), startLineNumber = safePage * 24 + 1,
                            highlightedLine = matches.getOrNull(current)?.plus(1), onCopied = onCopied)
                        if (pages > 1) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            LabIconButton(Icons.AutoMirrored.Outlined.ArrowBack, resources.getString(R.string.source_previous_page), enabled = safePage > 0) { page = safePage - 1 }
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                                Text(resources.getString(R.string.source_page_count, safePage + 1, pages), Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge)
                            }
                            LabIconButton(Icons.AutoMirrored.Outlined.ArrowForward, resources.getString(R.string.source_next_page), enabled = safePage < pages - 1) { page = safePage + 1 }
                        }
                    } ?: CircularProgressIndicator(Modifier.size(24.dp))
                }
            }
        }
    }
}
