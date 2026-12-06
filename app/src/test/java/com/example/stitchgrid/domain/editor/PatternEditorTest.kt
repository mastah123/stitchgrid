package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.SymbolPool
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternEditorTest {

    private val red = 0xFFFF0000.toInt()
    private val green = 0xFF00FF00.toInt()
    private val blue = 0xFF0000FF.toInt()

    /** A 5 by 5 editor with one red color (index 0). Cell (x, y) is at index y * 5 + x. */
    private fun editorWithRed(): PatternEditor {
        val editor = PatternEditor(Pattern.empty("Test", CraftType.OTHER, 5, 5, now = 0))
        assertEquals(0, editor.addColor(red, null, null, null))
        return editor
    }

    private fun PatternEditor.draw(
        tool: Tool,
        x: Int,
        y: Int,
        colorIndex: Int = 0,
        mirror: MirrorMode = MirrorMode.NONE,
        filled: Boolean = false,
    ): Boolean = beginStroke(tool, x, y, colorIndex, mirror, filled)

    @Test
    fun `pencil paints a cell and the stroke becomes an undo step`() {
        val editor = editorWithRed()

        assertTrue(editor.draw(Tool.PENCIL, 1, 1))
        assertEquals(1, editor.cells[6].toInt())
        assertTrue(editor.endStroke())
        assertTrue(editor.canUndo)
    }

    @Test
    fun `dragging the pencil fills the gap between events`() {
        val editor = editorWithRed()

        editor.draw(Tool.PENCIL, 0, 0)
        editor.continueStroke(4, 0)
        editor.endStroke()

        for (x in 0..4) assertEquals(1, editor.cells[x].toInt())
    }

    @Test
    fun `undo and redo restore the cells`() {
        val editor = editorWithRed()
        editor.draw(Tool.PENCIL, 2, 2)
        editor.endStroke()

        assertTrue(editor.undo())
        assertEquals(0, editor.cells[12].toInt())
        assertTrue(editor.redo())
        assertEquals(1, editor.cells[12].toInt())
        assertFalse(editor.redo())
    }

    @Test
    fun `undo with nothing to undo returns false`() {
        assertFalse(editorWithRed().undo())
    }

    @Test
    fun `eraser clears a painted cell`() {
        val editor = editorWithRed()
        editor.draw(Tool.PENCIL, 3, 3)
        editor.endStroke()

        editor.draw(Tool.ERASER, 3, 3, colorIndex = -1)
        editor.endStroke()

        assertEquals(0, editor.cells[18].toInt())
    }

    @Test
    fun `an erase that changes nothing is not an undo step`() {
        val editor = editorWithRed()

        assertTrue(editor.draw(Tool.ERASER, 0, 0, colorIndex = -1))
        assertFalse(editor.endStroke())
        assertFalse(editor.canUndo)
    }

    @Test
    fun `painting the same color again is not an undo step`() {
        val editor = editorWithRed()
        editor.draw(Tool.PENCIL, 1, 1)
        editor.endStroke()

        editor.draw(Tool.PENCIL, 1, 1)
        assertFalse(editor.endStroke())

        assertTrue(editor.undo())
        assertFalse(editor.undo())
    }

    @Test
    fun `fill covers the whole empty grid`() {
        val editor = editorWithRed()

        editor.draw(Tool.FILL, 2, 2)
        editor.endStroke()

        assertTrue(editor.cells.all { it.toInt() == 1 })
    }

    @Test
    fun `fill stays inside a closed outline`() {
        val editor = editorWithRed()
        editor.addColor(green, null, null, null)
        editor.draw(Tool.RECTANGLE, 1, 1, colorIndex = 1)
        editor.continueStroke(3, 3)
        editor.endStroke()

        editor.draw(Tool.FILL, 2, 2, colorIndex = 0)
        editor.endStroke()

        assertEquals(1, editor.cells[12].toInt())
        assertEquals(2, editor.cells[6].toInt())
        assertEquals(0, editor.cells[0].toInt())
    }

    @Test
    fun `line preview is replaced as the end point moves`() {
        val editor = editorWithRed()

        editor.draw(Tool.LINE, 0, 0)
        editor.continueStroke(4, 0)
        editor.continueStroke(0, 4)
        editor.endStroke()

        assertEquals(1, editor.cells[0].toInt())
        assertEquals(0, editor.cells[4].toInt())
        assertEquals(1, editor.cells[20].toInt())
    }

    @Test
    fun `line end is kept inside the grid`() {
        val editor = editorWithRed()

        editor.draw(Tool.LINE, 0, 0)
        editor.continueStroke(10, 10)
        editor.endStroke()

        assertEquals(1, editor.cells[24].toInt())
    }

    @Test
    fun `rectangle outline leaves the inside empty`() {
        val editor = editorWithRed()

        editor.draw(Tool.RECTANGLE, 0, 0)
        editor.continueStroke(2, 2)
        editor.endStroke()

        assertEquals(1, editor.cells[0].toInt())
        assertEquals(1, editor.cells[1].toInt())
        assertEquals(1, editor.cells[12].toInt())
        assertEquals(0, editor.cells[6].toInt())
    }

    @Test
    fun `filled rectangle paints the inside`() {
        val editor = editorWithRed()

        editor.draw(Tool.RECTANGLE, 0, 0, filled = true)
        editor.continueStroke(2, 2)
        editor.endStroke()

        assertEquals(1, editor.cells[6].toInt())
    }

    @Test
    fun `left right mirror paints the opposite cell`() {
        val editor = editorWithRed()

        editor.draw(Tool.PENCIL, 0, 2, mirror = MirrorMode.LEFT_RIGHT)
        editor.endStroke()

        assertEquals(1, editor.cells[10].toInt())
        assertEquals(1, editor.cells[14].toInt())
        assertEquals(0, editor.cells[12].toInt())
    }

    @Test
    fun `both mirror paints four corners`() {
        val editor = editorWithRed()

        editor.draw(Tool.PENCIL, 0, 0, mirror = MirrorMode.BOTH)
        editor.endStroke()

        listOf(0, 4, 20, 24).forEach { assertEquals(1, editor.cells[it].toInt()) }
    }

    @Test
    fun `cancelling a stroke reverts it and records nothing`() {
        val editor = editorWithRed()

        editor.draw(Tool.PENCIL, 1, 1)
        editor.continueStroke(3, 1)
        editor.cancelStroke()

        assertTrue(editor.cells.all { it.toInt() == 0 })
        assertFalse(editor.canUndo)
    }

    @Test
    fun `starting outside the grid does nothing`() {
        val editor = editorWithRed()

        assertFalse(editor.draw(Tool.PENCIL, 5, 0))
        assertFalse(editor.draw(Tool.PENCIL, 0, -1))
    }

    @Test
    fun `a color tool needs a color from the palette`() {
        val editor = PatternEditor(Pattern.empty("Test", CraftType.OTHER, 5, 5, now = 0))

        assertFalse(editor.draw(Tool.PENCIL, 0, 0, colorIndex = 0))
        assertFalse(editor.draw(Tool.PENCIL, 0, 0, colorIndex = -1))
    }

    @Test
    fun `the eyedropper is not a stroke`() {
        assertFalse(editorWithRed().draw(Tool.EYEDROPPER, 0, 0))
    }

    @Test
    fun `color index at reports empty cells and outside points as minus one`() {
        val editor = editorWithRed()
        editor.draw(Tool.PENCIL, 1, 0)
        editor.endStroke()

        assertEquals(0, editor.colorIndexAt(1, 0))
        assertEquals(-1, editor.colorIndexAt(0, 0))
        assertEquals(-1, editor.colorIndexAt(9, 9))
    }

    @Test
    fun `revision changes only when something changes`() {
        val editor = editorWithRed()
        val start = editor.revision

        editor.draw(Tool.ERASER, 0, 0, colorIndex = -1)
        editor.endStroke()
        assertEquals(start, editor.revision)

        editor.draw(Tool.PENCIL, 0, 0)
        assertNotEquals(start, editor.revision)
    }

    // Palette

    @Test
    fun `colors get different symbols`() {
        val editor = editorWithRed()
        editor.addColor(green, null, null, null)
        editor.addColor(blue, null, null, null)

        val symbols = editor.palette.map { it.symbol }
        assertEquals(3, symbols.toSet().size)
    }

    @Test
    fun `adding an identical color reuses it`() {
        val editor = editorWithRed()

        assertEquals(0, editor.addColor(red, null, null, null))
        assertEquals(1, editor.palette.size)
    }

    @Test
    fun `the same color from a thread brand is a separate entry`() {
        val editor = editorWithRed()

        assertEquals(1, editor.addColor(red, "Red", "DMC", "321"))
        assertEquals(2, editor.palette.size)
    }

    @Test
    fun `adding a color to a full palette returns minus one`() {
        val editor = PatternEditor(Pattern.empty("Test", CraftType.OTHER, 5, 5, now = 0))
        for (i in 0 until SymbolPool.MAX_COLORS) {
            assertTrue(editor.addColor(0xFF000000.toInt() or i, null, null, null) >= 0)
        }

        assertEquals(-1, editor.addColor(0xFFFFFFFF.toInt(), null, null, null))
    }

    @Test
    fun `updating a color keeps its symbol and index`() {
        val editor = editorWithRed()
        val symbol = editor.palette[0].symbol

        editor.updateColor(0, blue, null, null, null)

        assertEquals(blue, editor.palette[0].argb)
        assertEquals(symbol, editor.palette[0].symbol)
    }

    @Test
    fun `a color in use can not be removed`() {
        val editor = editorWithRed()
        editor.draw(Tool.PENCIL, 0, 0)
        editor.endStroke()

        assertTrue(editor.isColorUsed(0))
        assertFalse(editor.removeColor(0))
        assertEquals(1, editor.palette.size)
    }

    @Test
    fun `removing an unused color renumbers later colors and clears history`() {
        val editor = editorWithRed()
        editor.addColor(green, null, null, null)
        editor.addColor(blue, null, null, null)
        editor.draw(Tool.PENCIL, 0, 0, colorIndex = 2)
        editor.endStroke()
        assertTrue(editor.canUndo)

        assertTrue(editor.removeColor(1))

        assertEquals(2, editor.palette.size)
        assertEquals(blue, editor.palette[1].argb)
        assertEquals(2, editor.cells[0].toInt())
        assertEquals(1, editor.colorIndexAt(0, 0))
        assertFalse(editor.canUndo)
    }

    @Test
    fun `removing a color that does not exist returns false`() {
        assertFalse(editorWithRed().removeColor(5))
    }

    @Test
    fun `snapshot is a copy that later edits do not change`() {
        val editor = editorWithRed()
        val snapshot = editor.snapshot()

        editor.draw(Tool.PENCIL, 0, 0)
        editor.endStroke()

        assertEquals(0, snapshot.cells[0].toInt())
        assertEquals(1, editor.cells[0].toInt())
    }
}
