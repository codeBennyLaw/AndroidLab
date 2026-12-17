package com.example.androidlab.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LearningProgressEntity::class, LifecycleEventEntity::class, AppSettingEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AndroidLabDatabase : RoomDatabase() {
    abstract fun learningProgressDao(): LearningProgressDao
    abstract fun lifecycleEventDao(): LifecycleEventDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        fun create(context: Context): AndroidLabDatabase = Room.databaseBuilder(
            context,
            AndroidLabDatabase::class.java,
            "android_lab.db",
        ).build()
    }
}
