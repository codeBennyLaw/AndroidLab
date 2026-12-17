package com.example.androidlab.data

import android.content.Context
import androidx.core.content.edit

/** Startup-only mirror; Room remains the source of truth. Writes run on IO. */
class StartupAppearanceCache(context: Context, name: String = "startup_appearance") {
    private val preferences = context.getSharedPreferences(name, Context.MODE_PRIVATE)
    val dynamicColor: Boolean get() = preferences.getBoolean("dynamic_color", false)
    @Synchronized
    fun initializeFromRoom(enabled: Boolean) {
        if (!preferences.contains("dynamic_color")) writeDynamicColor(enabled)
    }
    @Synchronized
    fun writeDynamicColor(enabled: Boolean) {
        if (!preferences.contains("dynamic_color") || dynamicColor != enabled) {
            preferences.edit(commit = true) { putBoolean("dynamic_color", enabled) }
        }
    }
}
