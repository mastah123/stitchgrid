package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrushTest {

    @Test
    fun `size one is the point itself`() {
        val points = listOf(GridPoint(2, 3))
        assertEquals(points, Brush.expand(points, 1))
    }

    @Test
    fun `size three is centered`() {
        val cells = Brush.expand(listOf(GridPoint(2, 2)), 3).toSet()
        assertEquals(9, cells.size)
        assertTrue(GridPoint(1, 1) in cells)
        assertTrue(GridPoint(3, 3) in cells)
    }

    @Test
    fun `size two reaches right and down`() {
        val cells = Brush.expand(listOf(GridPoint(2, 2)), 2).toSet()
        assertEquals(setOf(GridPoint(2, 2), GridPoint(3, 2), GridPoint(2, 3), GridPoint(3, 3)), cells)
    }

    @Test
    fun `overlapping points give each cell once`() {
        val cells = Brush.expand(listOf(GridPoint(1, 1), GridPoint(2, 1)), 2)
        assertEquals(6, cells.size)
        assertEquals(cells.toSet().size, cells.size)
    }

    @Test
    fun `sizes are kept in range`() {
        assertEquals(1, Brush.clamp(0))
        assertEquals(3, Brush.clamp(9))
        assertEquals(9, Brush.expand(listOf(GridPoint(5, 5)), 99).size)
    }

    private fun editor(): PatternEditor {
        val editor = PatternEditor(Pattern.empty("T", CraftType.OTHER, 5, 5, now = 0))
        editor.addColor(0xFFFF0000.toInt(), null, null, null)
        return editor
    }

    @Test
    fun `pencil with a 3x3 brush paints nine cells and undoes in one step`() {
        val e = editor()
        assertTrue(e.beginStroke(Tool.PENCIL, 2, 2, 0, MirrorMode.NONE, false, brush = 3))
        assertTrue(e.endStroke())
        assertEquals(9, e.cells.count { it.toInt() == 1 })
        assertTrue(e.undo())
        assertEquals(0, e.cells.count { it.toInt() != 0 })
    }

    @Test
    fun `a brush at the corner only paints cells inside the grid`() {
        val e = editor()
        e.beginStroke(Tool.PENCIL, 0, 0, 0, MirrorMode.NONE, false, brush = 3)
        e.endStroke()
        assertEquals(4, e.cells.count { it.toInt() == 1 })
    }

    @Test
    fun `eraser with a 2x2 brush clears four cells`() {
        val e = editor()
        e.beginStroke(Tool.RECTANGLE, 0, 0, 0, MirrorMode.NONE, true)
        e.continueStroke(4, 4)
        e.endStroke()
        e.beginStroke(Tool.ERASER, 1, 1, 0, MirrorMode.NONE, false, brush = 2)
        e.endStroke()
        assertEquals(25 - 4, e.cells.count { it.toInt() == 1 })
        assertEquals(0, e.cells[1 * 5 + 1].toInt())
        assertEquals(0, e.cells[2 * 5 + 2].toInt())
    }

    @Test
    fun `a dragged stroke with a brush covers the path`() {
        val e = editor()
        e.beginStroke(Tool.PENCIL, 0, 1, 0, MirrorMode.NONE, false, brush = 3)
        e.continueStroke(4, 1)
        e.endStroke()
        // Rows 0 to 2 are all painted.
        assertEquals(15, e.cells.count { it.toInt() == 1 })
    }

    @Test
    fun `shapes ignore the brush size`() {
        val e = editor()
        e.beginStroke(Tool.LINE, 0, 0, 0, MirrorMode.NONE, false, brush = 3)
        e.continueStroke(4, 0)
        e.endStroke()
        assertEquals(5, e.cells.count { it.toInt() == 1 })
    }
}
