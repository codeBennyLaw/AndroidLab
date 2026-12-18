package com.example.androidlab.navigation

import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.*
import androidx.navigation3.scene.*
import androidx.navigation3.ui.NavDisplay
import com.example.androidlab.BuildConfig
import com.example.androidlab.R
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.data.*
import com.example.androidlab.home.HomeScreen
import com.example.androidlab.home.HomeViewModel
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.lesson.LessonDetailScreen
import com.example.androidlab.model.DemoType
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute : NavKey
@Serializable data class LessonRoute(val lessonId: String, val step: Int = 0, val sourceLine: Int? = null) : NavKey

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun learningWindowDirective() = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
    .copy(horizontalPartitionSpacerSize = 0.dp)

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AndroidLabApp(repository: LearningRepository, initialSnapshot: AppSnapshot? = null, trainingDao: com.example.androidlab.data.local.TrainingDao? = null) {
    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(repository, initialSnapshot, trainingDao))
    val mode by repository.themeMode.collectAsStateWithLifecycle(initialValue = initialSnapshot?.themeMode ?: ThemeMode.SYSTEM)
    val dynamic by repository.dynamicColor.collectAsStateWithLifecycle(initialValue = initialSnapshot?.dynamicColor ?: true)
    val dark = when (mode) { ThemeMode.SYSTEM -> isSystemInDarkTheme(); ThemeMode.LIGHT -> false; ThemeMode.DARK -> true }
    AndroidLabTheme(darkTheme = dark, dynamicColor = dynamic) {
        val activity = LocalActivity.current as? ComponentActivity
        DisposableEffect(activity, dark) {
            activity?.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark })
            if (Build.VERSION.SDK_INT >= 29) activity?.window?.isNavigationBarContrastEnforced = false
            onDispose {}
        }
        val stack = rememberNavBackStack(HomeRoute)
        var homeDestination by rememberSaveable { mutableIntStateOf(0) }
        var searchRequest by remember { mutableIntStateOf(0) }
        val graphFocus = remember { FocusRequester() }
        LaunchedEffect(Unit) { graphFocus.requestFocus() }
        val keyboardModifier = Modifier.focusRequester(graphFocus).onPreviewKeyEvent { event ->
            if (event.type != KeyEventType.KeyDown || event.nativeKeyEvent.repeatCount != 0) false
            else {
                val number = listOf(Key.One, Key.Two, Key.Three).indexOf(event.key)
                val search = event.isCtrlPressed && (event.key == Key.K || event.key == Key.F) ||
                    event.key == Key.Slash && homeDestination != 1 && stack.lastOrNull() == HomeRoute
                when {
                    event.isCtrlPressed && number >= 0 || search -> {
                        while (stack.size > 1) stack.removeLastOrNull()
                        homeDestination = if (search) 1 else number
                        if (search) searchRequest++
                        true
                    }
                    event.isCtrlPressed && event.key == Key.Tab && stack.lastOrNull() == HomeRoute -> {
                        homeDestination = (homeDestination + if (event.isShiftPressed) 2 else 1) % 3; true
                    }
                    else -> false
                }
            }
        }.focusable()
        val windowDirective = learningWindowDirective()
        val strategy = rememberListDetailSceneStrategy<NavKey>(
            // Keep the same adaptive scene while settings temporarily use one full-width pane.
            shouldHandleSinglePaneLayout = windowDirective.maxHorizontalPartitions > 1,
            directive = if (homeDestination == 2) windowDirective.copy(maxHorizontalPartitions = 1) else windowDirective,
        )
        val pop: () -> Unit = { if (stack.size > 1) stack.removeLastOrNull() }
        val provider: (NavKey) -> NavEntry<NavKey> = entryProvider {
            entry<HomeRoute>(metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.choose_lesson), style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(12.dp)); Text(stringResource(R.string.choose_lesson_note))
                    }
                }
            })) {
                val state by homeViewModel.uiState.collectAsStateWithLifecycle()
                val searchQuery by homeViewModel.queryInput.collectAsStateWithLifecycle()
                val dual = LocalListDetailSceneScope.current != null
                NavigationSceneSurface(detail = false) {
                    HomeScreen(state, BuildConfig.BUILD_VARIANT_LABEL,
                        homeViewModel::setQuery, homeViewModel::setCategory, homeViewModel::setDifficulty,
                        homeViewModel::setThemeMode, homeViewModel::toggleLearned,
                        onOpenLesson = { id ->
                            val route = LessonRoute(id)
                            if (stack.lastOrNull() != route) {
                                if (dual && stack.lastOrNull() is LessonRoute) stack[stack.lastIndex] = route else stack.add(route)
                            }
                        }, onDynamicColorChange = homeViewModel::setDynamicColor,
                        onInteractiveOnlyChange = homeViewModel::setInteractiveOnly, onUnlearnedOnlyChange = homeViewModel::setUnlearnedOnly,
                        selectedLessonId = (stack.lastOrNull() as? LessonRoute)?.lessonId,
                        externalDestination = homeDestination, externalSearchRequest = searchRequest, onDestinationChange = {
                            if (it == 2) while (stack.size > 1) stack.removeLastOrNull()
                            homeDestination = it
                        }, searchQuery = searchQuery, onOpenLearningEntry = { id, step, line ->
                            val route = LessonRoute(id, step, line)
                            if (dual && stack.lastOrNull() is LessonRoute) stack[stack.lastIndex] = route else stack.add(route)
                        })
                }
            }
            entry<LessonRoute>(metadata = ListDetailSceneStrategy.detailPane()) { route ->
                val lesson = LessonCatalog.all.first { it.id == route.lessonId }
                val learned by homeViewModel.learnedLessonIds.collectAsStateWithLifecycle()
                val events = if (lesson.demoType == DemoType.LIFECYCLE) repository.lifecycleEvents.collectAsStateWithLifecycle(initialValue = emptyList()).value else emptyList()
                val notes = if (lesson.demoType == DemoType.ROOM_SQLITE) repository.labNotes.collectAsStateWithLifecycle(initialValue = emptyList()).value else emptyList()
                val dual = LocalListDetailSceneScope.current != null
                NavigationSceneSurface(detail = true) {
                    if (lesson.isCore) com.example.androidlab.curriculum.ImmersiveLessonScreen(
                        lesson, trainingDao, repository, pop,
                        onToggleLearned = { homeViewModel.toggleLearned(lesson.id, lesson.id in learned) },
                        isLearned = lesson.id in learned, showBack = !dual,
                        initialStep = route.step, sourceLine = route.sourceLine,
                    ) else
                    LessonDetailScreen(lesson, lesson.id in learned, events, notes, onBack = pop,
                        onToggleLearned = { homeViewModel.toggleLearned(lesson.id, lesson.id in learned) },
                        onClearLifecycle = homeViewModel::clearLifecycleLogs, onAddLabNote = homeViewModel::addLabNote,
                        onDeleteLabNote = homeViewModel::deleteLabNote, showBack = !dual, trainingDao = trainingDao)
                }
            }
        }
        val entries = rememberDecoratedNavEntries(stack, listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()), provider)
        val scenes = rememberSceneState(entries, listOf(strategy), onBack = pop)
        val navigation = rememberNavigationEventState(scenes)
        NavigationBackHandler(scenes, navigation, onBackCompleted = pop)
        val axisDirection = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
        val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
        val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            NavDisplay(
                sceneState = scenes,
                navigationEventState = navigation,
                modifier = keyboardModifier.fillMaxSize(),
                transitionSpec = {
                    ((slideInHorizontally(spatial) { (it * .12f * axisDirection).toInt() } + fadeIn(effects)) togetherWith
                        (slideOutHorizontally(spatial) { -(it * .08f * axisDirection).toInt() } + fadeOut(effects)))
                        .apply { targetContentZIndex = 1f }
                },
                popTransitionSpec = {
                    ((slideInHorizontally(spatial) { -(it * .08f * axisDirection).toInt() } + fadeIn(effects)) togetherWith
                        (slideOutHorizontally(spatial) { (it * .12f * axisDirection).toInt() } + fadeOut(effects)))
                        .apply { targetContentZIndex = -1f }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun NavigationSceneSurface(detail: Boolean, content: @Composable () -> Unit) {
    val outline = MaterialTheme.colorScheme.outlineVariant
    val dual = androidx.compose.material3.adaptive.navigation3.LocalListDetailSceneScope.current != null
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Surface(Modifier.fillMaxSize().testTag(if (detail) "lesson-scene" else "home-scene").drawWithContent {
        drawContent()
        if (detail && dual) {
            val x = if (rtl) size.width else 0f
            drawLine(outline, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, size.height), 1.dp.toPx())
        }
    }, content = content)
}

private class HomeViewModelFactory(private val repository: LearningRepository, private val initialSnapshot: AppSnapshot?, private val trainingDao: com.example.androidlab.data.local.TrainingDao?) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        HomeViewModel(repository, extras.createSavedStateHandle(), initialSnapshot = initialSnapshot, trainingDao = trainingDao) as T
}
