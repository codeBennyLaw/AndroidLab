package com.example.androidlab.curriculum

import java.io.File
import org.junit.Assert.*
import org.junit.Test
import com.example.androidlab.lesson.LessonCatalog

class CurriculumQualityTest {
    private val assets = File("src/main/assets/curriculum")
    private fun lessons(): List<DeepLesson> = assets.walkTopDown().filter { it.extension == "json" }
        .map { Curriculum.json.decodeFromString<DeepLesson>(it.readText()) }.toList()

    @Test fun everyCoreLessonHasACompleteLoopAndNoStaleSourceAnchor() {
        val lessons = lessons()
        assertEquals(54, lessons.size)
        assertEquals(CoreIndex.ids, lessons.map { it.id }.toSet())
        assertTrue(LessonCatalog.all.map { it.id }.containsAll(CoreIndex.ids))
        val kinds = mutableSetOf<String>()
        lessons.forEach { lesson ->
            assertTrue(lesson.id, lesson.why.length >= 40 && lesson.consequence.length >= 30)
            assertEquals(4, lesson.mechanism.size)
            assertTrue(lesson.wrong != lesson.right)
            assertTrue(lesson.code.size in 1..40)
            assertTrue(lesson.challenges.size in 3..5)
            assertEquals(CoreIndex.questionIds(lesson.id), lesson.challenges.map { it.id }.toSet())
            assertTrue(lesson.debugging.size >= 2 && lesson.takeaway.isNotEmpty())
            val anchor = lesson.source
            val source = File("src/main/java/com/example/androidlab/${anchor.filePath}").readLines()
            assertTrue(lesson.id, lesson.code.size >= 15 || lesson.code.size == source.size)
            assertTrue(lesson.id, anchor.startLine >= 1 && anchor.endLine <= source.size)
            val slice = source.subList(anchor.startLine-1, anchor.endLine)
            assertTrue(lesson.id, slice.any { anchor.symbolName in it })
            assertEquals("${lesson.id}: stale code slice", slice, lesson.code)
            anchor.annotations.keys.forEach { assertTrue(it in anchor.startLine..anchor.endLine) }
            lesson.annotations.keys.forEach { assertTrue(it in 1..lesson.code.size) }
            lesson.challenges.forEach { challenge ->
                kinds += challenge.kind
                assertTrue(challenge.explanation.isNotBlank())
                if (challenge.kind in setOf("trace", "assembly")) {
                    val indices = challenge.answer.split(',').map(String::toInt)
                    assertEquals(challenge.options.indices.toSet(), indices.toSet())
                    assertEquals(indices.size, indices.distinct().size)
                }
                if (challenge.spec in setOf("passed", "unique", "nullable"))
                    assertTrue(lesson.id, LogicSandbox.verify(challenge.answer, challenge.spec).all { it.second })
            }
        }
        assertEquals(setOf("bug","trace","assembly","decision","spec"), kinds)
    }

    @Test fun allEightStagesHaveIndependentCrossLessonCapstones() {
        assertEquals(8, CoreRoadmap.stages.size)
        assertEquals(CoreIndex.ids, CoreRoadmap.stages.flatMap { it.topics }.mapNotNull { it.lessonId }.toSet())
        CoreRoadmap.stages.forEach { assertEquals(4, CoreRoadmap.capstoneLessonIds(it.id).size) }
    }
}
