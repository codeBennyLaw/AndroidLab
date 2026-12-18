package com.example.androidlab.curriculum

import android.content.res.AssetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

@Serializable
data class MechanismStep(val title: String, val detail: String, val state: String)
@Serializable
data class DebugCase(val symptom: String, val clue: String, val cause: String, val fix: String)
@Serializable
data class SourceAnchor(val filePath: String, val symbolName: String, val startLine: Int,
    val endLine: Int, val annotations: Map<Int, String>)
@Serializable
data class Challenge(val id: String, val kind: String, val prompt: String,
    val options: List<String> = emptyList(), val answer: String, val explanation: String,
    val code: String = "", val spec: String = "")
@Serializable
data class DeepLesson(val id: String, val stage: String, val engine: String, val mode: String,
    val why: String, val mechanism: List<MechanismStep>, val wrong: String, val right: String,
    val consequence: String, val code: List<String>, val annotations: Map<Int, String>,
    val debugging: List<DebugCase>, val source: SourceAnchor, val challenges: List<Challenge>,
    val takeaway: List<String>, val input: String = "59,60,90", val program: String = "filter >= 60 | map * 2",
    val reading: String = "https://developer.android.com/courses/android-basics-compose/course")

/** Only the tiny index is eager; each lesson asset is decoded off Main on first entry. */
object Curriculum {
    val json = Json { ignoreUnknownKeys = false }
    private val cache = ConcurrentHashMap<String, DeepLesson>()
    suspend fun load(assets: AssetManager, id: String): DeepLesson = withContext(Dispatchers.IO) {
        cache[id] ?: assets.open("curriculum/${CoreIndex.stageById.getValue(id)}/$id.json")
            .bufferedReader().use { json.decodeFromString<DeepLesson>(it.readText()) }
            .also { cache[id] = it }
    }
}
