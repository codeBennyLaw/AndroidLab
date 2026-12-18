package com.example.androidlab.curriculum

import android.database.sqlite.SQLiteDatabase
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.androidlab.AndroidLabApplication
import com.example.androidlab.data.local.AndroidLabDatabase
import com.example.androidlab.lesson.CodeBlock
import kotlinx.coroutines.*

@Composable
internal fun MigrationSandbox() {
    var result by remember { mutableStateOf("先检查旧笔记，再迁移或注入失败；每轮使用新的独立内存库。") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    suspend fun run(fail: Boolean): String = withContext(Dispatchers.IO) {
        SQLiteDatabase.create(null).use { db ->
            db.execSQL("CREATE TABLE lab_notes(id INTEGER PRIMARY KEY,text TEXT NOT NULL,createdAt INTEGER NOT NULL)")
            db.execSQL("INSERT INTO lab_notes VALUES(1,'迁移前的笔记',10)")
            val events = mutableListOf("旧表：id / text / createdAt", "旧笔记：迁移前的笔记")
            db.beginTransaction()
            try {
                AndroidLabDatabase.NOTE_CONTEXT_MIGRATION.forEach { sql -> db.execSQL(sql); events += sql }
                if (fail) db.execSQL("INSERT INTO table_that_does_not_exist VALUES(1)")
                db.setTransactionSuccessful()
                events += "事务提交"
            } catch (e: android.database.sqlite.SQLiteException) { events += "注入失败：${e.message}；回滚本轮结构变化" }
            finally { db.endTransaction() }
            db.rawQuery("PRAGMA table_info(lab_notes)",null).use { cursor ->
                val columns = buildList { while(cursor.moveToNext()) add(cursor.getString(1)) }
                events += "实际字段：${columns.joinToString()}"
            }
            db.rawQuery("SELECT text FROM lab_notes WHERE id=1",null).use { cursor ->
                cursor.moveToFirst(); events += "旧数据仍为：${cursor.getString(0)}"
            }
            events.joinToString("\n")
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("真实 SQLite 迁移与回滚", style = MaterialTheme.typography.titleMedium)
        Text("与本 App 3→4 笔记关联迁移共用 SQL；演练库不接触个人笔记。")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({ busy = true; scope.launch { try { result = run(false) } finally { busy = false } } }, enabled = !busy) { Text("执行迁移") }
            OutlinedButton({ busy = true; scope.launch { try { result = run(true) } finally { busy = false } } }, enabled = !busy) { Text("注入失败") }
        }
        CodeBlock(result)
    }
}

@Composable
internal fun RoomTransactionSandbox() {
    val context = LocalContext.current
    val dao = (context.applicationContext as? AndroidLabApplication)?.container?.trainingDao ?: return
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf("实验使用独立的 lab:room-counter 身份，不计入课程训练进度。") }
    var busy by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("真实 Room 并发读改写", style = MaterialTheme.typography.titleMedium)
        Button({ busy = true; scope.launch {
            try {
                val before = dao.find("lab:room-counter","counter")?.attempts ?: 0
                coroutineScope { (1..8).map { launch { dao.record("lab:room-counter","counter","事务实验",false) } }.joinAll() }
                val after = dao.find("lab:room-counter","counter")!!.attempts
                result = "提交前 $before 次\n并发完成 8 次 record\n提交后 $after 次\n${if (after-before == 8) "全部计数保留" else "计数不符合预期，请检查事务边界"}"
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { result = "事务实验失败：${e.message}" }
            finally { busy = false }
        } }, enabled = !busy) { Text("并发提交 8 次") }
        CodeBlock(result)
    }
}
