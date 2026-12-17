package com.example.androidlab.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.androidlab.model.DemoType
import androidx.activity.compose.LocalActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.androidlab.BuildConfig
import com.example.androidlab.data.LearningRepository
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.home.HomeScreen
import com.example.androidlab.home.HomeViewModel
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.lesson.LessonDetailScreen
import com.example.androidlab.core.ui.theme.AndroidLabTheme

@Composable
fun AndroidLabApp(repository: LearningRepository) {
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(repository),
    )
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val darkTheme = when (homeState.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    AndroidLabTheme(darkTheme = darkTheme) {
        val activity = LocalActivity.current as? ComponentActivity
        SideEffect {
            activity?.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { darkTheme },
                navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { darkTheme },
            )
            if (android.os.Build.VERSION.SDK_INT >= 29) activity?.window?.isNavigationBarContrastEnforced = false
        }
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "home") {
            composable("home") {
                HomeScreen(
                    state = homeState,
                    buildVariantLabel = BuildConfig.BUILD_VARIANT_LABEL,
                    onQueryChange = homeViewModel::setQuery,
                    onCategoryChange = homeViewModel::setCategory,
                    onDifficultyChange = homeViewModel::setDifficulty,
                    onThemeModeChange = homeViewModel::setThemeMode,
                    onToggleLearned = homeViewModel::toggleLearned,
                    onOpenLesson = { lessonId -> navController.navigate("lesson/$lessonId") },
                )
            }
            composable(
                route = "lesson/{lessonId}",
                arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val lessonId = backStackEntry.arguments?.getString("lessonId") ?: return@composable
                val lesson = LessonCatalog.all.firstOrNull { it.id == lessonId } ?: return@composable
                val lifecycleEvents = if (lesson.demoType == DemoType.LIFECYCLE) {
                    repository.lifecycleEvents.collectAsStateWithLifecycle(initialValue = emptyList()).value
                } else emptyList()
                val labNotes = if (lesson.demoType == DemoType.ROOM_SQLITE) {
                    repository.labNotes.collectAsStateWithLifecycle(initialValue = emptyList()).value
                } else emptyList()
                LessonDetailScreen(
                    lesson = lesson,
                    isLearned = lesson.id in homeState.learnedLessonIds,
                    lifecycleEvents = lifecycleEvents,
                    labNotes = labNotes,
                    onBack = { navController.popBackStack() },
                    onToggleLearned = { homeViewModel.toggleLearned(lesson.id, lesson.id in homeState.learnedLessonIds) },
                    onClearLifecycle = homeViewModel::clearLifecycleLogs,
                    onAddLabNote = homeViewModel::addLabNote,
                    onDeleteLabNote = homeViewModel::deleteLabNote,
                )
            }
        }
    }
}

private class HomeViewModelFactory(
    private val repository: LearningRepository,
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return HomeViewModel(repository, extras.createSavedStateHandle()) as T
    }
}
