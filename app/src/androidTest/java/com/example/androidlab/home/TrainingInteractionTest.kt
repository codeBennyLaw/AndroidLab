package com.example.androidlab.home

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.platform.LocalContext
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.data.local.AndroidLabDatabase
import com.example.androidlab.lesson.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction

class TrainingInteractionTest {
    @get:Rule val rule = createComposeRule()

    @Test fun learnerCanSubmitWrongThenCorrectAnswerAndSeeSavedProgress() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "training-ui-test.db"
        context.deleteDatabase(name)
        val db = AndroidLabDatabase.create(context, name)
        try {
            rule.setContent { AndroidLabTheme(dynamicColor = false) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { LessonTrainingPanel("project-filter", db.trainingDao()) }
            } }
            rule.onNodeWithText("任意满足即可").performScrollTo().performClick()
            rule.onNodeWithText("任意满足即可").assertIsSelected().assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            rule.onNodeWithTag("training-submit-decision").performScrollTo().performClick()
            rule.waitUntil { rule.onAllNodesWithText("尚未通过 · 尝试 1 次 · 最近答错").fetchSemanticsNodes().isNotEmpty() }
            rule.onNodeWithText("取两个条件交集").performScrollTo().performClick()
            rule.onNodeWithTag("training-submit-decision").performScrollTo().performClick()
            rule.waitUntil { rule.onAllNodesWithText("已通过 · 尝试 2 次 · 最近答对").fetchSemanticsNodes().isNotEmpty() }
            rule.onNode(hasText("已通过 · 尝试 2 次 · 最近答对", substring = true)).assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
            rule.onAllNodesWithText("查看参考答案")[0].performScrollTo().performClick()
            val explanation = TrainingCatalog.byLesson.getValue("project-filter").first().explanation
            rule.onAllNodesWithText(explanation, useUnmergedTree = true).assertCountEquals(1)
            rule.onNodeWithTag("training-answer-implementation").performScrollTo().performTextInput("&&")
            rule.onNodeWithTag("training-answer-implementation").assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Done)).performImeAction()
            rule.waitUntil { rule.onNodeWithTag("training-progress").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current == 2f }
        } finally { db.close(); context.deleteDatabase(name) }
    }

    @Test fun queryWorkbenchRunsEditedSqlInsideTheScreen() {
        rule.setContent { AndroidLabTheme(dynamicColor = false) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { ProjectLabPanel("project-sql") }
        } }
        rule.onNodeWithTag("sql-query").performScrollTo().performTextReplacement("SELECT COUNT(*) AS count FROM courses WHERE learned=1")
        rule.onNodeWithText("运行 SQL").performScrollTo().performClick()
        rule.waitUntil { rule.onAllNodesWithContentDescription("count\n2\n显示 1 行（最多 20 行、8 列）").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("sql-result").assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        rule.onNodeWithTag("sql-query").performScrollTo().performTextReplacement("SELECT missing FROM courses")
        rule.onNodeWithText("运行 SQL").performScrollTo().performClick()
        rule.waitUntil { rule.onAllNodes(hasContentDescription("no such column", substring = true)).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun offlineSourcesContainExactFilesAndCanBeOpenedWithoutNetwork() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        LearningSources.paths.values.distinct().forEach { path ->
            val source = context.assets.open("com/example/androidlab/$path").bufferedReader().use { it.readText() }
            assertTrue(source.startsWith("package com.example.androidlab"))
        }
        rule.setContent { AndroidLabTheme(dynamicColor = false) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { LearningSourcePanel("project-room") }
        } }
        rule.onNodeWithText("应用源码").performClick()
        rule.waitUntil { rule.onAllNodesWithText("TrainingDao.kt").fetchSemanticsNodes().isNotEmpty() }
        rule.waitUntil { rule.onAllNodesWithContentDescription("下一段").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithContentDescription("下一段").performScrollTo().performClick()
        rule.onNodeWithText("第 2 / 2 页").assertExists()
    }

    @Test fun sourceSearchMovesBetweenMatchesAcrossPagesAndClears() {
        val source = (1..50).map { if (it == 2 || it == 30) "val match$it = $it" else "// line $it" }
        rule.setContent { AndroidLabTheme(dynamicColor = false) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                SourceReaderCard("SearchSample.kt", source, true, {}, {})
            }
        } }
        rule.onNode(hasSetTextAction()).performScrollTo().performTextInput("val match")
        rule.onNodeWithText("1 / 2 处匹配").assertExists()
        rule.onNodeWithContentDescription("下一处匹配").performClick()
        rule.onNodeWithText("2 / 2 处匹配").assertExists()
        rule.onNodeWithText("第 2 / 3 页").assertExists()
        rule.onNodeWithContentDescription("上一处匹配").performClick()
        rule.onNodeWithText("1 / 2 处匹配").assertExists()
        rule.onNode(hasSetTextAction()).performImeAction()
        rule.onNodeWithText("第 1 / 3 页").assertExists()
        rule.onNodeWithContentDescription("清空输入").performClick()
        rule.onNode(hasSetTextAction()).assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, androidx.compose.ui.text.AnnotatedString("")))
    }
    @Test fun singlePageReaderKeepsSearchWideAndOmitsPagination() {
        rule.setContent { AndroidLabTheme(dynamicColor = false) {
            SourceReaderCard("sample/Only.kt", listOf("val first = 1", "val second = 2"), true, {}, {}, initialSearch = "val")
        } }
        rule.onNodeWithText("应用源码").assertExists()
        rule.onNodeWithText("Only.kt").assertExists()
        rule.onNodeWithContentDescription("下一段").assertDoesNotExist()
        rule.onNodeWithContentDescription("上一段").assertDoesNotExist()
        val input = rule.onNode(hasSetTextAction()).getUnclippedBoundsInRoot()
        val next = rule.onNodeWithContentDescription("下一处匹配").getUnclippedBoundsInRoot()
        assertTrue(next.top >= input.bottom)
    }

}
