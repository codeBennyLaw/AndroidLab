package com.example.androidlab.model

enum class Difficulty(val label: String) {
    BEGINNER("入门"),
    INTERMEDIATE("进阶"),
}

enum class LessonCategory(val label: String, val colorHex: Long) {
    BASICS("Kotlin 与基础", 0xFF2D6CDF),
    UI("Compose 与 XML", 0xFF0C9B72),
}

data class Lesson(
    val id: String,
    val title: String,
    val category: LessonCategory,
    val technologies: List<String>,
    val difficulty: Difficulty,
    val summary: String,
    val objective: String,
    val prerequisites: String,
    val apis: List<String>,
    val steps: List<String>,
    val codeNotes: List<String>,
    val faq: List<Pair<String, String>>,
    val exercises: List<String>,
    val sourceHint: String,
    val demoType: DemoType,
)

enum class DemoType {
    LIFECYCLE,
    COMPOSE_BASICS,
    XML_RECYCLERVIEW,
    XML_COMPOSE_COMPARISON,
}
