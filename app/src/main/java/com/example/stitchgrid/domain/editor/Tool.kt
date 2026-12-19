package com.example.stitchgrid.domain.editor

/** The drawing tools of the editor. */
enum class Tool { PENCIL, ERASER, FILL, EYEDROPPER, LINE, RECTANGLE, SELECT, PARTIAL, BACKSTITCH }

/** Symmetry applied while drawing. */
enum class MirrorMode {
    NONE,
    LEFT_RIGHT,
    TOP_BOTTOM,
    BOTH,
    ;

    /** The next mode in the cycle Off, Left-right, Top-bottom, Both. */
    fun next(): MirrorMode = entries[(ordinal + 1) % entries.size]
}
