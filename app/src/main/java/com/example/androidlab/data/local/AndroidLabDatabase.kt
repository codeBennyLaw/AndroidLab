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
        TrainingAttempt::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class AndroidLabDatabase : RoomDatabase() {
    abstract fun learningProgressDao(): LearningProgressDao
    abstract fun lifecycleEventDao(): LifecycleEventDao
    abstract fun settingsDao(): SettingsDao
    abstract fun labNoteDao(): LabNoteDao
    abstract fun trainingDao(): TrainingDao

    companion object {
        fun create(context: Context, name: String = "android_lab.db"): AndroidLabDatabase = Room.databaseBuilder(
            context,
            AndroidLabDatabase::class.java,
            name,
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build()

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                NOTE_CONTEXT_MIGRATION.forEach(db::execSQL)
            }
        }
        val NOTE_CONTEXT_MIGRATION = listOf(
            "ALTER TABLE lab_notes ADD COLUMN lessonId TEXT",
            "ALTER TABLE lab_notes ADD COLUMN sourcePath TEXT",
            "ALTER TABLE lab_notes ADD COLUMN sourceLine INTEGER",
        )

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE IF NOT EXISTS `training_attempts` (`lessonId` TEXT NOT NULL, `exerciseId` TEXT NOT NULL, `answer` TEXT NOT NULL, `attempts` INTEGER NOT NULL, `solved` INTEGER NOT NULL, `lastCorrect` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`lessonId`, `exerciseId`))""")
            }
        }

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
