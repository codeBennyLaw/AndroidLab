package com.example.androidlab.lesson

import com.example.androidlab.model.DemoType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonCatalogTest {
    @Test
    fun curriculumHasUniqueIdsAndCompleteBeginnerFriendlyLessonGuides() {
        val lessons = LessonCatalog.all

        assertEquals(90, lessons.size)
        assertEquals(lessons.size, lessons.map { it.id }.distinct().size)
        assertEquals(54, lessons.count { it.isCore })
        assertTrue(lessons.filter { it.isCore }.all { it.isInteractive })
        assertEquals(67, lessons.count { it.demoType == DemoType.CODE_GUIDE })

        lessons.forEach { lesson ->
            assertTrue(lesson.objective.isNotBlank())
            assertTrue(lesson.prerequisites.isNotBlank())
            assertTrue(lesson.steps.isNotEmpty())
            assertTrue(lesson.codeNotes.isNotEmpty())
            assertTrue(lesson.faq.isNotEmpty())
            assertTrue(lesson.exercises.isNotEmpty())
            assertTrue(lesson.estimatedMinutes > 0)
        }
    }
}
