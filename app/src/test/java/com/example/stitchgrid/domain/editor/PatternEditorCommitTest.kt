package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternEditorCommitTest {

    private fun editor(): PatternEditor {
        val e = PatternEditor(Pattern.empty("T", CraftType.OTHER, 3, 3, now = 0))
        e.addColor(0xFFFF0000.toInt(), null, null, null)
        e.addColor(0xFF00FF00.toInt(), null, null, null)
        return e
    }

    @Test
    fun `commit is one undo and redo step`() {
        val e = editor()
        assertTrue(e.commit(mapOf(0 to 1.toShort(), 4 to 2.toShort())))
        assertEquals(1.toShort(), e.cells[0])
        assertTrue(e.undo())
        assertEquals(0.toShort(), e.cells[0])
        assertFalse(e.canUndo)
        assertTrue(e.redo())
        assertEquals(2.toShort(), e.cells[4])
    }

    @Test
    fun `commit with no real change does nothing`() {
        val e = editor()
        assertFalse(e.commit(mapOf(0 to 0.toShort(), 99 to 1.toShort())))
        assertFalse(e.canUndo)
    }

    @Test
    fun `replace color changes every cell of that color`() {
        val e = editor()
        e.commit(mapOf(0 to 1.toShort(), 1 to 1.toShort(), 2 to 2.toShort()))
        assertEquals(2, e.replaceColor(0, 1))
        assertTrue(e.cells.take(3).all { it == 2.toShort() })
        assertTrue(e.isColorUsed(1))
        assertFalse(e.isColorUsed(0))
        e.undo()
        assertEquals(1.toShort(), e.cells[0])
    }

    @Test
    fun `replace color ignores bad input`() {
        val e = editor()
        e.commit(mapOf(0 to 1.toShort()))
        assertEquals(0, e.replaceColor(0, 0))
        assertEquals(0, e.replaceColor(0, 5))
        assertEquals(0, e.replaceColor(1, 0)) // nothing uses color 1
    }
}
