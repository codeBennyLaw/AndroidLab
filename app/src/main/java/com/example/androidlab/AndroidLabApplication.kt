package com.example.androidlab

import android.app.Application
import com.example.androidlab.data.RoomLearningRepository
import com.example.androidlab.data.local.AndroidLabDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.google.android.material.color.DynamicColors

class AndroidLabApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
        container = AppContainer(this)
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

    fun recordLifecycleEvent(eventName: String) {
        applicationScope.launch {
            repository.recordLifecycleEvent(eventName)
        }
    }
}
