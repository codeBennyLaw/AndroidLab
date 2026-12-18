package com.example.androidlab.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.androidlab.data.LearningRepository
import com.example.androidlab.data.ThemeMode
import com.example.androidlab.data.AppSnapshot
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
    initialSnapshot: AppSnapshot? = null,
    trainingDao: com.example.androidlab.data.local.TrainingDao? = null,
) : ViewModel() {
    private val exercises = com.example.androidlab.lesson.TrainingCatalog.byLesson.mapValues { (_, questions) -> questions.map { it.id }.toSet() }
    private val trainingSolved = (trainingDao?.observeAll() ?: kotlinx.coroutines.flow.flowOf(emptyList())).map { rows ->
        rows.count { it.solved && exercises[it.lessonId]?.contains(it.exerciseId) == true }
    }.distinctUntilChanged()
    private val query = savedState.getStateFlow("query", "")
    val queryInput: StateFlow<String> = query
    private val selectedCategory = savedState.getStateFlow<String?>("category", null)
    private val selectedDifficulty = savedState.getStateFlow<Difficulty?>("difficulty", null)
    private val interactiveOnly = savedState.getStateFlow("interactiveOnly", false)
    private val unlearnedOnly = savedState.getStateFlow("unlearnedOnly", false)
    private val catalogIds = LessonCatalog.all.map { it.id }.toSet()
    private val searchIndex = LessonCatalog.all.associate { lesson ->
        lesson.id to "${lesson.title} ${lesson.summary} ${lesson.technologies.joinToString(" ")}".lowercase()
    }

    private val initialLearned = initialSnapshot?.progress.orEmpty().filter { (id, completed) -> completed && id in catalogIds }.keys.toSet()
    val learnedLessonIds: StateFlow<Set<String>> = repository.progress.map { progress ->
        progress.filter { (id, completed) -> completed && id in catalogIds }.keys.toSet()
    }.distinctUntilChanged().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialLearned)

    private data class Filters(val query: String, val category: String?, val difficulty: Difficulty?, val interactive: Boolean, val unlearned: Boolean)
    private val filters = combine(query, selectedCategory, selectedDifficulty, interactiveOnly, unlearnedOnly, ::Filters)
    private val filterProgress = combine(unlearnedOnly, learnedLessonIds) { enabled, ids -> if (enabled) ids else emptySet() }.distinctUntilChanged()
    private val initialFilters = Filters(query.value, selectedCategory.value, selectedDifficulty.value, interactiveOnly.value, unlearnedOnly.value)
    private fun filteredLessons(filter: Filters, learned: Set<String>): List<com.example.androidlab.model.Lesson> {
        val normalized = filter.query.trim().lowercase()
        return LessonCatalog.all.filter { lesson ->
            (normalized.isBlank() || searchIndex.getValue(lesson.id).contains(normalized)) &&
                (filter.category == null || lesson.category.label == filter.category) &&
                (filter.difficulty == null || lesson.difficulty == filter.difficulty) &&
                (!filter.interactive || lesson.isInteractive) && (!filter.unlearned || lesson.id !in learned)
        }
    }
    private val results = combine(filters, filterProgress) { filter, learned -> filter to filteredLessons(filter, learned) }.flowOn(computationDispatcher)

    val uiState: StateFlow<HomeUiState> = combine(results, learnedLessonIds, repository.themeMode, repository.dynamicColor, trainingSolved) { (filter, lessons), learned, theme, dynamic, solved ->
        HomeUiState(lessons = lessons, totalLessonCount = LessonCatalog.all.size, query = filter.query,
            selectedCategory = filter.category, selectedDifficulty = filter.difficulty, learnedLessonIds = learned,
            trainingSolved = solved, themeMode = theme, dynamicColor = dynamic, interactiveOnly = filter.interactive, unlearnedOnly = filter.unlearned)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000),
        HomeUiState(lessons = filteredLessons(initialFilters, initialLearned), totalLessonCount = LessonCatalog.all.size, learnedLessonIds = initialLearned,
            query = initialFilters.query, selectedCategory = initialFilters.category, selectedDifficulty = initialFilters.difficulty,
            interactiveOnly = initialFilters.interactive, unlearnedOnly = initialFilters.unlearned,
            themeMode = initialSnapshot?.themeMode ?: ThemeMode.SYSTEM, dynamicColor = initialSnapshot?.dynamicColor ?: true))

    fun setInteractiveOnly(enabled: Boolean) { savedState["interactiveOnly"] = enabled }
    fun setUnlearnedOnly(enabled: Boolean) { savedState["unlearnedOnly"] = enabled }
    fun setDynamicColor(enabled: Boolean) { viewModelScope.launch { repository.setDynamicColor(enabled) } }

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
