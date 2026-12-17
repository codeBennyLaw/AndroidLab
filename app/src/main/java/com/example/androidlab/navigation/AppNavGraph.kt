package com.example.androidlab.navigation

import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateDp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.example.androidlab.BuildConfig
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.data.LearningRepository
import com.example.androidlab.data.AppSnapshot
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.home.HomeScreen
import com.example.androidlab.home.HomeViewModel
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.lesson.LessonDetailScreen
import com.example.androidlab.model.DemoType
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute : NavKey
@Serializable data class LessonRoute(val lessonId: String) : NavKey

@Composable
fun AndroidLabApp(repository: LearningRepository, initialSnapshot: AppSnapshot? = null) {
    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(repository, initialSnapshot))
    // Search/results do not invalidate the app theme or navigation host on each keystroke.
    val themeMode by repository.themeMode.collectAsStateWithLifecycle(initialValue = initialSnapshot?.themeMode ?: ThemeMode.SYSTEM)
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val dynamic by repository.dynamicColor.collectAsStateWithLifecycle(initialValue = initialSnapshot?.dynamicColor ?: true)
    AndroidLabTheme(darkTheme = darkTheme, dynamicColor = dynamic) {
        val activity = LocalActivity.current as? ComponentActivity
        LaunchedEffect(darkTheme) {
            activity?.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            )
            if (Build.VERSION.SDK_INT >= 29) activity?.window?.isNavigationBarContrastEnforced = false
        }
        val backStack = rememberNavBackStack(HomeRoute)
        val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
        val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        NavDisplay(
            backStack = backStack,
            // NavDisplay owns gesture progress/cancellation. Use theme springs for ordinary navigation
            // because Navigation 3 1.2's default forward/pop animations are 700 ms crossfades.
            // At the root it leaves back-to-home to Android rather than consuming it for tabs.
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            transitionSpec = {
                (slideInHorizontally(spatial) { it / 12 } + fadeIn(effects)) togetherWith fadeOut(effects)
            },
            popTransitionSpec = {
                fadeIn(effects) togetherWith (slideOutHorizontally(spatial) { it / 12 } + fadeOut(effects))
            },
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
            entryProvider = entryProvider {
                entry<HomeRoute> {
                    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
                    Surface(Modifier.fillMaxSize()) {
                        HomeScreen(state, BuildConfig.BUILD_VARIANT_LABEL,
                            homeViewModel::setQuery, homeViewModel::setCategory, homeViewModel::setDifficulty,
                            homeViewModel::setThemeMode, homeViewModel::toggleLearned,
                            onOpenLesson = { id ->
                                val route = LessonRoute(id)
                                if (backStack.lastOrNull() != route) backStack.add(route)
                            })
                    }
                }
                entry<LessonRoute> { route ->
                    val lesson = LessonCatalog.all.first { it.id == route.lessonId }
                    val learnedIds by homeViewModel.learnedLessonIds.collectAsStateWithLifecycle()
                    val lifecycleEvents = if (lesson.demoType == DemoType.LIFECYCLE) {
                        repository.lifecycleEvents.collectAsStateWithLifecycle(initialValue = emptyList()).value
                    } else emptyList()
                    val labNotes = if (lesson.demoType == DemoType.ROOM_SQLITE) {
                        repository.labNotes.collectAsStateWithLifecycle(initialValue = emptyList()).value
                    } else emptyList()
                    NavigationLessonSurface {
                        LessonDetailScreen(lesson, lesson.id in learnedIds, lifecycleEvents, labNotes,
                            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                            onToggleLearned = { homeViewModel.toggleLearned(lesson.id, lesson.id in learnedIds) },
                            onClearLifecycle = homeViewModel::clearLifecycleLogs,
                            onAddLabNote = homeViewModel::addLabNote, onDeleteLabNote = homeViewModel::deleteLabNote)
                    }
                }
            },
        )
    }
}

@Composable
private fun NavigationLessonSurface(content: @Composable () -> Unit) {
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.Dp>()
    val corner = LocalNavAnimatedContentScope.current.transition.animateDp(
        transitionSpec = { spatial }, label = "destination-corner",
    ) { state -> if (state == EnterExitState.Visible) 0.dp else 28.dp }
    // This is part of NavDisplay's seekable transition, so cancelling a system gesture
    // also reverses the corner without a separate back callback or progress observer.
    Surface(Modifier.fillMaxSize().graphicsLayer {
        shape = RoundedCornerShape(corner.value.coerceAtLeast(0.dp))
        clip = true
    }, content = content)
}

private class HomeViewModelFactory(private val repository: LearningRepository, private val initialSnapshot: AppSnapshot?) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        HomeViewModel(repository, extras.createSavedStateHandle(), initialSnapshot = initialSnapshot) as T
}
