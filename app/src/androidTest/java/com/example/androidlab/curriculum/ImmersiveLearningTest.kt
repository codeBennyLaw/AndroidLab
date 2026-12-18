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
import kotlinx.coroutines.flow.first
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
            rule.onNodeWithTag("training-progress").assertIsDisplayed().assert(SemanticsMatcher.expectValue(
                androidx.compose.ui.semantics.SemanticsProperties.ProgressBarRangeInfo,
                androidx.compose.ui.semantics.ProgressBarRangeInfo(0f,0f..4f)))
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

    @Test fun lessonNotesAndSourceBookmarksSurviveReopeningAlongsideOldNotes() = runBlocking {
        val name = "immersive-notes-test.db"
        context.deleteDatabase(name)
        try {
            var db = AndroidLabDatabase.create(context,name)
            try {
                val repository = RoomLearningRepository(db.learningProgressDao(),db.lifecycleEventDao(),db.labNoteDao(),db.settingsDao())
                repository.addLabNote("不关联课程的旧笔记")
                repository.addLearningNote("观察事务边界","project-room","data/local/TrainingDao.kt",29)
            } finally { db.close() }
            db = AndroidLabDatabase.create(context,name)
            try {
                val notes = db.labNoteDao().observeAll().first()
                assertEquals(2,notes.size)
                assertNull(notes.first { it.text == "不关联课程的旧笔记" }.lessonId)
                val linked = notes.first { it.lessonId == "project-room" }
                assertEquals("data/local/TrainingDao.kt",linked.sourcePath)
                assertEquals(29,linked.sourceLine)
            } finally { db.close() }
        } finally { context.deleteDatabase(name) }
    }

    @Test fun migrationLabShowsCommittedColumnsAndRollsThemBackOnFailure() {
        rule.setContent { AndroidLabTheme(dynamicColor = false) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { MigrationSandbox() }
        } }
        rule.onNodeWithText("执行迁移").performClick()
        rule.waitUntil { rule.onAllNodesWithText("实际字段：id, text, createdAt, lessonId, sourcePath, sourceLine",substring = true).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("注入失败").performScrollTo().performClick()
        rule.waitUntil { rule.onAllNodesWithText("回滚本轮结构变化",substring = true).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("实际字段：id, text, createdAt\n",substring = true).assertExists()
        rule.onNodeWithText("旧数据仍为：迁移前的笔记",substring = true).assertExists()
    }

    @Test fun roomLabUsesActualAtomicRecordsForEightConcurrentSubmissions() {
        rule.setContent { AndroidLabTheme(dynamicColor = false) { RoomTransactionSandbox() } }
        rule.onNodeWithText("并发提交 8 次").performClick()
        rule.waitUntil { rule.onAllNodesWithText("全部计数保留",substring = true).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun semanticsLabReadsActualButtonNodesFromItsOwnViewport() {
        rule.setContent { AndroidLabTheme(dynamicColor = false) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { SemanticsViewport() }
        } }
        rule.onNodeWithText("检查真实 Semantics 树").performScrollTo().performClick()
        rule.onNodeWithText("role=Button",substring = true).assertExists()
        rule.onNodeWithText("开始测试课程",substring = true).assertExists()
    }
}
