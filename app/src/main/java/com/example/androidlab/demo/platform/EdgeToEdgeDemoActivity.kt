package com.example.androidlab.demo.platform

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidlab.AndroidLabApplication
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.lesson.EdgeToEdgeDemoScreen

class EdgeToEdgeDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mode = (application as AndroidLabApplication).container.repository.themeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM).value
            val dark = when (mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }
            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                )
            }
            AndroidLabTheme(darkTheme = dark) {
                EdgeToEdgeDemoScreen(onBack = ::finish)
            }
        }
    }
}
