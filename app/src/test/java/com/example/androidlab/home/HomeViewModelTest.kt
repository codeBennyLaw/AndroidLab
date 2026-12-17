package com.example.androidlab.home

import com.example.androidlab.data.LearningRepository
import com.example.androidlab.data.LifecycleEvent
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.model.LessonCategory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun searchFiltersTitleAndProgressRemainsBasedOnFullCatalog() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeLearningRepository()
        val viewModel = HomeViewModel(repository)
        val subscription = backgroundScope.launch { viewModel.uiState.collect {} }

        advanceUntilIdle()
        assertEquals(4, viewModel.uiState.value.lessons.size)
        assertEquals(4, viewModel.uiState.value.totalCount)

        viewModel.setQuery("RecyclerView")
        advanceUntilIdle()

        assertEquals(listOf("xml-recyclerview"), viewModel.uiState.value.lessons.map { it.id })
        assertEquals(4, viewModel.uiState.value.totalCount)
        assertEquals(0f, viewModel.uiState.value.progress, 0.001f)
        subscription.cancel()
    }

    @Test
    fun categoryFilterAndLearnedStateAreReflectedInUiState() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeLearningRepository()
        val viewModel = HomeViewModel(repository)
        val subscription = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        repository.progress.value = mapOf("compose-basics" to true)
        viewModel.setCategory(LessonCategory.UI.label)
        advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.lessons.size)
        assertTrue(viewModel.uiState.value.lessons.all { it.category == LessonCategory.UI })
        assertEquals(setOf("compose-basics"), viewModel.uiState.value.learnedLessonIds)
        assertEquals(0.25f, viewModel.uiState.value.progress, 0.001f)
        subscription.cancel()
    }
}

private class FakeLearningRepository : LearningRepository {
    override val progress = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    private val theme = MutableStateFlow(ThemeMode.SYSTEM)

    override val lifecycleEvents: Flow<List<LifecycleEvent>> = MutableStateFlow(emptyList())
    override val themeMode: Flow<ThemeMode> = theme

    override suspend fun setLessonCompleted(lessonId: String, completed: Boolean) {
        progress.value = progress.value + (lessonId to completed)
    }

    override suspend fun recordLifecycleEvent(eventName: String) = Unit

    override suspend fun clearLifecycleEvents() = Unit

    override suspend fun setThemeMode(mode: ThemeMode) {
        theme.value = mode
    }
}
