package com.example.stitchgrid.ui.editor

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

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

    /** Fits the whole grid into the canvas and centers it. */
    fun fit(gridWidth: Int, gridHeight: Int) {
        val cw = canvasSize.width.toFloat()
        val ch = canvasSize.height.toFloat()
        if (cw <= 0f || ch <= 0f) return
        val fitted = (min(cw / gridWidth, ch / gridHeight) * FIT_MARGIN).coerceIn(1f, MAX_CELL_PX)
        minCellPx = max(1f, fitted * 0.5f)
        cellPx = fitted
        offset = Offset((cw - gridWidth * fitted) / 2f, (ch - gridHeight * fitted) / 2f)
    }

    /** Applies a two-finger gesture: zoom around [centroid], then pan by [pan]. */
    fun transform(centroid: Offset, pan: Offset, zoom: Float, gridWidth: Int, gridHeight: Int) {
        val newCell = (cellPx * zoom).coerceIn(minCellPx, MAX_CELL_PX)
        val factor = newCell / cellPx
        offset = centroid - (centroid - offset) * factor + pan
        cellPx = newCell
        clampOffset(gridWidth, gridHeight)
    }

    fun cellX(px: Float): Int = floor((px - offset.x) / cellPx).toInt()

    fun cellY(py: Float): Int = floor((py - offset.y) / cellPx).toInt()

    /** Keeps the grid from being dragged completely out of view. */
    private fun clampOffset(gridWidth: Int, gridHeight: Int) {
        offset = Offset(
            clampAxis(offset.x, gridWidth * cellPx, canvasSize.width.toFloat()),
            clampAxis(offset.y, gridHeight * cellPx, canvasSize.height.toFloat()),
        )
    }

    private fun clampAxis(value: Float, gridPx: Float, canvasPx: Float): Float {
        val lo = if (gridPx >= canvasPx) canvasPx - gridPx - EDGE_SLACK_PX else 0f
        val hi = if (gridPx >= canvasPx) EDGE_SLACK_PX else canvasPx - gridPx
        return value.coerceIn(min(lo, hi), max(lo, hi))
    }

    companion object {
        private const val DEFAULT_CELL_PX = 20f
        private const val MAX_CELL_PX = 96f
        private const val FIT_MARGIN = 0.96f
        private const val EDGE_SLACK_PX = 48f
    }
}
