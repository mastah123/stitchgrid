package com.example.stitchgrid.ui.editor

import com.example.stitchgrid.domain.BraceletStrip
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.editor.Selection
import com.example.stitchgrid.domain.editor.MirrorMode
import com.example.stitchgrid.domain.editor.Tool
import com.example.stitchgrid.ui.grid.GridTouch
import com.example.stitchgrid.ui.grid.Viewport
import com.example.stitchgrid.ui.grid.drawAssistantGrid
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.BraceletTriangles
import com.example.stitchgrid.ui.grid.braceletLayoutHeight
import com.example.stitchgrid.ui.grid.braceletLayoutWidth
import com.example.stitchgrid.ui.grid.braceletPadTop
import com.example.stitchgrid.ui.grid.drawBackstitches
import com.example.stitchgrid.ui.grid.drawBraceletGrid
import com.example.stitchgrid.ui.grid.drawPartials
import com.example.stitchgrid.ui.grid.drawGridNumbers
import com.example.stitchgrid.ui.grid.drawOutsideShape
import com.example.stitchgrid.ui.grid.drawPatternGrid
import com.example.stitchgrid.ui.grid.rememberGridColors
import com.example.stitchgrid.ui.grid.drawReference
import com.example.stitchgrid.ui.grid.rememberPaletteVisuals

/**
 * The editable pattern grid. One finger draws, two fingers pan and zoom.
 */
@Composable
fun GridCanvas(
    state: EditorUiState,
    viewport: Viewport,
    onStrokeStart: (GridTouch) -> Unit,
    onStrokeMove: (GridTouch) -> Unit,
    onStrokeEnd: () -> Unit,
    onStrokeCancel: () -> Unit,
    onLongPress: (GridTouch) -> Unit,
    onKnotString: (Int) -> Unit,
    onKnotEdge: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = rememberGridColors()
    val visuals = rememberPaletteVisuals(state.palette, state.showSymbols)
    val measurer = rememberTextMeasurer()

    // A bracelet is drawn as knots, its odd rows moved half a knot, so it needs half a knot more room.
    val bracelet = state.shape == PatternShape.BRACELET
    val layoutWidth = if (bracelet) braceletLayoutWidth(state.width) else state.width
    val layoutHeight = if (bracelet) braceletLayoutHeight(state.width, state.height) else state.height
    viewport.brick = bracelet
    viewport.stripWidth = if (bracelet) state.width else 0
    viewport.stripRows = if (bracelet) state.height else 0
    viewport.stripPeriod = if (bracelet) BraceletStrip.period(state.cells, state.width, state.height) else 0
    viewport.padTop = if (bracelet) braceletPadTop(state.width, state.height) else 0f
    viewport.tagsFrom = viewport.padTop - 1.1f

    LaunchedEffect(viewport.canvasSize, layoutWidth, layoutHeight) {
        viewport.settle(layoutWidth, layoutHeight) { viewport.fit(layoutWidth, layoutHeight) }
    }

    val gridWidth by rememberUpdatedState(layoutWidth)
    val gridHeight by rememberUpdatedState(layoutHeight)
    val stringCount by rememberUpdatedState(if (bracelet) state.width * 2 else 0)
    val currentKnotString by rememberUpdatedState(onKnotString)
    val currentKnotEdge by rememberUpdatedState(onKnotEdge)
    val toolActive by rememberUpdatedState(state.toolActive)
    val currentStart by rememberUpdatedState(onStrokeStart)
    val currentMove by rememberUpdatedState(onStrokeMove)
    val currentEnd by rememberUpdatedState(onStrokeEnd)
    val currentCancel by rememberUpdatedState(onStrokeCancel)
    val currentLongPress by rememberUpdatedState(onLongPress)
    val pickOnHold by rememberUpdatedState(state.longPressPick && !state.tool.isSelect && state.tool != Tool.EYEDROPPER)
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
                    // A touch on a string tag above a bracelet fixes that string's start color.
                    val tag = viewport.tagAt(down.position.x, down.position.y, stringCount)
                    // A touch on an edge triangle of the finished-look strip does the same for its outer string.
                    val edge = if (tag == null) viewport.edgeAt(down.position.x, down.position.y) else null
                    if (tag != null || edge != null) {
                        if (tag != null) currentKnotString(tag) else if (edge != null) currentKnotEdge(edge.first, edge.second)
                        down.consume()
                        do {
                            val event = awaitPointerEvent()
                            event.changes.forEach { it.consume() }
                        } while (event.changes.any { it.pressed })
                        return@awaitEachGesture
                    }
                    // With the tools off a touch never draws: one finger pans, two pan and zoom.
                    var drawing = toolActive
                    if (drawing && pickOnHold) {
                        // Wait to see what the touch is: a hold picks the color under the finger, a second finger
                        // starts a pan or zoom, anything else is a stroke that began where the finger went down.
                        val timeout = viewConfiguration.longPressTimeoutMillis
                        val slop = viewConfiguration.touchSlop
                        var multi = false
                        val ended = withTimeoutOrNull(timeout) {
                            var done = false
                            while (!done) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (event.changes.count { it.pressed } >= 2) {
                                    multi = true
                                    done = true
                                } else if (change == null || !change.pressed || (change.position - down.position).getDistance() > slop) {
                                    done = true
                                }
                            }
                            true
                        }
                        if (ended == null) {
                            currentLongPress(viewport.touchAt(down.position.x, down.position.y))
                            do {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                            } while (event.changes.any { it.pressed })
                            return@awaitEachGesture
                        }
                        if (multi) {
                            drawing = false
                        } else {
                            currentStart(viewport.touchAt(down.position.x, down.position.y))
                            if (currentEvent.changes.none { it.id == down.id && it.pressed }) {
                                currentEnd()
                                return@awaitEachGesture
                            }
                        }
                    } else if (drawing) {
                        currentStart(viewport.touchAt(down.position.x, down.position.y))
                    }
                    down.consume()
                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount >= 2 || !drawing) {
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
                                currentMove(viewport.touchAt(change.position.x, change.position.y))
                                change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })
                    if (drawing) currentEnd()
                }
            },
    ) {
        val image = state.reference
        val underlay: (DrawScope.() -> Unit)? = if (image != null && state.referenceSettings.visible) {
            val block: DrawScope.() -> Unit = {
                drawReference(viewport, state.width, state.height, image, state.referenceSettings)
            }
            block
        } else {
            null
        }
        if (bracelet) {
            drawBraceletGrid(viewport, state.width, state.height, state.cells, visuals, state.showGrid, colors, state.knotChart, state.knotPinned, BraceletTriangles.colors(state.partials, state.width, state.palette.map { it.argb }))
        } else {
            drawPatternGrid(viewport, state.width, state.height, state.cells, visuals, state.showGrid, colors, underlay)
            drawAssistantGrid(viewport, state.width, state.height, state.assistantGrid, colors.accent.copy(alpha = 0.55f))
            drawOutsideShape(viewport, state.width, state.height, state.shape, colors)
            drawPartials(viewport, state.partials, visuals.colors, colors)
            drawBackstitches(viewport, state.backstitches, visuals.colors, colors)
        }

        val cell = viewport.cellPx
        val ox = viewport.offset.x
        val oy = viewport.offset.y
        if (state.mirror == MirrorMode.DIAGONAL) {
            val side = minOf(state.width, state.height) * cell
            drawLine(colors.accent, Offset(ox, oy), Offset(ox + side, oy + side), strokeWidth = 2f)
        }
        if (state.mirror == MirrorMode.LEFT_RIGHT || state.mirror == MirrorMode.BOTH || state.mirror == MirrorMode.ROTATE) {
            val mx = ox + state.width * cell / 2f
            drawLine(colors.accent, Offset(mx, oy), Offset(mx, oy + state.height * cell), strokeWidth = 2f)
        }
        if (state.mirror == MirrorMode.TOP_BOTTOM || state.mirror == MirrorMode.BOTH || state.mirror == MirrorMode.ROTATE) {
            val my = oy + state.height * cell / 2f
            drawLine(colors.accent, Offset(ox, my), Offset(ox + state.width * cell, my), strokeWidth = 2f)
        }

        val selection = state.selection
        if (state.tool.isSelect && selection != null) {
            if (selection.mask == null) {
                val topLeft = Offset(ox + selection.x0 * cell, oy + selection.y0 * cell)
                val size = Size(selection.width * cell, selection.height * cell)
                drawRect(colors.accent.copy(alpha = 0.2f), topLeft, size)
                drawRect(colors.accent, topLeft, size, style = Stroke(width = 3f))
            } else {
                drawRegionSelection(selection, ox, oy, cell, colors.accent)
            }
        }
        if (state.showNumbers && !bracelet) drawGridNumbers(viewport, state.width, state.height, measurer, colors)
    }
}

/** A region made by fill-select: every selected cell tinted, with a line only along the outer edge. */
private fun DrawScope.drawRegionSelection(selection: Selection, ox: Float, oy: Float, cell: Float, color: Color) {
    val tint = color.copy(alpha = 0.2f)
    for (y in selection.y0..selection.y1) {
        for (x in selection.x0..selection.x1) {
            if (!selection.contains(x, y)) continue
            val left = ox + x * cell
            val top = oy + y * cell
            if (left > size.width || top > size.height || left + cell < 0f || top + cell < 0f) continue
            drawRect(tint, Offset(left, top), Size(cell, cell))
            if (!selection.contains(x - 1, y)) drawLine(color, Offset(left, top), Offset(left, top + cell), strokeWidth = 3f)
            if (!selection.contains(x + 1, y)) drawLine(color, Offset(left + cell, top), Offset(left + cell, top + cell), strokeWidth = 3f)
            if (!selection.contains(x, y - 1)) drawLine(color, Offset(left, top), Offset(left + cell, top), strokeWidth = 3f)
            if (!selection.contains(x, y + 1)) drawLine(color, Offset(left, top + cell), Offset(left + cell, top + cell), strokeWidth = 3f)
        }
    }
}
