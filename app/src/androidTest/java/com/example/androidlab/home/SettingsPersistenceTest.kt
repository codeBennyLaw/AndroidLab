package com.example.androidlab.home

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidlab.data.RoomLearningRepository
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.data.local.AndroidLabDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SettingsPersistenceTest {
    @Test fun dynamicColorAndThemeSurviveClosingAndReopeningSQLite() = runBlocking<Unit> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "expressive-settings-test.db"
        context.deleteSharedPreferences(name)
        context.deleteDatabase(name)
        val cache = com.example.androidlab.data.StartupAppearanceCache(context, name)
        assertFalse(cache.dynamicColor)
        fun open() = Room.databaseBuilder(context, AndroidLabDatabase::class.java, name).build()
        fun repository(db: AndroidLabDatabase) = RoomLearningRepository(db.learningProgressDao(), db.lifecycleEventDao(), db.labNoteDao(), db.settingsDao(), cache::writeDynamicColor)
        try {
            val first = open()
            try {
                val data = repository(first)
                assertTrue(data.dynamicColor.first())
                cache.initializeFromRoom(true)
                assertTrue(cache.dynamicColor)
                data.setDynamicColor(false)
                cache.initializeFromRoom(true)
                assertFalse(com.example.androidlab.data.StartupAppearanceCache(context, name).dynamicColor)
                data.setThemeMode(ThemeMode.DARK)
                data.setLessonCompleted("room-sqlite", true)
            } finally { first.close() }
            val reopened = open()
            try {
                val data = repository(reopened)
                assertFalse(data.dynamicColor.first())
                assertEquals(ThemeMode.DARK, data.themeMode.first())
                assertEquals(true, data.progress.first()["room-sqlite"])
            } finally { reopened.close() }
        } finally { context.deleteDatabase(name); context.deleteSharedPreferences(name) }
    }
}
