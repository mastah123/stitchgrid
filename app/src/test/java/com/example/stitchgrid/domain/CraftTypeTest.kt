package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CraftTypeTest {

    @Test
    fun `known names map to their craft`() {
        assertEquals(CraftType.BEADING, CraftType.fromName("BEADING"))
    }

    @Test
    fun `unknown names fall back to other`() {
        assertEquals(CraftType.OTHER, CraftType.fromName("WEAVING"))
        assertEquals(CraftType.OTHER, CraftType.fromName(""))
    }

    @Test
    fun `default sizes are inside the allowed range`() {
        CraftType.entries.forEach {
            assertTrue(it.defaultWidth in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE)
            assertTrue(it.defaultHeight in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE)
        }
    }
}
