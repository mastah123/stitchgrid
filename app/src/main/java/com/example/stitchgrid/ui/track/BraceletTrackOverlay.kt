package com.example.stitchgrid.ui.track

import com.example.stitchgrid.domain.BraceletStrip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.stitchgrid.domain.ProgressBits
import com.example.stitchgrid.ui.grid.BRACELET_STRIP_GAP
import com.example.stitchgrid.ui.grid.BRACELET_STRIP_STACKS
import com.example.stitchgrid.ui.grid.GridColors
import com.example.stitchgrid.ui.grid.Viewport
import com.example.stitchgrid.ui.grid.braceletKnots
import com.example.stitchgrid.ui.grid.braceletPadTop
import com.example.stitchgrid.ui.grid.braceletShift
import kotlin.math.max

private const val DONE_RADIUS = 0.43f
private const val HIGHLIGHT_ALPHA = 0.35f

/**
 * What tracking adds to a bracelet: done knots are marked on the chart and on the diamonds beside it (dimmed, or
 * with a check mark), while the current row and the ticked knot are highlighted on both.
 */
fun DrawScope.drawBraceletTracking(viewport: Viewport, state: TrackUiState, hasStrip: Boolean, colors: GridColors) {
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y + braceletPadTop(state.width, state.height) * cell
    val stripLeft = ox + (state.width + 0.5f + BRACELET_STRIP_GAP) * cell
    val half = cell / 2f
    val line = max(1.5f, cell * 0.08f)
    val dim = state.settings.dimDone
    val checks = Path()

    fun check(cx: Float, cy: Float) {
        checks.moveTo(cx - cell * 0.22f, cy + cell * 0.02f)
        checks.lineTo(cx - cell * 0.06f, cy + cell * 0.18f)
        checks.lineTo(cx + cell * 0.24f, cy - cell * 0.2f)
    }

    fun diamond(cx: Float, cy: Float) = Path().apply {
        moveTo(cx, cy - half)
        lineTo(cx + half, cy)
        lineTo(cx, cy + half)
        lineTo(cx - half, cy)
        close()
    }

    // The diamonds are cut straight through the first and the last row, like the strip itself.
    val cutTop = oy + half
    val period = BraceletStrip.period(state.cells, state.width, state.height)
    val cutBottom = oy + (((BRACELET_STRIP_STACKS - 1) * period + state.height - 1) * 0.5f + 0.5f) * cell
    fun inStrip(block: () -> Unit) {
        drawContext.canvas.save()
        drawContext.canvas.clipRect(stripLeft, cutTop, stripLeft + state.width * cell, cutBottom)
        block()
        drawContext.canvas.restore()
    }

    for (row in 0 until state.height) {
        val boardY = oy + (row + 0.5f) * cell
        val stripY = oy + (row * 0.5f + 0.5f) * cell
        if (boardY < -cell && stripY < -cell) continue
        if (boardY > size.height + cell && stripY > size.height + cell) continue
        for (x in 0 until braceletKnots(state.width, row)) {
            if (!ProgressBits.isSet(state.progress, row * state.width + x)) continue
            val shift = braceletShift(row)
            val boardX = ox + (x + 0.5f + shift) * cell
            val stripX = stripLeft + (x + 0.5f + shift) * cell
            if (dim) {
                drawCircle(colors.dim, radius = cell * DONE_RADIUS, center = Offset(boardX, boardY))
                if (hasStrip) inStrip { for (stack in 0 until BRACELET_STRIP_STACKS) drawPath(diamond(stripX, stripY + stack * period * half), colors.dim) }
            } else {
                check(boardX, boardY)
                if (hasStrip) for (stack in 0 until BRACELET_STRIP_STACKS) check(stripX, stripY + stack * period * half)
            }
        }
    }
    if (!dim) drawPath(checks, colors.outline, style = Stroke(width = line))

    if (state.currentRow !in 0 until state.height) return
    val row = state.currentRow
    val shift = braceletShift(row)
    if (hasStrip) {
        for (stack in 0 until BRACELET_STRIP_STACKS) {
            val stripY = oy + (row * 0.5f + 0.5f) * cell + stack * period * half
            for (x in 0 until braceletKnots(state.width, row)) {
                val path = diamond(stripLeft + (x + 0.5f + shift) * cell, stripY)
                inStrip {
                    drawPath(path, colors.accent.copy(alpha = HIGHLIGHT_ALPHA))
                    drawPath(path, colors.accent, style = Stroke(width = line, join = StrokeJoin.Round))
                }
            }
            if (state.lastX in 0 until braceletKnots(state.width, row)) {
                val path = diamond(stripLeft + (state.lastX + 0.5f + shift) * cell, stripY)
                inStrip { drawPath(path, colors.accent, style = Stroke(width = line * 2f, join = StrokeJoin.Round)) }
            }
        }
    }
    // The chart gets the same highlight: the current row, and the ticked knot a little stronger.
    val y = oy + (row + 0.5f) * cell
    for (x in 0 until braceletKnots(state.width, row)) {
        val center = Offset(ox + (x + 0.5f + shift) * cell, y)
        drawCircle(colors.accent.copy(alpha = HIGHLIGHT_ALPHA), radius = cell * DONE_RADIUS, center = center)
        drawCircle(colors.accent, radius = cell * DONE_RADIUS, center = center, style = Stroke(width = if (x == state.lastX) line * 2f else line))
    }
}
