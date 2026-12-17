package com.example.androidlab.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.androidlab.data.LearningRepository
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.model.Difficulty
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn

class HomeViewModel(
    private val repository: LearningRepository,
    private val savedState: SavedStateHandle,
    computationDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private val query = savedState.getStateFlow("query", "")
    private val selectedCategory = savedState.getStateFlow<String?>("category", null)
    private val selectedDifficulty = savedState.getStateFlow<Difficulty?>("difficulty", null)
    private val catalogIds = LessonCatalog.all.map { it.id }.toSet()
    private val searchIndex = LessonCatalog.all.associate { lesson ->
        lesson.id to "${lesson.title} ${lesson.summary} ${lesson.technologies.joinToString(" ")}".lowercase()
    }

    private data class Filters(val query: String, val category: String?, val difficulty: Difficulty?)
    private val filters = combine(query, selectedCategory, selectedDifficulty, ::Filters)
    private val results = filters.map { filter ->
        val normalizedQuery = filter.query.trim().lowercase()
        val filtered = LessonCatalog.all.filter { lesson ->
            val matchesQuery = normalizedQuery.isBlank() || searchIndex.getValue(lesson.id).contains(normalizedQuery)
            val matchesCategory = filter.category == null || lesson.category.label == filter.category
            val matchesDifficulty = filter.difficulty == null || lesson.difficulty == filter.difficulty
            matchesQuery && matchesCategory && matchesDifficulty
        }
        filter to filtered
    }.flowOn(computationDispatcher)

    val learnedLessonIds: StateFlow<Set<String>> = repository.progress.map { progress ->
        progress.filter { (id, completed) -> completed && id in catalogIds }.keys.toSet()
    }.distinctUntilChanged().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val uiState: StateFlow<HomeUiState> = combine(results, learnedLessonIds, repository.themeMode) { (filter, filtered), learned, themeMode ->
        HomeUiState(
            lessons = filtered,
            totalLessonCount = LessonCatalog.all.size,
            query = filter.query,
            selectedCategory = filter.category,
            selectedDifficulty = filter.difficulty,
            learnedLessonIds = learned,
            themeMode = themeMode,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000),
        HomeUiState(lessons = LessonCatalog.all, totalLessonCount = LessonCatalog.all.size))

    fun setQuery(value: String) {
        savedState["query"] = value
    }

    fun setCategory(category: String?) {
        savedState["category"] = category
    }

    fun setDifficulty(difficulty: Difficulty?) {
        savedState["difficulty"] = difficulty
    }

    fun toggleLearned(lessonId: String, isLearned: Boolean) {
        viewModelScope.launch {
            repository.setLessonCompleted(lessonId, !isLearned)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun clearLifecycleLogs() {
        viewModelScope.launch {
            repository.clearLifecycleEvents()
        }
    }

    fun addLabNote(text: String) {
        val note = text.trim()
        if (note.isEmpty()) return
        viewModelScope.launch {
            repository.addLabNote(note)
        }
    }

    fun deleteLabNote(id: Long) {
        viewModelScope.launch {
            repository.deleteLabNote(id)
        }
    }
}
