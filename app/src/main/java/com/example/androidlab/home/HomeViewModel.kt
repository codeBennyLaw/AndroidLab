package com.example.androidlab.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidlab.data.LearningRepository
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.model.Difficulty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: LearningRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<String?>(null)
    private val selectedDifficulty = MutableStateFlow<Difficulty?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        query,
        selectedCategory,
        selectedDifficulty,
        repository.progress,
        repository.themeMode,
    ) { currentQuery, category, difficulty, progress, themeMode ->
        val normalizedQuery = currentQuery.trim().lowercase()
        val filtered = LessonCatalog.all.filter { lesson ->
            val matchesQuery = normalizedQuery.isBlank() || listOf(
                lesson.title,
                lesson.summary,
                lesson.technologies.joinToString(" "),
            ).joinToString(" ").lowercase().contains(normalizedQuery)
            val matchesCategory = category == null || lesson.category.label == category
            val matchesDifficulty = difficulty == null || lesson.difficulty == difficulty
            matchesQuery && matchesCategory && matchesDifficulty
        }
        HomeUiState(
            lessons = filtered,
            totalLessonCount = LessonCatalog.all.size,
            query = currentQuery,
            selectedCategory = category,
            selectedDifficulty = difficulty,
            learnedLessonIds = progress.filterValues { it }.keys,
            themeMode = themeMode,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun setCategory(category: String?) {
        selectedCategory.value = category
    }

    fun setDifficulty(difficulty: Difficulty?) {
        selectedDifficulty.value = difficulty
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
