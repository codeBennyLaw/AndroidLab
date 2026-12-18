package com.example.androidlab.home

import androidx.activity.BackEventCompat
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import com.example.androidlab.data.*
import com.example.androidlab.navigation.AndroidLabApp
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Drives the actual dispatcher; physical edge gestures still require device acceptance. */
class PredictiveBackTest {
    @get:Rule val rule = createComposeRule()

    @Test fun rootDoesNotConsumeSystemBack() {
        lateinit var dispatcher: OnBackPressedDispatcher
        rule.setContent {
            val owner = LocalOnBackPressedDispatcherOwner.current!!
            SideEffect { dispatcher = owner.onBackPressedDispatcher }
            AndroidLabApp(BackTestRepository())
        }
        rule.onNodeWithTag("roadmap-tree").assertIsDisplayed()
        rule.runOnIdle { assertFalse(dispatcher.hasEnabledCallbacks()) }
    }

    @Test fun embeddedStackDoesNotTakeSystemBackFromTheLesson() {
        lateinit var dispatcher: OnBackPressedDispatcher
        rule.setContent {
            val owner = LocalOnBackPressedDispatcherOwner.current!!
            SideEffect { dispatcher = owner.onBackPressedDispatcher }
            AndroidLabApp(BackTestRepository())
        }
        val title = com.example.androidlab.lesson.LessonCatalog.all.first { it.id == "project-navigation" }.title
        rule.onNode(hasText("实验室") and hasClickAction()).performClick()
        rule.onNodeWithTag("lesson-search").performTextInput(title)
        rule.onNode(hasText(title) and !hasSetTextAction()).performScrollTo().performClick()
        rule.onNode(hasText("交互实验") and hasClickAction()).performClick()
        repeat(2) { rule.onNodeWithText("进入下一级").performScrollTo().performClick() }
        rule.onNodeWithText("实验详情").assertExists()
        rule.onNodeWithText("实验返回").performScrollTo().performClick()
        rule.onNodeWithText("实验列表").assertExists()
        rule.runOnIdle {
            dispatcher.dispatchOnBackStarted(BackEventCompat(0f, 500f, 0f, BackEventCompat.EDGE_LEFT))
            dispatcher.dispatchOnBackProgressed(BackEventCompat(160f, 500f, .5f, BackEventCompat.EDGE_LEFT))
            dispatcher.dispatchOnBackCancelled()
        }
        rule.onNodeWithText("实验列表").assertExists()
        rule.runOnIdle {
            dispatcher.dispatchOnBackStarted(BackEventCompat(0f, 500f, 0f, BackEventCompat.EDGE_RIGHT))
            dispatcher.dispatchOnBackProgressed(BackEventCompat(160f, 500f, .8f, BackEventCompat.EDGE_RIGHT))
            dispatcher.onBackPressed()
        }
        rule.onNodeWithTag("lesson-search").assertIsDisplayed()
        rule.runOnIdle { assertFalse(dispatcher.hasEnabledCallbacks()) }
    }

    @Test fun savedNavigationRestoresTheLessonBeforePoppingBackToTheTree() {
        val restoration = StateRestorationTester(rule)
        val repository = BackTestRepository()
        lateinit var dispatcher: OnBackPressedDispatcher
        restoration.setContent {
            val owner = LocalOnBackPressedDispatcherOwner.current!!
            SideEffect { dispatcher = owner.onBackPressedDispatcher }
            AndroidLabApp(repository)
        }
        rule.onNodeWithTag("next-lesson").performClick()
        rule.onNodeWithText("学习目标").assertIsDisplayed()
        restoration.emulateSavedInstanceStateRestore()
        rule.onNodeWithText("学习目标").assertIsDisplayed()
        rule.runOnIdle { dispatcher.onBackPressed() }
        rule.onNodeWithTag("roadmap-tree").assertIsDisplayed()
    }

    @Test fun cancelledGestureKeepsTheLessonAndCommittedGesturePopsOneEntry() {
        val repository = BackTestRepository()
        lateinit var dispatcher: OnBackPressedDispatcher
        rule.setContent {
            val owner = LocalOnBackPressedDispatcherOwner.current!!
            SideEffect { dispatcher = owner.onBackPressedDispatcher }
            AndroidLabApp(repository)
        }
        rule.onNodeWithTag("next-lesson").performClick()
        rule.onNodeWithText("学习目标").assertIsDisplayed()
        rule.runOnIdle {
            dispatcher.dispatchOnBackStarted(BackEventCompat(0f, 500f, 0f, BackEventCompat.EDGE_LEFT))
            dispatcher.dispatchOnBackProgressed(BackEventCompat(160f, 500f, .6f, BackEventCompat.EDGE_LEFT))
            dispatcher.dispatchOnBackCancelled()
        }
        rule.waitForIdle()
        rule.onNodeWithText("学习目标").assertIsDisplayed()
        rule.runOnIdle {
            assertEquals(emptyMap<String, Boolean>(), repository.progress.value)
            dispatcher.dispatchOnBackStarted(BackEventCompat(0f, 500f, 0f, BackEventCompat.EDGE_RIGHT))
            dispatcher.dispatchOnBackProgressed(BackEventCompat(160f, 500f, .9f, BackEventCompat.EDGE_RIGHT))
            dispatcher.onBackPressed()
        }
        rule.waitForIdle()
        rule.onNodeWithTag("roadmap-tree").assertIsDisplayed()
        rule.runOnIdle { assertEquals(emptyMap<String, Boolean>(), repository.progress.value) }
    }
}

private class BackTestRepository : LearningRepository {
    override val dynamicColor = MutableStateFlow(true)
    override suspend fun setDynamicColor(enabled: Boolean) { dynamicColor.value = enabled }
    override val progress = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    override val themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    override val lifecycleEvents = MutableStateFlow<List<LifecycleEvent>>(emptyList())
    override val labNotes = MutableStateFlow<List<LabNote>>(emptyList())
    override suspend fun setLessonCompleted(lessonId: String, completed: Boolean) {
        progress.value = progress.value + (lessonId to completed)
    }
    override suspend fun setThemeMode(mode: ThemeMode) { themeMode.value = mode }
    override suspend fun recordLifecycleEvent(eventName: String) = Unit
    override suspend fun clearLifecycleEvents() = Unit
    override suspend fun addLabNote(text: String) = Unit
    override suspend fun deleteLabNote(id: Long) = Unit
}
