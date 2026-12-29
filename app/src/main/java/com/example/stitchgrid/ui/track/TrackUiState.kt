package com.example.stitchgrid.ui.track

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.editor.GridPoint
import com.example.stitchgrid.domain.export.KnotChart
import com.example.stitchgrid.domain.export.ThreadKnotChart
import com.example.stitchgrid.ui.grid.braceletLayoutHeight
import com.example.stitchgrid.ui.grid.braceletLayoutWidth
import com.example.stitchgrid.domain.tracking.TrackingSettings

/**
 * Everything the tracker screen draws. [cells] and [progress] are shared arrays (not copies),
 * so [revision] is what tells a new state apart from the previous one.
 */
data class TrackUiState(
    val name: String,
    val width: Int,
    val height: Int,
    val cells: ShortArray,
    val palette: List<PaletteColor>,
    val partials: List<PartialStitch>,
    val backstitches: List<Backstitch>,
    val progress: ByteArray,
    val doneCount: Int,
    val stitchCount: Int,
    val percent: Int,
    val currentRow: Int,
    val rowNumber: Int,
    val lastX: Int,
    val settings: TrackingSettings,
    val locked: Boolean,
    val canUndo: Boolean,
    val canRedo: Boolean = false,
    /** Increases when the screen should scroll to the current row. */
    val scrollToken: Int,
    /** Where to zoom in when the screen opens, or null to show the whole grid. */
    val initialFocus: GridPoint?,
    val revision: Int,
    /** Total time spent stitching, including time not yet saved. */
    val trackedMillis: Long = 0,
    /** False while the timer is stopped because nothing has been tapped for a while. */
    val timerRunning: Boolean = false,
    val shape: PatternShape = PatternShape.SQUARE,
    /** Notes by row index (starting at 0). */
    val rowNotes: Map<Int, String> = emptyMap(),
    /** Written knots for each row of a bracelet; empty when there is no knot chart. */
    val knotRows: List<String> = emptyList(),
    /** The knot chart of a bracelet, or null when there is none (then the knots are drawn as a plain board). */
    val knotChart: KnotChart? = null,
    /** The straight-grid knot chart of a pattern that is not a bracelet; null when it has no colored cell. */
    val threadChart: ThreadKnotChart? = null,
) {
    /** A bracelet is drawn as its knot chart with the finished-look strip beside it. */
    val isBracelet: Boolean get() = shape == PatternShape.BRACELET

    /** The size of what the canvas shows, in cells: the bracelet picture is wider and taller than the board. */
    val layoutWidth: Int get() = if (isBracelet) braceletLayoutWidth(width) else width
    val layoutHeight: Int get() = if (isBracelet) braceletLayoutHeight(width, height) else height
}

sealed interface TrackLoadState {
    data object Loading : TrackLoadState
    data object NotFound : TrackLoadState
    data object Failed : TrackLoadState
    data class Ready(val ui: TrackUiState) : TrackLoadState
}

/** One-off results shown to the person as a short message. */
enum class TrackMessage { SAVE_FAILED, NOTHING_TO_MARK, NO_STITCH, LOCKED }
