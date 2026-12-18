package com.example.androidlab.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import com.example.androidlab.roadmap.RoadmapScreen
import com.example.androidlab.core.ui.theme.AndroidLabTheme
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
    fun tabSwitchKeepsLibraryScrollAndRemovesHiddenSearchFocusAndSemantics() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                "调试版", {}, {}, {}, {}, { _, _ -> }, {}, initialTab = HomeTab.LABS)
        }
        composeRule.onNodeWithTag("lesson-grid").performScrollToIndex(12)
        val scrollAxis = SemanticsProperties.VerticalScrollAxisRange
        val before = composeRule.onNodeWithTag("lesson-grid").fetchSemanticsNode().config[scrollAxis].value()
        composeRule.onNodeWithTag("lesson-search").performClick().assertIsFocused()
        composeRule.onNodeWithTag("home-tab-2").performClick()
        composeRule.onNodeWithTag("lesson-search").assertDoesNotExist()
        composeRule.onNodeWithTag("home-tab-0").performClick()
        composeRule.onNodeWithTag("home-tab-1").performClick()
        composeRule.onNodeWithTag("lesson-search").assertIsDisplayed().assertIsNotFocused()
        val after = composeRule.onNodeWithTag("lesson-grid").fetchSemanticsNode().config[scrollAxis].value()
        composeRule.runOnIdle {
            org.junit.Assert.assertTrue(before > 0f)
            assertEquals(before, after, 1f)
        }
        composeRule.onNodeWithTag("home-tab-2").performClick()
        restoration.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithTag("home-tab-1").performClick()
        val restored = composeRule.onNodeWithTag("lesson-grid").fetchSemanticsNode().config[scrollAxis].value()
        composeRule.runOnIdle { assertEquals(before, restored, 1f) }
    }

    @Test
    fun reselectingTabsStillRunsTheNavigationAction() {
        val selectedTabs = mutableListOf<Int>()
        composeRule.setContent {
            HomeScreen(
                state = HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                buildVariantLabel = "调试版", onQueryChange = {}, onCategoryChange = {},
                onDifficultyChange = {}, onThemeModeChange = {}, onToggleLearned = { _, _ -> },
                onOpenLesson = {}, onDestinationChange = selectedTabs::add,
            )
        }

        composeRule.onNodeWithTag("home-tab-0").performClick()
        composeRule.onNodeWithTag("home-tab-1").performClick()
        composeRule.onNodeWithTag("home-tab-1").performClick()
        composeRule.onNodeWithTag("home-tab-2").performClick()
        composeRule.onNodeWithTag("home-tab-0").performClick()

        composeRule.runOnIdle {
            assertEquals(listOf(0, 1, 1, 2, 0), selectedTabs)
        }
    }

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

        composeRule.onNodeWithText("实验室").performClick()
        composeRule.onNodeWithTag("lesson-search").performTextInput("Room")
        composeRule.runOnIdle { assertEquals("Room", searchValue) }
        composeRule.onNodeWithTag("lesson-grid").performScrollToNode(hasText("Activity 生命周期"))
        composeRule.onNodeWithText("Activity 生命周期").performClick()
        composeRule.runOnIdle { assertEquals("activity-lifecycle", openedLessonId) }
    }

    @Test
    fun treeOpensTheRecommendedCourse() {
        var openedLessonId: String? = null
        composeRule.setContent {
            HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                "调试版", {}, {}, {}, {}, { _, _ -> }, { openedLessonId = it })
        }
        composeRule.onNodeWithTag("next-lesson").performClick()
        composeRule.runOnIdle { assertEquals("studio-first-app", openedLessonId) }
    }

    @Test
    fun roadmapShowsAndOpensAnExplicitZeroExperienceStartingPoint() {
        var openedLessonId: String? = null
        composeRule.setContent {
            AndroidLabTheme(dynamicColor = false) {
                RoadmapScreen(emptySet(), PaddingValues(0.dp), onOpenLesson = { openedLessonId = it })
            }
        }
        composeRule.onNodeWithTag("beginner-start-card").assertIsDisplayed()
        composeRule.onNodeWithText("开始开发起步").performClick()
        composeRule.runOnIdle { assertEquals("studio-first-app", openedLessonId) }
    }

    @Test
    fun expandedBranchAndPendingTopicRestoreWithoutOpeningALesson() {
        var openedLessonId: String? = null
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            AndroidLabTheme(dynamicColor = false) {
                RoadmapScreen(emptySet(), PaddingValues(0.dp), onOpenLesson = { openedLessonId = it })
            }
        }
        composeRule.onNodeWithText("拓展专题 36").performClick()
        composeRule.onNodeWithTag("roadmap-tree").performScrollToNode(hasTestTag("stage-connectivity"))
        composeRule.onNodeWithTag("stage-connectivity").performClick()
        restoration.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithTag("roadmap-tree").performScrollToNode(hasTestTag("topic-uwb-matter"))
        composeRule.onNodeWithTag("topic-uwb-matter").performClick()
        composeRule.onNodeWithText("学习范围").assertIsDisplayed()
        restoration.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithText("学习范围").assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(null, openedLessonId) }
    }
}
