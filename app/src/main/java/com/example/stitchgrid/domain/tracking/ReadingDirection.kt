package com.example.stitchgrid.domain.tracking

/** The direction rows are worked in. Alternating starts left to right on row 1. */
enum class ReadingDirection {
    LEFT_TO_RIGHT,
    RIGHT_TO_LEFT,
    ALTERNATING,
    ;

    fun next(): ReadingDirection = entries[(ordinal + 1) % entries.size]
}
