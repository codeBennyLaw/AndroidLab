package com.example.androidlab.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LearningProgressEntity::class,
        LifecycleEventEntity::class,
        AppSettingEntity::class,
        LabNoteEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AndroidLabDatabase : RoomDatabase() {
    abstract fun learningProgressDao(): LearningProgressDao
    abstract fun lifecycleEventDao(): LifecycleEventDao
    abstract fun settingsDao(): SettingsDao
    abstract fun labNoteDao(): LabNoteDao

    companion object {
        fun create(context: Context): AndroidLabDatabase = Room.databaseBuilder(
            context,
            AndroidLabDatabase::class.java,
            "android_lab.db",
        ).addMigrations(MIGRATION_1_2).build()

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `lab_notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `text` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )""".trimIndent(),
                )
            }
        }
    }
}
