package com.example.androidlab

import android.app.Application
import com.example.androidlab.data.RoomLearningRepository
import com.example.androidlab.data.local.AndroidLabDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.google.android.material.color.DynamicColors
import com.google.android.material.color.DynamicColorsOptions
import com.example.androidlab.data.AppSnapshot
import androidx.appcompat.app.AppCompatDelegate
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged

class AndroidLabApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        DynamicColors.applyToActivitiesIfAvailable(this, DynamicColorsOptions.Builder()
            .setPrecondition { _, _ -> container.snapshot.value?.dynamicColor != false }.build())
    }
}

class AppContainer(application: Application) {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val database = AndroidLabDatabase.create(application)
    val repository = RoomLearningRepository(
        progressDao = database.learningProgressDao(),
        lifecycleEventDao = database.lifecycleEventDao(),
        labNoteDao = database.labNoteDao(),
        settingsDao = database.settingsDao(),
    )

    val snapshot = combine(repository.themeMode, repository.dynamicColor, repository.progress, ::AppSnapshot)
        .stateIn(applicationScope, SharingStarted.Eagerly, null)

    init {
        applicationScope.launch {
            snapshot.filterNotNull().map { it.themeMode }.distinctUntilChanged().collect { mode ->
                val night = when (mode) {
                    com.example.androidlab.data.ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                    com.example.androidlab.data.ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                    com.example.androidlab.data.ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                }
                if (AppCompatDelegate.getDefaultNightMode() != night) AppCompatDelegate.setDefaultNightMode(night)
            }
        }
    }

    fun recordLifecycleEvent(eventName: String) {
        applicationScope.launch {
            repository.recordLifecycleEvent(eventName)
        }
    }
}
