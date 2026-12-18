package com.example.androidlab.data

import com.example.androidlab.data.local.AppSettingEntity
import com.example.androidlab.data.local.LearningProgressDao
import com.example.androidlab.data.local.LearningProgressEntity
import com.example.androidlab.data.local.LifecycleEventDao
import com.example.androidlab.data.local.LifecycleEventEntity
import com.example.androidlab.data.local.LabNoteDao
import com.example.androidlab.data.local.LabNoteEntity
import com.example.androidlab.data.local.SettingsDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(val storageValue: String, val label: String) {
    SYSTEM("system", "跟随系统"),
    LIGHT("light", "浅色"),
    DARK("dark", "深色"),
}

data class LifecycleEvent(
    val name: String,
    val recordedAt: Long,
)

data class LabNote(
    val id: Long,
    val text: String,
    val createdAt: Long,
    val lessonId: String? = null,
    val sourcePath: String? = null,
    val sourceLine: Int? = null,
)

data class AppSnapshot(val themeMode: ThemeMode, val dynamicColor: Boolean, val progress: Map<String, Boolean>)

interface LearningRepository {
    val progress: Flow<Map<String, Boolean>>
    val lifecycleEvents: Flow<List<LifecycleEvent>>
    val labNotes: Flow<List<LabNote>>
    val themeMode: Flow<ThemeMode>
    val dynamicColor: Flow<Boolean>

    suspend fun setLessonCompleted(lessonId: String, completed: Boolean)
    suspend fun recordLifecycleEvent(eventName: String)
    suspend fun clearLifecycleEvents()
    suspend fun addLabNote(text: String)
    suspend fun addLearningNote(text: String, lessonId: String, sourcePath: String? = null, sourceLine: Int? = null) {
        addLabNote(text)
    }
    suspend fun deleteLabNote(id: Long)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDynamicColor(enabled: Boolean)
}

class RoomLearningRepository(
    private val progressDao: LearningProgressDao,
    private val lifecycleEventDao: LifecycleEventDao,
    private val labNoteDao: LabNoteDao,
    private val settingsDao: SettingsDao,
    private val onDynamicColorPersisted: (Boolean) -> Unit = {},
) : LearningRepository {
    override val progress: Flow<Map<String, Boolean>> = progressDao.observeAll().map { items ->
        items.associate { it.lessonId to it.completed }
    }

    override val lifecycleEvents: Flow<List<LifecycleEvent>> = lifecycleEventDao.observeRecent().map { items ->
        items.map { LifecycleEvent(name = it.eventName, recordedAt = it.recordedAt) }
    }

    override val labNotes: Flow<List<LabNote>> = labNoteDao.observeAll().map { items ->
        items.map { LabNote(it.id, it.text, it.createdAt, it.lessonId, it.sourcePath, it.sourceLine) }
    }

    override val themeMode: Flow<ThemeMode> = settingsDao.observe(THEME_KEY).map { setting ->
        ThemeMode.entries.firstOrNull { it.storageValue == setting?.value } ?: ThemeMode.SYSTEM
    }
    override val dynamicColor: Flow<Boolean> = settingsDao.observe("dynamic_color").map { it?.value != "false" }

    override suspend fun setDynamicColor(enabled: Boolean) {
        settingsDao.upsert(AppSettingEntity(key = "dynamic_color", value = enabled.toString()))
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { onDynamicColorPersisted(enabled) }
    }

    override suspend fun setLessonCompleted(lessonId: String, completed: Boolean) {
        progressDao.upsert(
            LearningProgressEntity(
                lessonId = lessonId,
                completed = completed,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun recordLifecycleEvent(eventName: String) {
        lifecycleEventDao.insert(
            LifecycleEventEntity(
                eventName = eventName,
                recordedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun clearLifecycleEvents() {
        lifecycleEventDao.clear()
    }

    override suspend fun addLabNote(text: String) {
        labNoteDao.insert(LabNoteEntity(text = text, createdAt = System.currentTimeMillis()))
    }

    override suspend fun addLearningNote(text: String, lessonId: String, sourcePath: String?, sourceLine: Int?) {
        labNoteDao.insert(LabNoteEntity(text = text, createdAt = System.currentTimeMillis(),
            lessonId = lessonId, sourcePath = sourcePath, sourceLine = sourceLine))
    }

    override suspend fun deleteLabNote(id: Long) {
        labNoteDao.delete(id)
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        settingsDao.upsert(AppSettingEntity(key = THEME_KEY, value = mode.storageValue))
    }

    private companion object {
        const val THEME_KEY = "theme_mode"
    }
}
