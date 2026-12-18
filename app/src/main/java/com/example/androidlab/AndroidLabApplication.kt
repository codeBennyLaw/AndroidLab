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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged

class AndroidLabApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        DynamicColors.applyToActivitiesIfAvailable(this, DynamicColorsOptions.Builder()
            .setPrecondition { _, _ -> container.startupAppearance.dynamicColor }.build())
    }
}

class AppContainer(application: Application) {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val startupAppearance = com.example.androidlab.data.StartupAppearanceCache(application)
    private val database = AndroidLabDatabase.create(application)
    val repository = RoomLearningRepository(
        progressDao = database.learningProgressDao(),
        lifecycleEventDao = database.lifecycleEventDao(),
        labNoteDao = database.labNoteDao(),
        settingsDao = database.settingsDao(),
        onDynamicColorPersisted = startupAppearance::writeDynamicColor,
    )

    val trainingDao = database.trainingDao()

    val snapshot = combine(repository.themeMode, repository.dynamicColor, repository.progress, ::AppSnapshot)
        .stateIn(applicationScope, SharingStarted.Eagerly, null)

    init {
        applicationScope.launch {
            val initial = snapshot.filterNotNull().first()
            kotlinx.coroutines.withContext(Dispatchers.IO) { startupAppearance.initializeFromRoom(initial.dynamicColor) }
        }
    }

    fun recordLifecycleEvent(eventName: String) {
        applicationScope.launch {
            repository.recordLifecycleEvent(eventName)
        }
    }
}
