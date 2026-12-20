package com.example.stitchgrid.domain

/** Lightweight view of a pattern for lists. Does not carry the cell data. */
data class PatternSummary(
    val id: Long,
    val name: String,
    val craftType: CraftType,
    val width: Int,
    val height: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val stitchCount: Int,
    val doneCount: Int,
    val folder: String = "",
    val trackedMillis: Long = 0,
    val favorite: Boolean = false,
) {
    /** Whole-number progress from 0 to 100. */
    val progressPercent: Int
        get() = if (stitchCount <= 0) 0 else (doneCount * 100L / stitchCount).toInt().coerceIn(0, 100)
}
