package com.example.androidlab.curriculum

import com.example.androidlab.lesson.LessonCatalog
import com.example.androidlab.roadmap.RoadmapStage
import com.example.androidlab.roadmap.RoadmapTopic

object CoreRoadmap {
    private val titles = linkedMapOf("language" to "从零起步：Kotlin 与可测试逻辑", "ui" to "界面、布局与渲染", "architecture" to "状态、导航与恢复",
        "async" to "协程、Flow 与并发", "data" to "SQL、Room 与事务", "network" to "离线与故障恢复",
        "platform" to "真机系统能力", "engineering" to "规格与工程验收")
    val stages: List<RoadmapStage> by lazy {
        titles.entries.mapIndexed { index, (id, title) ->
            val topics = CoreIndex.stageById.filterValues { it == id }.keys.map { lessonId ->
                RoadmapTopic(lessonId, LessonCatalog.all.first { it.id == lessonId }.title, lessonId)
            }
            RoadmapStage(id, title, "完成本阶段课程的讲解、手操和验收，再进入综合闯关。",
                if (index == 0) emptyList() else listOf(titles.keys.elementAt(index - 1)),
                topics, "https://developer.android.com/courses/android-basics-compose/course")
        }
    }
    fun capstoneLessonIds(stage: String): List<String> = CoreIndex.stageById.filterValues { it == stage }.keys.take(4)
}
