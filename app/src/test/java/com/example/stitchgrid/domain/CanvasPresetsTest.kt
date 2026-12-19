package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CanvasPresetsTest {
    @Test
    fun `every preset is a valid size`() {
        assertTrue(CanvasPresets.SIZES.all { PatternRules.parseSize(it.toString()) == it })
    }

    @Test
    fun `presets grow and end at the largest size`() {
        assertEquals(CanvasPresets.SIZES.sorted(), CanvasPresets.SIZES)
        assertEquals(PatternRules.MAX_SIZE, CanvasPresets.SIZES.last())
    }
}
