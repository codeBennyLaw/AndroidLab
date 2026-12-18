package com.example.androidlab.lesson

import org.junit.Assert.*
import org.junit.Test

class TrainingCatalogTest {
    @Test fun authoredExercisesBelongToExistingLessonsAndAcceptTheirOwnAnswers() {
        assertEquals(32, TrainingCatalog.byLesson.size)
        assertEquals(64, TrainingCatalog.byLesson.values.sumOf { it.size })
        assertFalse(TrainingCatalog.byLesson.getValue("kotlin-basics")[1].check("f ilter"))
        val ids = LessonCatalog.all.map { it.id }.toSet()
        TrainingCatalog.byLesson.forEach { (lesson, questions) ->
            assertTrue(lesson in ids)
            assertEquals(questions.size, questions.map { it.id }.distinct().size)
            questions.forEach { question ->
                assertFalse(question.check(""))
                assertFalse(question.check("任意无关代码"))
                assertTrue(question.explanation.isNotBlank())
                question.accepted.forEach { assertTrue(question.check(" $it\n")) }
                if (question.options.isNotEmpty()) assertTrue(question.accepted.all { it.toInt() in question.options.indices })
            }
        }
    }

    @Test fun offlineFailuresKeepExistingBodyButNeverInventACache() {
        assertNull(OfflineCache().receive(0).body)
        assertTrue(OfflineCache().receive(304).message.contains("没有"))
        val cached = OfflineCache().receive(200, "课程 A")
        listOf(0, 401, 500, 304).forEach { assertEquals("课程 A", cached.receive(it).body) }
        assertTrue(cached.receive(500).message.contains("过期"))
        assertTrue(cached.receive(401).message.contains("登录"))
    }
}
