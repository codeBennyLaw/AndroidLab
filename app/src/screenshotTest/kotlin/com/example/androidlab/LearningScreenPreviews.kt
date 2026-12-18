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
import com.example.androidlab.lesson.SourceReaderCard
import com.example.androidlab.lesson.TrainingChoiceGroup
import com.example.androidlab.lesson.TrainingFeedback
import com.example.androidlab.lesson.SqlResultTable
import com.example.androidlab.lesson.SqlWorkspace
import com.example.androidlab.data.local.TrainingAttempt
import androidx.compose.material3.*

@PreviewTest
@Preview(name = "Training phone", widthDp = 375, heightDp = 812, locale = "zh")
@Preview(name = "Training dark large font", widthDp = 360, heightDp = 1000, fontScale = 2f, locale = "zh", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun TrainingFeedbackPreview() {
    AndroidLabTheme(dynamicColor = false) { Surface {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            com.example.androidlab.lesson.TrainingProgressHeader(1, 2)
            TrainingChoiceGroup(listOf("任意满足即可", "取两个条件交集", "只使用最后一个条件"), "1", {})
            TrainingFeedback(TrainingAttempt("project-filter", "decision", "1", 2, true, true, 0), "两个筛选条件通过 && 取交集。")
            TrainingFeedback(TrainingAttempt("project-filter", "implementation", "||", 1, false, false, 0), "检查运算符是否同时满足两个条件。")
        }
    } }
}

@PreviewTest
@Preview(name = "Source phone", widthDp = 375, heightDp = 1050, locale = "zh")
@Preview(name = "Source dark large font", widthDp = 360, heightDp = 1050, fontScale = 2f, locale = "zh", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SourceReaderPreview() {
    AndroidLabTheme(dynamicColor = false) { Surface {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            SourceReaderCard("PreviewSample.kt", listOf("package example", "", "// Preview sample", "val title = \"AndroidLab\"", "val passed = 12"), true, {}, {}, initialSearch = "val")
        }
    } }
}

@PreviewTest
@Preview(name = "SQL result phone", widthDp = 375, heightDp = 812, locale = "zh")
@Preview(name = "SQL result dark RTL", widthDp = 411, heightDp = 891, locale = "ar", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SqlResultsPreview() {
    AndroidLabTheme(dynamicColor = false) { Surface {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SqlResultTable(SqlWorkspace.sample)
            SqlResultTable(SqlWorkspace.Result(error = "查询失败：no such column: missing"))
        }
    } }
}

@PreviewTest
@Preview(name = "Navigation phone", widthDp = 375, heightDp = 812, locale = "zh")
@Preview(name = "Navigation large font", widthDp = 360, heightDp = 1000, fontScale = 2f, locale = "zh")
@Composable
fun NavigationPracticePreview() { PracticePreview("project-navigation") }

@PreviewTest
@Preview(name = "State phone", widthDp = 375, heightDp = 812, locale = "zh")
@Composable
fun StatePracticePreview() { PracticePreview("project-state") }

@PreviewTest
@Preview(name = "Cache dark", widthDp = 375, heightDp = 812, locale = "zh", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun CachePracticePreview() { PracticePreview("project-cache") }

@Composable
private fun PracticePreview(id: String) {
    AndroidLabTheme(dynamicColor = false) { Surface {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) { ProjectLabPanel(id) }
    } }
}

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
@Preview(name = "Dark tablet list detail", widthDp = 1280, heightDp = 800, locale = "zh", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Foldable list detail", widthDp = 1000, heightDp = 900, locale = "zh")
@Preview(name = "Compact list detail", widthDp = 375, heightDp = 812, locale = "zh")
@Composable
fun NativeListDetailPreview() {
    AndroidLabTheme(dynamicColor = false) {
        val lesson = LessonCatalog.all.first()
        val strategy = androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy<String>(directive = com.example.androidlab.navigation.learningWindowDirective())
        Surface(Modifier.fillMaxSize()) {
        androidx.navigation3.ui.NavDisplay(backStack = listOf("list", "detail"), onBack = {}, sceneStrategies = listOf(strategy),
            entryProvider = { key ->
                androidx.navigation3.runtime.NavEntry(key, metadata = if (key == "list")
                    androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy.listPane()
                    else androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy.detailPane()) {
                    if (key == "list") HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                        "调试版", {}, {}, {}, {}, { _, _ -> }, {}, initialTab = HomeTab.LABS, selectedLessonId = lesson.id)
                    else com.example.androidlab.navigation.NavigationSceneSurface(detail = true) {
                        LessonDetailScreen(lesson, false, emptyList(), emptyList(), {}, {}, {}, {}, {},
                            showBack = androidx.compose.material3.adaptive.navigation3.LocalListDetailSceneScope.current == null)
                    }
                }
            })
        }
    }
}
