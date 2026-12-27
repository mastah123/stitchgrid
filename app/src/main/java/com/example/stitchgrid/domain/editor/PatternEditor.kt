package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.BraceletKinds
import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PatternShape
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
class PatternEditor(pattern: Pattern, initialCells: ShortArray = pattern.cells) {
    val width: Int = pattern.width
    val height: Int = pattern.height

    /** Live cell data (0 = empty, otherwise palette index + 1). Read it, don't write to it. */
    val cells: ShortArray = initialCells.copyOf()

    var palette: List<PaletteColor> = pattern.palette
        private set

    /** Increases whenever the cells or the palette change, so callers can detect changes. */
    var revision: Int = 0
        private set

    /** Half and quarter stitches. Read only; changed through strokes and [replaceColor]. */
    var partials: List<PartialStitch> = pattern.partials
        private set

    var backstitches: List<Backstitch> = pattern.backstitches
        private set

    /** The layer new half, quarter and back stitches are put on. */
    var drawLayer: Int = 0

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
        val kind: PartialKind,
        val startPartials: List<PartialStitch>,
        val startBackstitches: List<Backstitch>,
        val brush: Int = 1,
        val tiles: Int = 1,
    ) {
        val oldValues = HashMap<Int, Short>()
        var lastX = anchorX
        var lastY = anchorY
    }

    /** The outline of the board. Cells outside it can not be changed. */
    val shape: PatternShape = pattern.shape

    /** True when ([x], [y]) is a cell of the board: inside the grid and inside the shape. */
    fun inBounds(x: Int, y: Int): Boolean = shape.contains(width, height, x, y)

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
        kind: PartialKind = PartialKind.HALF_SLASH,
        brush: Int = 1,
        tiles: Int = 1,
    ): Boolean {
        cancelStroke()
        if (!inBounds(x, y) || tool == Tool.EYEDROPPER || tool.isSelect || tool == Tool.BACKSTITCH) return false
        if (tool != Tool.ERASER && colorIndex !in palette.indices) return false

        val value: Short = if (tool == Tool.ERASER) 0 else (colorIndex + 1).toShort()
        val s = Stroke(tool, value, mirror, filled, x, y, kind, partials, backstitches, Brush.clamp(brush), tiles.coerceIn(1, Mirror.MAX_TILES))
        stroke = s
        when (tool) {
            Tool.FILL -> {
                val region = FloodFill.region(cells, width, height, x, y, value) { cx, cy -> inBounds(cx, cy) }
                for (i in region) setCell(s, i)
            }
            Tool.PENCIL, Tool.ERASER, Tool.PARTIAL -> paint(s, listOf(GridPoint(x, y)))
            Tool.LINE, Tool.RECTANGLE, Tool.CIRCLE, Tool.ELLIPSE -> redrawShape(s, x, y)
            Tool.EYEDROPPER, Tool.SELECT, Tool.LASSO, Tool.LASSO_LINE, Tool.WAND, Tool.BACKSTITCH -> Unit
        }
        return true
    }

    /** Extends the running stroke to ([x], [y]). Does nothing when no stroke is running. */
    fun continueStroke(x: Int, y: Int) {
        val s = stroke ?: return
        when (s.tool) {
            Tool.PENCIL, Tool.ERASER, Tool.PARTIAL -> {
                if (x == s.lastX && y == s.lastY) return
                val path = Shapes.line(s.lastX, s.lastY, x, y).filter { inBounds(it.x, it.y) }
                paint(s, path)
                s.lastX = x
                s.lastY = y
            }
            Tool.LINE, Tool.RECTANGLE, Tool.CIRCLE, Tool.ELLIPSE -> {
                val cx = x.coerceIn(0, width - 1)
                val cy = y.coerceIn(0, height - 1)
                if (cx == s.lastX && cy == s.lastY) return
                redrawShape(s, cx, cy)
            }
            Tool.FILL, Tool.EYEDROPPER, Tool.SELECT, Tool.LASSO, Tool.LASSO_LINE, Tool.WAND, Tool.BACKSTITCH -> Unit
        }
    }

    /** Finishes the stroke. Returns true when it changed something and became an undo step. */
    fun endStroke(): Boolean {
        val s = stroke ?: return false
        stroke = null
        val changed = s.oldValues.entries.filter { cells[it.key] != it.value }.sortedBy { it.key }
        val partialsChanged = partials != s.startPartials
        val backstitchesChanged = backstitches != s.startBackstitches
        if (changed.isEmpty() && !partialsChanged && !backstitchesChanged) return false
        val indices = IntArray(changed.size) { changed[it].key }
        val before = ShortArray(changed.size) { changed[it].value }
        val after = ShortArray(changed.size) { cells[indices[it]] }
        history.push(
            Edit(
                indices, before, after,
                partialsBefore = if (partialsChanged) s.startPartials else null,
                partialsAfter = if (partialsChanged) partials else null,
                backstitchesBefore = if (backstitchesChanged) s.startBackstitches else null,
                backstitchesAfter = if (backstitchesChanged) backstitches else null,
            ),
        )
        return true
    }

    // Backstitch

    /** Starts a backstitch line at corner ([cx], [cy]). Corners run 0..width and 0..height. */
    fun beginBackstitch(cx: Int, cy: Int, colorIndex: Int, mirror: MirrorMode): Boolean {
        cancelStroke()
        if (cx !in 0..width || cy !in 0..height || colorIndex !in palette.indices) return false
        stroke = Stroke(
            Tool.BACKSTITCH, (colorIndex + 1).toShort(), mirror, false, cx, cy,
            PartialKind.HALF_SLASH, partials, backstitches,
        )
        return true
    }

    /** Moves the free end of the running backstitch line to corner ([cx], [cy]), clamped to the grid. */
    fun continueBackstitch(cx: Int, cy: Int) {
        val s = stroke ?: return
        if (s.tool != Tool.BACKSTITCH) return
        val x = cx.coerceIn(0, width)
        val y = cy.coerceIn(0, height)
        if (x == s.lastX && y == s.lastY) return
        var next = s.startBackstitches
        if (x != s.anchorX || y != s.anchorY) {
            for (line in StitchLists.backstitchVariants(s.anchorX, s.anchorY, x, y, s.value - 1, width, height, s.mirror)) {
                next = StitchLists.withBackstitch(next, line.copy(layer = drawLayer))
            }
        }
        backstitches = next
        s.lastX = x
        s.lastY = y
        revision++
    }

    /**
     * Removes the backstitch nearest to the point ([fx], [fy]) (in cell units) if one is close
     * enough. One undo step. Returns false when there was none.
     */
    fun removeBackstitchNear(fx: Double, fy: Double): Boolean {
        cancelStroke()
        val mine = backstitches.withIndex().filter { it.value.layer == drawLayer }
        val nearest = StitchLists.nearestBackstitch(mine.map { it.value }, fx, fy)
        if (nearest < 0) return false
        val index = mine[nearest].index
        val before = backstitches
        backstitches = before.filterIndexed { i, _ -> i != index }
        history.push(
            Edit(IntArray(0), ShortArray(0), ShortArray(0), backstitchesBefore = before, backstitchesAfter = backstitches),
        )
        revision++
        return true
    }

    /** Reverts everything the running stroke changed and forgets it. */
    fun cancelStroke() {
        val s = stroke ?: return
        stroke = null
        restore(s)
    }

    /**
     * Applies [changes] (cell index -> new value) as one undo step, and optionally new half/quarter
     * stitch and backstitch lists. Returns false when nothing would change.
     */
    fun commit(
        changes: Map<Int, Short>,
        newPartials: List<PartialStitch>? = null,
        newBackstitches: List<Backstitch>? = null,
    ): Boolean {
        cancelStroke()
        val indices = changes.keys
            .filter { it in cells.indices && cells[it] != changes[it] && inBounds(it % width, it / width) }
            .sorted()
            .toIntArray()
        val partialsChanged = newPartials != null && newPartials != partials
        val backstitchesChanged = newBackstitches != null && newBackstitches != backstitches
        if (indices.isEmpty() && !partialsChanged && !backstitchesChanged) return false
        val before = ShortArray(indices.size) { cells[indices[it]] }
        val after = ShortArray(indices.size) { changes.getValue(indices[it]) }
        val oldPartials = partials
        val oldBackstitches = backstitches
        applyValues(indices, after)
        if (partialsChanged) partials = newPartials!!
        if (backstitchesChanged) backstitches = newBackstitches!!
        history.push(
            Edit(
                indices, before, after,
                partialsBefore = if (partialsChanged) oldPartials else null,
                partialsAfter = if (partialsChanged) partials else null,
                backstitchesBefore = if (backstitchesChanged) oldBackstitches else null,
                backstitchesAfter = if (backstitchesChanged) backstitches else null,
            ),
        )
        return true
    }

    /** Removes everything drawn on the active layer. Returns false when it was already empty. */
    fun clearLayer(): Boolean {
        val changes = HashMap<Int, Short>()
        for (i in cells.indices) if (cells[i] != 0.toShort()) changes[i] = 0
        return commit(
            changes,
            newPartials = partials.filter { it.layer != drawLayer },
            newBackstitches = backstitches.filter { it.layer != drawLayer },
        )
    }

    /** Draws a one-cell outline of [colorIndex] around the drawing on the active layer. Returns false when there is nothing to outline. */
    fun outline(colorIndex: Int): Boolean {
        if (colorIndex !in palette.indices) return false
        val value = (colorIndex + 1).toShort()
        val changes = HashMap<Int, Short>()
        for (i in Outline.around(cells, width, height) { x, y -> inBounds(x, y) }) changes[i] = value
        return commit(changes)
    }

    /** Moves everything on the active layer to the middle of the grid, as one undo step. */
    fun centerContent(): SelectionResult {
        val shift = CenterContent.shiftFor(
            cells, width, height,
            partials.filter { it.layer == drawLayer },
            backstitches.filter { it.layer == drawLayer },
        )
        if (shift == null || shift.isZero) return SelectionResult.NOTHING_CHANGED
        val changes = HashMap<Int, Short>()
        for (i in cells.indices) if (cells[i] != 0.toShort()) changes[i] = 0
        for (i in cells.indices) {
            if (cells[i] == 0.toShort()) continue
            val x = i % width + shift.dx
            val y = i / width + shift.dy
            if (x !in 0 until width || y !in 0 until height || !inBounds(x, y)) return SelectionResult.DOES_NOT_FIT
            changes[y * width + x] = cells[i]
        }
        val movedPartials = partials.map { if (it.layer == drawLayer) it.copy(x = it.x + shift.dx, y = it.y + shift.dy) else it }
        val movedLines = backstitches.map {
            if (it.layer == drawLayer) it.copy(x1 = it.x1 + shift.dx, y1 = it.y1 + shift.dy, x2 = it.x2 + shift.dx, y2 = it.y2 + shift.dy) else it
        }
        return if (commit(changes, movedPartials, movedLines)) SelectionResult.DONE else SelectionResult.NOTHING_CHANGED
    }

    /**
     * Changes every stitch of color [from] (full, half/quarter and backstitch) to color [to].
     * Returns how many stitches changed.
     */
    fun replaceColor(from: Int, to: Int): Int {
        if (from == to || from !in palette.indices || to !in palette.indices) return 0
        val fromValue = (from + 1).toShort()
        val toValue = (to + 1).toShort()
        val changes = HashMap<Int, Short>()
        for (i in cells.indices) if (cells[i] == fromValue) changes[i] = toValue
        val newPartials = partials.map { if (it.colorIndex == from) it.copy(colorIndex = to) else it }
        val newBackstitches = backstitches.map { if (it.colorIndex == from) it.copy(colorIndex = to) else it }
        val count = changes.size + partials.count { it.colorIndex == from } + backstitches.count { it.colorIndex == from }
        return if (commit(changes, newPartials, newBackstitches)) count else 0
    }

    fun undo(): Boolean {
        val edit = history.popUndo() ?: return false
        edit.partialsBefore?.let { partials = it }
        edit.backstitchesBefore?.let { backstitches = it }
        applyValues(edit.indices, edit.before)
        return true
    }

    fun redo(): Boolean {
        val edit = history.popRedo() ?: return false
        edit.partialsAfter?.let { partials = it }
        edit.backstitchesAfter?.let { backstitches = it }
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

    private fun isKnotTypeOnBracelet(p: PartialStitch): Boolean = shape == PatternShape.BRACELET && BraceletKinds.isKnotType(p)

    fun isColorUsed(index: Int): Boolean {
        val value = (index + 1).toShort()
        return cells.any { it == value } ||
            partials.any { it.colorIndex == index && !isKnotTypeOnBracelet(it) } ||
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
        partials = partials.map {
            when {
                // A knot type holds no color (older versions stored color 1 in it).
                isKnotTypeOnBracelet(it) -> it.copy(colorIndex = BraceletKinds.NO_COLOR)
                it.colorIndex > index -> it.copy(colorIndex = it.colorIndex - 1)
                else -> it
            }
        }
        backstitches = backstitches.map { if (it.colorIndex > index) it.copy(colorIndex = it.colorIndex - 1) else it }
        palette = palette.filterIndexed { i, _ -> i != index }
        history.clear()
        revision++
        return true
    }

    fun snapshot(): DesignSnapshot = DesignSnapshot(palette, cells.copyOf(), partials, backstitches)

    // Internals

    private fun paint(s: Stroke, points: List<GridPoint>) {
        if (s.tool == Tool.PARTIAL) {
            paintPartials(s, points)
            return
        }
        val shaped = if (s.tool == Tool.PENCIL || s.tool == Tool.ERASER) Brush.expand(points, s.brush) else points
        for (p in Mirror.expand(shaped, width, height, s.mirror, s.tiles)) {
            if (!inBounds(p.x, p.y)) continue
            setCell(s, p.y * width + p.x)
            if (s.tool == Tool.ERASER) erasePartials(p.x, p.y)
        }
    }

    private fun paintPartials(s: Stroke, points: List<GridPoint>) {
        var next = partials
        for (p in points) {
            if (!inBounds(p.x, p.y)) continue
            for (stitch in StitchLists.partialVariants(p.x, p.y, s.kind, s.value - 1, width, height, s.mirror)) {
                next = StitchLists.withPartial(next, stitch.copy(layer = drawLayer))
            }
        }
        if (next !== partials) {
            partials = next
            revision++
        }
    }

    private fun erasePartials(x: Int, y: Int) {
        // Only the stitches of the layer being edited are erased.
        val next = partials.filterNot { it.x == x && it.y == y && it.layer == drawLayer }
        if (next.size != partials.size) {
            partials = next
            revision++
        }
    }

    private fun redrawShape(s: Stroke, x: Int, y: Int) {
        restore(s)
        val points = when (s.tool) {
            Tool.LINE -> Shapes.line(s.anchorX, s.anchorY, x, y)
            Tool.CIRCLE -> Shapes.circle(s.anchorX, s.anchorY, x, y, s.filled)
            Tool.ELLIPSE -> Shapes.ellipse(s.anchorX, s.anchorY, x, y, s.filled)
            else -> Shapes.rectangle(s.anchorX, s.anchorY, x, y, s.filled)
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
        var changed = false
        if (s.oldValues.isNotEmpty()) {
            for ((index, old) in s.oldValues) cells[index] = old
            s.oldValues.clear()
            changed = true
        }
        if (partials !== s.startPartials) {
            partials = s.startPartials
            changed = true
        }
        if (backstitches !== s.startBackstitches) {
            backstitches = s.startBackstitches
            changed = true
        }
        if (changed) revision++
    }

    private fun applyValues(indices: IntArray, values: ShortArray) {
        for (k in indices.indices) cells[indices[k]] = values[k]
        revision++
    }
}
