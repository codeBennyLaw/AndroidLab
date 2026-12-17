package com.example.androidlab

import android.os.Bundle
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
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (android.os.Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        recordLifecycle("onCreate")
        setContent {
            AndroidLabApp(repository = repository)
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
