package com.example.androidlab.home

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.androidlab.R
import com.example.androidlab.core.ui.*
import com.example.androidlab.model.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun LessonLibrary(
    state: HomeUiState, searchQuery: String, padding: PaddingValues,
    onQuery: (String) -> Unit, onCategory: (String?) -> Unit, onDifficulty: (Difficulty?) -> Unit,
    onToggle: (String, Boolean) -> Unit, onOpen: (String) -> Unit,
    onInteractive: (Boolean) -> Unit, onUnlearned: (Boolean) -> Unit,
    searchFocus: FocusRequester, searchRequest: Int, selectedLessonId: String?,
    isActive: () -> Boolean = { true },
) {
    var filtersExpanded by rememberSaveable { mutableStateOf(false) }
    var searchFocused by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val motion = LocalMotionEnabled.current
    var handledSearchRequest by remember { mutableIntStateOf(0) }
    TabActivation(isActive) { active ->
        LaunchedEffect(searchRequest, active) {
            if (active && searchRequest > handledSearchRequest) {
                handledSearchRequest = searchRequest
                searchFocus.requestFocus()
            }
        }
        if (!active && filtersExpanded) SideEffect { filtersExpanded = false }
    }
    Column(Modifier.widthIn(max = 1120.dp).fillMaxSize().padding(top = padding.calculateTopPadding())
        .consumeWindowInsets(padding).onPreviewKeyEvent {
            if (it.type != KeyEventType.KeyDown || it.nativeKeyEvent.repeatCount != 0) false
            else when {
                it.key == Key.Escape && filtersExpanded -> { filtersExpanded = false; true }
                it.key == Key.Escape && (searchQuery.isNotEmpty() || searchFocused) -> { onQuery(""); focusManager.clearFocus(); keyboard?.hide(); true }
                it.key == Key.Slash && !searchFocused -> { searchFocus.requestFocus(); true }
                else -> false
            }
        }) {
        Column(Modifier.fillMaxWidth().testTag("fixed-library-controls").padding(horizontal = 16.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                SearchBar(
                    inputField = {
                        SearchBarDefaults.InputField(query = searchQuery, onQueryChange = onQuery,
                            onSearch = { keyboard?.hide() }, expanded = false, onExpandedChange = {},
                            placeholder = { Text(stringResource(R.string.search_hint)) },
                            leadingIcon = { Icon(Icons.Outlined.Search, null) },
                            trailingIcon = {
                                AnimatedVisibility(searchQuery.isNotEmpty(), enter = fadeIn(LabMotion.effects(motion)) + scaleIn(LabMotion.spatial(motion)),
                                    exit = fadeOut(LabMotion.effects(motion))) {
                                    LabIconButton(Icons.Outlined.Close, stringResource(R.string.clear_search)) { onQuery("") }
                                }
                            },
                            modifier = Modifier.testTag("lesson-search").focusRequester(searchFocus).onFocusChanged { searchFocused = it.isFocused })
                    }, expanded = false, onExpandedChange = {}, modifier = Modifier.weight(1f).widthIn(min = 280.dp),
                    shape = CircleShape, windowInsets = WindowInsets(0, 0, 0, 0),
                ) {}
                Row(Modifier.weight(1f).widthIn(min = 280.dp), verticalAlignment = Alignment.CenterVertically) {
                val chipsScroll = rememberScrollState()
                val fadeColor = MaterialTheme.colorScheme.surface
                Row(Modifier.weight(1f).drawWithCache {
                    val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
                    val width = 24.dp.toPx()
                    val brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                        if (rtl) listOf(fadeColor, androidx.compose.ui.graphics.Color.Transparent) else listOf(androidx.compose.ui.graphics.Color.Transparent, fadeColor),
                        if (rtl) 0f else size.width - width, if (rtl) width else size.width)
                    onDrawWithContent { drawContent(); if (chipsScroll.canScrollForward) drawRect(brush) }
                }.horizontalScroll(chipsScroll), horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    QuickChip(stringResource(R.string.only_interactive), state.interactiveOnly) { onInteractive(!state.interactiveOnly) }
                    QuickChip(stringResource(R.string.project_practice), searchQuery == "拆解 AndroidLab") { onQuery(if (searchQuery == "拆解 AndroidLab") "" else "拆解 AndroidLab") }
                    QuickChip(stringResource(R.string.only_unlearned), state.unlearnedOnly) { onUnlearned(!state.unlearnedOnly) }
                    QuickChip(state.selectedDifficulty?.label ?: stringResource(R.string.level), state.selectedDifficulty != null, selector = true) { filtersExpanded = true }
                    QuickChip(state.selectedCategory ?: stringResource(R.string.topics), state.selectedCategory != null, selector = true) { filtersExpanded = true }
                }
                    LabIconButton(Icons.Outlined.Tune, stringResource(R.string.filters)) { filtersExpanded = true }
                }
            }
            Text(stringResource(R.string.results_count, state.lessons.size), style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
        }
        LazyVerticalGrid(columns = GridCells.Adaptive(300.dp), modifier = Modifier.weight(1f).fillMaxWidth().testTag("lesson-grid"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = padding.calculateBottomPadding() + 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.lessons.isEmpty()) item(key = "empty", span = { GridItemSpan(maxLineSpan) }, contentType = "empty") {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.SearchOff, null)
                    Text(stringResource(R.string.no_results), style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { onQuery(""); onCategory(null); onDifficulty(null); onInteractive(false); onUnlearned(false) }) {
                        Text(stringResource(R.string.reset_search))
                    }
                }
            }
            items(state.lessons, key = { it.id }, contentType = { "lesson" }) { lesson ->
                LessonCard(lesson, lesson.id in state.learnedLessonIds, lesson.id == selectedLessonId,
                    Modifier.animateItem(LabMotion.effects(motion), LabMotion.spatial(motion), LabMotion.effects(motion)),
                    onClick = { onOpen(lesson.id) }, onToggle = { onToggle(lesson.id, lesson.id in state.learnedLessonIds) })
            }
        }
    }
    TabActivation(isActive) { active ->
        if (active && filtersExpanded) ModalBottomSheet(onDismissRequest = { filtersExpanded = false }) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.filters), style = MaterialTheme.typography.headlineSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip(stringResource(R.string.only_interactive), state.interactiveOnly) { onInteractive(!state.interactiveOnly) }
                    QuickChip(stringResource(R.string.only_unlearned), state.unlearnedOnly) { onUnlearned(!state.unlearnedOnly) }
                }
                Text(stringResource(R.string.topics), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip(stringResource(R.string.all_categories), state.selectedCategory == null) { onCategory(null) }
                    LessonCategory.entries.forEach { category -> QuickChip(category.label, category.label == state.selectedCategory) { onCategory(category.label) } }
                }
                Text(stringResource(R.string.level), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip(stringResource(R.string.all_levels), state.selectedDifficulty == null) { onDifficulty(null) }
                    Difficulty.entries.forEach { level -> QuickChip(level.label, level == state.selectedDifficulty) { onDifficulty(level) } }
                }
                FilledTonalButton(onClick = { onCategory(null); onDifficulty(null); onInteractive(false); onUnlearned(false) }) { Text(stringResource(R.string.clear_filters)) }
                Button(onClick = { filtersExpanded = false }, modifier = Modifier.align(Alignment.End)) { Text(stringResource(R.string.done)) }
            }
        }
    }
}

@Composable
internal fun QuickChip(label: String, selected: Boolean, selector: Boolean = false, onClick: () -> Unit) {
    val haptic = rememberToggleHaptic()
    FilterChip(selected, shape = CircleShape, onClick = { haptic(!selected); onClick() }, label = { Text(label) },
        trailingIcon = if (selector) { { Icon(Icons.Outlined.ArrowDropDown, null, Modifier.size(18.dp)) } } else null,
        leadingIcon = if (selected) { { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)) } } else null)
}

@Composable
private fun LessonCard(lesson: Lesson, learned: Boolean, selected: Boolean, modifier: Modifier, onClick: () -> Unit, onToggle: () -> Unit) {
    val motion = LocalMotionEnabled.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .985f else 1f, LabMotion.spatial(motion), label = "lesson-card-press")
    Card(onClick = onClick, interactionSource = interactionSource, modifier = modifier.fillMaxWidth().graphicsLayer {
        scaleX = scale
        scaleY = scale
    }.labFocusRing(MaterialTheme.colorScheme.primary),
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary.copy(alpha = .75f)
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = .72f)),
        colors = CardDefaults.cardColors(containerColor =
            if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (lesson.isInteractive) Icons.Outlined.Science else Icons.AutoMirrored.Outlined.MenuBook, null, tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(if (lesson.isInteractive) R.string.interactive else R.string.reading), Modifier.weight(1f).padding(start = 8.dp), style = MaterialTheme.typography.labelMedium)
                val label = stringResource(if (learned) R.string.unmark_learned else R.string.mark_learned)
                LabTooltip(label) {
                    IconToggleButton(learned, { onToggle() }) {
                        AnimatedContent(learned, transitionSpec = { (fadeIn(LabMotion.effects(motion)) + scaleIn(LabMotion.spatial(motion), .85f)) togetherWith fadeOut(LabMotion.effects(motion)) }, label = "complete-icon") {
                            Icon(if (it) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle, label,
                                tint = if (it) MaterialTheme.colorScheme.primary else if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Text(lesson.title, style = MaterialTheme.typography.titleMedium)
            Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            val trainingCount = com.example.androidlab.lesson.TrainingCatalog.questionIdsByLesson[lesson.id]?.size ?: 0
            val training = if (trainingCount > 0) stringResource(R.string.training_meta_count, trainingCount) else null
            Text(listOfNotNull(lesson.category.label, stringResource(R.string.lesson_meta, lesson.difficulty.label, lesson.estimatedMinutes), training).joinToString(" · "), style = MaterialTheme.typography.labelSmall)
        }
    }
}
