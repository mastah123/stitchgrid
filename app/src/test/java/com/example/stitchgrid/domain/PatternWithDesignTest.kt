package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternWithDesignTest {

    private val red = PaletteColor(0xFFFF0000.toInt(), "A")

    private fun base(): Pattern {
        val progress = ProgressBits.create(6)
        ProgressBits.set(progress, 0, true)
        ProgressBits.set(progress, 1, true)
        return Pattern(
            id = 1,
            name = "Test",
            craftType = CraftType.OTHER,
            width = 3,
            height = 2,
            palette = emptyList(),
            cells = shortArrayOf(1, 1, 0, 0, 0, 0),
            partials = emptyList(),
            backstitches = emptyList(),
            progress = progress,
            createdAt = 10,
            updatedAt = 10,
        )
    }

    @Test
    fun `keeps progress on cells that still have a stitch and clears the rest`() {
        val updated = base().withDesign(listOf(red), shortArrayOf(1, 0, 0, 0, 0, 0), emptyList(), emptyList(), 99)

        assertTrue(ProgressBits.isSet(updated.progress, 0))
        assertFalse(ProgressBits.isSet(updated.progress, 1))
        assertEquals(1, updated.doneCount)
    }

    @Test
    fun `a cell with only a partial stitch keeps its progress`() {
        val partial = PartialStitch(1, 0, PartialKind.HALF_SLASH, 0)
        val updated = base().withDesign(listOf(red), ShortArray(6), listOf(partial), emptyList(), 99)

        assertTrue(ProgressBits.isSet(updated.progress, 1))
        assertFalse(ProgressBits.isSet(updated.progress, 0))
    }

    @Test
    fun `replaces the design and keeps identity and creation time`() {
        val updated = base().withDesign(listOf(red), shortArrayOf(1, 1, 1, 0, 0, 0), emptyList(), emptyList(), 99)

        assertEquals(listOf(red), updated.palette)
        assertEquals(3, updated.stitchCount)
        assertEquals(99L, updated.updatedAt)
        assertEquals(10L, updated.createdAt)
        assertEquals(1L, updated.id)
        assertEquals("Test", updated.name)
    }

    @Test
    fun `leaves the original pattern untouched`() {
        val original = base()
        original.withDesign(listOf(red), ShortArray(6), emptyList(), emptyList(), 99)

        assertEquals(2, original.doneCount)
        assertEquals(2, original.stitchCount)
    }
}
