package com.example.stitchgrid.domain

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternResizeTest {

    // 3x2: 1 2 3 / 4 5 6, with cells 0 and 5 done.
    private fun base(): Pattern {
        val progress = ProgressBits.create(6)
        ProgressBits.set(progress, 0, true)
        ProgressBits.set(progress, 5, true)
        return Pattern(
            id = 1, name = "T", craftType = CraftType.OTHER, width = 3, height = 2,
            palette = emptyList(), cells = shortArrayOf(1, 2, 3, 4, 5, 6),
            partials = listOf(PartialStitch(2, 1, PartialKind.HALF_SLASH, 0)),
            backstitches = listOf(Backstitch(0, 0, 3, 2, 0), Backstitch(0, 0, 1, 0, 0)),
            progress = progress, createdAt = 5, updatedAt = 5,
        )
    }

    @Test
    fun `anchor offsets`() {
        assertEquals(0, Anchor.START.offset(3, 7))
        assertEquals(2, Anchor.CENTER.offset(3, 7))
        assertEquals(4, Anchor.END.offset(3, 7))
        assertEquals(-1, Anchor.CENTER.offset(4, 3)) // floor of -0.5
        assertEquals(-1, Anchor.END.offset(4, 3))
    }

    @Test
    fun `growing from the top left keeps cells in place`() {
        val r = base().resized(4, 3, Anchor.START, Anchor.START, 9)
        assertArrayEquals(shortArrayOf(1, 2, 3, 0, 4, 5, 6, 0, 0, 0, 0, 0), r.cells)
        assertTrue(ProgressBits.isSet(r.progress, 0))
        assertTrue(ProgressBits.isSet(r.progress, 1 * 4 + 2))
        assertEquals(2, r.doneCount)
        assertEquals(9L, r.updatedAt)
        assertEquals(5L, r.createdAt)
    }

    @Test
    fun `growing from the bottom right moves content`() {
        val r = base().resized(4, 3, Anchor.END, Anchor.END, 9)
        assertEquals(1.toShort(), r.cells[1 * 4 + 1])
        assertEquals(6.toShort(), r.cells[2 * 4 + 3])
        assertEquals(PartialStitch(3, 2, PartialKind.HALF_SLASH, 0), r.partials.single())
        assertEquals(Backstitch(1, 1, 4, 3, 0), r.backstitches.first())
    }

    @Test
    fun `shrinking drops what falls outside, with its progress`() {
        val r = base().resized(2, 1, Anchor.START, Anchor.START, 9)
        assertArrayEquals(shortArrayOf(1, 2), r.cells)
        assertEquals(1, r.doneCount)
        assertTrue(r.partials.isEmpty())
        assertEquals(listOf(Backstitch(0, 0, 1, 0, 0)), r.backstitches)
    }

    @Test
    fun `shrinking with the end anchor keeps the far side`() {
        val r = base().resized(2, 2, Anchor.END, Anchor.START, 9)
        assertArrayEquals(shortArrayOf(2, 3, 5, 6), r.cells)
        assertFalse(ProgressBits.isSet(r.progress, 0))
        assertTrue(ProgressBits.isSet(r.progress, 3))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `size outside the range is rejected`() {
        base().resized(0, 2, Anchor.START, Anchor.START, 9)
    }
}
