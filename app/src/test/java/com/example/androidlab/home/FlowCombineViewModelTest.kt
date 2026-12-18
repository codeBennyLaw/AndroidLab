package com.example.androidlab.home

import com.example.androidlab.demo.compose.FlowCombineViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FlowCombineViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun eitherInputUpdatesTheCombinedResultAndClearingRestoresMatches() = runTest(dispatcher.dispatcher) {
        val model = FlowCombineViewModel()
        backgroundScope.launch { model.matches.collect {} }
        advanceUntilIdle()
        assertEquals(listOf("Red", "Blue", "Green", "Amber", "Purple"), model.matches.value)
        model.setQuery("RE")
        advanceUntilIdle()
        assertEquals(listOf("Red", "Green"), model.matches.value)
        model.setShortOnly(true)
        advanceUntilIdle()
        assertEquals(listOf("Red"), model.matches.value)
        model.setQuery("missing")
        advanceUntilIdle()
        assertEquals(emptyList<String>(), model.matches.value)
        model.setQuery("")
        advanceUntilIdle()
        assertEquals(listOf("Red", "Blue"), model.matches.value)
        model.setShortOnly(false)
        advanceUntilIdle()
        assertEquals(5, model.matches.value.size)
    }
}
