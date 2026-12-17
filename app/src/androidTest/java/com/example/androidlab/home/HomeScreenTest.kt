package com.example.androidlab.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun searchInputAndLessonRowSendUserActions() {
        var openedLessonId: String? = null
        var searchValue = ""

        composeRule.setContent {
            HomeScreen(
                state = HomeUiState(
                    lessons = LessonCatalog.all,
                    totalLessonCount = LessonCatalog.all.size,
                    themeMode = ThemeMode.SYSTEM,
                ),
                buildVariantLabel = "调试版",
                onQueryChange = { searchValue = it },
                onCategoryChange = {},
                onDifficultyChange = { _: Difficulty? -> },
                onThemeModeChange = {},
                onToggleLearned = { _, _ -> },
                onOpenLesson = { openedLessonId = it },
            )
        }

        composeRule.onNodeWithTag("lesson-search").performTextInput("Room")
        composeRule.runOnIdle { assertEquals("Room", searchValue) }
        composeRule.onNodeWithText("Activity 生命周期").performClick()
        composeRule.runOnIdle { assertEquals("activity-lifecycle", openedLessonId) }
    }
}
