package com.example.androidlab.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.example.androidlab.core.ui.LocalMotionEnabled
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.lesson.LessonCatalog
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MotionInteractionTest {
    @get:Rule val rule = createComposeRule()

    @Test fun interruptedCornerSpringsRemainValidAtTheZeroRadiusBoundary() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            AndroidLabTheme(dynamicColor = false) {
                com.example.androidlab.lesson.MaterialMotionPanel()
            }
        }
        repeat(3) {
            rule.onNodeWithTag("motion-switch").performClick()
            rule.mainClock.advanceTimeBy(48)
        }
        rule.mainClock.advanceTimeBy(1_500)
        rule.onNodeWithText("直角").assertIsDisplayed()
        rule.onNodeWithTag("motion-switch").performClick()
        rule.mainClock.advanceTimeBy(1_500)
        rule.onNodeWithText("圆角").assertIsDisplayed()
    }

    @Test fun libraryScrollKeepsTheAppBarAndSearchControlsFixed() {
        rule.setContent {
            AndroidLabTheme(dynamicColor = false) {
                HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                    "调试版", {}, {}, {}, {}, { _, _ -> }, {}, initialTab = HomeTab.LABS)
            }
        }
        val appBar = rule.onNodeWithTag("fixed-app-bar").fetchSemanticsNode().boundsInRoot
        val controls = rule.onNodeWithTag("fixed-library-controls").fetchSemanticsNode().boundsInRoot
        rule.onNodeWithTag("lesson-grid").performTouchInput { swipeUp() }
        rule.waitForIdle()
        assertEquals(appBar, rule.onNodeWithTag("fixed-app-bar").fetchSemanticsNode().boundsInRoot)
        assertEquals(controls, rule.onNodeWithTag("fixed-library-controls").fetchSemanticsNode().boundsInRoot)
    }

    @Test fun roadmapScrollKeepsTheAppBarAndTreeControlsFixed() {
        rule.setContent {
            AndroidLabTheme(dynamicColor = false) {
                HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                    "调试版", {}, {}, {}, {}, { _, _ -> }, {})
            }
        }
        val controls = rule.onNodeWithTag("fixed-roadmap-controls").fetchSemanticsNode().boundsInRoot
        val appBar = rule.onNodeWithTag("fixed-app-bar").fetchSemanticsNode().boundsInRoot
        rule.onNodeWithTag("roadmap-tree").performTouchInput { swipeUp() }
        rule.waitForIdle()
        assertEquals(controls, rule.onNodeWithTag("fixed-roadmap-controls").fetchSemanticsNode().boundsInRoot)
        assertEquals(appBar, rule.onNodeWithTag("fixed-app-bar").fetchSemanticsNode().boundsInRoot)
    }

    @Test fun disabledMotionShowsTheSelectedPageWithinOneFrame() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            AndroidLabTheme(dynamicColor = false) {
                CompositionLocalProvider(LocalMotionEnabled provides false) {
                    HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                        "调试版", {}, {}, {}, {}, { _, _ -> }, {})
                }
            }
        }
        rule.onNodeWithText("实验室").performClick()
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithTag("lesson-search").assertIsDisplayed()
    }

    @Test fun rapidDestinationChangesKeepTheFinalDestinationUsable() {
        var opened: String? = null
        rule.mainClock.autoAdvance = false
        rule.setContent {
            AndroidLabTheme(dynamicColor = false) {
                CompositionLocalProvider(LocalMotionEnabled provides true) {
                    HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                        "调试版", {}, {}, {}, {}, { _, _ -> }, { opened = it })
                }
            }
        }
        rule.onNode(hasText("实验室") and hasClickAction()).performClick()
        rule.mainClock.advanceTimeBy(48)
        rule.onNode(hasText("我的") and hasClickAction()).performClick()
        rule.mainClock.advanceTimeBy(48)
        rule.onNode(hasText("学习路线") and hasClickAction()).performClick()
        rule.mainClock.advanceTimeBy(500)
        rule.onNodeWithTag("next-lesson").assertIsDisplayed().performClick()
        rule.runOnIdle { assertEquals("studio-first-app", opened) }
    }

    @Test fun completionSnackbarCanUndoTheSameCourse() {
        val toggles = mutableListOf<Pair<String, Boolean>>()
        rule.setContent {
            AndroidLabTheme(dynamicColor = false) {
                HomeScreen(HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size),
                    "调试版", {}, {}, {}, {}, { id, completed -> toggles += id to completed }, {}, initialTab = HomeTab.LABS)
            }
        }
        rule.onAllNodesWithContentDescription("标记为已学习")[0].performClick()
        rule.onNodeWithText("撤销").performClick()
        rule.runOnIdle {
            assertEquals(listOf("kotlin-basics" to false, "kotlin-basics" to true), toggles)
        }
    }
}
