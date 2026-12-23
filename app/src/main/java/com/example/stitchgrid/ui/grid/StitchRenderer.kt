package com.example.stitchgrid.ui.grid

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import kotlin.math.max

private const val INSET = 0.12f

/** Draws half and quarter stitches as lines inside their cell, in the stitch's color. */
fun DrawScope.drawPartials(
    viewport: Viewport,
    partials: List<PartialStitch>,
    paletteColors: List<Color>,
    colors: GridColors,
) {
    if (partials.isEmpty()) return
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    val width = max(2f, cell * 0.2f)
    for (p in partials) {
        val left = ox + p.x * cell
        val top = oy + p.y * cell
        if (left + cell < 0f || top + cell < 0f || left > size.width || top > size.height) continue
        val color = paletteColors.getOrNull(p.colorIndex) ?: continue
        val (a, b) = partialEnds(p.kind)
        val start = Offset(left + a.first * cell, top + a.second * cell)
        val end = Offset(left + b.first * cell, top + b.second * cell)
        drawLine(colors.outline.copy(alpha = 0.6f), start, end, strokeWidth = width + 3f, cap = StrokeCap.Round)
        drawLine(color, start, end, strokeWidth = width, cap = StrokeCap.Round)
    }
}

/** Draws backstitch lines between grid corners, in the line's color. */
fun DrawScope.drawBackstitches(
    viewport: Viewport,
    backstitches: List<Backstitch>,
    paletteColors: List<Color>,
    colors: GridColors,
) {
    if (backstitches.isEmpty()) return
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    val width = max(2f, cell * 0.14f)
    for (b in backstitches) {
        val color = paletteColors.getOrNull(b.colorIndex) ?: continue
        val start = Offset(ox + b.x1 * cell, oy + b.y1 * cell)
        val end = Offset(ox + b.x2 * cell, oy + b.y2 * cell)
        drawLine(colors.outline.copy(alpha = 0.6f), start, end, strokeWidth = width + 3f, cap = StrokeCap.Round)
        drawLine(color, start, end, strokeWidth = width, cap = StrokeCap.Round)
    }
}

/** Start and end of the stitch line inside a cell, as fractions of the cell size. */
internal fun partialEnds(kind: PartialKind): Pair<Pair<Float, Float>, Pair<Float, Float>> {
    val near = INSET
    val far = 1f - INSET
    val mid = 0.5f
    return when (kind) {
        PartialKind.HALF_SLASH -> (near to far) to (far to near)
        PartialKind.HALF_BACKSLASH -> (near to near) to (far to far)
        PartialKind.QUARTER_TOP_LEFT -> (near to near) to (mid to mid)
        PartialKind.QUARTER_TOP_RIGHT -> (far to near) to (mid to mid)
        PartialKind.QUARTER_BOTTOM_LEFT -> (near to far) to (mid to mid)
        PartialKind.QUARTER_BOTTOM_RIGHT -> (far to far) to (mid to mid)
    }
}
