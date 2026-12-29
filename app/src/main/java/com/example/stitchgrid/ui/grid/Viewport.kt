package com.example.stitchgrid.ui.grid

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.example.stitchgrid.domain.BraceletStrip
import com.example.stitchgrid.domain.ViewState
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Zoom and pan of the grid. [cellPx] is the on-screen size of one cell in pixels, and [offset]
 * is where the top-left corner of the grid sits inside the canvas.
 */
@Stable
class Viewport {
    var cellPx by mutableFloatStateOf(DEFAULT_CELL_PX)
        private set
    var offset by mutableStateOf(Offset.Zero)
        private set
    var canvasSize by mutableStateOf(IntSize.Zero)

    private var minCellPx = 1f
    private var pending: ViewState? = null

    /** Sets a position to go back to the first time the canvas size is known. */
    fun setPending(view: ViewState?) {
        pending = view
    }

    /** The current zoom and scroll, or null while the canvas has no size yet. */
    fun snapshot(): ViewState? {
        if (canvasSize.width <= 0 || canvasSize.height <= 0 || cellPx <= 0f) return null
        return ViewState(
            cellPx = cellPx,
            centerX = (canvasSize.width / 2f - offset.x) / cellPx,
            centerY = (canvasSize.height / 2f - offset.y) / cellPx,
        )
    }

    /**
     * Goes back to the position given to [setPending], once. Returns false (and changes nothing)
     * when there is none or the canvas has no size yet.
     */
    fun applyPending(gridWidth: Int, gridHeight: Int): Boolean {
        val view = pending ?: return false
        val fitted = fitCellPx(gridWidth, gridHeight) ?: return false
        pending = null
        minCellPx = max(1f, fitted * 0.25f)
        cellPx = view.cellPx.coerceIn(minCellPx, MAX_CELL_PX)
        offset = Offset(
            canvasSize.width / 2f - view.centerX * cellPx,
            canvasSize.height / 2f - view.centerY * cellPx,
        )
        clampOffset(gridWidth, gridHeight)
        return true
    }

    private var placedState by mutableStateOf(false)

    /** True once the grid has been put in place; before that the position is not worth saving. */
    val isPlaced: Boolean get() = placedState
    private var placedSize = IntSize.Zero
    private var placedGrid = IntSize.Zero

    /**
     * Puts the grid in place when the canvas or the grid changes size. The first time it goes back
     * to the remembered position, or calls [initial] when there is none. Later it keeps whatever is
     * in the middle of the canvas where it is, so a change of canvas size never loses the zoom or
     * the position. A grid of another size is started again with [initial].
     */
    fun settle(gridWidth: Int, gridHeight: Int, initial: () -> Unit) {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return
        val grid = IntSize(gridWidth, gridHeight)
        if (!placedState || grid != placedGrid) {
            if (!(!placedState && applyPending(gridWidth, gridHeight))) initial()
            placedState = true
        } else if (canvasSize != placedSize && cellPx > 0f) {
            val centerX = (placedSize.width / 2f - offset.x) / cellPx
            val centerY = (placedSize.height / 2f - offset.y) / cellPx
            offset = Offset(canvasSize.width / 2f - centerX * cellPx, canvasSize.height / 2f - centerY * cellPx)
            clampOffset(gridWidth, gridHeight)
        }
        placedSize = canvasSize
        placedGrid = grid
    }

    /** Fits the whole grid into the canvas and centers it. */
    fun fit(gridWidth: Int, gridHeight: Int) {
        val fitted = fitCellPx(gridWidth, gridHeight) ?: return
        minCellPx = max(1f, fitted * 0.25f)
        cellPx = fitted
        offset = Offset(
            (canvasSize.width - gridWidth * fitted) / 2f,
            (canvasSize.height - gridHeight * fitted) / 2f,
        )
    }

    /**
     * Zooms to at least [targetCellPx] (but never less than a full fit) and centers the cell at
     * ([cellX], [cellY]).
     */
    fun focusOn(gridWidth: Int, gridHeight: Int, cellX: Int, cellY: Int, targetCellPx: Float) {
        val fitted = fitCellPx(gridWidth, gridHeight) ?: return
        minCellPx = max(1f, fitted * 0.25f)
        cellPx = max(fitted, targetCellPx).coerceAtMost(MAX_CELL_PX)
        offset = Offset(
            canvasSize.width / 2f - (cellX + 0.5f) * cellPx,
            canvasSize.height / 2f - (cellY + 0.5f) * cellPx,
        )
        clampOffset(gridWidth, gridHeight)
    }

    /** Scrolls up or down so that [row] is in the middle of the canvas. */
    fun centerRow(gridWidth: Int, gridHeight: Int, row: Int) {
        if (canvasSize.height <= 0) return
        offset = Offset(offset.x, canvasSize.height / 2f - (row + 0.5f) * cellPx)
        clampOffset(gridWidth, gridHeight)
    }

    /** Applies a gesture: zoom around [centroid], then pan by [pan]. */
    fun transform(centroid: Offset, pan: Offset, zoom: Float, gridWidth: Int, gridHeight: Int) {
        // Ignore a broken gesture reading (NaN, infinity, zero) instead of corrupting the view.
        if (!zoom.isFinite() || zoom <= 0f || !centroid.x.isFinite() || !centroid.y.isFinite() ||
            !pan.x.isFinite() || !pan.y.isFinite()
        ) return
        val newCell = (cellPx * zoom).coerceIn(minCellPx, MAX_CELL_PX)
        val factor = newCell / cellPx
        offset = centroid - (centroid - offset) * factor + pan
        cellPx = newCell
        clampOffset(gridWidth, gridHeight)
    }

    /** True for a bracelet board, whose odd rows are moved half a cell to the right. */
    var brick: Boolean = false

    /** On a bracelet board: the room above the knots, in cells. Touches there are not on a knot. */
    var padTop: Float = 0f

    /** On a bracelet board: the knots across and the rows, so that a touch on the finished-look strip finds its knot. */
    var stripWidth: Int = 0
    var stripRows: Int = 0
    var stripPeriod: Int = 0

    /** The string tags of a bracelet start this many cells from the top of the picture. */
    var tagsFrom: Float = 0f

    /** The string (0 from the left) whose tag is at the touch, or null when the touch is not on the tags. */
    fun tagAt(px: Float, py: Float, strings: Int): Int? {
        if (!brick) return null
        val fx = (px - offset.x) / cellPx
        val fy = (py - offset.y) / cellPx
        if (fy < tagsFrom || fy >= padTop) return null
        return floor(fx * 2f).toInt().takeIf { it in 0 until strings }
    }

    /** The odd row and side (true for the right) of the finished-look edge triangle at the touch, or null. */
    fun edgeAt(px: Float, py: Float): Pair<Int, Boolean>? {
        if (!brick || stripRows <= 0) return null
        val sx = (px - offset.x) / cellPx - (stripWidth + 0.5f + BRACELET_STRIP_GAP)
        val sy = (py - offset.y) / cellPx - padTop
        for (stack in 0 until BRACELET_STRIP_STACKS) {
            BraceletStrip.edgeAt(sx, sy - stack * stripPeriod * 0.5f, stripWidth, stripRows)?.let { return it }
        }
        return null
    }

    fun cellX(px: Float): Int = floor((px - offset.x) / cellPx).toInt()

    /** Describes a touch at canvas position ([px], [py]): its cell, nearest corner and exact position. */
    fun touchAt(px: Float, py: Float): GridTouch {
        if (brick && stripRows > 0) {
            val sx = (px - offset.x) / cellPx - (stripWidth + 0.5f + BRACELET_STRIP_GAP)
            if (sx > -BRACELET_STRIP_GAP / 2f) {
                // On the strip: a diamond counts as touches on its knot on the board, anything else as off the board.
                val sy = (py - offset.y) / cellPx - padTop
                var hit: Pair<Int, Int>? = null
                for (stack in 0 until BRACELET_STRIP_STACKS) {
                    hit = BraceletStrip.knotAt(sx, sy - stack * stripPeriod * 0.5f, stripWidth, stripRows)
                    if (hit != null) break
                }
                val found = hit ?: return GridTouch(x = -1, y = -1, cornerX = -1, cornerY = -1, fx = -1.0, fy = -1.0)
                val knotX = offset.x + (found.first + 0.5f + braceletShift(found.second)) * cellPx
                val knotY = offset.y + (padTop + found.second + 0.5f) * cellPx
                return boardTouchAt(knotX, knotY)
            }
        }
        return boardTouchAt(px, py)
    }

    private fun boardTouchAt(px: Float, py: Float): GridTouch {
        val fx = (px - offset.x) / cellPx
        val fy = (py - offset.y) / cellPx
        val row = floor(fy - (if (brick) padTop else 0f)).toInt()
        val shift = if (brick) braceletShift(row) else 0f
        return GridTouch(
            x = floor(fx - shift).toInt(),
            y = row,
            cornerX = fx.roundToInt(),
            cornerY = (fy - (if (brick) padTop else 0f)).roundToInt(),
            fx = fx.toDouble(),
            fy = fy.toDouble() - (if (brick) padTop else 0f),
        )
    }

    fun cellY(py: Float): Int = floor((py - offset.y) / cellPx).toInt()

    private fun fitCellPx(gridWidth: Int, gridHeight: Int): Float? {
        val cw = canvasSize.width.toFloat()
        val ch = canvasSize.height.toFloat()
        if (cw <= 0f || ch <= 0f) return null
        return (min(cw / gridWidth, ch / gridHeight) * FIT_MARGIN).coerceIn(1f, MAX_CELL_PX)
    }

    /** Keeps the grid from being dragged completely out of view. */
    private fun clampOffset(gridWidth: Int, gridHeight: Int) {
        offset = Offset(
            clampAxis(offset.x, gridWidth * cellPx, canvasSize.width.toFloat()),
            clampAxis(offset.y, gridHeight * cellPx, canvasSize.height.toFloat()),
        )
    }

    /** Any part of the grid may be moved anywhere, as long as a strip of it stays on screen. */
    private fun clampAxis(value: Float, gridPx: Float, canvasPx: Float): Float {
        val visible = min(gridPx, min(canvasPx, VISIBLE_PX))
        return value.coerceIn(visible - gridPx, canvasPx - visible)
    }

    companion object {
        private const val DEFAULT_CELL_PX = 20f
        private const val MAX_CELL_PX = 160f
        private const val FIT_MARGIN = 0.96f
        private const val VISIBLE_PX = 96f
    }
}
