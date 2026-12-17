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
    private val repository: LearningRepository
        get() = (application as AndroidLabApplication).container.repository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        val container = (application as AndroidLabApplication).container
        splash.setKeepOnScreenCondition { container.snapshot.value == null }
        splash.setOnExitAnimationListener { provider ->
            provider.view.animate().alpha(0f).setDuration(120).withEndAction { provider.remove() }.start()
        }
        enableEdgeToEdge()
        if (android.os.Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        recordLifecycle("onCreate")
        setContent {
            val snapshot by produceState<AppSnapshot?>(initialValue = container.snapshot.value) {
                if (value == null) value = container.snapshot.filterNotNull().first()
            }
            snapshot?.let { AndroidLabApp(repository = repository, initialSnapshot = it) }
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

    private fun recordLifecycle(event: String) {
        (application as AndroidLabApplication).container.recordLifecycleEvent(event)
    }
}
