package com.example.stitchgrid.ui.track

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import com.example.stitchgrid.ui.grid.Viewport

/**
 * The tracker's touch handling: one finger drags to pan, two fingers pinch to zoom, and a touch that never
 * moved and never had a second finger is a tap, reported with its position.
 */
@Composable
fun Modifier.trackGestures(viewport: Viewport, gridWidth: Int, gridHeight: Int, onTap: (Offset) -> Unit): Modifier {
    val width by rememberUpdatedState(gridWidth)
    val height by rememberUpdatedState(gridHeight)
    val currentTap by rememberUpdatedState(onTap)
    return pointerInput(Unit) {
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
                        gridWidth = width,
                        gridHeight = height,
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
                            gridWidth = width,
                            gridHeight = height,
                        )
                        event.changes.forEach { if (it.positionChanged()) it.consume() }
                    }
                }
            } while (event.changes.any { it.pressed })
            if (!panning && !multiTouch) currentTap(down.position)
        }
    }
}
