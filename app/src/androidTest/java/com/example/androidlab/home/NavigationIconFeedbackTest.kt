package com.example.androidlab.home

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.junit4.v2.createComposeRule
import kotlinx.coroutines.CoroutineScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NavigationIconFeedbackTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var feedback: NavigationIconFeedback
    private lateinit var scope: CoroutineScope

    private fun start() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            feedback = remember { NavigationIconFeedback() }
            scope = rememberCoroutineScope()
        }
    }

    @Test fun repeatedTapReplaysAndInterruptedAnimationKeepsItsCurrentSize() {
        start()
        repeat(2) {
            compose.runOnIdle { feedback.play(scope, enabled = true) }
            compose.mainClock.advanceTimeBy(64)
            compose.runOnIdle { assertTrue(feedback.scale.value < .98f) }
            compose.mainClock.advanceTimeBy(1_000)
            compose.runOnIdle { assertEquals(1f, feedback.scale.value, .001f) }
        }

        compose.runOnIdle { feedback.play(scope, enabled = true) }
        compose.mainClock.advanceTimeBy(48)
        compose.runOnIdle {
            val before = feedback.scale.value
            feedback.play(scope, enabled = true)
            assertEquals(before, feedback.scale.value, .001f)
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.runOnIdle { assertEquals(1f, feedback.scale.value, .001f) }
    }

    @Test fun disabledMotionCancelsThePulseAndReturnsToRest() {
        start()
        compose.runOnIdle { feedback.play(scope, enabled = true) }
        compose.mainClock.advanceTimeBy(64)
        compose.runOnIdle { assertTrue(feedback.scale.value < .98f) }
        compose.runOnIdle { feedback.play(scope, enabled = false) }
        compose.mainClock.advanceTimeByFrame()
        compose.runOnIdle { assertEquals(1f, feedback.scale.value, .001f) }
    }
}
