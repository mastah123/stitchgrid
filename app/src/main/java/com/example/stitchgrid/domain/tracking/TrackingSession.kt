package com.example.stitchgrid.domain.tracking

import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.ProgressBits

/**
 * Tracking logic for one pattern, independent of the UI. A tap ticks a whole cell (full and
 * partial stitches together). Only cells that hold a stitch can be ticked.
 */
class TrackingSession(pattern: Pattern, position: TrackPosition? = null) {
    val width: Int = pattern.width
    val height: Int = pattern.height

    private val occupied: BooleanArray = pattern.occupancy()

    /** Live progress bits (one per cell). Read it, don't write to it. */
    val progress: ByteArray = pattern.progress.copyOf()

    var doneCount: Int = 0
        private set

    val stitchCount: Int = occupied.count { it }

    var currentRow: Int = 0
        private set

    /** Column and row of the last ticked cell, or -1 when nothing was ticked yet. */
    var lastX: Int = -1
        private set
    var lastY: Int = -1
        private set

    /** Increases on every change so callers can detect it. */
    var revision: Int = 0
        private set

    private val undoStack = ArrayDeque<TickGroup>()
    private val redoStack = ArrayDeque<TickGroup>()

    val canUndo: Boolean get() = undoStack.isNotEmpty()

    val canRedo: Boolean get() = redoStack.isNotEmpty()

    /** Whole-number progress from 0 to 100. */
    val percent: Int
        get() = if (stitchCount == 0) 0 else (doneCount * 100L / stitchCount).toInt().coerceIn(0, 100)

    private class TickGroup(val indices: IntArray, val ticked: Boolean, val rowBefore: Int?, val rowAfter: Int)

    init {
        // Progress on a cell without a stitch makes no sense, so drop it.
        for (i in occupied.indices) {
            if (!occupied[i] && ProgressBits.isSet(progress, i)) ProgressBits.set(progress, i, false)
        }
        doneCount = ProgressBits.count(progress)
        if (position != null) {
            currentRow = position.row.coerceIn(0, height - 1)
            if (position.lastX in 0 until width && position.lastY in 0 until height) {
                lastX = position.lastX
                lastY = position.lastY
            }
        }
    }

    fun isStitch(x: Int, y: Int): Boolean = x in 0 until width && y in 0 until height && occupied[y * width + x]

    fun isDone(x: Int, y: Int): Boolean =
        x in 0 until width && y in 0 until height && ProgressBits.isSet(progress, y * width + x)

    /**
     * Moves the highlighted column by [delta] cells (-1 left, +1 right) without ticking anything.
     * Without a column yet it starts at the left edge, or at the right edge when moving left.
     */
    fun moveColumn(delta: Int) {
        val base = if (lastX >= 0) lastX else if (delta > 0) -1 else width
        lastX = (base + delta).coerceIn(0, width - 1)
        revision++
    }

    /** Moves the current row by [delta] rows (-1 up, +1 down) without ticking anything. */
    fun moveRow(delta: Int) {
        setRow((currentRow + delta).coerceIn(0, height - 1))
    }

    /**
     * Ticks the cell at ([x], [y]), or unticks it when it was already done, and makes its row the
     * current row. Returns false when the point is outside the grid or has no stitch.
     */
    fun toggle(x: Int, y: Int): Boolean {
        if (!isStitch(x, y)) return false
        val index = y * width + x
        val nowDone = !ProgressBits.isSet(progress, index)
        ProgressBits.set(progress, index, nowDone)
        doneCount += if (nowDone) 1 else -1
        push(TickGroup(intArrayOf(index), nowDone, rowBefore = null, rowAfter = y))
        lastX = x
        lastY = y
        currentRow = y
        revision++
        return true
    }

    /**
     * Ticks every stitch in row [y] that is not done yet, then moves to row [nextRow]. Returns the
     * number of cells ticked; 0 means there was nothing to do and nothing changed.
     */
    fun markRowDone(y: Int, nextRow: Int): Int {
        if (y !in 0 until height) return 0
        return markDone((0 until width).map { y * width + it }, nextRow)
    }

    /** Ticks every stitch in column [x] that is not done yet. Returns the number of cells ticked. */
    fun markColumnDone(x: Int): Int {
        if (x !in 0 until width) return 0
        return markDone((0 until height).map { it * width + x }, currentRow)
    }

    private fun markDone(cells: List<Int>, nextRow: Int): Int {
        val pending = cells.filter { occupied[it] && !ProgressBits.isSet(progress, it) }
        if (pending.isEmpty()) return 0
        for (index in pending) ProgressBits.set(progress, index, true)
        doneCount += pending.size
        val rowBefore = currentRow
        currentRow = nextRow.coerceIn(0, height - 1)
        push(TickGroup(pending.toIntArray(), ticked = true, rowBefore = rowBefore, rowAfter = currentRow))
        revision++
        return pending.size
    }

    /** Unticks every stitch and forgets the undo history. Returns false when nothing was done yet. */
    fun reset(): Boolean {
        if (doneCount == 0) return false
        progress.fill(0)
        doneCount = 0
        undoStack.clear()
        redoStack.clear()
        revision++
        return true
    }

    /** Moves the highlight to the cell at ([x], [y]) without ticking it. */
    fun moveTo(x: Int, y: Int) {
        if (x !in 0 until width || y !in 0 until height) return
        lastX = x
        lastY = y
        currentRow = y
        revision++
    }

    fun setRow(y: Int) {
        currentRow = y.coerceIn(0, height - 1)
        revision++
    }

    /** Reverts the latest tick or row. Returns false when there is nothing to undo. */
    fun undo(): Boolean {
        val group = undoStack.removeLastOrNull() ?: return false
        for (index in group.indices) ProgressBits.set(progress, index, !group.ticked)
        doneCount += if (group.ticked) -group.indices.size else group.indices.size
        group.rowBefore?.let { currentRow = it }
        redoStack.addLast(group)
        revision++
        return true
    }

    /** Applies the change that [undo] took back. Returns false when there is nothing to redo. */
    fun redo(): Boolean {
        val group = redoStack.removeLastOrNull() ?: return false
        for (index in group.indices) ProgressBits.set(progress, index, group.ticked)
        doneCount += if (group.ticked) group.indices.size else -group.indices.size
        currentRow = group.rowAfter
        undoStack.addLast(group)
        revision++
        return true
    }

    private fun push(group: TickGroup) {
        redoStack.clear()
        undoStack.addLast(group)
        while (undoStack.size > MAX_UNDO) undoStack.removeFirst()
    }

    companion object {
        const val MAX_UNDO = 200
    }
}
