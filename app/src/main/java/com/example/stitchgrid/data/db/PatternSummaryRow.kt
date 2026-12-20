package com.example.stitchgrid.data.db

/** The columns the library list needs, without the heavy cell data. */
data class PatternSummaryRow(
    val id: Long,
    val name: String,
    val craftType: String,
    val width: Int,
    val height: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val stitchCount: Int,
    val doneCount: Int,
    val folder: String,
    val trackedMillis: Long,
    val favorite: Boolean,
)
