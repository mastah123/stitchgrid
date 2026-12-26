package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PartialStitch

/**
 * One undoable change: the cells touched and their values before and after. When half/quarter
 * stitches or backstitches changed too, their whole lists before and after are kept (they are
 * immutable lists, so this only holds references); otherwise those fields are null.
 */
class Edit(
    val indices: IntArray,
    val before: ShortArray,
    val after: ShortArray,
    val partialsBefore: List<PartialStitch>? = null,
    val partialsAfter: List<PartialStitch>? = null,
    val backstitchesBefore: List<Backstitch>? = null,
    val backstitchesAfter: List<Backstitch>? = null,
) {
    val size: Int get() = indices.size
}

/**
 * Undo and redo stacks. Memory is bounded two ways: at most [maxSteps] edits, and at most
 * [maxCells] changed cells in total (the oldest edits are dropped first, the newest is kept).
 */
class EditHistory(
    private val maxSteps: Int = DEFAULT_MAX_STEPS,
    private val maxCells: Int = DEFAULT_MAX_CELLS,
) {
    private val undoStack = ArrayDeque<Edit>()
    private val redoStack = ArrayDeque<Edit>()
    private var undoCells = 0

    /** Counts edits made minus edits undone, also after old edits were dropped: where in the history we are. */
    var position: Int = 0
        private set

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    /** Records a new edit. A new edit ends the redo chain. */
    fun push(edit: Edit) {
        redoStack.clear()
        undoStack.addLast(edit)
        position++
        undoCells += edit.size
        while (undoStack.size > maxSteps || (undoCells > maxCells && undoStack.size > 1)) {
            undoCells -= undoStack.removeFirst().size
        }
    }

    /** Takes the latest edit off the undo stack so the caller can revert it. */
    fun popUndo(): Edit? {
        val edit = undoStack.removeLastOrNull() ?: return null
        undoCells -= edit.size
        position--
        redoStack.addLast(edit)
        return edit
    }

    /** Takes the latest undone edit so the caller can apply it again. */
    fun popRedo(): Edit? {
        val edit = redoStack.removeLastOrNull() ?: return null
        undoStack.addLast(edit)
        position++
        undoCells += edit.size
        return edit
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
        undoCells = 0
        position = 0
    }

    companion object {
        const val DEFAULT_MAX_STEPS = 100
        const val DEFAULT_MAX_CELLS = 1_000_000
    }
}
