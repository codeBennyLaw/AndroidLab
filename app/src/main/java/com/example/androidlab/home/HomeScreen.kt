package com.example.androidlab.home

import androidx.compose.animation.*
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidlab.R
import com.example.androidlab.core.ui.*
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.model.Difficulty
import com.example.androidlab.roadmap.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class HomeTab { ROADMAP, LABS, PROFILE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState, buildVariantLabel: String,
    onQueryChange: (String) -> Unit, onCategoryChange: (String?) -> Unit,
    onDifficultyChange: (Difficulty?) -> Unit, onThemeModeChange: (ThemeMode) -> Unit,
    onToggleLearned: (String, Boolean) -> Unit, onOpenLesson: (String) -> Unit,
    initialTab: HomeTab = HomeTab.ROADMAP, onDynamicColorChange: (Boolean) -> Unit = {},
    onInteractiveOnlyChange: (Boolean) -> Unit = {}, onUnlearnedOnlyChange: (Boolean) -> Unit = {},
    selectedLessonId: String? = null,
    externalDestination: Int? = null, externalSearchRequest: Int = 0, onDestinationChange: (Int) -> Unit = {},
    searchQuery: String = state.query,
    onOpenLearningEntry: (String, Int, Int?) -> Unit = { id, _, _ -> onOpenLesson(id) },
) {
    var destination by rememberSaveable { mutableIntStateOf(initialTab.ordinal) }
    val navigationFeedback = remember { List(HomeTab.entries.size) { NavigationIconFeedback() } }
    LaunchedEffect(externalDestination) { externalDestination?.let { destination = it } }
    val holder = rememberSaveableStateHolder()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = rememberToggleHaptic()
    var feedbackJob by remember { mutableStateOf<Job?>(null) }
    val marked = stringResource(R.string.marked_feedback)
    val unmarked = stringResource(R.string.unmarked_feedback)
    val undo = stringResource(R.string.undo)
    val toggle: (String, Boolean) -> Unit = { id, learned ->
        haptic(!learned); onToggleLearned(id, learned)
        feedbackJob?.cancel(); snackbar.currentSnackbarData?.dismiss()
        feedbackJob = scope.launch {
            if (snackbar.showSnackbar(if (learned) unmarked else marked, undo, duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed) {
                haptic(learned); onToggleLearned(id, !learned)
            }
        }
    }
    val roadState = rememberRoadmapState(state.learnedLessonIds)
    val searchFocus = remember { FocusRequester() }
    val rootFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var searchRequest by remember { mutableIntStateOf(0) }
    val motion = LocalMotionEnabled.current
    LaunchedEffect(destination) {
        if (destination != HomeTab.LABS.ordinal) {
            focusManager.clearFocus()
            keyboard?.hide()
        }
    }
    val titles = listOf(stringResource(R.string.nav_roadmap), stringResource(R.string.nav_labs), stringResource(R.string.nav_profile))
    val outline = listOf(Icons.Outlined.AccountTree, Icons.Outlined.Science, Icons.Outlined.PersonOutline)
    val filled = listOf(Icons.Filled.AccountTree, Icons.Filled.Science, Icons.Filled.Person)
    // A separate pinned state per destination retains tonal elevation without moving the toolbar.
    val behaviors = listOf(TopAppBarDefaults.pinnedScrollBehavior(), TopAppBarDefaults.pinnedScrollBehavior(), TopAppBarDefaults.pinnedScrollBehavior())
    LaunchedEffect(Unit) { rootFocus.requestFocus() }
    val adaptiveType = NavigationSuiteScaffoldDefaults.navigationSuiteType(currentWindowAdaptiveInfoV2())
    val navigationType = if (adaptiveType == NavigationSuiteType.ShortNavigationBarCompact) {
        NavigationSuiteType.NavigationBar
    } else adaptiveType
    NavigationSuiteScaffold(
        layoutType = navigationType,
        modifier = Modifier.focusRequester(rootFocus).onPreviewKeyEvent { event ->
            if (externalDestination != null || event.type != KeyEventType.KeyDown || event.nativeKeyEvent.repeatCount != 0) false
            else if (event.isCtrlPressed && event.key in listOf(Key.One, Key.Two, Key.Three)) {
                destination = listOf(Key.One, Key.Two, Key.Three).indexOf(event.key); true
            } else if (event.isCtrlPressed && (event.key == Key.K || event.key == Key.F) || event.key == Key.Slash && destination != 1) {
                destination = 1; searchRequest++; true
            } else false
        }.focusable(),
        navigationSuiteItems = {
            titles.forEachIndexed { index, title ->
                item(
                    modifier = Modifier.testTag("home-tab-$index"), selected = destination == index, onClick = {
                    navigationFeedback[index].play(scope, motion)
                    destination = index
                    onDestinationChange(index)
                }, icon = { Crossfade(destination == index, animationSpec = LabMotion.effects(motion), label = "nav-icon",
                    modifier = Modifier.graphicsLayer {
                        val scale = navigationFeedback[index].scale.value
                        scaleX = scale
                        scaleY = scale
                    }) {
                        Icon(if (it) filled[index] else outline[index], null)
                    } }, label = { Text(title, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) })
            }
        },
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(behaviors[destination].nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbar) }, contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(modifier = Modifier.testTag("fixed-app-bar"), scrollBehavior = behaviors[destination],
                    title = { Crossfade(destination, animationSpec = LabMotion.effects(motion), label = "toolbar-title") { Text(titles[it], maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } },
                    actions = { AnimatedVisibility(destination == 0, enter = fadeIn(LabMotion.effects(motion)) + scaleIn(LabMotion.spatial(motion), .9f), exit = fadeOut(LabMotion.effects(motion))) {
                        Row(Modifier.testTag("fixed-roadmap-controls")) {
                            LabIconButton(Icons.Outlined.Info, stringResource(R.string.coverage_title)) { roadState.sheet.value = "coverage" }
                            LabIconButton(Icons.Outlined.UnfoldMore, stringResource(R.string.expand_all), enabled = roadState.expanded.value.size < LearningRoadmap.stages.size) { roadState.expandAll() }
                            LabIconButton(Icons.Outlined.UnfoldLess, stringResource(R.string.collapse_all), enabled = roadState.expanded.value.isNotEmpty()) { roadState.expanded.value = emptyList() }
                        }
                    } })
            },
        ) { padding ->
            RetainedTabContent(destination, HomeTab.entries.size) { index ->
                holder.SaveableStateProvider(index) {
                    when (index) {
                        0 -> RoadmapScreen(state.learnedLessonIds, padding, onOpenLesson, roadState, selectedLessonId, onOpenLearningEntry,
                            isActive = { destination == index })
                        1 -> LessonLibrary(state, searchQuery, padding, onQueryChange, onCategoryChange, onDifficultyChange,
                            toggle, onOpenLesson, onInteractiveOnlyChange, onUnlearnedOnlyChange, searchFocus, searchRequest + externalSearchRequest, selectedLessonId,
                            isActive = { destination == index })
                        else -> LearningProfile(state, padding, buildVariantLabel, onThemeModeChange, onDynamicColorChange)
                    }
                }
            }
        }
    }
}
