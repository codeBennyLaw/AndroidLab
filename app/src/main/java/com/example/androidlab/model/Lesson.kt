package com.example.androidlab.model

enum class Difficulty(val label: String) {
    BEGINNER("入门"),
    INTERMEDIATE("进阶"),
    ADVANCED("挑战"),
}

enum class LessonCategory(val label: String, val colorHex: Long) {
    KOTLIN("Kotlin 入门", 0xFF5B63B7),
    ANDROID("Android 基础", 0xFF2D6CDF),
    VIEWS("XML 与 View", 0xFFAA6532),
    COMPOSE("Jetpack Compose", 0xFF0C8B72),
    ARCHITECTURE("架构与状态", 0xFF7756A8),
    DATA("SQLite 与 Room", 0xFFAA4F65),
    CONCURRENCY("协程基础", 0xFF167A83),
    NETWORK("网络与文件", 0xFF31718A),
    PLATFORM("Android 15 系统能力", 0xFF527B48),
    ENGINEERING("测试与工程化", 0xFF696969),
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
    val estimatedMinutes: Int = 10,
    val codeExample: String? = null,
) {
    val isCore: Boolean get() = id in com.example.androidlab.curriculum.CoreIndex.ids
    val isInteractive: Boolean get() = isCore || demoType != DemoType.CODE_GUIDE
}

enum class DemoType {
    CODE_GUIDE,
    PROJECT_LAB,
    KOTLIN_BASICS,
    LIFECYCLE,
    ANDROID_COMPONENTS,
    COMPOSE_BASICS,
    XML_RECYCLERVIEW,
    XML_COMPOSE_COMPARISON,
    VIEWMODEL_STATEFLOW,
    MVVM_DATA_FLOW,
    ROOM_SQLITE,
    COROUTINE_CANCELLATION,
    EDGE_TO_EDGE,
    NOTIFICATION,
    MATERIAL_MOTION,
    FLOW_COMBINE,
}
