package com.example.androidlab.curriculum

import org.junit.Assert.*
import org.junit.Test

class LogicSandboxTest {
    @Test fun equivalentPipelinesPassAllFixtures() {
        assertTrue(LogicSandbox.verify("filter >= 60 | map * 2", "passed").all { it.second })
        assertTrue(LogicSandbox.verify("filter > 59 | map + 0 | map * 2", "passed").all { it.second })
        assertFalse(LogicSandbox.verify("filter > 60 | map * 2", "passed").all { it.second })
        assertTrue(LogicSandbox.verify("sorted | distinct", "unique").all { it.second })
    }
    @Test fun traceContainsRealIntermediateValues() {
        val run = LogicSandbox.execute("1,2,3", "filter >= 2 | map * 3")
        assertEquals(listOf(6, 9), run.values)
        assertEquals(3, run.steps.size)
    }
    @Test fun nullableCasesDistinguishAbsentBlankAndNonblank() {
        assertTrue(LogicSandbox.verify("trim | nonBlank | default 同学", "nullable").all { it.second })
        assertFalse(LogicSandbox.verify("default 同学", "nullable").all { it.second })
        assertEquals("Ada", LogicSandbox.executeNullable(" Ada ", "trim | nonBlank | default 同学"))
    }
    @Test fun noReflectionOrUnboundedPrograms() {
        assertTrue(runCatching { LogicSandbox.execute("1", "Runtime.exec") }.isFailure)
        assertTrue(runCatching { LogicSandbox.execute("2147483647", "map + 1") }.isFailure)
    }
}
