package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.SymbolPool

/** The editable parts of a pattern, copied out of the editor so they can be saved safely. */
class DesignSnapshot(
    val palette: List<PaletteColor>,
    val cells: ShortArray,
    val partials: List<PartialStitch>,
    val backstitches: List<Backstitch>,
)

/**
 * Editing logic for one pattern, independent of the UI.
 *
 * A stroke runs from [beginStroke] to [endStroke]. While it runs, every cell it touches is
 * remembered, so [cancelStroke] can revert it and shape tools can redraw the preview.
 * A finished stroke becomes one undo step.
 */
class PatternEditor(pattern: Pattern) {
    val width: Int = pattern.width
    val height: Int = pattern.height

    /** Live cell data (0 = empty, otherwise palette index + 1). Read it, don't write to it. */
    val cells: ShortArray = pattern.cells.copyOf()

    var palette: List<PaletteColor> = pattern.palette
        private set

    /** Increases whenever the cells or the palette change, so callers can detect changes. */
    var revision: Int = 0
        private set

    private var partials: List<PartialStitch> = pattern.partials
    private var backstitches: List<Backstitch> = pattern.backstitches
    private val history = EditHistory()
    private var stroke: Stroke? = null

    val canUndo: Boolean get() = history.canUndo
    val canRedo: Boolean get() = history.canRedo

    private class Stroke(
        val tool: Tool,
        val value: Short,
        val mirror: MirrorMode,
        val filled: Boolean,
        val anchorX: Int,
        val anchorY: Int,
    ) {
        val oldValues = HashMap<Int, Short>()
        var lastX = anchorX
        var lastY = anchorY
    }

    fun inBounds(x: Int, y: Int): Boolean = x in 0 until width && y in 0 until height

    /** Palette index of the full stitch at ([x], [y]), or -1 for an empty cell or outside the grid. */
    fun colorIndexAt(x: Int, y: Int): Int = if (inBounds(x, y)) cells[y * width + x] - 1 else -1

    /**
     * Starts a stroke. Returns false when nothing was started: the point is outside the grid,
     * the tool needs a color but [colorIndex] is not in the palette, or the tool is the eyedropper
     * (which the caller handles with [colorIndexAt]).
     */
    fun beginStroke(
        tool: Tool,
        x: Int,
        y: Int,
        colorIndex: Int,
        mirror: MirrorMode,
        filled: Boolean,
    ): Boolean {
        cancelStroke()
        if (!inBounds(x, y) || tool == Tool.EYEDROPPER || tool == Tool.SELECT) return false
        if (tool != Tool.ERASER && colorIndex !in palette.indices) return false

        val value: Short = if (tool == Tool.ERASER) 0 else (colorIndex + 1).toShort()
        val s = Stroke(tool, value, mirror, filled, x, y)
        stroke = s
        when (tool) {
            Tool.FILL -> for (i in FloodFill.region(cells, width, height, x, y, value)) setCell(s, i)
            Tool.PENCIL, Tool.ERASER -> paint(s, listOf(GridPoint(x, y)))
            Tool.LINE, Tool.RECTANGLE -> redrawShape(s, x, y)
            Tool.EYEDROPPER, Tool.SELECT -> Unit
        }
        return true
    }

    /** Extends the running stroke to ([x], [y]). Does nothing when no stroke is running. */
    fun continueStroke(x: Int, y: Int) {
        val s = stroke ?: return
        when (s.tool) {
            Tool.PENCIL, Tool.ERASER -> {
                if (x == s.lastX && y == s.lastY) return
                val path = Shapes.line(s.lastX, s.lastY, x, y).filter { inBounds(it.x, it.y) }
                paint(s, path)
                s.lastX = x
                s.lastY = y
            }
            Tool.LINE, Tool.RECTANGLE -> {
                val cx = x.coerceIn(0, width - 1)
                val cy = y.coerceIn(0, height - 1)
                if (cx == s.lastX && cy == s.lastY) return
                redrawShape(s, cx, cy)
            }
            Tool.FILL, Tool.EYEDROPPER, Tool.SELECT -> Unit
        }
    }

    /** Finishes the stroke. Returns true when it changed something and became an undo step. */
    fun endStroke(): Boolean {
        val s = stroke ?: return false
        stroke = null
        val changed = s.oldValues.entries.filter { cells[it.key] != it.value }.sortedBy { it.key }
        if (changed.isEmpty()) return false
        val indices = IntArray(changed.size) { changed[it].key }
        val before = ShortArray(changed.size) { changed[it].value }
        val after = ShortArray(changed.size) { cells[indices[it]] }
        history.push(Edit(indices, before, after))
        return true
    }

    /** Reverts everything the running stroke changed and forgets it. */
    fun cancelStroke() {
        val s = stroke ?: return
        stroke = null
        restore(s)
    }

    /**
     * Applies [changes] (cell index -> new value) as one undo step. Returns false when nothing
     * would change. Used by selection actions and color replacing.
     */
    fun commit(changes: Map<Int, Short>): Boolean {
        cancelStroke()
        val indices = changes.keys.filter { it in cells.indices && cells[it] != changes[it] }.sorted().toIntArray()
        if (indices.isEmpty()) return false
        val before = ShortArray(indices.size) { cells[indices[it]] }
        val after = ShortArray(indices.size) { changes.getValue(indices[it]) }
        applyValues(indices, after)
        history.push(Edit(indices, before, after))
        return true
    }

    /** Changes every full stitch of color [from] to color [to]. Returns how many cells changed. */
    fun replaceColor(from: Int, to: Int): Int {
        if (from == to || from !in palette.indices || to !in palette.indices) return 0
        val fromValue = (from + 1).toShort()
        val toValue = (to + 1).toShort()
        val changes = HashMap<Int, Short>()
        for (i in cells.indices) if (cells[i] == fromValue) changes[i] = toValue
        return if (commit(changes)) changes.size else 0
    }

    fun undo(): Boolean {
        val edit = history.popUndo() ?: return false
        applyValues(edit.indices, edit.before)
        return true
    }

    fun redo(): Boolean {
        val edit = history.popRedo() ?: return false
        applyValues(edit.indices, edit.after)
        return true
    }

    // Palette

    /**
     * Adds a color and returns its index. An identical color (same ARGB, brand and code) is
     * reused. Returns -1 when the palette is full.
     */
    fun addColor(argb: Int, name: String?, brand: String?, code: String?): Int {
        val existing = palette.indexOfFirst { it.argb == argb && it.brand == brand && it.code == code }
        if (existing >= 0) return existing
        val symbol = SymbolPool.nextFree(palette.map { it.symbol }) ?: return -1
        palette = palette + PaletteColor(argb, symbol, name, brand, code)
        revision++
        return palette.lastIndex
    }

    /** Changes a color in place. Its symbol and every stitch that uses it stay the same. */
    fun updateColor(index: Int, argb: Int, name: String?, brand: String?, code: String?) {
        if (index !in palette.indices) return
        palette = palette.mapIndexed { i, color ->
            if (i == index) color.copy(argb = argb, name = name, brand = brand, code = code) else color
        }
        revision++
    }

    fun isColorUsed(index: Int): Boolean {
        val value = (index + 1).toShort()
        return cells.any { it == value } ||
            partials.any { it.colorIndex == index } ||
            backstitches.any { it.colorIndex == index }
    }

    /**
     * Removes a color that nothing uses and renumbers the colors after it. Returns false when
     * the color is in use or does not exist. Undo history is cleared because it refers to the
     * old numbering.
     */
    fun removeColor(index: Int): Boolean {
        if (index !in palette.indices || isColorUsed(index)) return false
        cancelStroke()
        for (i in cells.indices) {
            if (cells[i] > index + 1) cells[i] = (cells[i] - 1).toShort()
        }
        partials = partials.map { if (it.colorIndex > index) it.copy(colorIndex = it.colorIndex - 1) else it }
        backstitches = backstitches.map { if (it.colorIndex > index) it.copy(colorIndex = it.colorIndex - 1) else it }
        palette = palette.filterIndexed { i, _ -> i != index }
        history.clear()
        revision++
        return true
    }

    fun snapshot(): DesignSnapshot = DesignSnapshot(palette, cells.copyOf(), partials, backstitches)

    // Internals

    private fun paint(s: Stroke, points: List<GridPoint>) {
        for (p in Mirror.expand(points, width, height, s.mirror)) {
            if (inBounds(p.x, p.y)) setCell(s, p.y * width + p.x)
        }
    }

    private fun redrawShape(s: Stroke, x: Int, y: Int) {
        restore(s)
        val points = if (s.tool == Tool.LINE) {
            Shapes.line(s.anchorX, s.anchorY, x, y)
        } else {
            Shapes.rectangle(s.anchorX, s.anchorY, x, y, s.filled)
        }
        paint(s, points)
        s.lastX = x
        s.lastY = y
    }

    private fun setCell(s: Stroke, index: Int) {
        val current = cells[index]
        if (current == s.value) return
        if (!s.oldValues.containsKey(index)) s.oldValues[index] = current
        cells[index] = s.value
        revision++
    }

    private fun restore(s: Stroke) {
        if (s.oldValues.isEmpty()) return
        for ((index, old) in s.oldValues) cells[index] = old
        s.oldValues.clear()
        revision++
    }

    private fun applyValues(indices: IntArray, values: ShortArray) {
        for (k in indices.indices) cells[indices[k]] = values[k]
        revision++
    }
}
