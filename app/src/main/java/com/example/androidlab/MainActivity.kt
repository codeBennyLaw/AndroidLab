package com.example.androidlab

import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.produceState
import com.example.androidlab.data.AppSnapshot
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.getValue
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.androidlab.data.LearningRepository
import com.example.androidlab.navigation.AndroidLabApp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        if (BuildConfig.DEBUG && event.keyCode == android.view.KeyEvent.KEYCODE_BACK) {
            com.example.androidlab.navigation.NavigationBackDiagnostics.record(
                "key=BACK action=${event.action} source=${event.source}",
            )
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dump(prefix: String, fd: java.io.FileDescriptor?, writer: java.io.PrintWriter, args: Array<out String>?) {
        super.dump(prefix, fd, writer, args)
        com.example.androidlab.navigation.NavigationBackDiagnostics.dump(prefix, writer)
    }

    private var contentReady = false
    private val repository: LearningRepository
        get() = (application as AndroidLabApplication).container.repository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        val container = (application as AndroidLabApplication).container
        splash.setKeepOnScreenCondition { !contentReady }
        splash.setOnExitAnimationListener { provider ->
            provider.view.animate().alpha(0f).setDuration(120).withEndAction { provider.remove() }.start()
        }
        enableEdgeToEdge()
        if (android.os.Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        recordLifecycle("onCreate")
        val snapshotAtCreate = container.snapshot.value
        setContent {
            val snapshot by produceState<AppSnapshot?>(initialValue = snapshotAtCreate) {
                if (value == null) value = container.snapshot.filterNotNull().first()
            }
            snapshot?.let {
                AndroidLabApp(repository = repository, initialSnapshot = it, trainingDao = container.trainingDao)
                androidx.compose.runtime.SideEffect { contentReady = true }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        recordLifecycle("onStart")
    }

    override fun onResume() {
        super.onResume()
        recordLifecycle("onResume")
    }

    override fun onPause() {
        recordLifecycle("onPause")
        super.onPause()
    }

    override fun onStop() {
        recordLifecycle("onStop")
        super.onStop()
    }

    override fun onDestroy() {
        recordLifecycle("onDestroy")
        super.onDestroy()
    }

    override fun onProvideKeyboardShortcuts(data: MutableList<android.view.KeyboardShortcutGroup>, menu: android.view.Menu?, deviceId: Int) {
        super.onProvideKeyboardShortcuts(data, menu, deviceId)
        val ctrl = android.view.KeyEvent.META_CTRL_ON
        val shortcuts = listOf(
            android.view.KeyboardShortcutInfo(getString(R.string.shortcut_search), android.view.KeyEvent.KEYCODE_K, ctrl),
            android.view.KeyboardShortcutInfo(getString(R.string.shortcut_search), android.view.KeyEvent.KEYCODE_F, ctrl),
            android.view.KeyboardShortcutInfo(getString(R.string.shortcut_roadmap), android.view.KeyEvent.KEYCODE_1, ctrl),
            android.view.KeyboardShortcutInfo(getString(R.string.shortcut_labs), android.view.KeyEvent.KEYCODE_2, ctrl),
            android.view.KeyboardShortcutInfo(getString(R.string.shortcut_profile), android.view.KeyEvent.KEYCODE_3, ctrl),
            android.view.KeyboardShortcutInfo(getString(R.string.shortcut_next_tab), android.view.KeyEvent.KEYCODE_TAB, ctrl),
            android.view.KeyboardShortcutInfo(getString(R.string.shortcut_previous_tab), android.view.KeyEvent.KEYCODE_TAB, ctrl or android.view.KeyEvent.META_SHIFT_ON),
            android.view.KeyboardShortcutInfo(getString(R.string.shortcut_dismiss), android.view.KeyEvent.KEYCODE_ESCAPE, 0),
            android.view.KeyboardShortcutInfo(getString(R.string.shortcut_home_search), android.view.KeyEvent.KEYCODE_SLASH, 0),
        )
        data.add(android.view.KeyboardShortcutGroup(getString(R.string.shortcut_group), shortcuts))
    }

    private fun recordLifecycle(event: String) {
        (application as AndroidLabApplication).container.recordLifecycleEvent(event)
    }
}
