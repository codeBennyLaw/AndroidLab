package com.example.androidlab.curriculum

import android.database.sqlite.SQLiteDatabase
import android.os.CancellationSignal
import com.example.androidlab.lesson.SqlWorkspace
import kotlinx.coroutines.*
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** An isolated business database. All callers execute on IO, including close/rollback. */
class RelationalWorkspace(private val fixture: Int = 0) : AutoCloseable {
    private var database: SQLiteDatabase? = null
    private fun database(): SQLiteDatabase = database ?: SQLiteDatabase.create(null).also { db ->
        db.execSQL("PRAGMA foreign_keys=ON")
        DDL.forEach { db.execSQL(it) }
        db.execSQL("INSERT INTO stages VALUES(1,'语言'),(2,'界面'),(3,'数据')")
        db.execSQL("INSERT INTO courses VALUES(1,'Kotlin',1,0),(2,'空安全',1,0),(3,'Compose',2,1),(4,'XML',2,0),(5,'Room',3,0),(6,'SQL',3,0)")
        db.execSQL("INSERT INTO attempts VALUES(1,1,0),(2,1,1),(3,3,1)")
        when (fixture) {
            1 -> db.execSQL("UPDATE courses SET learned=1 WHERE id IN (1,5)")
            2 -> { db.execSQL("DELETE FROM attempts"); db.execSQL("UPDATE courses SET learned=1") }
        }
        database = db
    }
    fun execute(sql: String, signal: CancellationSignal): SqlWorkspace.Result {
        require(sql.length <= 2000) { "SQL 最多 2000 字。" }
        val statement = sql.trim().removeSuffix(";").trim()
        require(!statement.contains(';')) { "每次执行一条语句。" }
        val db = database()
        if (Regex("^(BEGIN|COMMIT|ROLLBACK)( TRANSACTION)?$", RegexOption.IGNORE_CASE).matches(statement) ||
            Regex("^UPDATE courses SET learned\\s*=\\s*[01] WHERE id\\s*=\\s*[1-6]$", RegexOption.IGNORE_CASE).matches(statement)) {
            db.execSQL(statement)
            return SqlWorkspace.Result(listOf("事务状态"), listOf(listOf(if (db.inTransaction()) "事务进行中" else "已提交或回滚")))
        }
        require(Regex("^(SELECT\\b|EXPLAIN QUERY PLAN SELECT\\b|PRAGMA table_info\\((stages|courses|attempts)\\)$)", RegexOption.IGNORE_CASE).containsMatchIn(statement)) {
            "支持 SELECT、EXPLAIN QUERY PLAN SELECT、PRAGMA table_info(表名)、BEGIN、UPDATE courses SET learned=0/1 WHERE id=1…6、COMMIT、ROLLBACK。"
        }
        return db.rawQuery(statement, null, signal).use { cursor ->
            val rows = buildList {
                while (size < 100 && cursor.moveToNext()) add((0 until minOf(cursor.columnCount, 8)).map { cursor.getString(it)?.take(500) ?: "NULL" })
            }
            SqlWorkspace.Result(cursor.columnNames.take(8), rows)
        }
    }
    override fun close() { database?.close(); database = null }
    companion object {
        val DDL = listOf(
            "CREATE TABLE stages(id INTEGER PRIMARY KEY,title TEXT NOT NULL)",
            "CREATE TABLE courses(id INTEGER PRIMARY KEY,title TEXT NOT NULL,stage_id INTEGER NOT NULL REFERENCES stages(id),learned INTEGER NOT NULL)",
            "CREATE TABLE attempts(id INTEGER PRIMARY KEY,course_id INTEGER NOT NULL REFERENCES courses(id),correct INTEGER NOT NULL)",
            "CREATE INDEX idx_courses_stage ON courses(stage_id)",
        )
        const val REFERENCE = "SELECT s.title, COUNT(*) AS count FROM stages s JOIN courses c ON c.stage_id=s.id WHERE c.learned=0 GROUP BY s.id,s.title HAVING COUNT(*)>=2 ORDER BY s.title"
        suspend fun verify(sql: String): List<Pair<String, Boolean>> = (0..2).map { fixture ->
            "数据集 ${fixture + 1}" to runCatching {
                timed { signal ->
                    RelationalWorkspace(fixture).use { workspace ->
                        val actual = workspace.execute(sql, signal)
                        val expected = workspace.execute(REFERENCE, signal)
                        actual.columns.size == 2 && actual.rows.sortedBy { it.joinToString() } == expected.rows.sortedBy { it.joinToString() }
                    }
                }
            }.getOrElse { if (it is CancellationException) throw it else false }
        }
        suspend fun <T> timed(block: (CancellationSignal) -> T): T = coroutineScope {
            val signal = CancellationSignal()
            val deadline = launch { delay(2000); signal.cancel() }
            val parentScope = this
            try { suspendCancellableCoroutine { continuation ->
                val worker = parentScope.launch(Dispatchers.IO) {
                    try { val result = block(signal); if (continuation.isActive) continuation.resume(result) }
                    catch (e: Exception) { if (continuation.isActive) continuation.resumeWithException(e) }
                }
                continuation.invokeOnCancellation { signal.cancel(); worker.cancel() }
            } }
            finally { signal.cancel(); deadline.cancel() }
        }
    }
}
