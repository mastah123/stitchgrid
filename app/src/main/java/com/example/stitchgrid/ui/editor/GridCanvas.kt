package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.ColorMath
import com.example.stitchgrid.domain.editor.MirrorMode
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private const val MIN_SYMBOL_CELL_PX = 14
private const val MIN_GRID_CELL_PX = 8f
private const val MIN_GUIDE_CELL_PX = 3f
private const val GUIDE_EVERY = 10

/**
 * The pattern grid. One finger draws, two fingers pan and zoom. Only the visible cells are
 * drawn, and runs of equal cells in a row are drawn as one rectangle.
 */
@Composable
fun GridCanvas(
    state: EditorUiState,
    viewport: Viewport,
    onStrokeStart: (Int, Int) -> Unit,
    onStrokeMove: (Int, Int) -> Unit,
    onStrokeEnd: () -> Unit,
    onStrokeCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val scheme = MaterialTheme.colorScheme
    val emptyColor = scheme.surfaceVariant
    val lineColor = scheme.onSurfaceVariant.copy(alpha = 0.25f)
    val guideColor = scheme.onSurfaceVariant.copy(alpha = 0.6f)
    val outlineColor = scheme.outline
    val mirrorColor = scheme.primary

    val paletteColors = remember(state.palette) { state.palette.map { Color(it.argb) } }
    val symbolColors = remember(state.palette) {
        state.palette.map { if (ColorMath.isLight(it.argb)) Color.Black else Color.White }
    }

    val symbolSizeKey = if (state.showSymbols) viewport.cellPx.toInt() else 0
    val symbolLayouts = remember(state.palette, symbolSizeKey) {
        if (symbolSizeKey < MIN_SYMBOL_CELL_PX) {
            emptyList()
        } else {
            val fontSize = with(density) { (symbolSizeKey * 0.6f).toSp() }
            state.palette.map { textMeasurer.measure(it.symbol, TextStyle(fontSize = fontSize)) }
        }
    }

    LaunchedEffect(viewport.canvasSize, state.width, state.height) {
        viewport.fit(state.width, state.height)
    }

    val gridWidth by rememberUpdatedState(state.width)
    val gridHeight by rememberUpdatedState(state.height)
    val currentStart by rememberUpdatedState(onStrokeStart)
    val currentMove by rememberUpdatedState(onStrokeMove)
    val currentEnd by rememberUpdatedState(onStrokeEnd)
    val currentCancel by rememberUpdatedState(onStrokeCancel)
    val description = stringResource(R.string.editor_canvas_description, state.width, state.height)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged { viewport.canvasSize = it }
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var drawing = true
                    currentStart(viewport.cellX(down.position.x), viewport.cellY(down.position.y))
                    down.consume()
                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount >= 2) {
                            if (drawing) {
                                // A second finger means pan or zoom, so undo the stroke it started.
                                drawing = false
                                currentCancel()
                            }
                            viewport.transform(
                                centroid = event.calculateCentroid(),
                                pan = event.calculatePan(),
                                zoom = event.calculateZoom(),
                                gridWidth = gridWidth,
                                gridHeight = gridHeight,
                            )
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        } else if (drawing) {
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change != null && change.pressed) {
                                currentMove(viewport.cellX(change.position.x), viewport.cellY(change.position.y))
                                change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })
                    if (drawing) currentEnd()
                }
            },
    ) {
        val cell = viewport.cellPx
        val ox = viewport.offset.x
        val oy = viewport.offset.y
        val gw = state.width
        val gh = state.height
        val cells = state.cells

        drawRect(emptyColor, topLeft = Offset(ox, oy), size = Size(gw * cell, gh * cell))

        val x0 = max(0, floor(-ox / cell).toInt())
        val x1 = min(gw, ceil((size.width - ox) / cell).toInt())
        val y0 = max(0, floor(-oy / cell).toInt())
        val y1 = min(gh, ceil((size.height - oy) / cell).toInt())

        if (x0 < x1 && y0 < y1) {
            for (y in y0 until y1) {
                var x = x0
                while (x < x1) {
                    val v = cells[y * gw + x].toInt()
                    if (v <= 0 || v > paletteColors.size) {
                        x++
                        continue
                    }
                    var end = x + 1
                    while (end < x1 && cells[y * gw + end].toInt() == v) end++
                    drawRect(
                        color = paletteColors[v - 1],
                        topLeft = Offset(ox + x * cell, oy + y * cell),
                        size = Size((end - x) * cell, cell),
                    )
                    x = end
                }
            }

            if (symbolLayouts.isNotEmpty()) {
                for (y in y0 until y1) {
                    for (x in x0 until x1) {
                        val v = cells[y * gw + x].toInt()
                        if (v <= 0 || v > symbolLayouts.size) continue
                        val layout = symbolLayouts[v - 1]
                        drawText(
                            textLayoutResult = layout,
                            color = symbolColors[v - 1],
                            topLeft = Offset(
                                ox + x * cell + (cell - layout.size.width) / 2f,
                                oy + y * cell + (cell - layout.size.height) / 2f,
                            ),
                        )
                    }
                }
            }

            if (cell >= MIN_GUIDE_CELL_PX) {
                val thin = state.showGrid && cell >= MIN_GRID_CELL_PX
                for (gx in x0..x1) {
                    val guide = gx % GUIDE_EVERY == 0
                    if (!guide && !thin) continue
                    val px = ox + gx * cell
                    drawLine(
                        color = if (guide) guideColor else lineColor,
                        start = Offset(px, oy),
                        end = Offset(px, oy + gh * cell),
                        strokeWidth = if (guide) 2f else 1f,
                    )
                }
                for (gy in y0..y1) {
                    val guide = gy % GUIDE_EVERY == 0
                    if (!guide && !thin) continue
                    val py = oy + gy * cell
                    drawLine(
                        color = if (guide) guideColor else lineColor,
                        start = Offset(ox, py),
                        end = Offset(ox + gw * cell, py),
                        strokeWidth = if (guide) 2f else 1f,
                    )
                }
            }
        }

        drawRect(outlineColor, topLeft = Offset(ox, oy), size = Size(gw * cell, gh * cell), style = Stroke(width = 2f))

        if (state.mirror == MirrorMode.LEFT_RIGHT || state.mirror == MirrorMode.BOTH) {
            val mx = ox + gw * cell / 2f
            drawLine(mirrorColor, Offset(mx, oy), Offset(mx, oy + gh * cell), strokeWidth = 2f)
        }
        if (state.mirror == MirrorMode.TOP_BOTTOM || state.mirror == MirrorMode.BOTH) {
            val my = oy + gh * cell / 2f
            drawLine(mirrorColor, Offset(ox, my), Offset(ox + gw * cell, my), strokeWidth = 2f)
        }
    }
}
