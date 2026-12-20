package com.example.stitchgrid.domain.editor

/** The drawing tools of the editor. */
enum class Tool { PENCIL, ERASER, FILL, EYEDROPPER, LINE, RECTANGLE, CIRCLE, ELLIPSE, SELECT, PARTIAL, BACKSTITCH }

/** Symmetry applied while drawing. */
enum class MirrorMode {
    NONE,
    LEFT_RIGHT,
    TOP_BOTTOM,
    BOTH,
    DIAGONAL,
    ROTATE,
    ;

    /** The next mode in the cycle Off, Left-right, Top-bottom, Both, Diagonal, Rotate. */
    fun next(): MirrorMode = entries[(ordinal + 1) % entries.size]
}
