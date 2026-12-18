package com.example.androidlab.home

import android.database.sqlite.SQLiteDatabase
import android.os.CancellationSignal
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidlab.data.local.AndroidLabDatabase
import com.example.androidlab.lesson.SqlWorkspace
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class TrainingPersistenceTest {
    @Test fun migrationPreservesNotesAndProgressAndAttemptsSurviveReopening() = runBlocking<Unit> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "training-migration-test.db"
        context.deleteDatabase(name)
        val path = context.getDatabasePath(name)
        path.parentFile!!.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(path, null).use { db ->
            db.execSQL("CREATE TABLE learning_progress(lessonId TEXT NOT NULL PRIMARY KEY, completed INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE lifecycle_events(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, eventName TEXT NOT NULL, recordedAt INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE app_settings(`key` TEXT NOT NULL PRIMARY KEY, value TEXT NOT NULL)")
            db.execSQL("CREATE TABLE lab_notes(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, text TEXT NOT NULL, createdAt INTEGER NOT NULL)")
            db.execSQL("INSERT INTO lab_notes VALUES(1,'升级前的笔记',10)")
            db.execSQL("INSERT INTO learning_progress VALUES('room-sqlite',1,10)")
            db.version = 2
        }
        try {
            val first = AndroidLabDatabase.create(context, name)
            try {
                assertEquals("升级前的笔记", first.labNoteDao().observeAll().first().single().text)
                assertTrue(first.learningProgressDao().observeAll().first().single().completed)
                val dao = first.trainingDao()
                (1..8).map { async { dao.record("project-room", "decision", "0", false) } }.awaitAll()
                dao.record("project-room", "decision", "1", true)
                dao.record("project-room", "decision", "0", false)
            } finally { first.close() }
            val reopened = AndroidLabDatabase.create(context, name)
            try {
                val attempt = reopened.trainingDao().observe("project-room").first().single()
                assertEquals(10, attempt.attempts)
                assertTrue(attempt.solved)
                assertFalse(attempt.lastCorrect)
                assertEquals("0", attempt.answer)
            } finally { reopened.close() }
        } finally { context.deleteDatabase(name) }
    }

    @Test fun sqlWorkspaceExecutesRealQueriesAndReturnsActionableErrors() {
        val result = SqlWorkspace.run("SELECT COUNT(*) AS learned_count FROM courses WHERE learned=1", CancellationSignal())
        assertTrue(result.contains("learned_count\n2\n"))
        assertTrue(SqlWorkspace.run("SELECT bad_column FROM courses", CancellationSignal()).contains("SQLite"))
        assertTrue(SqlWorkspace.run("DELETE FROM courses", CancellationSignal()).contains("SELECT"))
        assertTrue(SqlWorkspace.run(SqlWorkspace.DEFAULT_QUERY, CancellationSignal()).contains("网络 | 30"))
    }
}
