package com.example.stitchgrid.domain.editor

/** The drawing tools of the editor. */
enum class Tool {
    PENCIL, ERASER, FILL, EYEDROPPER, LINE, RECTANGLE, CIRCLE, ELLIPSE,

    /** Selects a rectangle. */
    SELECT,
    PARTIAL, BACKSTITCH,

    /** Selects the cells inside a loop drawn with a finger. */
    LASSO,

    /** Selects only the cells the finger passes over. */
    LASSO_LINE,

    /** Selects cells of the same color with a tap. */
    WAND,
    ;

    /** True for the tools that make a selection instead of drawing. */
    val isSelect: Boolean get() = this == SELECT || this == LASSO || this == LASSO_LINE || this == WAND
}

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
