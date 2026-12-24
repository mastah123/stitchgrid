package com.example.stitchgrid.ui.grid

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/** Spacings the assistant grid cycles through; 0 is off. */
val ASSISTANT_GRID_STEPS = listOf(0, 2, 3, 4, 5, 6, 8)

/** The next spacing after [current] in [ASSISTANT_GRID_STEPS]. */
fun nextAssistantGrid(current: Int): Int {
    val i = ASSISTANT_GRID_STEPS.indexOf(current)
    return ASSISTANT_GRID_STEPS[(i + 1) % ASSISTANT_GRID_STEPS.size]
}

/** Extra guide lines every [every] cells, drawn over the pattern to help count and place shapes. */
fun DrawScope.drawAssistantGrid(viewport: Viewport, gridWidth: Int, gridHeight: Int, every: Int, color: Color) {
    if (every <= 0) return
    val range = visibleCells(viewport, gridWidth, gridHeight)
    if (range.isEmpty) return
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    val top = oy + range.y0 * cell
    val bottom = oy + range.y1 * cell
    val left = ox + range.x0 * cell
    val right = ox + range.x1 * cell
    for (gx in range.x0..range.x1) {
        if (gx % every != 0) continue
        val x = ox + gx * cell
        drawLine(color, Offset(x, top), Offset(x, bottom), strokeWidth = 1.5f)
    }
    for (gy in range.y0..range.y1) {
        if (gy % every != 0) continue
        val y = oy + gy * cell
        drawLine(color, Offset(left, y), Offset(right, y), strokeWidth = 1.5f)
    }
}
