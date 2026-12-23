package com.example.stitchgrid.ui.preview

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.ui.grid.Viewport
import com.example.stitchgrid.ui.grid.visibleCells
import kotlin.math.max

private val FABRIC = Color(0xFFF3ECDD)
private val FABRIC_LINE = Color(0xFFD9CFB8)
private val BOARD = Color(0xFFE9EAF0)
private val BOARD_HOLE = Color(0xFFD3D5DE)
private val FLAT_BACKGROUND = Color(0xFFFFFFFF)

/**
 * Draws the finished pattern the way it will look: flat, stitched on fabric or as beads on a board.
 * Only the visible cells are drawn. Cells outside a round or hexagonal board are left out.
 */
fun DrawScope.drawPreview(
    pattern: Pattern,
    style: PreviewStyle,
    viewport: Viewport,
    colors: List<Color>,
) {
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    val w = pattern.width
    val h = pattern.height
    val range = visibleCells(viewport, w, h)
    if (range.isEmpty) return

    val background = when (style) {
        PreviewStyle.FLAT -> FLAT_BACKGROUND
        PreviewStyle.STITCH -> FABRIC
        PreviewStyle.BEAD -> BOARD
    }
    for (y in range.y0 until range.y1) {
        for (x in range.x0 until range.x1) {
            if (!pattern.shape.contains(w, h, x, y)) continue
            val left = ox + x * cell
            val top = oy + y * cell
            drawRect(background, Offset(left, top), Size(cell + 1f, cell + 1f))
            val v = pattern.cells[y * w + x].toInt()
            val color = colors.getOrNull(v - 1)
            if (color == null || v <= 0) {
                if (style == PreviewStyle.BEAD && cell >= 6f) {
                    drawCircle(BOARD_HOLE, radius = cell * 0.12f, center = Offset(left + cell / 2, top + cell / 2))
                } else if (style == PreviewStyle.STITCH && cell >= 8f) {
                    drawRect(FABRIC_LINE.copy(alpha = 0.5f), Offset(left, top), Size(cell, cell), style = Stroke(1f))
                }
                continue
            }
            when (style) {
                PreviewStyle.FLAT -> drawRect(color, Offset(left, top), Size(cell + 1f, cell + 1f))
                PreviewStyle.STITCH -> drawStitch(color, left, top, cell)
                PreviewStyle.BEAD -> drawBead(color, left, top, cell)
            }
        }
    }

    if (style == PreviewStyle.STITCH || style == PreviewStyle.FLAT) {
        val width = max(1.5f, cell * 0.14f)
        for (b in pattern.visibleBackstitches) {
            val color = colors.getOrNull(b.colorIndex) ?: continue
            drawLine(
                color = color,
                start = Offset(ox + b.x1 * cell, oy + b.y1 * cell),
                end = Offset(ox + b.x2 * cell, oy + b.y2 * cell),
                strokeWidth = width,
                cap = StrokeCap.Round,
            )
        }
    }
}

/** Two crossing threads: the lower one a little darker, the upper one lighter. */
private fun DrawScope.drawStitch(color: Color, left: Float, top: Float, cell: Float) {
    val inset = cell * 0.14f
    val width = max(1.5f, cell * 0.3f)
    val dark = lerp(color, Color.Black, 0.22f)
    drawLine(
        dark,
        Offset(left + inset, top + cell - inset),
        Offset(left + cell - inset, top + inset),
        strokeWidth = width,
        cap = StrokeCap.Round,
    )
    drawLine(
        lerp(color, Color.White, 0.08f),
        Offset(left + inset, top + inset),
        Offset(left + cell - inset, top + cell - inset),
        strokeWidth = width,
        cap = StrokeCap.Round,
    )
}

/** A round bead with a hole in the middle and a soft highlight. */
private fun DrawScope.drawBead(color: Color, left: Float, top: Float, cell: Float) {
    val center = Offset(left + cell / 2, top + cell / 2)
    drawCircle(lerp(color, Color.Black, 0.12f), radius = cell * 0.47f, center = center)
    drawCircle(color, radius = cell * 0.43f, center = center)
    if (cell >= 6f) {
        drawCircle(
            lerp(color, Color.White, 0.5f).copy(alpha = 0.6f),
            radius = cell * 0.12f,
            center = Offset(center.x - cell * 0.15f, center.y - cell * 0.15f),
        )
        drawCircle(BOARD, radius = cell * 0.12f, center = center)
    }
}
