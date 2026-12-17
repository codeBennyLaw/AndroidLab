package com.example.androidlab.home

import com.example.androidlab.data.ThemeMode
import com.example.androidlab.model.Difficulty
import com.example.androidlab.model.Lesson

data class HomeUiState(
    val lessons: List<Lesson> = emptyList(),
    val totalLessonCount: Int = 0,
    val query: String = "",
    val selectedCategory: String? = null,
    val selectedDifficulty: Difficulty? = null,
    val learnedLessonIds: Set<String> = emptySet(),
    val dynamicColor: Boolean = true,
    val interactiveOnly: Boolean = false,
    val unlearnedOnly: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
    val totalCount: Int get() = totalLessonCount
    val learnedCount: Int get() = learnedLessonIds.size
    val progress: Float get() = if (totalCount == 0) 0f else learnedCount.toFloat() / totalCount
}
