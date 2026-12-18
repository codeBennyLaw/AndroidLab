package com.example.androidlab.lesson

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.CancellationSignal
import android.os.OperationCanceledException

object SqlWorkspace {
    const val DEFAULT_QUERY = "SELECT title, minutes FROM courses WHERE learned = 0 ORDER BY minutes DESC"
    data class Result(val columns: List<String> = emptyList(), val rows: List<List<String>> = emptyList(), val error: String? = null) {
        fun asText(rowLimit: Int = 20): String = error ?: buildString {
            appendLine(columns.joinToString(" | "))
            rows.forEach { appendLine(it.joinToString(" | ")) }
            append("显示 ${rows.size} 行（最多 $rowLimit 行、8 列）")
        }
    }
    val sample = Result(listOf("id", "title", "minutes", "learned", "kind"), listOf(
        listOf("1", "Kotlin", "15", "1", "实验"), listOf("2", "Compose", "20", "0", "实验"),
        listOf("3", "Room", "25", "1", "实验"), listOf("4", "Flow", "18", "0", "实验"), listOf("5", "网络", "30", "0", "导读")))
    fun run(query: String, cancellation: CancellationSignal): String = execute(query, cancellation).asText()

    fun execute(query: String, cancellation: CancellationSignal): Result {
        if (query.length > 2000 || !Regex("^\\s*SELECT\\b", RegexOption.IGNORE_CASE).containsMatchIn(query))
            return Result(error = "请输入不超过 2000 字的 SELECT 查询。工作台仅练习读取，示例表每次运行重新创建。")
        return try {
            SQLiteDatabase.create(null).use { db ->
                db.execSQL("CREATE TABLE courses(id INTEGER PRIMARY KEY, title TEXT, minutes INTEGER, learned INTEGER, kind TEXT)")
                sample.rows.forEach { db.execSQL("INSERT INTO courses VALUES(?,?,?,?,?)", it.toTypedArray()) }
                db.execSQL("PRAGMA query_only=ON")
                db.rawQuery(query.trim().removeSuffix(";"), null, cancellation).use { cursor ->
                    val rows = buildList {
                        while (size < 20 && cursor.moveToNext()) add((0 until minOf(cursor.columnCount, 8)).map { cursor.getString(it)?.take(200) ?: "NULL" })
                    }
                    Result(cursor.columnNames.take(8), rows)
                }
            }
        } catch (_: OperationCanceledException) { Result(error = "查询已取消，请缩小查询范围。") }
        catch (e: SQLiteException) { Result(error = "SQLite：${e.message}") }
    }
}
