package com.example.stitchgrid.domain.editor

enum class SelectionResult { DONE, NOTHING_CHANGED, NO_SELECTION, NO_CLIPBOARD, DOES_NOT_FIT }

/**
 * The selection, the clipboard and the actions on them for one [editor]. Every action that
 * changes cells is one undo step. Only full stitches are affected.
 */
class SelectionController(
    private val editor: PatternEditor,
    var clipboard: CellBlock? = null,
) {
    var selection: Selection? = null
        private set

    private var anchor: GridPoint? = null
    private val loop = ArrayList<GridPoint>()
    private var loopFilled = true

    val hasClipboard: Boolean get() = clipboard != null

    // Choosing the rectangle

    fun begin(x: Int, y: Int) {
        val p = GridPoint(x.coerceIn(0, editor.width - 1), y.coerceIn(0, editor.height - 1))
        anchor = p
        selection = Selection.between(p.x, p.y, p.x, p.y, editor.width, editor.height)
    }

    /** Returns true when the rectangle changed. */
    fun drag(x: Int, y: Int): Boolean {
        val a = anchor ?: return false
        val next = Selection.between(a.x, a.y, x, y, editor.width, editor.height)
        if (next == selection) return false
        selection = next
        return true
    }

    fun end() {
        anchor = null
        loop.clear()
    }

    /**
     * Starts a lasso at ([x], [y]); it replaces the current selection. With [filled] the cells inside the
     * loop are selected too, otherwise only the cells the finger passes over.
     */
    fun lassoBegin(x: Int, y: Int, filled: Boolean = true) {
        loopFilled = filled
        loop.clear()
        loop.add(clamped(x, y))
        selection = loopSelection()
    }

    /** Extends the lasso loop. Returns true when the selection changed. */
    fun lassoDrag(x: Int, y: Int): Boolean {
        val p = clamped(x, y)
        if (loop.isEmpty() || loop.last() == p) return false
        loop.add(p)
        val next = loopSelection()
        if (next == selection) return false
        selection = next
        return true
    }

    private fun clamped(x: Int, y: Int) = GridPoint(x.coerceIn(0, editor.width - 1), y.coerceIn(0, editor.height - 1))

    private fun loopSelection(): Selection? {
        val grid = if (loopFilled) Lasso.fill(loop, editor.width, editor.height) else Lasso.line(loop, editor.width, editor.height)
        for (i in grid.indices) if (grid[i] && !editor.inBounds(i % editor.width, i / editor.width)) grid[i] = false
        return Selection.fromGrid(grid, editor.width, editor.height)
    }

    fun selectAll() {
        selection = Selection(0, 0, editor.width - 1, editor.height - 1)
    }

    /**
     * Magic wand: the region of touching cells with the same color around ([x], [y]) is added to
     * the selection, or taken out of it when that cell is already selected.
     */
    fun toggleRegion(x: Int, y: Int) {
        if (x !in 0 until editor.width || y !in 0 until editor.height || !editor.inBounds(x, y)) return
        toggle(x, y, FloodFill.region(editor.cells, editor.width, editor.height, x, y, NO_VALUE) { cx, cy -> editor.inBounds(cx, cy) })
    }

    /** Magic wand for the whole pattern: every cell with the color of ([x], [y]), toggled like [toggleRegion]. */
    fun toggleColor(x: Int, y: Int) {
        if (x !in 0 until editor.width || y !in 0 until editor.height || !editor.inBounds(x, y)) return
        val target = editor.cells[y * editor.width + x]
        toggle(x, y, editor.cells.indices.filter { editor.cells[it] == target && editor.inBounds(it % editor.width, it / editor.width) }.toIntArray())
    }

    private fun toggle(x: Int, y: Int, region: IntArray) {
        val grid = selection?.toGrid(editor.width, editor.height) ?: BooleanArray(editor.width * editor.height)
        val add = !grid[y * editor.width + x]
        for (i in region) grid[i] = add
        selection = Selection.fromGrid(grid, editor.width, editor.height)
        anchor = null
    }

    /** Selects what is not selected, and the other way round. With nothing selected it selects everything. */
    fun invert() {
        val grid = selection?.toGrid(editor.width, editor.height) ?: BooleanArray(editor.width * editor.height)
        for (i in grid.indices) grid[i] = !grid[i] && editor.inBounds(i % editor.width, i / editor.width)
        selection = Selection.fromGrid(grid, editor.width, editor.height)
        anchor = null
    }

    fun deselect() {
        selection = null
        anchor = null
    }

    // Actions

    fun copy(): SelectionResult {
        val s = selection ?: return SelectionResult.NO_SELECTION
        clipboard = SelectionOps.maskedBlock(editor.cells, editor.width, s)
        return SelectionResult.DONE
    }

    fun cut(): SelectionResult {
        val copied = copy()
        return if (copied == SelectionResult.DONE) delete() else copied
    }

    fun delete(): SelectionResult {
        val s = selection ?: return SelectionResult.NO_SELECTION
        return result(editor.commit(SelectionOps.clear(s, editor.width)))
    }

    /** Pastes at the selection's top-left corner (or the grid's), moved back inside the grid if needed. */
    fun paste(): SelectionResult {
        val block = clipboard ?: return SelectionResult.NO_CLIPBOARD
        val x = (selection?.x0 ?: 0).coerceAtMost(editor.width - block.width).coerceAtLeast(0)
        val y = (selection?.y0 ?: 0).coerceAtMost(editor.height - block.height).coerceAtLeast(0)
        val changes = SelectionOps.paste(block, x, y, editor.width, editor.height)
        selection = Selection(
            x, y,
            minOf(x + block.width - 1, editor.width - 1),
            minOf(y + block.height - 1, editor.height - 1),
        )
        return result(editor.commit(changes))
    }

    fun flipHorizontally(): SelectionResult {
        val s = selection ?: return SelectionResult.NO_SELECTION
        val change = SelectionOps.flipHorizontally(editor.cells, editor.width, editor.height, s)
        selection = change.selection
        return result(editor.commit(change.changes))
    }

    fun flipVertically(): SelectionResult {
        val s = selection ?: return SelectionResult.NO_SELECTION
        val change = SelectionOps.flipVertically(editor.cells, editor.width, editor.height, s)
        selection = change.selection
        return result(editor.commit(change.changes))
    }

    fun rotate(): SelectionResult {
        val s = selection ?: return SelectionResult.NO_SELECTION
        val change = SelectionOps.rotate(editor.cells, editor.width, editor.height, s)
            ?: return SelectionResult.DOES_NOT_FIT
        selection = change.selection
        return result(editor.commit(change.changes))
    }

    /** Moves the selected cells by ([dx], [dy]) and the selection with them. */
    fun move(dx: Int, dy: Int): SelectionResult {
        val s = selection ?: return SelectionResult.NO_SELECTION
        val change = SelectionOps.move(editor.cells, editor.width, editor.height, s, dx, dy)
            ?: return SelectionResult.NOTHING_CHANGED
        selection = change.selection
        return result(editor.commit(change.changes))
    }

    private companion object {
        /** A value no cell holds, so a region is found even around an empty cell. */
        const val NO_VALUE: Short = -1
    }

    private fun result(changed: Boolean) = if (changed) SelectionResult.DONE else SelectionResult.NOTHING_CHANGED
}
