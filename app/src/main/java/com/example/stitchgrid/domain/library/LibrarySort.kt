package com.example.stitchgrid.domain.library

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternSummary

/** The orders the library can be sorted in. Favorites always come first. */
enum class LibrarySort {
    /** Most recently changed first. */
    RECENT,

    /** A to Z, ignoring case. */
    NAME,

    /** Most finished first. */
    PROGRESS,

    /** Newest first. */
    CREATED,

    /** Grouped by craft, in the order of the craft list; recent first inside a craft. */
    CRAFT;

    /** [craftFirst] only matters for [CRAFT]: that craft comes before the others. */
    fun apply(patterns: List<PatternSummary>, craftFirst: CraftType? = null): List<PatternSummary> {
        val order: Comparator<PatternSummary> = when (this) {
            RECENT -> compareByDescending<PatternSummary> { it.updatedAt }.thenByDescending { it.id }
            NAME -> compareBy<PatternSummary, String>(String.CASE_INSENSITIVE_ORDER) { it.name }.thenBy { it.id }
            PROGRESS -> compareByDescending<PatternSummary> { it.progressPercent }.thenByDescending { it.updatedAt }
            CREATED -> compareByDescending<PatternSummary> { it.createdAt }.thenByDescending { it.id }
            CRAFT -> compareBy<PatternSummary> { if (it.craftType == craftFirst) -1 else it.craftType.ordinal }.thenByDescending { it.updatedAt }.thenByDescending { it.id }
        }
        return patterns.sortedWith(compareByDescending<PatternSummary> { it.favorite }.then(order))
    }

    companion object {
        fun fromName(name: String?): LibrarySort = entries.firstOrNull { it.name == name } ?: RECENT
    }
}
