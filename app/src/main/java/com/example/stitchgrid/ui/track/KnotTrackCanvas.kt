package com.example.stitchgrid.ui.track

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.export.ThreadKnotChart
import com.example.stitchgrid.ui.grid.Viewport
import com.example.stitchgrid.ui.grid.drawGridNumbers
import com.example.stitchgrid.ui.grid.rememberGridColors
import com.example.stitchgrid.ui.grid.rememberPaletteVisuals

/** The tracker's knot view: the knot grid with the same highlight and done marks as the pixel grid. */
@Composable
fun KnotTrackCanvas(
    state: TrackUiState,
    chart: ThreadKnotChart,
    viewport: Viewport,
    onTap: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = rememberGridColors()
    val visuals = rememberPaletteVisuals(state.palette, false)
    val measurer = rememberTextMeasurer()
    val description = stringResource(R.string.track_knot_description, state.width, state.height)

    LaunchedEffect(viewport.canvasSize, state.width, state.height) {
        viewport.settle(state.width, state.height) { viewport.fit(state.width, state.height) }
    }
    LaunchedEffect(state.scrollToken) {
        if (state.scrollToken > 0) viewport.centerRow(state.width, state.height, state.currentRow)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged { viewport.canvasSize = it }
            .semantics { contentDescription = description }
            .trackGestures(viewport, state.width, state.height) { position ->
                onTap(viewport.cellX(position.x), viewport.cellY(position.y))
            },
    ) {
        drawThreadKnots(viewport, chart)
        drawTrackingOverlay(viewport, state, visuals, colors)
        drawGridNumbers(viewport, state.width, state.height, measurer, colors)
    }
}

/** What to tie in the current row: its direction, the threads in order with their knot counts, and threads coming in or leaving. */
@Composable
fun KnotRowInfo(state: TrackUiState, chart: ThreadKnotChart, modifier: Modifier = Modifier) {
    if (state.currentRow !in 0 until chart.rows) return
    val row = chart.rowSteps(state.currentRow)
    val arrow = if (row.rightwards) "\u2192" else "\u2190"
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
        shadowElevation = 3.dp,
        modifier = modifier.padding(horizontal = 12.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            Text(text = stringResource(R.string.row_label, state.rowNumber, state.height) + "  " + arrow, style = MaterialTheme.typography.titleSmall)
            Text(
                text = row.steps.joinToString("  \u00B7  ") { "${it.first} \u00D7${it.second}" },
                style = MaterialTheme.typography.bodySmall,
            )
            if (row.enters.isNotEmpty()) {
                Text(stringResource(R.string.track_knot_in, row.enters.joinToString(", ")), style = MaterialTheme.typography.bodySmall)
            }
            if (row.leaves.isNotEmpty()) {
                Text(stringResource(R.string.track_knot_out, row.leaves.joinToString(", ")), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
