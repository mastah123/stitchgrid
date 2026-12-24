package com.example.stitchgrid.data.export

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import com.example.stitchgrid.domain.ColorMath
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.ChartLayout
import com.example.stitchgrid.domain.export.ExportShape
import kotlin.math.max

/**
 * Draws a pattern chart (colors, symbols, grid, half/quarter stitches, backstitches and
 * numbers) onto an Android canvas. Shared by the PNG and PDF exports.
 */
class ChartDrawer(
    private val pattern: Pattern,
    private val showSymbols: Boolean,
    private val showGrid: Boolean,
    /** A bolder grid line every this many cells; 0 for none. */
    private val guideEvery: Int = 10,
    private val shape: ExportShape = ExportShape.BOX,
) {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val symbolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val stitchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val numberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF222222.toInt() }

    /**
     * Draws the cells of [tile] with the top-left corner of the tile at ([originX], [originY]).
     * Row and column numbers go in the space above and to the left of that point.
     */
    fun draw(canvas: Canvas, tile: ChartLayout.Tile, cell: Float, originX: Float, originY: Float, numberSize: Float) {
        drawNumbers(canvas, tile, cell, originX, originY, numberSize)
        canvas.save()
        canvas.translate(originX - tile.x0 * cell, originY - tile.y0 * cell)
        canvas.clipRect(tile.x0 * cell, tile.y0 * cell, tile.x1 * cell, tile.y1 * cell)
        drawCells(canvas, tile, cell)
        if (showGrid) drawGrid(canvas, tile, cell)
        drawPartials(canvas, tile, cell)
        drawBackstitches(canvas, cell)
        canvas.restore()
    }

    private fun drawCells(canvas: Canvas, tile: ChartLayout.Tile, cell: Float) {
        symbolPaint.textSize = cell * 0.65f
        val offset = (symbolPaint.ascent() + symbolPaint.descent()) / 2f
        for (y in tile.y0 until tile.y1) {
            for (x in tile.x0 until tile.x1) {
                val v = pattern.cells[y * pattern.width + x].toInt()
                if (v <= 0 || v > pattern.palette.size) continue
                if (!pattern.shape.contains(pattern.width, pattern.height, x, y)) continue
                val color = pattern.palette[v - 1]
                drawCell(canvas, x * cell, y * cell, cell, color.argb)
                if (showSymbols && cell >= MIN_SYMBOL_CELL) {
                    symbolPaint.color = if (ColorMath.isLight(color.argb)) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
                    canvas.drawText(color.symbol, (x + 0.5f) * cell, (y + 0.5f) * cell - offset, symbolPaint)
                }
            }
        }
    }

    private fun drawCell(canvas: Canvas, left: Float, top: Float, cell: Float, argb: Int) {
        fill.color = argb
        when (shape) {
            ExportShape.BOX -> canvas.drawRect(left, top, left + cell, top + cell, fill)
            ExportShape.CROSS -> {
                val pad = cell * 0.12f
                stitchPaint.color = argb
                stitchPaint.strokeWidth = cell * 0.24f
                canvas.drawLine(left + pad, top + pad, left + cell - pad, top + cell - pad, stitchPaint)
                canvas.drawLine(left + cell - pad, top + pad, left + pad, top + cell - pad, stitchPaint)
            }
            ExportShape.BEAD -> {
                val cx = left + cell / 2f
                val cy = top + cell / 2f
                canvas.drawCircle(cx, cy, cell * 0.46f, fill)
                if (!showSymbols || cell < MIN_SYMBOL_CELL) {
                    fill.color = 0xFFFFFFFF.toInt()
                    canvas.drawCircle(cx, cy, cell * 0.14f, fill)
                }
            }
        }
    }

    private fun drawGrid(canvas: Canvas, tile: ChartLayout.Tile, cell: Float) {
        for (x in tile.x0..tile.x1) {
            val strong = guideEvery > 0 && x % guideEvery == 0
            linePaint.color = if (strong) 0xFF444444.toInt() else 0xFFBBBBBB.toInt()
            linePaint.strokeWidth = if (strong) max(1.5f, cell * 0.08f) else max(0.5f, cell * 0.03f)
            canvas.drawLine(x * cell, tile.y0 * cell, x * cell, tile.y1 * cell, linePaint)
        }
        for (y in tile.y0..tile.y1) {
            val strong = guideEvery > 0 && y % guideEvery == 0
            linePaint.color = if (strong) 0xFF444444.toInt() else 0xFFBBBBBB.toInt()
            linePaint.strokeWidth = if (strong) max(1.5f, cell * 0.08f) else max(0.5f, cell * 0.03f)
            canvas.drawLine(tile.x0 * cell, y * cell, tile.x1 * cell, y * cell, linePaint)
        }
    }

    private fun drawPartials(canvas: Canvas, tile: ChartLayout.Tile, cell: Float) {
        stitchPaint.strokeWidth = max(1.5f, cell * 0.18f)
        for (p in pattern.visiblePartials) {
            if (p.x !in tile.x0 until tile.x1 || p.y !in tile.y0 until tile.y1) continue
            val color = pattern.palette.getOrNull(p.colorIndex) ?: continue
            val l = p.x * cell
            val t = p.y * cell
            val near = 0.12f
            val far = 0.88f
            val mid = 0.5f
            val (ax, ay, bx, by) = when (p.kind) {
                PartialKind.HALF_SLASH -> listOf(near, far, far, near)
                PartialKind.HALF_BACKSLASH -> listOf(near, near, far, far)
                PartialKind.QUARTER_TOP_LEFT -> listOf(near, near, mid, mid)
                PartialKind.QUARTER_TOP_RIGHT -> listOf(far, near, mid, mid)
                PartialKind.QUARTER_BOTTOM_LEFT -> listOf(near, far, mid, mid)
                PartialKind.QUARTER_BOTTOM_RIGHT -> listOf(far, far, mid, mid)
            }
            stitchPaint.color = 0x99000000.toInt()
            stitchPaint.strokeWidth = max(1.5f, cell * 0.18f) + 2f
            canvas.drawLine(l + ax * cell, t + ay * cell, l + bx * cell, t + by * cell, stitchPaint)
            stitchPaint.color = color.argb
            stitchPaint.strokeWidth = max(1.5f, cell * 0.18f)
            canvas.drawLine(l + ax * cell, t + ay * cell, l + bx * cell, t + by * cell, stitchPaint)
        }
    }

    private fun drawBackstitches(canvas: Canvas, cell: Float) {
        for (b in pattern.visibleBackstitches) {
            val color = pattern.palette.getOrNull(b.colorIndex) ?: continue
            stitchPaint.color = 0x99000000.toInt()
            stitchPaint.strokeWidth = max(1.5f, cell * 0.12f) + 2f
            canvas.drawLine(b.x1 * cell, b.y1 * cell, b.x2 * cell, b.y2 * cell, stitchPaint)
            stitchPaint.color = color.argb
            stitchPaint.strokeWidth = max(1.5f, cell * 0.12f)
            canvas.drawLine(b.x1 * cell, b.y1 * cell, b.x2 * cell, b.y2 * cell, stitchPaint)
        }
    }

    /** Column numbers above and row numbers to the left: every 10th, and the first of the tile. */
    private fun drawNumbers(canvas: Canvas, tile: ChartLayout.Tile, cell: Float, originX: Float, originY: Float, size: Float) {
        numberPaint.textSize = size
        numberPaint.textAlign = Paint.Align.CENTER
        for (x in tile.x0 until tile.x1) {
            val n = x + 1
            if (n % 10 != 0 && x != tile.x0) continue
            canvas.drawText(n.toString(), originX + (x - tile.x0 + 0.5f) * cell, originY - size * 0.4f, numberPaint)
        }
        numberPaint.textAlign = Paint.Align.RIGHT
        val offset = (numberPaint.ascent() + numberPaint.descent()) / 2f
        for (y in tile.y0 until tile.y1) {
            val n = y + 1
            if (n % 10 != 0 && y != tile.y0) continue
            canvas.drawText(n.toString(), originX - size * 0.3f, originY + (y - tile.y0 + 0.5f) * cell - offset, numberPaint)
        }
    }

    private companion object {
        const val MIN_SYMBOL_CELL = 9f
    }
}
