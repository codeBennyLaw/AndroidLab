package com.example.androidlab.curriculum

import java.io.File
import java.sql.DriverManager
import org.junit.Assert.*
import org.junit.Test

/** Executes every authored SQL answer against SQLite, including empty and changed datasets. */
class SqlSpecificationTest {
    @Test fun allSqlReferenceAnswersMatchIndependentExpectedResults() {
        Class.forName("org.sqlite.JDBC")
        val lessons = File("src/main/assets/curriculum").walkTopDown().filter { it.extension == "json" }
            .map { Curriculum.json.decodeFromString<DeepLesson>(it.readText()) }.toList()
        lessons.flatMap { it.challenges }.filter { it.spec == "sql" }.forEach { question ->
            (0..2).forEach { fixture -> DriverManager.getConnection("jdbc:sqlite::memory:").use { connection ->
                connection.createStatement().use { statement ->
                    RelationalWorkspace.DDL.forEach { statement.execute(it) }
                    statement.execute("INSERT INTO stages VALUES(1,'语言'),(2,'界面'),(3,'数据')")
                    statement.execute("INSERT INTO courses VALUES(1,'Kotlin',1,0),(2,'空安全',1,0),(3,'Compose',2,1),(4,'XML',2,0),(5,'Room',3,0),(6,'SQL',3,0)")
                    if (fixture == 1) statement.execute("UPDATE courses SET learned=1 WHERE id IN (1,5)")
                    if (fixture == 2) statement.execute("UPDATE courses SET learned=1")
                    val rows = statement.executeQuery(question.answer).use { cursor -> buildList {
                        while (cursor.next()) add(listOf(cursor.getString(1), cursor.getString(2)))
                    } }
                    val expected = if (fixture == 0) listOf(listOf("数据","2"),listOf("语言","2")) else emptyList()
                    assertEquals(expected.sortedBy { it[0] }, rows.sortedBy { it[0] })
                }
            } }
        }
    }

    @Test fun actualRollbackAndIndexPlanAreObservable() {
        Class.forName("org.sqlite.JDBC")
        DriverManager.getConnection("jdbc:sqlite::memory:").use { connection -> connection.createStatement().use { sql ->
            RelationalWorkspace.DDL.forEach { sql.execute(it) }
            sql.execute("INSERT INTO stages VALUES(1,'语言')")
            sql.execute("INSERT INTO courses VALUES(1,'Kotlin',1,0)")
            sql.execute("BEGIN"); sql.execute("UPDATE courses SET learned=1 WHERE id=1"); sql.execute("ROLLBACK")
            sql.executeQuery("SELECT learned FROM courses").use { assertTrue(it.next()); assertEquals(0,it.getInt(1)) }
            sql.executeQuery("EXPLAIN QUERY PLAN SELECT * FROM courses WHERE stage_id=1").use {
                assertTrue(it.next()); assertTrue(it.getString(4).contains("idx_courses_stage"))
            }
        } }
    }
}
