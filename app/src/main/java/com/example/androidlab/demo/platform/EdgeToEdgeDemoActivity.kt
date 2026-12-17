package com.example.androidlab.demo.platform

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidlab.AndroidLabApplication
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.lesson.EdgeToEdgeDemoScreen

class EdgeToEdgeDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as AndroidLabApplication).container
        val snapshotAtCreate = container.snapshot.value
        setContent {
            val dynamic = container.repository.dynamicColor.collectAsStateWithLifecycle(initialValue = snapshotAtCreate?.dynamicColor ?: true).value
            val mode = container.repository.themeMode
                .collectAsStateWithLifecycle(initialValue = snapshotAtCreate?.themeMode ?: ThemeMode.SYSTEM).value
            val dark = when (mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                )
                if (android.os.Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
                onDispose {}
            }
            AndroidLabTheme(darkTheme = dark, dynamicColor = dynamic) {
                EdgeToEdgeDemoScreen(onBack = ::finish)
            }
        }
    }
}
