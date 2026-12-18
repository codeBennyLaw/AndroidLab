package com.example.androidlab.navigation

import android.annotation.SuppressLint
import android.os.Build
import android.window.BackEvent
import android.window.OnBackAnimationCallback
import android.window.OnBackInvokedDispatcher
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.yield

/** Opt-in Debug comparison of raw window callbacks with the Navigation 3 dispatcher state. */
@Composable
@SuppressLint("VisibleForTests")
internal fun DebugPlatformBackProbe(activity: ComponentActivity?, enabled: Boolean) {
    LaunchedEffect(activity, enabled) {
        if (activity != null && enabled && Build.VERSION.SDK_INT >= 34) {
            // NavigationBackHandler enables its input in SideEffect. Register after that input.
            yield()
            val dispatcher = activity.onBackPressedDispatcher
            val callback = object : OnBackAnimationCallback {
                override fun onBackStarted(backEvent: BackEvent) {
                    NavigationBackDiagnostics.record("platform-start $backEvent")
                    dispatcher.dispatchOnBackStarted(BackEventCompat(backEvent))
                }

                override fun onBackProgressed(backEvent: BackEvent) {
                    NavigationBackDiagnostics.record("platform-progress $backEvent")
                    dispatcher.dispatchOnBackProgressed(BackEventCompat(backEvent))
                }

                override fun onBackCancelled() {
                    NavigationBackDiagnostics.record("platform-cancel")
                    dispatcher.dispatchOnBackCancelled()
                }

                override fun onBackInvoked() {
                    NavigationBackDiagnostics.record("platform-complete")
                    dispatcher.onBackPressed()
                }
            }
            activity.onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback,
            )
            NavigationBackDiagnostics.record("platform-probe-registered")
            try {
                awaitCancellation()
            } finally {
                activity.onBackInvokedDispatcher.unregisterOnBackInvokedCallback(callback)
                NavigationBackDiagnostics.record("platform-probe-unregistered")
            }
        }
    }
}
