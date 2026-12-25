package com.example.stitchgrid.ui.track

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.editor.GridPoint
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
)

sealed interface TrackLoadState {
    data object Loading : TrackLoadState
    data object NotFound : TrackLoadState
    data object Failed : TrackLoadState
    data class Ready(val ui: TrackUiState) : TrackLoadState
}

/** One-off results shown to the person as a short message. */
enum class TrackMessage { SAVE_FAILED, NOTHING_TO_MARK, NO_STITCH, LOCKED }
