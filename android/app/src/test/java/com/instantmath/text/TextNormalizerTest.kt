package com.instantmath.text

import org.junit.Assert.assertEquals
import org.junit.Test

class TextNormalizerTest {
    @Test
    fun normalize_fullwidth_and_operators() {
        assertEquals("Ax=0, Bx=0", TextNormalizer.normalize("Ax＝0，　Bx＝0"))
        assertEquals("x<=y", TextNormalizer.normalize("x≤y"))
        assertEquals("x>=y", TextNormalizer.normalize("x≥y"))
        assertEquals("x!=y", TextNormalizer.normalize("x≠y"))
    }
}

