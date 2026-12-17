package com.example.androidlab.lesson

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.CancellationSignal
import android.os.OperationCanceledException

object SqlWorkspace {
    const val DEFAULT_QUERY = "SELECT title, minutes FROM courses WHERE learned = 0 ORDER BY minutes DESC"
    fun run(query: String, cancellation: CancellationSignal): String {
        if (query.length > 2000 || !Regex("^\\s*SELECT\\b", RegexOption.IGNORE_CASE).containsMatchIn(query))
            return "请输入不超过 2000 字的 SELECT 查询。工作台仅练习读取，示例表每次运行重新创建。"
        return try {
            SQLiteDatabase.create(null).use { db ->
                db.execSQL("CREATE TABLE courses(id INTEGER PRIMARY KEY, title TEXT, minutes INTEGER, learned INTEGER, kind TEXT)")
                db.execSQL("INSERT INTO courses VALUES(1,'Kotlin',15,1,'实验'),(2,'Compose',20,0,'实验'),(3,'Room',25,1,'实验'),(4,'Flow',18,0,'实验'),(5,'网络',30,0,'导读')")
                db.execSQL("PRAGMA query_only=ON")
                db.rawQuery(query.trim().removeSuffix(";"), null, cancellation).use { cursor ->
                    buildString {
                        appendLine(cursor.columnNames.take(8).joinToString(" | "))
                        var rows = 0
                        while (rows < 20 && cursor.moveToNext()) {
                            appendLine((0 until minOf(cursor.columnCount, 8)).joinToString(" | ") { cursor.getString(it)?.take(200) ?: "NULL" })
                            rows++
                        }
                        append("显示 $rows 行（最多 20 行、8 列）")
                    }
                }
            }
        } catch (_: OperationCanceledException) { "查询已取消，请缩小查询范围。" }
        catch (e: SQLiteException) { "SQLite：${e.message}" }
    }
}
