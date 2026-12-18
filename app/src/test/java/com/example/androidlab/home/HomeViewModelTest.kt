package com.example.androidlab.home

import com.example.androidlab.data.LearningRepository
import com.example.androidlab.data.LifecycleEvent
import com.example.androidlab.data.LabNote
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.model.LessonCategory
import com.example.androidlab.lesson.LessonCatalog
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import androidx.lifecycle.SavedStateHandle
import com.example.androidlab.model.Difficulty

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test fun trainingProgressCountsCurrentExercisesAndDoesNotMarkLessonsLearned() = runTest(mainDispatcherRule.dispatcher) {
        val rows = MutableStateFlow(emptyList<com.example.androidlab.data.local.TrainingAttempt>())
        val dao = object : com.example.androidlab.data.local.TrainingDao() {
            override fun observeAll() = rows
            override fun observe(lessonId: String) = rows
            override suspend fun find(lessonId: String, exerciseId: String) = rows.value.find { it.lessonId == lessonId && it.exerciseId == exerciseId }
            override suspend fun upsert(attempt: com.example.androidlab.data.local.TrainingAttempt) { rows.value += attempt }
        }
        val model = HomeViewModel(FakeLearningRepository(), SavedStateHandle(), mainDispatcherRule.dispatcher, trainingDao = dao)
        backgroundScope.launch { model.uiState.collect {} }
        advanceUntilIdle()
        assertEquals(0, model.uiState.value.trainingSolved)
        assertEquals(com.example.androidlab.lesson.TrainingCatalog.questionIdsByLesson.values.sumOf { it.size }, model.uiState.value.trainingTotal)
        val valid = com.example.androidlab.data.local.TrainingAttempt("project-filter", "deep-bug", "4:1", 1, true, true, 1)
        rows.value = listOf(valid, valid.copy(lessonId = "removed-lesson"), valid.copy(exerciseId = "removed-exercise"),
            valid.copy(exerciseId = "deep-assembly", solved = false), valid.copy(exerciseId = "decision"))
        advanceUntilIdle()
        assertEquals(1, model.uiState.value.trainingSolved)
        assertTrue(model.uiState.value.learnedLessonIds.isEmpty())
        rows.value = rows.value.map { if (it.exerciseId == "deep-assembly") it.copy(solved = true) else it }
        advanceUntilIdle()
        assertEquals(2, model.uiState.value.trainingSolved)
        assertTrue(model.uiState.value.learnedLessonIds.isEmpty())
    }

    @Test fun startupSnapshotAlreadyContainsPersistedProgressAndAppearance() = runTest(mainDispatcherRule.dispatcher) {
        val snapshot = com.example.androidlab.data.AppSnapshot(ThemeMode.DARK, false, mapOf("room-sqlite" to true))
        val restored = SavedStateHandle(mapOf("category" to LessonCategory.DATA.label, "interactiveOnly" to true, "unlearnedOnly" to true))
        val model = HomeViewModel(FakeLearningRepository(), restored, mainDispatcherRule.dispatcher, snapshot)
        assertEquals(setOf("room-sqlite"), model.uiState.value.learnedLessonIds)
        assertEquals(ThemeMode.DARK, model.uiState.value.themeMode)
        assertEquals(false, model.uiState.value.dynamicColor)
        assertEquals(setOf("project-room", "project-sql", "sql-fundamentals", "sql-relations-transactions", "room-migrations"), model.uiState.value.lessons.map { it.id }.toSet())
        assertTrue(model.uiState.value.interactiveOnly && model.uiState.value.unlearnedOnly)
    }

    @Test fun quickFiltersIntersectAndCompletionRemovesAnUnlearnedResult() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeLearningRepository()
        val saved = SavedStateHandle()
        val model = HomeViewModel(repository, saved, mainDispatcherRule.dispatcher)
        backgroundScope.launch { model.uiState.collect {} }
        model.setInteractiveOnly(true)
        model.setUnlearnedOnly(true)
        advanceUntilIdle()
        assertTrue(model.uiState.value.lessons.all { it.isInteractive })
        val before = model.uiState.value.lessons.size
        repository.setLessonCompleted("room-sqlite", true)
        advanceUntilIdle()
        assertEquals(before - 1, model.uiState.value.lessons.size)
        assertTrue(model.uiState.value.lessons.none { it.id == "room-sqlite" })
        assertEquals(true, saved.get<Boolean>("interactiveOnly"))
        assertEquals(true, saved.get<Boolean>("unlearnedOnly"))
    }

    @Test
    fun completionAndThemeChangesReuseTheFilteredCatalog() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeLearningRepository()
        val viewModel = HomeViewModel(repository, SavedStateHandle(), mainDispatcherRule.dispatcher)
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        viewModel.setCategory(LessonCategory.DATA.label)
        advanceUntilIdle()
        val results = viewModel.uiState.value.lessons
        repository.setLessonCompleted("room-sqlite", true)
        repository.setThemeMode(ThemeMode.DARK)
        advanceUntilIdle()
        assertSame(results, viewModel.uiState.value.lessons)
        assertEquals(setOf("room-sqlite"), viewModel.uiState.value.learnedLessonIds)
        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
    }

    @Test
    fun searchFiltersTitleAndProgressRemainsBasedOnFullCatalog() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeLearningRepository()
        val viewModel = HomeViewModel(repository, SavedStateHandle(), mainDispatcherRule.dispatcher)
        val subscription = backgroundScope.launch { viewModel.uiState.collect {} }

        advanceUntilIdle()
        assertEquals(LessonCatalog.all.size, viewModel.uiState.value.lessons.size)
        assertEquals(LessonCatalog.all.size, viewModel.uiState.value.totalCount)

        viewModel.setQuery("XML RecyclerView 列表")
        advanceUntilIdle()

        assertEquals(listOf("xml-recyclerview"), viewModel.uiState.value.lessons.map { it.id })
        assertEquals(LessonCatalog.all.size, viewModel.uiState.value.totalCount)
        assertEquals(0f, viewModel.uiState.value.progress, 0.001f)
        subscription.cancel()
    }

    @Test
    fun categoryFilterAndLearnedStateAreReflectedInUiState() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeLearningRepository()
        val viewModel = HomeViewModel(repository, SavedStateHandle(), mainDispatcherRule.dispatcher)
        val subscription = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        repository.progress.value = mapOf("compose-basics" to true)
        viewModel.setCategory(LessonCategory.COMPOSE.label)
        advanceUntilIdle()

        val composeLessons = LessonCatalog.all.filter { it.category == LessonCategory.COMPOSE }
        assertEquals(composeLessons.size, viewModel.uiState.value.lessons.size)
        assertTrue(viewModel.uiState.value.lessons.all { it.category == LessonCategory.COMPOSE })
        assertEquals(setOf("compose-basics"), viewModel.uiState.value.learnedLessonIds)
        assertEquals(1f / LessonCatalog.all.size, viewModel.uiState.value.progress, 0.001f)
        subscription.cancel()
    }

    @Test
    fun restoredSearchFiltersAndObsoleteProgressDoNotCorruptCourseProgress() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeLearningRepository()
        repository.progress.value = mapOf("removed-lesson" to true, "room-sqlite" to true)
        val saved = SavedStateHandle(mapOf("query" to "SQLite", "category" to LessonCategory.DATA.label,
            "difficulty" to Difficulty.BEGINNER))
        val viewModel = HomeViewModel(repository, saved, mainDispatcherRule.dispatcher)
        val subscription = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        assertEquals("SQLite", viewModel.uiState.value.query)
        assertEquals(LessonCategory.DATA.label, viewModel.uiState.value.selectedCategory)
        assertEquals(Difficulty.BEGINNER, viewModel.uiState.value.selectedDifficulty)
        assertEquals(setOf("room-sqlite"), viewModel.uiState.value.learnedLessonIds)
        viewModel.setQuery("migration")
        assertEquals("migration", saved.get<String>("query"))
        assertEquals("migration", viewModel.queryInput.value)
        subscription.cancel()
    }
}

private class FakeLearningRepository : LearningRepository {
    override val dynamicColor = MutableStateFlow(true)
    override suspend fun setDynamicColor(enabled: Boolean) { dynamicColor.value = enabled }
    override val progress = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    private val theme = MutableStateFlow(ThemeMode.SYSTEM)

    override val lifecycleEvents: Flow<List<LifecycleEvent>> = MutableStateFlow(emptyList())
    override val labNotes: Flow<List<LabNote>> = MutableStateFlow(emptyList())
    override val themeMode: Flow<ThemeMode> = theme

    override suspend fun setLessonCompleted(lessonId: String, completed: Boolean) {
        progress.value = progress.value + (lessonId to completed)
    }

    override suspend fun recordLifecycleEvent(eventName: String) = Unit

    override suspend fun clearLifecycleEvents() = Unit

    override suspend fun addLabNote(text: String) = Unit

    override suspend fun deleteLabNote(id: Long) = Unit

    override suspend fun setThemeMode(mode: ThemeMode) {
        theme.value = mode
    }
}
