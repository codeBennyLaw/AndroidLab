package com.example.androidlab.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningProgressDao {
    @Query("SELECT * FROM learning_progress")
    fun observeAll(): Flow<List<LearningProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: LearningProgressEntity)
}

@Dao
interface LifecycleEventDao {
    @Query("SELECT * FROM lifecycle_events ORDER BY id DESC LIMIT 50")
    fun observeRecent(): Flow<List<LifecycleEventEntity>>

    @Insert
    suspend fun insert(event: LifecycleEventEntity)

    @Query("DELETE FROM lifecycle_events")
    suspend fun clear()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE `key` = :key LIMIT 1")
    fun observe(key: String): Flow<AppSettingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(setting: AppSettingEntity)
}
