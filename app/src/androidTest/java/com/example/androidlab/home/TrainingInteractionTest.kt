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
            rule.onNodeWithTag("training-submit-decision").performScrollTo().performClick()
            rule.waitUntil { rule.onAllNodesWithText("尚未通过 · 尝试 1 次 · 最近答错").fetchSemanticsNodes().isNotEmpty() }
            rule.onNodeWithText("取两个条件交集").performScrollTo().performClick()
            rule.onNodeWithTag("training-submit-decision").performScrollTo().performClick()
            rule.waitUntil { rule.onAllNodesWithText("已通过 · 尝试 2 次 · 最近答对").fetchSemanticsNodes().isNotEmpty() }
            rule.onNodeWithTag("training-answer-implementation").performScrollTo().performTextInput("&&")
            rule.onNodeWithTag("training-submit-implementation").performScrollTo().performClick()
            rule.waitUntil { rule.onAllNodesWithText("已通过 2 / 2。训练结果独立于手动已学标记，提交后保存到本机 SQLite。").fetchSemanticsNodes().isNotEmpty() }
        } finally { db.close(); context.deleteDatabase(name) }
    }

    @Test fun queryWorkbenchRunsEditedSqlInsideTheScreen() {
        rule.setContent { AndroidLabTheme(dynamicColor = false) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { ProjectLabPanel("project-sql") }
        } }
        rule.onNodeWithTag("sql-query").performScrollTo().performTextReplacement("SELECT COUNT(*) AS count FROM courses WHERE learned=1")
        rule.onNodeWithText("运行 SQL").performScrollTo().performClick()
        rule.waitUntil { rule.onAllNodesWithText("count\n2\n显示 1 行（最多 20 行、8 列）").fetchSemanticsNodes().isNotEmpty() }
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
        rule.onNodeWithText("阅读本 App 源码（离线）").performClick()
        rule.waitUntil { rule.onAllNodesWithText("data/local/TrainingDao.kt").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("下一段").performScrollTo().performClick()
        rule.onNodeWithText("第 2 / 2 页 · 从第 25 行开始").assertExists()
    }
}
