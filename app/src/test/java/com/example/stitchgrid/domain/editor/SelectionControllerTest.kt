package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.Pattern
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SelectionControllerTest {

    private val palette = listOf(PaletteColor(0xFFFF0000.toInt(), "A"), PaletteColor(0xFF00FF00.toInt(), "B"))

    private fun editor(cells: ShortArray, w: Int = 4, h: Int = 3): PatternEditor {
        val p = Pattern.empty("T", CraftType.OTHER, w, h, 0).withDesign(palette, cells, emptyList(), emptyList(), 0)
        return PatternEditor(p)
    }

    private val start = shortArrayOf(1, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)

    @Test
    fun `dragging builds a normalized selection`() {
        val c = SelectionController(editor(start))
        c.begin(2, 2)
        assertTrue(c.drag(0, 1))
        assertFalse(c.drag(0, 1))
        c.end()
        assertEquals(Selection(0, 1, 2, 2), c.selection)
    }

    @Test
    fun `actions need a selection`() {
        val c = SelectionController(editor(start))
        assertEquals(SelectionResult.NO_SELECTION, c.copy())
        assertEquals(SelectionResult.NO_SELECTION, c.delete())
        assertEquals(SelectionResult.NO_SELECTION, c.move(1, 0))
        assertEquals(SelectionResult.NO_CLIPBOARD, c.paste())
    }

    @Test
    fun `cut then paste elsewhere and undo`() {
        val e = editor(start)
        val c = SelectionController(e)
        c.begin(0, 0)
        c.drag(1, 0)
        assertEquals(SelectionResult.DONE, c.cut())
        assertTrue(e.cells.all { it.toInt() == 0 })

        c.begin(2, 2)
        c.end()
        assertEquals(SelectionResult.DONE, c.paste())
        // 2-wide block at x=2 would overflow a 4-wide grid by 0, so it fits at x=2.
        assertEquals(1.toShort(), e.cells[2 * 4 + 2])
        assertEquals(2.toShort(), e.cells[2 * 4 + 3])
        assertEquals(Selection(2, 2, 3, 2), c.selection)

        assertTrue(e.undo())
        assertTrue(e.cells.all { it.toInt() == 0 })
        assertTrue(e.undo())
        assertArrayEquals(start, e.cells)
    }

    @Test
    fun `move is one undo step and moves the selection`() {
        val e = editor(start)
        val c = SelectionController(e)
        c.selectAll()
        c.begin(0, 0)
        c.drag(1, 0)
        assertEquals(SelectionResult.DONE, c.move(0, 1))
        assertEquals(1.toShort(), e.cells[4])
        assertEquals(Selection(0, 1, 1, 1), c.selection)
        assertEquals(SelectionResult.NOTHING_CHANGED, SelectionController(e).also { it.begin(3, 2) }.move(1, 0))
        e.undo()
        assertArrayEquals(start, e.cells)
    }

    @Test
    fun `clipboard survives into a new controller`() {
        val c = SelectionController(editor(start))
        c.begin(0, 0)
        c.copy()
        val next = SelectionController(editor(ShortArray(12)), c.clipboard)
        assertTrue(next.hasClipboard)
        assertNull(next.selection)
    }
}
