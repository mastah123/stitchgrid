package com.example.stitchgrid.ui.grid

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.stitchgrid.domain.CellStyle

/** Below this cell size the shapes are unreadable, so plain squares are drawn instead (faster too). */
const val MIN_STYLE_CELL_PX = 6f

/** Draws one filled cell whose top-left corner is ([left], [top]) in the given [style]. */
fun DrawScope.drawStyledCell(style: CellStyle, color: Color, left: Float, top: Float, cell: Float, hole: Color) {
    when (style) {
        CellStyle.SQUARE -> drawRect(color, Offset(left, top), Size(cell, cell))
        CellStyle.CROSS -> {
            val pad = cell * 0.12f
            val width = cell * 0.24f
            drawLine(color, Offset(left + pad, top + pad), Offset(left + cell - pad, top + cell - pad), width, StrokeCap.Round)
            drawLine(color, Offset(left + cell - pad, top + pad), Offset(left + pad, top + cell - pad), width, StrokeCap.Round)
        }
        CellStyle.ROUND_BEAD -> {
            val center = Offset(left + cell / 2f, top + cell / 2f)
            drawCircle(color, radius = cell * 0.46f, center = center)
            drawCircle(hole, radius = cell * 0.14f, center = center)
        }
        CellStyle.SEED_BEAD -> {
            val w = cell * 0.78f
            val h = cell * 0.92f
            val x = left + (cell - w) / 2f
            val y = top + (cell - h) / 2f
            drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(w * 0.45f))
            drawCircle(hole, radius = cell * 0.1f, center = Offset(left + cell / 2f, top + cell / 2f))
        }
        CellStyle.CROCHET -> {
            val pad = cell * 0.06f
            drawRoundRect(color, Offset(left + pad, top + pad), Size(cell - 2 * pad, cell - 2 * pad), CornerRadius(cell * 0.28f))
            drawLine(
                hole.copy(alpha = 0.35f),
                Offset(left + cell * 0.3f, top + cell * 0.5f),
                Offset(left + cell * 0.7f, top + cell * 0.5f),
                cell * 0.08f,
                StrokeCap.Round,
            )
        }
        CellStyle.THREAD -> {
            val pad = cell * 0.1f
            drawLine(color, Offset(left + pad, top + cell - pad), Offset(left + cell - pad, top + pad), cell * 0.3f, StrokeCap.Round)
        }
    }
}
