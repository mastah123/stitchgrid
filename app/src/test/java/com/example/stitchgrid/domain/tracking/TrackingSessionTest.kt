package com.example.stitchgrid.domain.tracking

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.ProgressBits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackingSessionTest {

    /** 3x2 grid: row 0 has stitches at x=0,1; row 1 has a stitch at x=2. */
    private fun pattern(progress: ByteArray = ProgressBits.create(6)) = Pattern(
        id = 1,
        name = "T",
        craftType = CraftType.OTHER,
        width = 3,
        height = 2,
        palette = emptyList(),
        cells = shortArrayOf(1, 1, 0, 0, 0, 1),
        partials = emptyList(),
        backstitches = emptyList(),
        progress = progress,
        createdAt = 0,
        updatedAt = 0,
    )

    @Test
    fun `toggle ticks and unticks a stitch`() {
        val s = TrackingSession(pattern())
        assertTrue(s.toggle(0, 0))
        assertTrue(s.isDone(0, 0))
        assertEquals(1, s.doneCount)
        assertEquals(33, s.percent)
        assertTrue(s.toggle(0, 0))
        assertFalse(s.isDone(0, 0))
        assertEquals(0, s.doneCount)
    }

    @Test
    fun `empty cells and outside points cannot be ticked`() {
        val s = TrackingSession(pattern())
        assertFalse(s.toggle(2, 0))
        assertFalse(s.toggle(-1, 0))
        assertFalse(s.toggle(0, 5))
        assertFalse(s.canUndo)
    }

    @Test
    fun `toggle sets the current row and last position`() {
        val s = TrackingSession(pattern())
        s.toggle(2, 1)
        assertEquals(1, s.currentRow)
        assertEquals(2, s.lastX)
        assertEquals(1, s.lastY)
    }

    @Test
    fun `undo reverts a tick`() {
        val s = TrackingSession(pattern())
        s.toggle(1, 0)
        assertTrue(s.undo())
        assertFalse(s.isDone(1, 0))
        assertFalse(s.canUndo)
        assertFalse(s.undo())
    }

    @Test
    fun `mark row done ticks the rest of the row and moves on`() {
        val s = TrackingSession(pattern())
        s.toggle(0, 0)
        assertEquals(1, s.markRowDone(0, 1))
        assertEquals(2, s.doneCount)
        assertEquals(1, s.currentRow)
    }

    @Test
    fun `mark row done does nothing when the row is finished`() {
        val s = TrackingSession(pattern())
        s.markRowDone(0, 1)
        val revision = s.revision
        assertEquals(0, s.markRowDone(0, 1))
        assertEquals(revision, s.revision)
    }

    @Test
    fun `undo of mark row done restores ticks and the row together`() {
        val s = TrackingSession(pattern())
        s.toggle(0, 0)
        s.markRowDone(0, 1)
        assertTrue(s.undo())
        assertEquals(1, s.doneCount)
        assertTrue(s.isDone(0, 0))
        assertFalse(s.isDone(1, 0))
        assertEquals(0, s.currentRow)
    }

    @Test
    fun `progress on cells without a stitch is dropped on load`() {
        val bits = ProgressBits.create(6)
        ProgressBits.set(bits, 2, true)
        ProgressBits.set(bits, 0, true)
        val s = TrackingSession(pattern(bits))
        assertEquals(1, s.doneCount)
        assertFalse(s.isDone(2, 0))
    }

    @Test
    fun `saved position is restored and clamped`() {
        val s = TrackingSession(pattern(), TrackPosition(row = 9, lastX = 1, lastY = 0))
        assertEquals(1, s.currentRow)
        assertEquals(1, s.lastX)
        val bad = TrackingSession(pattern(), TrackPosition(row = 0, lastX = 7, lastY = 0))
        assertEquals(-1, bad.lastX)
    }

    @Test
    fun `undo history is capped`() {
        val s = TrackingSession(pattern())
        repeat(TrackingSession.MAX_UNDO + 20) { s.toggle(0, 0) }
        var undone = 0
        while (s.undo()) undone++
        assertEquals(TrackingSession.MAX_UNDO, undone)
    }

    @Test
    fun `redo applies a tick again`() {
        val s = TrackingSession(pattern())
        s.toggle(1, 0)
        s.undo()
        assertFalse(s.isDone(1, 0))
        assertTrue(s.canRedo)
        assertTrue(s.redo())
        assertTrue(s.isDone(1, 0))
        assertEquals(1, s.doneCount)
        assertFalse(s.canRedo)
        assertFalse(s.redo())
    }

    @Test
    fun `redo of a row restores its ticks and the row`() {
        val s = TrackingSession(pattern())
        s.markRowDone(0, nextRow = 1)
        s.undo()
        assertEquals(0, s.currentRow)
        assertEquals(0, s.doneCount)
        assertTrue(s.redo())
        assertEquals(1, s.currentRow)
        assertEquals(2, s.doneCount)
    }

    @Test
    fun `a new tick clears redo`() {
        val s = TrackingSession(pattern())
        s.toggle(0, 0)
        s.undo()
        s.toggle(1, 0)
        assertFalse(s.canRedo)
    }

    @Test
    fun `moveColumn starts at an edge and stays inside the grid`() {
        val session = TrackingSession(pattern())
        session.moveColumn(1)
        assertEquals(0, session.lastX)
        repeat(5) { session.moveColumn(1) }
        assertEquals(2, session.lastX)
        session.moveColumn(-1)
        assertEquals(1, session.lastX)
    }

    @Test
    fun `moveRow clamps and does not tick`() {
        val session = TrackingSession(pattern())
        session.moveRow(-1)
        assertEquals(0, session.currentRow)
        session.moveRow(5)
        assertEquals(1, session.currentRow)
        assertEquals(0, session.doneCount)
    }

    @Test
    fun `moveTo only moves the highlight`() {
        val s = TrackingSession(pattern())
        s.moveTo(2, 1)
        assertEquals(2, s.lastX)
        assertEquals(1, s.currentRow)
        assertEquals(0, s.doneCount)
        s.moveTo(9, 9)
        assertEquals(2, s.lastX)
    }

    @Test
    fun `markColumnDone ticks the stitches of one column and can be undone`() {
        val s = TrackingSession(pattern())
        assertEquals(1, s.markColumnDone(0))
        assertTrue(s.isDone(0, 0))
        assertFalse(s.isDone(1, 0))
        assertEquals(0, s.markColumnDone(0))
        assertTrue(s.undo())
        assertEquals(0, s.doneCount)
    }

    @Test
    fun `reset unticks everything and clears the history`() {
        val s = TrackingSession(pattern())
        assertFalse(s.reset())
        s.toggle(0, 0)
        s.toggle(2, 1)
        assertTrue(s.reset())
        assertEquals(0, s.doneCount)
        assertFalse(s.isDone(0, 0))
        assertFalse(s.canUndo)
        assertFalse(s.reset())
    }
}
