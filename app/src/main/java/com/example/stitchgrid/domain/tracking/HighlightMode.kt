package com.example.stitchgrid.domain.tracking

/** What the tracker highlights while stitching. */
enum class HighlightMode {
    OFF,
    ROW,
    COLUMN,
    BOTH,
    ;

    fun next(): HighlightMode = entries[(ordinal + 1) % entries.size]
}
