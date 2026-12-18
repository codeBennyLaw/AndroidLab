package com.example.androidlab

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.example.androidlab.core.ui.LocalMotionEnabled
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.home.HomeScreen
import com.example.androidlab.home.HomeUiState
import com.example.androidlab.home.HomeTab
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.lesson.LessonDetailScreen
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.androidlab.lesson.ProjectLabPanel

@PreviewTest
@Preview(name = "SQL phone", widthDp = 375, heightDp = 812, locale = "zh")
@Preview(name = "SQL dark large font", widthDp = 360, heightDp = 800, fontScale = 2f, locale = "zh", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SqlPracticePreview() {
    AndroidLabTheme(dynamicColor = false) {
        androidx.compose.material3.Surface {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) { ProjectLabPanel("project-sql") }
        }
    }
}

@PreviewTest
@Preview(name = "Catalog filter", widthDp = 375, heightDp = 812, locale = "zh")
@Preview(name = "Catalog filter tablet", widthDp = 1000, heightDp = 800, locale = "zh")
@Composable
fun CatalogPracticePreview() {
    AndroidLabTheme(dynamicColor = false) {
        androidx.compose.material3.Surface {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) { ProjectLabPanel("project-filter") }
        }
    }
}

@Preview(name = "Phone", device = Devices.PHONE, locale = "zh")
@Preview(name = "Foldable", device = Devices.FOLDABLE, locale = "zh")
@Preview(name = "Tablet", device = Devices.TABLET, locale = "zh")
@Preview(name = "Desktop", device = Devices.DESKTOP, locale = "zh")
@Preview(name = "Large font", widthDp = 360, heightDp = 800, fontScale = 2f, locale = "zh")
annotation class FormFactorPreviews

@PreviewTest
@FormFactorPreviews
@Composable
fun RoadmapPreview() {
    AndroidLabTheme(dynamicColor = false) {
        HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
            "调试版", {}, {}, {}, {}, { _, _ -> }, {})
    }
}

@PreviewTest
@Preview(name = "Phone dark", device = Devices.PHONE, locale = "zh")
@Composable
fun DarkRoadmapPreview() {
    AndroidLabTheme(darkTheme = true, dynamicColor = false) {
        HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
            "调试版", {}, {}, {}, {}, { _, _ -> }, {})
    }
}

@PreviewTest
@FormFactorPreviews
@Composable
fun LessonPreview() {
    AndroidLabTheme(dynamicColor = false) {
        LessonDetailScreen(LessonCatalog.all.first { it.id == "studio-first-app" },
            false, emptyList(), emptyList(), {}, {}, {}, {}, {})
    }
}

@PreviewTest
@Preview(name = "Phone", device = Devices.PHONE, locale = "zh")
@Preview(name = "Tablet", device = Devices.TABLET, locale = "zh")
@Preview(name = "Large font", widthDp = 360, heightDp = 800, fontScale = 2f, locale = "zh")
@Composable
fun LibraryPreview() {
    AndroidLabTheme(dynamicColor = false) {
        HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
            "调试版", {}, {}, {}, {}, { _, _ -> }, {}, initialTab = HomeTab.LABS)
    }
}

@PreviewTest
@Preview(name = "Phone", device = Devices.PHONE, locale = "zh")
@Preview(name = "Dark large font", widthDp = 360, heightDp = 800, fontScale = 2f, locale = "zh")
@Composable
fun ProfilePreview() {
    AndroidLabTheme(darkTheme = true, dynamicColor = false) {
        HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size,
            learnedLessonIds = setOf("studio-first-app"), trainingSolved = 12),
            "调试版", {}, {}, {}, {}, { _, _ -> }, {}, initialTab = HomeTab.PROFILE)
    }
}

@PreviewTest
@Preview(name = "Small phone", widthDp = 375, heightDp = 812, locale = "zh")
@Preview(name = "Phone landscape", widthDp = 812, heightDp = 375, locale = "zh")
@Preview(name = "RTL", widthDp = 411, heightDp = 891, locale = "ar")
@Composable
fun CompactRoadmapPreview() {
    AndroidLabTheme(dynamicColor = false) {
        HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
            "调试版", {}, {}, {}, {}, { _, _ -> }, {})
    }
}

@PreviewTest
@Preview(name = "Dark phone", widthDp = 375, heightDp = 812, locale = "zh")
@Preview(name = "Dark landscape", widthDp = 812, heightDp = 375, locale = "zh")
@Composable
fun DarkLibraryPreview() {
    AndroidLabTheme(darkTheme = true, dynamicColor = false) {
        HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
            "调试版", {}, {}, {}, {}, { _, _ -> }, {}, initialTab = HomeTab.LABS)
    }
}

@PreviewTest
@Preview(name = "Reduced motion", widthDp = 375, heightDp = 812, locale = "zh")
@Composable
fun ReducedMotionPreview() {
    AndroidLabTheme(dynamicColor = false) {
        CompositionLocalProvider(LocalMotionEnabled provides false) {
            HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                "调试版", {}, {}, {}, {}, { _, _ -> }, {})
        }
    }
}


@OptIn(androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi::class)
@PreviewTest
@Preview(name = "Tablet list detail", widthDp = 1280, heightDp = 800, locale = "zh")
@Preview(name = "Foldable list detail", widthDp = 1000, heightDp = 900, locale = "zh")
@Preview(name = "Compact list detail", widthDp = 375, heightDp = 812, locale = "zh")
@Composable
fun NativeListDetailPreview() {
    AndroidLabTheme(dynamicColor = false) {
        val lesson = LessonCatalog.all.first()
        val strategy = androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy<String>()
        androidx.navigation3.ui.NavDisplay(backStack = listOf("list", "detail"), onBack = {}, sceneStrategies = listOf(strategy),
            entryProvider = { key ->
                androidx.navigation3.runtime.NavEntry(key, metadata = if (key == "list")
                    androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy.listPane()
                    else androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy.detailPane()) {
                    if (key == "list") HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                        "调试版", {}, {}, {}, {}, { _, _ -> }, {}, initialTab = HomeTab.LABS, selectedLessonId = lesson.id)
                    else LessonDetailScreen(lesson, false, emptyList(), emptyList(), {}, {}, {}, {}, {},
                        showBack = androidx.compose.material3.adaptive.navigation3.LocalListDetailSceneScope.current == null)
                }
            })
    }
}
