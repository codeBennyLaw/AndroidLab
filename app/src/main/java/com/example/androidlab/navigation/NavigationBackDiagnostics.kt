package com.example.androidlab.navigation

import android.os.SystemClock
import com.example.androidlab.BuildConfig
import java.io.PrintWriter

/** Debug-only, bounded in-memory history, readable through Activity.dump without logcat or files. */
internal object NavigationBackDiagnostics {
    private val events = ArrayDeque<String>()

    @Synchronized
    fun record(event: String) {
        if (!BuildConfig.DEBUG) return
        if (events.size == 100) events.removeFirst()
        events.addLast("${SystemClock.uptimeMillis()} $event")
    }

    @Synchronized
    fun dump(prefix: String, writer: PrintWriter) {
        if (!BuildConfig.DEBUG) return
        writer.println("${prefix}AndroidLab predictive back (uptime ms):")
        events.forEach { writer.println("$prefix  $it") }
    }
}
