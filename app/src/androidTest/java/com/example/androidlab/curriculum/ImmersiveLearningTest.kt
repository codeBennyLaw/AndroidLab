package com.example.androidlab.curriculum

import android.os.CancellationSignal
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.data.RoomLearningRepository
import com.example.androidlab.data.local.AndroidLabDatabase
import com.example.androidlab.lesson.LessonCatalog
import kotlinx.coroutines.*
import org.junit.*
import org.junit.Assert.*

class ImmersiveLearningTest {
    @get:Rule val rule = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun allCoreAssetsAndSourceSlicesLoadFromTheActualApk() = runBlocking {
        CoreIndex.ids.forEach { id ->
            val lesson = Curriculum.load(context.assets, id)
            val lines = context.assets.open("com/example/androidlab/${lesson.source.filePath}").bufferedReader().use { it.readLines() }
            assertEquals(id, lesson.code, lines.subList(lesson.source.startLine-1, lesson.source.endLine))
        }
    }

    @Test fun learnerUsesFiveStepsAndStartsRealPipelineWithoutLeavingCourse() {
        val db = AndroidLabDatabase.create(context, "immersive-flow-test.db")
        try {
            val repository = RoomLearningRepository(db.learningProgressDao(), db.lifecycleEventDao(), db.labNoteDao(), db.settingsDao())
            rule.setContent { AndroidLabTheme(dynamicColor = false) {
                ImmersiveLessonScreen(LessonCatalog.all.first { it.id == "kotlin-basics" },db.trainingDao(),repository,{}, {},false)
            } }
            rule.waitUntil(10_000) { rule.onAllNodesWithText("带着问题开始").fetchSemanticsNodes().isNotEmpty() }
            rule.onNodeWithTag("learning-step-1").performClick()
            rule.onNodeWithText("点按节点观察机制").assertIsDisplayed()
            rule.onNodeWithTag("learning-step-2").performClick()
            rule.onNodeWithText("运行管道").performScrollTo().performClick()
            rule.onNodeWithText("输入 = [59, 60, 90]", substring = true).assertExists()
            rule.onNodeWithTag("learning-step-3").performClick()
            rule.onNodeWithText("闯关 0 / 4").assertExists()
        } finally { db.close(); context.deleteDatabase("immersive-flow-test.db") }
    }

    @Test fun bugRequiresBothLineAndPatchAndPersistsMistakeThenPass() = runBlocking {
        val db = AndroidLabDatabase.create(context, "immersive-bug-test.db")
        val lesson = Curriculum.load(context.assets,"kotlin-basics")
        val question = lesson.challenges.first()
        try {
            rule.setContent { AndroidLabTheme(dynamicColor = false) {
                val attempts by db.trainingDao().observe(lesson.id).collectAsStateWithLifecycle(initialValue = emptyList())
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    ChallengeCard(lesson.id, question, db.trainingDao(), attempts.firstOrNull { it.exerciseId == question.id })
                }
            } }
            val correct = question.answer.substringAfter(':').toInt()
            rule.onNodeWithTag("deep-bug-line-3").performScrollTo().performClick()
            rule.onNodeWithTag("deep-option-$correct").performScrollTo().performClick()
            rule.onNodeWithTag("deep-submit-deep-bug").performScrollTo().performClick()
            rule.waitUntil { runBlocking { db.trainingDao().find(lesson.id,question.id)?.attempts == 1 } }
            assertFalse(db.trainingDao().find(lesson.id,question.id)!!.lastCorrect)
            rule.onNodeWithTag("deep-bug-line-4").performScrollTo().performClick()
            rule.onNodeWithTag("deep-submit-deep-bug").performScrollTo().performClick()
            rule.waitUntil { runBlocking { db.trainingDao().find(lesson.id,question.id)?.solved == true } }
            assertEquals(2, db.trainingDao().find(lesson.id,question.id)!!.attempts)
        } finally { db.close(); context.deleteDatabase("immersive-bug-test.db") }
    }

    @Test fun relationalWorkspaceRunsJoinsIndexAndRealRollbackOnAndroid() = runBlocking {
        assertTrue(RelationalWorkspace.verify(RelationalWorkspace.REFERENCE).all { it.second })
        val equivalent = "SELECT stages.title,COUNT(courses.id) FROM courses INNER JOIN stages ON courses.stage_id=stages.id WHERE courses.learned=0 GROUP BY stages.title HAVING COUNT(courses.id)>1"
        assertTrue(RelationalWorkspace.verify(equivalent).all { it.second })
        assertFalse(RelationalWorkspace.verify("SELECT '语言',2").all { it.second })
        withContext(Dispatchers.IO) { RelationalWorkspace().use { workspace ->
            val signal = CancellationSignal()
            workspace.execute("BEGIN",signal)
            workspace.execute("UPDATE courses SET learned=1 WHERE id=1",signal)
            assertEquals("1",workspace.execute("SELECT learned FROM courses WHERE id=1",signal).rows.single().single())
            workspace.execute("ROLLBACK",signal)
            assertEquals("0",workspace.execute("SELECT learned FROM courses WHERE id=1",signal).rows.single().single())
            assertTrue(workspace.execute("EXPLAIN QUERY PLAN SELECT * FROM courses WHERE stage_id=1",signal).asText().contains("idx_courses_stage"))
        } }
    }
}
