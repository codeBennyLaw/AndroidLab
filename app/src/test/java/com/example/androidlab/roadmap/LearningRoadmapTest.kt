package com.example.androidlab.roadmap

import com.example.androidlab.lesson.LessonCatalog
import org.junit.Assert.*
import org.junit.Test

class LearningRoadmapTest {
    @Test fun everyLessonAppearsOnceAndPrerequisitesAlwaysPointToEarlierStages() {
        val stages = LearningRoadmap.stages
        assertEquals(stages.size, stages.map { it.id }.distinct().size)
        val topics = LearningRoadmap.topics
        assertEquals(topics.size, topics.map { it.id }.distinct().size)
        assertEquals(LessonCatalog.all.map { it.id }.sorted(), topics.mapNotNull { it.lessonId }.sorted())
        stages.forEachIndexed { index, stage ->
            val earlierStages = stages.take(index).map { it.id }.toSet()
            assertTrue("Invalid prerequisite in ${stage.id}", earlierStages.containsAll(stage.prerequisites))
            assertTrue(stage.topics.isNotEmpty())
            stage.topics.filter { it.lessonId == null }.forEach {
                assertTrue(it.scope.isNotBlank())
                assertTrue(it.checkpoint.isNotBlank())
                assertNull(LearningRoadmap.lessonFor(it))
            }
        }
    }

    @Test fun recommendationsFollowTheRouteWithoutOfferingMissingCourses() {
        assertEquals("studio-first-app", LearningRoadmap.nextLesson(emptySet())?.id)
        assertEquals("android-resources-manifest", LearningRoadmap.nextLesson(setOf("studio-first-app"))?.id)
        assertEquals("kotlin-basics", LearningRoadmap.nextLesson(setOf("studio-first-app", "android-resources-manifest"))?.id)
        assertNull(LearningRoadmap.nextLesson(LessonCatalog.all.map { it.id }.toSet()))
        assertEquals("data", LearningRoadmap.stageFor("room-sqlite")?.id)
        assertNull(LearningRoadmap.stageFor("unknown"))
    }
}
