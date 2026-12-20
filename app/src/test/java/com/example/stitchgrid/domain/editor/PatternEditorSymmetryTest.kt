package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternEditorSymmetryTest {
    private fun editor(size: Int = 6): PatternEditor {
        val e = PatternEditor(Pattern.empty("T", CraftType.OTHER, size, size, now = 0))
        e.addColor(0xFFFF0000.toInt(), null, null, null)
        return e
    }

    private fun PatternEditor.filled() = cells.indices.filter { cells[it] != 0.toShort() }.toSet()

    @Test
    fun `circle tool fills a round area with one undo step`() {
        val e = editor(9)
        e.beginStroke(Tool.CIRCLE, 4, 4, 0, MirrorMode.NONE, filled = true)
        e.continueStroke(4, 7)
        assertTrue(e.endStroke())
        assertTrue(e.cells[4 * 9 + 4] != 0.toShort())
        assertEquals(0.toShort(), e.cells[0])
        assertTrue(e.undo())
        assertTrue(e.filled().isEmpty())
    }

    @Test
    fun `ellipse tool draws inside its box`() {
        val e = editor(9)
        e.beginStroke(Tool.ELLIPSE, 1, 1, 0, MirrorMode.NONE, filled = false)
        e.continueStroke(7, 4)
        e.endStroke()
        assertTrue(e.filled().all { it % 9 in 1..7 && it / 9 in 1..4 })
        assertTrue(e.filled().isNotEmpty())
    }

    @Test
    fun `diagonal mirror paints the transposed cell`() {
        val e = editor()
        e.beginStroke(Tool.PENCIL, 1, 3, 0, MirrorMode.DIAGONAL, filled = false)
        e.endStroke()
        assertEquals(setOf(3 * 6 + 1, 1 * 6 + 3), e.filled())
    }

    @Test
    fun `tiles repeat a stroke`() {
        val e = editor()
        e.beginStroke(Tool.PENCIL, 1, 1, 0, MirrorMode.NONE, filled = false, tiles = 2)
        e.endStroke()
        assertEquals(setOf(1 * 6 + 1, 1 * 6 + 4, 4 * 6 + 1, 4 * 6 + 4), e.filled())
        e.undo()
        assertTrue(e.filled().isEmpty())
    }

    @Test
    fun `diagonal backstitch is transposed`() {
        val e = editor()
        e.beginBackstitch(1, 2, 0, MirrorMode.DIAGONAL)
        e.continueBackstitch(4, 2)
        e.endStroke()
        assertEquals(2, e.backstitches.size)
    }
}
