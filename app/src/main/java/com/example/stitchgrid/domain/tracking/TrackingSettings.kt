package com.example.stitchgrid.domain.tracking

/** Tracker options that are remembered between sessions and shared by all patterns. */
data class TrackingSettings(
    val highlight: HighlightMode = HighlightMode.ROW,
    val dimDone: Boolean = true,
    val direction: ReadingDirection = ReadingDirection.LEFT_TO_RIGHT,
    val startFromBottom: Boolean = false,
    val keepScreenOn: Boolean = true,
    val showSymbols: Boolean = false,
)

/** Where the person stopped in one pattern: the current row and the last stitch ticked. */
data class TrackPosition(val row: Int, val lastX: Int, val lastY: Int)
