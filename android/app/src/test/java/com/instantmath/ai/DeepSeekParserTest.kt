package com.instantmath.ai

import org.junit.Assert.assertEquals
import org.junit.Test

class DeepSeekParserTest {
    @Test
    fun parse_json_candidates() {
        val content = """{"candidates":["a","b","c"]}"""
        assertEquals(listOf("a", "b", "c"), DeepSeekParser.parseCandidates(content))
    }

    @Test
    fun parse_embedded_json_candidates() {
        val content = """Sure: {"candidates":["a","b","c"]} thanks"""
        assertEquals(listOf("a", "b", "c"), DeepSeekParser.parseCandidates(content))
    }

    @Test
    fun parse_lines_fallback() {
        val content = "a\nb\nc\nd"
        assertEquals(listOf("a", "b", "c"), DeepSeekParser.parseCandidates(content))
    }
}

