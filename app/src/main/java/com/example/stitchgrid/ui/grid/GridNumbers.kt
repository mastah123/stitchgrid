package com.example.stitchgrid.ui.grid

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.sp

private val STEPS = intArrayOf(1, 5, 10, 25, 50, 100)
private const val MIN_LABEL_GAP_PX = 30f
private const val PAD_PX = 3f

/**
 * Draws column numbers along the top and row numbers along the left edge. Labels stay in view
 * while the grid is scrolled, and thin out as you zoom out so they never crowd each other.
 * With [rowsFromBottom] the bottom row is numbered 1.
 */
fun DrawScope.drawGridNumbers(
    viewport: Viewport,
    gridWidth: Int,
    gridHeight: Int,
    measurer: TextMeasurer,
    colors: GridColors,
    rowsFromBottom: Boolean = false,
) {
    val cell = viewport.cellPx
    val step = STEPS.firstOrNull { it * cell >= MIN_LABEL_GAP_PX } ?: STEPS.last()
    val style = TextStyle(fontSize = 10.sp, color = colors.text)
    val range = visibleCells(viewport, gridWidth, gridHeight)
    if (range.isEmpty) return
    val ox = viewport.offset.x
    val oy = viewport.offset.y

    for (x in range.x0 until range.x1) {
        val n = x + 1
        if (n % step != 0) continue
        val layout = measurer.measure(n.toString(), style)
        val w = layout.size.width + 2 * PAD_PX
        val h = layout.size.height + 2 * PAD_PX
        val top = (oy - h).coerceAtLeast(0f)
        val left = ox + (x + 0.5f) * cell - w / 2f
        drawRect(colors.label, Offset(left, top), Size(w, h))
        drawText(layout, topLeft = Offset(left + PAD_PX, top + PAD_PX))
    }
    for (y in range.y0 until range.y1) {
        val n = if (rowsFromBottom) gridHeight - y else y + 1
        if (n % step != 0) continue
        val layout = measurer.measure(n.toString(), style)
        val w = layout.size.width + 2 * PAD_PX
        val h = layout.size.height + 2 * PAD_PX
        val left = (ox - w).coerceAtLeast(0f)
        val top = oy + (y + 0.5f) * cell - h / 2f
        drawRect(colors.label, Offset(left, top), Size(w, h))
        drawText(layout, topLeft = Offset(left + PAD_PX, top + PAD_PX))
    }
}
