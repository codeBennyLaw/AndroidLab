package com.example.androidlab.lesson

import org.junit.Assert.*
import org.junit.Test

class CodeTokenizerTest {
    @Test fun kotlinDecrementAndSqlLineCommentsUseTheirOwnSyntax() {
        val kotlin = "count-- // decreased"
        assertEquals(listOf("// decreased"), tokenizeCode(kotlin).filter { it.kind == CodeKind.COMMENT }.map { kotlin.substring(it.start, it.end) })
        val sql = "SELECT id -- stable key\nFROM courses"
        assertEquals(listOf("-- stable key"), tokenizeCode(sql).filter { it.kind == CodeKind.COMMENT }.map { sql.substring(it.start, it.end) })
    }

    @Test fun commentMarkersInsideStringsAreNotTokenizedAsComments() {
        val code = "val url = \"https://example.org\" // actual comment\nval count = 42"
        val tokens = tokenizeCode(code)
        val strings = tokens.filter { it.kind == CodeKind.STRING }.map { code.substring(it.start, it.end) }
        assertEquals(listOf("\"https://example.org\""), strings)
        assertEquals(listOf("// actual comment"), tokens.filter { it.kind == CodeKind.COMMENT }.map { code.substring(it.start, it.end) })
        assertEquals("42", tokens.single { it.kind == CodeKind.NUMBER }.let { code.substring(it.start, it.end) })
        assertTrue(tokens.zipWithNext().all { (a, b) -> a.end <= b.start })
    }
}
