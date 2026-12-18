package com.example.androidlab.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics

/**
 * Compose each tab on its first visit and keep its list slots until Home leaves composition.
 * Only the selected tab is measured and placed. Hidden tabs have no drawing, hit targets or
 * accessibility content. Callers must also gate separate windows and focus requests by selection.
 */
@Composable
internal fun RetainedTabContent(selectedTab: Int, tabCount: Int, content: @Composable (Int) -> Unit) {
    Layout(
        modifier = Modifier.fillMaxSize(),
        content = {
            repeat(tabCount) { index ->
                var visited by remember { mutableStateOf(false) }
                val active = index == selectedTab
                if (active && !visited) SideEffect { visited = true }
                val semantics = if (active) Modifier else Modifier.clearAndSetSemantics {}
                Box(semantics.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    if (active || visited) content(index)
                }
            }
        },
    ) { measurables, constraints ->
        val page = measurables[selectedTab].measure(constraints)
        layout(page.width, page.height) {
            page.placeRelative(0, 0)
        }
    }
}

/** Subscribe to selection in overlay/focus scopes, without invalidating the page body. */
@Composable
internal fun TabActivation(isActive: () -> Boolean, content: @Composable (Boolean) -> Unit) {
    content(isActive())
}
