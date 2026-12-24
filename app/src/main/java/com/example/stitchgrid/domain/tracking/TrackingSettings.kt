package com.example.stitchgrid.domain.tracking

/** Tracker options that are remembered between sessions and shared by all patterns. */
data class TrackingSettings(
    val dimDone: Boolean = true,
    val keepScreenOn: Boolean = true,
    val showSymbols: Boolean = false,
)

/** Where the person stopped in one pattern: the current row and the last stitch ticked. */
data class TrackPosition(val row: Int, val lastX: Int, val lastY: Int)
