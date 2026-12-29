package com.example.stitchgrid.ui.track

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.BraceletTriangles
import com.example.stitchgrid.ui.grid.Viewport
import com.example.stitchgrid.ui.grid.drawBackstitches
import com.example.stitchgrid.ui.grid.drawGridNumbers
import com.example.stitchgrid.ui.grid.drawPartials
import com.example.stitchgrid.ui.grid.drawOutsideShape
import com.example.stitchgrid.ui.grid.drawPatternGrid
import com.example.stitchgrid.ui.grid.braceletPadTop
import com.example.stitchgrid.ui.grid.drawBraceletGrid
import com.example.stitchgrid.ui.grid.rememberGridColors
import com.example.stitchgrid.ui.grid.rememberPaletteVisuals

private const val FOCUS_CELL_PX = 32f

/**
 * The tracking grid. A tap ticks a stitch, one finger drags to pan, two fingers pinch to zoom.
 */
@Composable
fun TrackCanvas(
    state: TrackUiState,
    viewport: Viewport,
    onTap: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = rememberGridColors()
    val visuals = rememberPaletteVisuals(state.palette, state.settings.showSymbols)
    val measurer = rememberTextMeasurer()
    val focus = state.initialFocus

    val bracelet = state.isBracelet
    val chart = state.knotChart?.takeIf { it.rows == state.height && it.strings == 2 * state.width }
    viewport.brick = bracelet
    viewport.padTop = if (bracelet) braceletPadTop(state.width, state.height) else 0f
    viewport.stripWidth = if (bracelet && chart != null) state.width else 0
    viewport.stripRows = if (bracelet && chart != null) state.height else 0
    viewport.stripPeriod = if (bracelet && chart != null) BraceletStrip.period(state.cells, state.width, state.height) else 0

    LaunchedEffect(viewport.canvasSize, state.layoutWidth, state.layoutHeight) {
        viewport.settle(state.layoutWidth, state.layoutHeight) {
            if (focus != null && !bracelet) {
                viewport.focusOn(state.width, state.height, focus.x, focus.y, FOCUS_CELL_PX)
            } else {
                viewport.fit(state.layoutWidth, state.layoutHeight)
            }
        }
    }
    LaunchedEffect(state.scrollToken) {
        if (state.scrollToken > 0) {
            val pad = if (bracelet) Math.round(viewport.padTop) else 0
            viewport.centerRow(state.layoutWidth, state.layoutHeight, state.currentRow + pad)
        }
    }

    val gridWidth by rememberUpdatedState(state.layoutWidth)
    val gridHeight by rememberUpdatedState(state.layoutHeight)
    val isBracelet by rememberUpdatedState(bracelet)
    val currentTap by rememberUpdatedState(onTap)
    val description = stringResource(R.string.track_canvas_description, state.width, state.height)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged { viewport.canvasSize = it }
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val slop = viewConfiguration.touchSlop
                    var panning = false
                    var multiTouch = false
                    var moved = Offset.Zero
                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount >= 2) {
                            multiTouch = true
                            viewport.transform(
                                centroid = event.calculateCentroid(),
                                pan = event.calculatePan(),
                                zoom = event.calculateZoom(),
                                gridWidth = gridWidth,
                                gridHeight = gridHeight,
                            )
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        } else if (pressedCount == 1 && !multiTouch) {
                            val pan = event.calculatePan()
                            moved += pan
                            if (panning || moved.getDistance() > slop) {
                                panning = true
                                viewport.transform(
                                    centroid = event.calculateCentroid(),
                                    pan = pan,
                                    zoom = 1f,
                                    gridWidth = gridWidth,
                                    gridHeight = gridHeight,
                                )
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                    // A touch that never moved and never had a second finger is a tap.
                    if (!panning && !multiTouch) {
                        if (isBracelet) {
                            val touch = viewport.touchAt(down.position.x, down.position.y)
                            currentTap(touch.x, touch.y)
                        } else {
                            currentTap(viewport.cellX(down.position.x), viewport.cellY(down.position.y))
                        }
                    }
                }
            },
    ) {
        if (bracelet) {
            drawBraceletGrid(viewport, state.width, state.height, state.cells, visuals, true, colors, chart, emptySet(), BraceletTriangles.colors(state.partials, state.width, state.palette.map { it.argb }))
            drawBraceletTracking(viewport, state, chart != null, colors)
        } else {
            drawPatternGrid(viewport, state.width, state.height, state.cells, visuals, showGrid = true, colors = colors)
            drawOutsideShape(viewport, state.width, state.height, state.shape, colors)
            drawPartials(viewport, state.partials, visuals.colors, colors)
            drawBackstitches(viewport, state.backstitches, visuals.colors, colors)
            drawTrackingOverlay(viewport, state, visuals, colors)
            drawGridNumbers(viewport, state.width, state.height, measurer, colors)
        }
    }
}
