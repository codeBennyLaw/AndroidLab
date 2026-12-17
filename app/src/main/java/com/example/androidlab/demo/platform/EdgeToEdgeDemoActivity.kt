package com.example.androidlab.demo.platform

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import com.example.androidlab.core.ui.theme.AndroidLabTheme
import com.example.androidlab.lesson.EdgeToEdgeDemoScreen

class EdgeToEdgeDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidLabTheme {
                EdgeToEdgeDemoScreen(onBack = ::finish)
            }
        }
    }
}
