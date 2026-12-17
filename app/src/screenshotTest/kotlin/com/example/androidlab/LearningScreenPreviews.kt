package com.example.androidlab

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.home.HomeScreen
import com.example.androidlab.home.HomeUiState
import com.example.androidlab.home.HomeTab
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.lesson.LessonDetailScreen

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
            learnedLessonIds = setOf("studio-first-app")),
            "调试版", {}, {}, {}, {}, { _, _ -> }, {}, initialTab = HomeTab.PROFILE)
    }
}
