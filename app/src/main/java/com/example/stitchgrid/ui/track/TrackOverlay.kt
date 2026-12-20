package com.example.stitchgrid.ui.track

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.stitchgrid.domain.ProgressBits
import com.example.stitchgrid.domain.tracking.HighlightMode
import com.example.stitchgrid.ui.grid.GridColors
import com.example.stitchgrid.ui.grid.PaletteVisuals
import com.example.stitchgrid.ui.grid.VisibleCells
import com.example.stitchgrid.ui.grid.Viewport
import com.example.stitchgrid.ui.grid.visibleCells
import kotlin.math.max

private const val MIN_MARK_CELL_PX = 10f

/**
 * Draws what tracking adds on top of the pattern: done stitches (dimmed, or with a check mark),
 * the current row and the last ticked column, and an arrow showing where the row starts.
 */
fun DrawScope.drawTrackingOverlay(
    viewport: Viewport,
    state: TrackUiState,
    visuals: PaletteVisuals,
    colors: GridColors,
) {
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    val gw = state.width
    val gh = state.height
    val range = visibleCells(viewport, gw, gh)
    if (range.isEmpty) return

    if (state.settings.dimDone) {
        for (y in range.y0 until range.y1) {
            var x = range.x0
            while (x < range.x1) {
                if (!ProgressBits.isSet(state.progress, y * gw + x)) {
                    x++
                    continue
                }
                var end = x + 1
                while (end < range.x1 && ProgressBits.isSet(state.progress, y * gw + end)) end++
                drawRect(colors.dim, Offset(ox + x * cell, oy + y * cell), Size((end - x) * cell, cell))
                x = end
            }
        }
    } else if (cell >= MIN_MARK_CELL_PX) {
        drawCheckMarks(viewport, state, visuals, colors, range)
    }

    val highlight = state.settings.highlight
    val showRow = highlight == HighlightMode.ROW || highlight == HighlightMode.BOTH
    val showColumn = highlight == HighlightMode.COLUMN || highlight == HighlightMode.BOTH

    if (showRow && state.currentRow in 0 until gh) {
        val top = oy + state.currentRow * cell
        val rowWidth = gw * cell
        drawRect(colors.accent.copy(alpha = 0.18f), Offset(ox, top), Size(rowWidth, cell))
        drawLine(colors.accent, Offset(ox, top), Offset(ox + rowWidth, top), strokeWidth = 2f)
        drawLine(colors.accent, Offset(ox, top + cell), Offset(ox + rowWidth, top + cell), strokeWidth = 2f)

        // An arrow in the first cell of the row, pointing the way the row is worked.
        val startX = if (state.movesRight) 0 else gw - 1
        if (cell >= MIN_MARK_CELL_PX && startX in range.x0 until range.x1 && state.currentRow in range.y0 until range.y1) {
            val left = ox + startX * cell
            val arrow = Path().apply {
                if (state.movesRight) {
                    moveTo(left + cell * 0.25f, top + cell * 0.2f)
                    lineTo(left + cell * 0.8f, top + cell * 0.5f)
                    lineTo(left + cell * 0.25f, top + cell * 0.8f)
                } else {
                    moveTo(left + cell * 0.75f, top + cell * 0.2f)
                    lineTo(left + cell * 0.2f, top + cell * 0.5f)
                    lineTo(left + cell * 0.75f, top + cell * 0.8f)
                }
                close()
            }
            drawPath(arrow, colors.accent)
        }
    }

    if (showColumn && state.lastX in 0 until gw) {
        val left = ox + state.lastX * cell
        val columnHeight = gh * cell
        drawRect(colors.accent.copy(alpha = 0.18f), Offset(left, oy), Size(cell, columnHeight))
        drawLine(colors.accent, Offset(left, oy), Offset(left, oy + columnHeight), strokeWidth = 2f)
        drawLine(colors.accent, Offset(left + cell, oy), Offset(left + cell, oy + columnHeight), strokeWidth = 2f)
    }
}

/** Check marks on done stitches, built as one path per color so big areas stay cheap to draw. */
private fun DrawScope.drawCheckMarks(
    viewport: Viewport,
    state: TrackUiState,
    visuals: PaletteVisuals,
    colors: GridColors,
    range: VisibleCells,
) {
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    val gw = state.width
    val paths = HashMap<Color, Path>()
    for (y in range.y0 until range.y1) {
        for (x in range.x0 until range.x1) {
            val index = y * gw + x
            if (!ProgressBits.isSet(state.progress, index)) continue
            val v = state.cells[index].toInt()
            val markColor = if (v > 0 && v <= visuals.symbolColors.size) visuals.symbolColors[v - 1] else colors.outline
            val path = paths.getOrPut(markColor) { Path() }
            val left = ox + x * cell
            val top = oy + y * cell
            path.moveTo(left + cell * 0.25f, top + cell * 0.55f)
            path.lineTo(left + cell * 0.42f, top + cell * 0.72f)
            path.lineTo(left + cell * 0.75f, top + cell * 0.30f)
        }
    }
    val style = Stroke(width = max(1.5f, cell * 0.08f))
    for ((color, path) in paths) drawPath(path, color, style = style)
}
