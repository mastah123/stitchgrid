package com.example.stitchgrid.ui.grid

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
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

/** Colors and symbol layouts derived from the palette. */
class PaletteVisuals(
    val colors: List<Color>,
    val symbolColors: List<Color>,
    val symbolLayouts: List<TextLayoutResult>,
)

/** Symbol layouts are measured again when the palette changes or the zoom changes by a pixel. */
@Composable
fun rememberPaletteVisuals(palette: List<PaletteColor>, showSymbols: Boolean, cellPx: Float): PaletteVisuals {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val colors = remember(palette) { palette.map { Color(it.argb) } }
    val symbolColors = remember(palette) {
        palette.map { if (ColorMath.isLight(it.argb)) Color.Black else Color.White }
    }
    val sizeKey = if (showSymbols) cellPx.toInt() else 0
    val layouts = remember(palette, sizeKey) {
        if (sizeKey < MIN_SYMBOL_CELL_PX) {
            emptyList()
        } else {
            val fontSize = with(density) { (sizeKey * 0.6f).toSp() }
            palette.map { textMeasurer.measure(it.symbol, TextStyle(fontSize = fontSize)) }
        }
    }
    return remember(colors, symbolColors, layouts) { PaletteVisuals(colors, symbolColors, layouts) }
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
) {
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    val gridSize = Size(gridWidth * cell, gridHeight * cell)

    drawRect(colors.empty, topLeft = Offset(ox, oy), size = gridSize)

    val range = visibleCells(viewport, gridWidth, gridHeight)
    if (!range.isEmpty) {
        for (y in range.y0 until range.y1) {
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

        if (visuals.symbolLayouts.isNotEmpty()) {
            for (y in range.y0 until range.y1) {
                for (x in range.x0 until range.x1) {
                    val v = cells[y * gridWidth + x].toInt()
                    if (v <= 0 || v > visuals.symbolLayouts.size) continue
                    val layout = visuals.symbolLayouts[v - 1]
                    drawText(
                        textLayoutResult = layout,
                        color = visuals.symbolColors[v - 1],
                        topLeft = Offset(
                            ox + x * cell + (cell - layout.size.width) / 2f,
                            oy + y * cell + (cell - layout.size.height) / 2f,
                        ),
                    )
                }
            }
        }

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
