package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.Pattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternEditorStitchesTest {

    private fun editor(): PatternEditor {
        val e = PatternEditor(Pattern.empty("T", CraftType.OTHER, 5, 5, now = 0))
        e.addColor(0xFFFF0000.toInt(), null, null, null)
        e.addColor(0xFF00FF00.toInt(), null, null, null)
        return e
    }

    private fun PatternEditor.partialStroke(x: Int, y: Int, kind: PartialKind, mirror: MirrorMode = MirrorMode.NONE, color: Int = 0) =
        beginStroke(Tool.PARTIAL, x, y, color, mirror, false, kind)

    @Test
    fun `partial tool places a stitch and undo and redo restore it`() {
        val e = editor()
        assertTrue(e.partialStroke(1, 1, PartialKind.HALF_SLASH))
        assertTrue(e.endStroke())
        assertEquals(listOf(PartialStitch(1, 1, PartialKind.HALF_SLASH, 0)), e.partials)
        assertEquals(0.toShort(), e.cells[6]) // full cell untouched

        assertTrue(e.undo())
        assertTrue(e.partials.isEmpty())
        assertTrue(e.redo())
        assertEquals(1, e.partials.size)
    }

    @Test
    fun `dragging places a partial in every cell it crosses`() {
        val e = editor()
        e.partialStroke(0, 2, PartialKind.QUARTER_TOP_LEFT)
        e.continueStroke(3, 2)
        e.endStroke()
        assertEquals(listOf(0, 1, 2, 3), e.partials.map { it.x })
        assertTrue(e.undo())
        assertTrue(e.partials.isEmpty())
    }

    @Test
    fun `partial tool follows the mirror and flips kinds`() {
        val e = editor()
        e.partialStroke(0, 0, PartialKind.HALF_SLASH, MirrorMode.LEFT_RIGHT)
        e.endStroke()
        assertEquals(
            setOf(PartialStitch(0, 0, PartialKind.HALF_SLASH, 0), PartialStitch(4, 0, PartialKind.HALF_BACKSLASH, 0)),
            e.partials.toSet(),
        )
    }

    @Test
    fun `cancelling a partial stroke restores the list`() {
        val e = editor()
        e.partialStroke(1, 1, PartialKind.HALF_SLASH)
        assertEquals(1, e.partials.size)
        e.cancelStroke()
        assertTrue(e.partials.isEmpty())
        assertFalse(e.canUndo)
    }

    @Test
    fun `partial tool needs a valid color`() {
        assertFalse(editor().partialStroke(1, 1, PartialKind.HALF_SLASH, color = 9))
    }

    @Test
    fun `eraser removes partials and full stitches in one undo step`() {
        val e = editor()
        e.beginStroke(Tool.PENCIL, 1, 1, 0, MirrorMode.NONE, false)
        e.endStroke()
        e.partialStroke(1, 1, PartialKind.HALF_SLASH)
        e.endStroke()
        e.partialStroke(2, 1, PartialKind.HALF_SLASH)
        e.endStroke()

        e.beginStroke(Tool.ERASER, 1, 1, 0, MirrorMode.NONE, false)
        assertTrue(e.endStroke())
        assertEquals(0.toShort(), e.cells[6])
        assertEquals(listOf(PartialStitch(2, 1, PartialKind.HALF_SLASH, 0)), e.partials)

        e.undo()
        assertEquals(1.toShort(), e.cells[6])
        assertEquals(2, e.partials.size)
    }

    @Test
    fun `eraser over a partial only is still an undo step`() {
        val e = editor()
        e.partialStroke(3, 3, PartialKind.HALF_SLASH)
        e.endStroke()
        e.beginStroke(Tool.ERASER, 3, 3, 0, MirrorMode.NONE, false)
        assertTrue(e.endStroke())
        assertTrue(e.partials.isEmpty())
    }

    @Test
    fun `backstitch line is drawn between corners`() {
        val e = editor()
        assertTrue(e.beginBackstitch(0, 0, 0, MirrorMode.NONE))
        e.continueBackstitch(3, 0)
        e.continueBackstitch(2, 2) // moving the free end replaces the preview
        assertEquals(listOf(Backstitch(0, 0, 2, 2, 0)), e.backstitches)
        assertTrue(e.endStroke())
        assertTrue(e.undo())
        assertTrue(e.backstitches.isEmpty())
        assertTrue(e.redo())
        assertEquals(1, e.backstitches.size)
    }

    @Test
    fun `backstitch corners are clamped and a zero length line is nothing`() {
        val e = editor()
        e.beginBackstitch(5, 5, 0, MirrorMode.NONE)
        e.continueBackstitch(9, 9)
        assertTrue(e.backstitches.isEmpty())
        assertFalse(e.endStroke())
        e.beginBackstitch(4, 5, 0, MirrorMode.NONE)
        e.continueBackstitch(99, 5)
        assertEquals(Backstitch(4, 5, 5, 5, 0), e.backstitches.single())
    }

    @Test
    fun `backstitch bad start is refused`() {
        assertFalse(editor().beginBackstitch(6, 0, 0, MirrorMode.NONE))
        assertFalse(editor().beginBackstitch(0, 0, 7, MirrorMode.NONE))
    }

    @Test
    fun `backstitch follows the mirror`() {
        val e = editor()
        e.beginBackstitch(0, 1, 0, MirrorMode.LEFT_RIGHT)
        e.continueBackstitch(1, 1)
        e.endStroke()
        assertEquals(setOf(Backstitch(0, 1, 1, 1, 0), Backstitch(5, 1, 4, 1, 0)), e.backstitches.toSet())
    }

    @Test
    fun `cancelling a backstitch restores the list`() {
        val e = editor()
        e.beginBackstitch(0, 0, 0, MirrorMode.NONE)
        e.continueBackstitch(2, 0)
        e.cancelStroke()
        assertTrue(e.backstitches.isEmpty())
    }

    @Test
    fun `removing a backstitch near a point is undoable`() {
        val e = editor()
        e.beginBackstitch(0, 2, 0, MirrorMode.NONE)
        e.continueBackstitch(4, 2)
        e.endStroke()
        assertFalse(e.removeBackstitchNear(2.0, 3.5))
        assertTrue(e.removeBackstitchNear(2.0, 2.2))
        assertTrue(e.backstitches.isEmpty())
        assertTrue(e.undo())
        assertEquals(1, e.backstitches.size)
    }

    @Test
    fun `replace color also recolors partials and backstitches`() {
        val e = editor()
        e.partialStroke(1, 1, PartialKind.HALF_SLASH)
        e.endStroke()
        e.beginBackstitch(0, 0, 0, MirrorMode.NONE)
        e.continueBackstitch(2, 0)
        e.endStroke()
        assertEquals(2, e.replaceColor(0, 1))
        assertEquals(1, e.partials.single().colorIndex)
        assertEquals(1, e.backstitches.single().colorIndex)
        assertFalse(e.isColorUsed(0))
        e.undo()
        assertEquals(0, e.partials.single().colorIndex)
        assertEquals(0, e.backstitches.single().colorIndex)
    }

    @Test
    fun `snapshot carries partials and backstitches`() {
        val e = editor()
        e.partialStroke(1, 1, PartialKind.HALF_SLASH)
        e.endStroke()
        assertEquals(1, e.snapshot().partials.size)
    }
}
