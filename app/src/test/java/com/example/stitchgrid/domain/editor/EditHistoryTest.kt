package com.example.stitchgrid.domain.editor

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class EditHistoryTest {

    private fun edit(size: Int = 1) = Edit(IntArray(size) { it }, ShortArray(size), ShortArray(size) { 1 })

    private fun undoCount(history: EditHistory): Int {
        var count = 0
        while (history.popUndo() != null) count++
        return count
    }

    @Test
    fun `position follows edits, undo and redo even when old edits are dropped`() {
        val history = EditHistory(maxSteps = 2)
        history.push(edit())
        history.push(edit())
        history.push(edit())
        assertEquals(3, history.position)
        history.popUndo()
        assertEquals(2, history.position)
        history.popRedo()
        assertEquals(3, history.position)
    }

    @Test
    fun `undo then redo returns the same edit`() {
        val history = EditHistory()
        val e = edit()
        history.push(e)

        assertSame(e, history.popUndo())
        assertTrue(history.canRedo)
        assertFalse(history.canUndo)
        assertSame(e, history.popRedo())
        assertTrue(history.canUndo)
    }

    @Test
    fun `a new edit clears the redo chain`() {
        val history = EditHistory()
        history.push(edit())
        history.popUndo()
        history.push(edit())

        assertFalse(history.canRedo)
    }

    @Test
    fun `empty history has nothing to undo or redo`() {
        val history = EditHistory()
        assertNull(history.popUndo())
        assertNull(history.popRedo())
    }

    @Test
    fun `keeps at most the allowed number of steps`() {
        val history = EditHistory(maxSteps = 3, maxCells = 1_000)
        repeat(5) { history.push(edit()) }

        assertEquals(3, undoCount(history))
    }

    @Test
    fun `drops old edits when the total changed cells get too large`() {
        val history = EditHistory(maxSteps = 100, maxCells = 10)
        repeat(3) { history.push(edit(size = 6)) }

        assertEquals(1, undoCount(history))
    }

    @Test
    fun `a single huge edit is still kept`() {
        val history = EditHistory(maxSteps = 100, maxCells = 10)
        history.push(edit(size = 50))

        assertTrue(history.canUndo)
    }

    @Test
    fun `clear removes everything`() {
        val history = EditHistory()
        history.push(edit())
        history.popUndo()
        history.clear()

        assertFalse(history.canUndo)
        assertFalse(history.canRedo)
    }
}
