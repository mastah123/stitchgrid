package com.example.stitchgrid.ui.grid

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.stitchgrid.domain.CellStyle
import com.example.stitchgrid.domain.ColorMath
import com.example.stitchgrid.domain.PaletteColor
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private const val MIN_SYMBOL_CELL_PX = 14
private const val MIN_GRID_CELL_PX = 8f
private const val MIN_GUIDE_CELL_PX = 3f
private const val GUIDE_EVERY = 10

/** Theme colors used when drawing the grid and its overlays. */
class GridColors(
    val empty: Color,
    val line: Color,
    val guide: Color,
    val outline: Color,
    val accent: Color,
    val dim: Color,
    val text: Color,
    val label: Color,
    /** Cells outside the board shape (circle, hexagon). */
    val outside: Color,
)

@Composable
fun rememberGridColors(): GridColors {
    val scheme = MaterialTheme.colorScheme
    return remember(scheme) {
        GridColors(
            empty = scheme.surfaceVariant,
            line = scheme.onSurfaceVariant.copy(alpha = 0.25f),
            guide = scheme.onSurfaceVariant.copy(alpha = 0.6f),
            outline = scheme.outline,
            accent = scheme.primary,
            dim = scheme.background.copy(alpha = 0.6f),
            text = scheme.onSurface,
            label = scheme.surface.copy(alpha = 0.85f),
            outside = scheme.background,
        )
    }
}

/** Colors and symbols derived from the palette. Symbols are drawn only when [showSymbols] is true. */
class PaletteVisuals(
    val colors: List<Color>,
    val symbolColors: List<Color>,
    val symbols: List<String>,
    val showSymbols: Boolean,
)

@Composable
fun rememberPaletteVisuals(palette: List<PaletteColor>, showSymbols: Boolean): PaletteVisuals {
    val colors = remember(palette) { palette.map { Color(it.argb) } }
    val symbolColors = remember(palette) {
        palette.map { if (ColorMath.isLight(it.argb)) Color.Black else Color.White }
    }
    val symbols = remember(palette) { palette.map { it.symbol } }
    return remember(colors, symbolColors, symbols, showSymbols) {
        PaletteVisuals(colors, symbolColors, symbols, showSymbols)
    }
}

/** The range of cells (x0 until x1, y0 until y1) that is on screen. */
class VisibleCells(val x0: Int, val x1: Int, val y0: Int, val y1: Int) {
    val isEmpty: Boolean get() = x0 >= x1 || y0 >= y1
}

fun DrawScope.visibleCells(viewport: Viewport, gridWidth: Int, gridHeight: Int): VisibleCells {
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    return VisibleCells(
        x0 = max(0, floor(-ox / cell).toInt()),
        x1 = min(gridWidth, ceil((size.width - ox) / cell).toInt()),
        y0 = max(0, floor(-oy / cell).toInt()),
        y1 = min(gridHeight, ceil((size.height - oy) / cell).toInt()),
    )
}

/**
 * Draws the pattern: background, colored cells (runs of equal cells in a row become one
 * rectangle), symbols, grid lines with a stronger line every 10 cells, and the outline.
 * Only the visible part is drawn.
 */
fun DrawScope.drawPatternGrid(
    viewport: Viewport,
    gridWidth: Int,
    gridHeight: Int,
    cells: ShortArray,
    visuals: PaletteVisuals,
    showGrid: Boolean,
    colors: GridColors,
    style: CellStyle = CellStyle.SQUARE,
    /** Drawn over the empty background and under the stitches, for example a reference picture. */
    underlay: (DrawScope.() -> Unit)? = null,
) {
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    val gridSize = Size(gridWidth * cell, gridHeight * cell)

    drawRect(colors.empty, topLeft = Offset(ox, oy), size = gridSize)
    underlay?.invoke(this)

    val range = visibleCells(viewport, gridWidth, gridHeight)
    if (!range.isEmpty) {
        if (style != CellStyle.SQUARE && cell >= MIN_STYLE_CELL_PX) {
            for (y in range.y0 until range.y1) {
                for (x in range.x0 until range.x1) {
                    val v = cells[y * gridWidth + x].toInt()
                    if (v <= 0 || v > visuals.colors.size) continue
                    drawStyledCell(style, visuals.colors[v - 1], ox + x * cell, oy + y * cell, cell, colors.empty)
                }
            }
        }
        val plain = style == CellStyle.SQUARE || cell < MIN_STYLE_CELL_PX
        for (y in range.y0 until range.y1) {
            if (!plain) break
            var x = range.x0
            while (x < range.x1) {
                val v = cells[y * gridWidth + x].toInt()
                if (v <= 0 || v > visuals.colors.size) {
                    x++
                    continue
                }
                var end = x + 1
                while (end < range.x1 && cells[y * gridWidth + end].toInt() == v) end++
                drawRect(
                    color = visuals.colors[v - 1],
                    topLeft = Offset(ox + x * cell, oy + y * cell),
                    size = Size((end - x) * cell, cell),
                )
                x = end
            }
        }

        if (visuals.showSymbols && cell >= MIN_SYMBOL_CELL_PX) drawSymbols(viewport, gridWidth, cells, visuals, range)

        if (cell >= MIN_GUIDE_CELL_PX) {
            val thin = showGrid && cell >= MIN_GRID_CELL_PX
            for (gx in range.x0..range.x1) {
                val guide = gx % GUIDE_EVERY == 0
                if (!guide && !thin) continue
                val px = ox + gx * cell
                drawLine(
                    color = if (guide) colors.guide else colors.line,
                    start = Offset(px, oy),
                    end = Offset(px, oy + gridSize.height),
                    strokeWidth = if (guide) 2f else 1f,
                )
            }
            for (gy in range.y0..range.y1) {
                val guide = gy % GUIDE_EVERY == 0
                if (!guide && !thin) continue
                val py = oy + gy * cell
                drawLine(
                    color = if (guide) colors.guide else colors.line,
                    start = Offset(ox, py),
                    end = Offset(ox + gridSize.width, py),
                    strokeWidth = if (guide) 2f else 1f,
                )
            }
        }
    }

    drawRect(colors.outline, topLeft = Offset(ox, oy), size = gridSize, style = Stroke(width = 2f))
}

/**
 * Draws the symbol of every visible stitch straight on the canvas. This avoids building a text
 * layout per cell, which made large pictures slow and memory hungry when zoomed in.
 */
private fun DrawScope.drawSymbols(
    viewport: Viewport,
    gridWidth: Int,
    cells: ShortArray,
    visuals: PaletteVisuals,
    range: VisibleCells,
) {
    val cell = viewport.cellPx
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        textSize = cell * 0.6f
        textAlign = android.graphics.Paint.Align.CENTER
    }
    val metrics = paint.fontMetrics
    val baselineShift = -(metrics.ascent + metrics.descent) / 2f
    val canvas = drawContext.canvas.nativeCanvas
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    for (y in range.y0 until range.y1) {
        for (x in range.x0 until range.x1) {
            val v = cells[y * gridWidth + x].toInt()
            if (v <= 0 || v > visuals.symbols.size) continue
            paint.color = visuals.symbolColors[v - 1].toArgb()
            canvas.drawText(
                visuals.symbols[v - 1],
                ox + (x + 0.5f) * cell,
                oy + (y + 0.5f) * cell + baselineShift,
                paint,
            )
        }
    }
}
