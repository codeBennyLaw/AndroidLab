package com.example.androidlab.home

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.data.*
import com.example.androidlab.lesson.CodeBlock
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.lesson.LessonDetailScreen
import com.example.androidlab.navigation.AndroidLabApp
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ExpressiveInteractionTest {
    @get:Rule val rule = createComposeRule()

    @Test fun wideDetailTitleSharesTheBodyReadingColumn() {
        val lesson = LessonCatalog.all.first { it.id == "studio-first-app" }
        rule.setContent { AndroidLabTheme(dynamicColor = false) {
            Box(Modifier.requiredWidth(1200.dp)) {
                LessonDetailScreen(lesson, false, emptyList(), emptyList(), {}, {}, {}, {}, {}, showBack = false)
            }
        } }
        val title = rule.onNodeWithText(lesson.title).getUnclippedBoundsInRoot()
        val body = rule.onNodeWithText(lesson.category.label).getUnclippedBoundsInRoot()
        assertEquals(body.left.value, title.left.value, 1f)
        val tab = rule.onNodeWithText("概览", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(body.left.value, tab.left.value, 1f)
    }

    @Test fun profileUsesTheWholeWindowWithoutACoursePlaceholder() {
        rule.setContent { AndroidLabApp(InteractionRepository()) }
        repeat(2) {
            rule.onNode(hasText("我的") and hasClickAction()).performClick()
            rule.onNodeWithText("我的学习进度").assertIsDisplayed()
            rule.onNodeWithText("选择一节课程开始学习").assertDoesNotExist()
            rule.onNode(hasText("实验室") and hasClickAction()).performClick()
            rule.onNodeWithTag("lesson-search").assertIsDisplayed()
        }
    }

    @Test fun pagerSwipeAndTabClickKeepSelectionInSync() {
        rule.setContent { AndroidLabTheme(dynamicColor = false) {
            LessonDetailScreen(LessonCatalog.all.first { it.id == "compose-basics" }, false, emptyList(), emptyList(), {}, {}, {}, {}, {})
        } }
        rule.onNodeWithTag("lesson-pager").performTouchInput { swipeLeft() }
        rule.onNode(hasText("交互实验") and hasClickAction()).assertIsSelected()
        rule.onNode(hasText("练习") and hasClickAction()).performClick().assertIsSelected()
        rule.onNode(hasText("概览") and hasClickAction()).performClick().assertIsSelected()
    }

    @Test fun overviewScrollSurvivesVisitingBothOtherPages() {
        rule.setContent { Box(Modifier.height(420.dp)) { AndroidLabTheme(dynamicColor = false) {
            LessonDetailScreen(LessonCatalog.all.first { it.id == "compose-basics" }, false, emptyList(), emptyList(), {}, {}, {}, {}, {})
        } } }
        rule.onNodeWithTag("lesson-page-0").performScrollToIndex(4)
        val scrollKey = androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange
        val before = rule.onNodeWithTag("lesson-page-0").fetchSemanticsNode().config[scrollKey].value()
        rule.onNode(hasText("交互实验") and hasClickAction()).performClick()
        rule.onNode(hasText("练习") and hasClickAction()).performClick()
        rule.onNode(hasText("概览") and hasClickAction()).performClick()
        val after = rule.onNodeWithTag("lesson-page-0").fetchSemanticsNode().config[scrollKey].value()
        assertTrue(before > 0f)
        assertEquals(before, after, 1f)
    }

    @Test fun codeWrapChangesLayoutAndCopyPreservesTheExactSource() {
        val code = "val longName = \"a deliberately long line of code to verify native code wrapping at a narrow width\""
        var copied = 0
        rule.setContent { AndroidLabTheme(dynamicColor = false) { Box(Modifier.width(240.dp)) { CodeBlock(code, startLineNumber = 101, highlightedLine = 101) { copied++ } } } }
        val before = rule.onNodeWithTag("code-text").fetchSemanticsNode().boundsInRoot.height
        rule.onNodeWithContentDescription("自动换行").performClick()
        val after = rule.onNodeWithTag("code-text").fetchSemanticsNode().boundsInRoot.height
        assertTrue(after > before)
        rule.onNodeWithContentDescription("复制代码").performClick()
        rule.waitUntil { copied == 1 }
        rule.runOnIdle {
            val clipboard = InstrumentationRegistry.getInstrumentation().targetContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            assertEquals(code, clipboard.primaryClip?.getItemAt(0)?.text?.toString())
        }
    }

    @Test fun globalSearchShortcutFocusesTheFieldAndEscapeClearsTheQuery() {
        rule.setContent { AndroidLabApp(InteractionRepository()) }
        rule.onRoot().performKeyInput { keyDown(Key.CtrlLeft); pressKey(Key.K); keyUp(Key.CtrlLeft) }
        rule.onNodeWithTag("lesson-search").assertIsFocused().performTextInput("Room")
        rule.onRoot().performKeyInput { pressKey(Key.Escape) }
        rule.waitUntil { rule.onNodeWithTag("lesson-search").fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.EditableText].text.isEmpty() }
        rule.onNodeWithTag("lesson-search").assertIsNotFocused()
    }
}

private class InteractionRepository : LearningRepository {
    override val progress = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    override val themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    override val dynamicColor = MutableStateFlow(true)
    override val lifecycleEvents = MutableStateFlow<List<LifecycleEvent>>(emptyList())
    override val labNotes = MutableStateFlow<List<LabNote>>(emptyList())
    override suspend fun setLessonCompleted(lessonId: String, completed: Boolean) { progress.value += lessonId to completed }
    override suspend fun setThemeMode(mode: ThemeMode) { themeMode.value = mode }
    override suspend fun setDynamicColor(enabled: Boolean) { dynamicColor.value = enabled }
    override suspend fun recordLifecycleEvent(eventName: String) = Unit
    override suspend fun clearLifecycleEvents() = Unit
    override suspend fun addLabNote(text: String) = Unit
    override suspend fun deleteLabNote(id: Long) = Unit
}
