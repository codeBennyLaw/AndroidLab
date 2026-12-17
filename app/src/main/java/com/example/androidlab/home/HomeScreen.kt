package com.example.androidlab.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.example.androidlab.core.ui.LabMotion
import com.example.androidlab.core.ui.LocalMotionEnabled
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.androidlab.R
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.model.Difficulty
import com.example.androidlab.model.Lesson
import com.example.androidlab.model.LessonCategory
import com.example.androidlab.roadmap.RoadmapScreen
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class HomeTab { ROADMAP, LABS, PROFILE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    buildVariantLabel: String,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onDifficultyChange: (Difficulty?) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onToggleLearned: (String, Boolean) -> Unit,
    onOpenLesson: (String) -> Unit,
    initialTab: HomeTab = HomeTab.ROADMAP,
) {
    var destination by rememberSaveable { mutableIntStateOf(initialTab.ordinal) }
    val motion = LocalMotionEnabled.current
    val appBarStates = listOf(rememberTopAppBarState(), rememberTopAppBarState(), rememberTopAppBarState())
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(appBarStates[destination])
    val stateHolder = rememberSaveableStateHolder()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var feedbackJob by remember { mutableStateOf<Job?>(null) }
    val markedMessage = stringResource(R.string.marked_feedback)
    val unmarkedMessage = stringResource(R.string.unmarked_feedback)
    val undo = stringResource(R.string.undo)
    val toggleWithFeedback: (String, Boolean) -> Unit = { id, wasLearned ->
        onToggleLearned(id, wasLearned)
        feedbackJob?.cancel()
        snackbar.currentSnackbarData?.dismiss()
        feedbackJob = scope.launch {
            val result = snackbar.showSnackbar(if (wasLearned) unmarkedMessage else markedMessage,
                actionLabel = undo, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) onToggleLearned(id, !wasLearned)
        }
    }
    val titles = listOf(stringResource(R.string.nav_roadmap), stringResource(R.string.nav_labs), stringResource(R.string.nav_profile))
    val icons = listOf(Icons.Outlined.AccountTree, Icons.Outlined.Science, Icons.Outlined.PersonOutline)
    BackHandler(enabled = destination != 0) { destination = 0 }
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            titles.forEachIndexed { index, title ->
                item(selected = destination == index, onClick = { destination = index },
                    icon = { Icon(icons[index], contentDescription = null) }, label = { Text(title) })
            }
        },
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbar) },
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(scrollBehavior = scrollBehavior, title = {
                    AnimatedContent(targetState = destination, transitionSpec = { LabMotion.content(motion) }, label = "destination-title") { target -> Text(titles[target]) }
                }, actions = {
                    Text("AndroidLab", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp))
                })
            },
        ) { padding ->
            AnimatedContent(targetState = destination, modifier = Modifier.fillMaxSize(),
                transitionSpec = { LabMotion.content(motion) }, label = "home-destination") { target ->
                stateHolder.SaveableStateProvider(target) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        when (target) {
                            0 -> RoadmapScreen(state.learnedLessonIds, padding, onOpenLesson)
                            1 -> LessonLibrary(state, padding, onQueryChange, onCategoryChange,
                                onDifficultyChange, toggleWithFeedback, onOpenLesson)
                            else -> LearningProfile(state, padding, buildVariantLabel, onThemeModeChange)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonLibrary(
    state: HomeUiState, padding: PaddingValues,
    onQueryChange: (String) -> Unit, onCategoryChange: (String?) -> Unit,
    onDifficultyChange: (Difficulty?) -> Unit,
    onToggleLearned: (String, Boolean) -> Unit, onOpenLesson: (String) -> Unit,
) {
    var filtersExpanded by rememberSaveable { mutableStateOf(false) }
    val motion = LocalMotionEnabled.current
    LazyVerticalGrid(
        columns = GridCells.Adaptive(320.dp),
        modifier = Modifier.widthIn(max = 1120.dp).fillMaxSize().consumeWindowInsets(padding).testTag("lesson-grid"),
        contentPadding = PaddingValues(16.dp, padding.calculateTopPadding() + 12.dp, 16.dp, padding.calculateBottomPadding() + 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "search", span = { GridItemSpan(maxLineSpan) }, contentType = "search") {
            OutlinedTextField(
                value = state.query, onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().testTag("lesson-search"), singleLine = true,
                label = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Outlined.Close, stringResource(R.string.clear_search))
                    }
                }, shape = MaterialTheme.shapes.extraLarge,
            )
        }
        item(key = "filters", span = { GridItemSpan(maxLineSpan) }, contentType = "filters") {
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AnimatedContent(targetState = state.lessons.size, Modifier.weight(1f),
                        transitionSpec = { LabMotion.content(motion) }, label = "search-count") { count ->
                        Text(stringResource(R.string.results_count, count), style = MaterialTheme.typography.titleSmall)
                    }
                    TextButton(onClick = { filtersExpanded = !filtersExpanded }) {
                        Icon(Icons.Outlined.Tune, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.filters))
                    }
                }
                AnimatedVisibility(visible = state.selectedCategory != null || state.selectedDifficulty != null,
                    enter = fadeIn(LabMotion.spec(motion)) + expandVertically(LabMotion.spec(motion)),
                    exit = fadeOut(LabMotion.spec(motion, LabMotion.Exit)) + shrinkVertically(LabMotion.spec(motion, LabMotion.Exit))) {
                    Column {
                    Text("${state.selectedCategory ?: stringResource(R.string.all_categories)} · ${state.selectedDifficulty?.label ?: stringResource(R.string.all_levels)}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    TextButton(onClick = { onCategoryChange(null); onDifficultyChange(null) }) { Text(stringResource(R.string.clear_filters)) }
                    }
                }
            }
        }
        if (state.lessons.isEmpty()) {
            item(key = "empty", span = { GridItemSpan(maxLineSpan) }, contentType = "empty") {
                Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.SearchOff, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.no_results), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
                    TextButton(onClick = { onQueryChange(""); onCategoryChange(null); onDifficultyChange(null) }) {
                        Text(stringResource(R.string.reset_search))
                    }
                }
            }
        }
        items(state.lessons, key = { it.id }, contentType = { "lesson" }) { lesson ->
            LessonCard(lesson, lesson.id in state.learnedLessonIds, modifier = Modifier.animateItem(
                fadeInSpec = LabMotion.spec(motion), placementSpec = LabMotion.spec(motion), fadeOutSpec = LabMotion.spec(motion, LabMotion.Exit)), onClick = { onOpenLesson(lesson.id) },
                onToggleLearned = { onToggleLearned(lesson.id, lesson.id in state.learnedLessonIds) })
        }
    }
    if (filtersExpanded) {
        AlertDialog(onDismissRequest = { filtersExpanded = false }, title = { Text(stringResource(R.string.filters)) },
            text = {
                LazyColumn {
                    item(key = "all", contentType = "filter") {
                        FilterOption(stringResource(R.string.all_categories), state.selectedCategory == null) { onCategoryChange(null) }
                    }
                    items(LessonCategory.entries, key = { it.name }, contentType = { "filter" }) { category ->
                        FilterOption(category.label, state.selectedCategory == category.label) { onCategoryChange(category.label) }
                    }
                    item(key = "level-title", contentType = "heading") {
                        HorizontalDivider(); Text(stringResource(R.string.level), Modifier.padding(top = 16.dp))
                        FilterOption(stringResource(R.string.all_levels), state.selectedDifficulty == null) { onDifficultyChange(null) }
                    }
                    items(Difficulty.entries, key = { it.name }, contentType = { "filter" }) { level ->
                        FilterOption(level.label, state.selectedDifficulty == level) { onDifficultyChange(level) }
                    }
                }
            }, confirmButton = { TextButton(onClick = { filtersExpanded = false }) { Text(stringResource(R.string.done)) } })
    }
}

@Composable
private fun FilterOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().selectable(selected = selected, role = Role.RadioButton, onClick = onClick).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = null)
        Text(label, Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp))
    }
}

@Composable
private fun LessonCard(lesson: Lesson, learned: Boolean, modifier: Modifier, onClick: () -> Unit, onToggleLearned: () -> Unit) {
    val motion = LocalMotionEnabled.current
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.985f else 1f, LabMotion.spec(motion, LabMotion.Feedback), label = "card-press")
    Card(onClick = onClick, interactionSource = interactions,
        modifier = modifier.fillMaxWidth().graphicsLayer { scaleX = scale; scaleY = scale }, shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (lesson.isInteractive) Icons.Outlined.Science else Icons.AutoMirrored.Outlined.MenuBook,
                    null, tint = MaterialTheme.colorScheme.primary)
                Text(if (lesson.isInteractive) stringResource(R.string.interactive) else stringResource(R.string.reading),
                    modifier = Modifier.weight(1f).padding(start = 8.dp), style = MaterialTheme.typography.labelMedium)
                val description = stringResource(if (learned) R.string.unmark_learned else R.string.mark_learned)
                IconToggleButton(checked = learned, onCheckedChange = { onToggleLearned() },
                    modifier = Modifier.semantics { contentDescription = description }) {
                    AnimatedContent(targetState = learned, transitionSpec = { LabMotion.content(motion) }, label = "learned-icon") { checked ->
                        Icon(if (checked) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked, null)
                    }
                }
            }
            Text(lesson.title, style = MaterialTheme.typography.titleMedium)
            Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text("${lesson.category.label} · ${stringResource(R.string.lesson_meta, lesson.difficulty.label, lesson.estimatedMinutes)}",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LearningProfile(state: HomeUiState, padding: PaddingValues, buildLabel: String, onThemeChange: (ThemeMode) -> Unit) {
    val motion = LocalMotionEnabled.current
    val progress by animateFloatAsState(state.progress, LabMotion.spec(motion, LabMotion.Page), label = "learning-progress")
    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize().consumeWindowInsets(padding),
        contentPadding = PaddingValues(16.dp, padding.calculateTopPadding() + 12.dp, 16.dp, padding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "progress", contentType = "progress") {
            Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.learning_progress), style = MaterialTheme.typography.titleMedium)
                    AnimatedContent(targetState = state.learnedCount, transitionSpec = { LabMotion.content(motion) }, label = "learned-count") { count ->
                        Text("$count / ${state.totalCount}", style = MaterialTheme.typography.headlineLarge)
                    }
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    Text(stringResource(R.string.progress_note), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item(key = "theme-heading", contentType = "heading") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.appearance), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.appearance_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(ThemeMode.entries, key = { it.name }, contentType = { "theme" }) { mode ->
            FilterOption(mode.label, state.themeMode == mode) { onThemeChange(mode) }
        }
        item(key = "about", contentType = "about") {
            HorizontalDivider()
            ListItem(supportingContent = { Text(stringResource(R.string.app_scope, LessonCatalog.all.count { it.isInteractive }, LessonCatalog.all.count { !it.isInteractive })) }) {
                Text("AndroidLab 1.0.0 · $buildLabel")
            }
            ListItem(supportingContent = { Text(stringResource(R.string.local_data_note)) }) { Text(stringResource(R.string.local_data)) }
        }
    }
}
