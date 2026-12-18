package com.example.androidlab.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RetainedTabContentTest {
    @get:Rule val compose = createComposeRule()

    @Test fun selectionChangesOnlyRecomposeTheActivationScope() {
        val active = mutableStateOf(true)
        var pageCompositions = 0
        compose.setContent {
            CountedPage(isActive = { active.value }, onComposed = { pageCompositions++ })
        }
        compose.onNodeWithText("Active: true").assertIsDisplayed()
        compose.runOnIdle { active.value = false }
        compose.onNodeWithText("Active: false").assertIsDisplayed()
        compose.runOnIdle { assertEquals(1, pageCompositions) }
    }

    @Test fun visitedPagesStayComposedButOnlyTheSelectedPageIsMeasuredAndClickable() {
        val selected = mutableIntStateOf(0)
        val creations = IntArray(3)
        val measures = IntArray(3)
        val clicks = IntArray(3)
        compose.setContent {
            RetainedTabContent(selected.intValue, 3) { index ->
                remember { creations[index]++ }
                Box(Modifier.fillMaxSize().layout { measurable, constraints ->
                    measures[index]++
                    val page = measurable.measure(constraints)
                    layout(page.width, page.height) { page.place(0, 0) }
                }.testTag("page-$index").clickable { clicks[index]++ }) {
                    Text("Tab $index")
                }
            }
        }
        compose.runOnIdle { assertArrayEquals(intArrayOf(1, 0, 0), creations) }
        compose.runOnIdle { selected.intValue = 1 }
        compose.onNodeWithText("Tab 0").assertDoesNotExist()
        compose.onNodeWithText("Tab 1").assertIsDisplayed()
        compose.onNodeWithTag("page-1").performTouchInput { click(center) }
        val hiddenMeasures = measures[0]
        compose.runOnIdle { selected.intValue = 2 }
        compose.onNodeWithText("Tab 1").assertDoesNotExist()
        compose.onNodeWithTag("page-2").performTouchInput { click(center) }
        compose.runOnIdle {
            assertEquals(hiddenMeasures, measures[0])
            selected.intValue = 0
        }
        compose.onNodeWithTag("page-0").performTouchInput { click(center) }
        compose.runOnIdle {
            assertArrayEquals(intArrayOf(1, 1, 1), creations)
            assertArrayEquals(intArrayOf(1, 1, 1), clicks)
        }
    }
}

@Composable
private fun CountedPage(isActive: () -> Boolean, onComposed: () -> Unit) {
    SideEffect(onComposed)
    TabActivation(isActive) { Text("Active: $it") }
}
