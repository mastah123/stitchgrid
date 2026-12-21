package com.example.stitchgrid.domain

/** How one filled cell is drawn, so each craft looks like its own material. */
enum class CellStyle {
    /** A plain filled square (pixel art, other). */
    SQUARE,

    /** Two crossing thread strokes. */
    CROSS,

    /** A round bead with a hole, like a fuse bead. */
    ROUND_BEAD,

    /** A tall seed bead with a hole. */
    SEED_BEAD,

    /** A rounded stitch block with a thread line across it. */
    CROCHET,

    /** One slanted thread stroke. */
    THREAD,
}

fun CraftType.cellStyle(): CellStyle = when (this) {
    CraftType.CROSS_STITCH -> CellStyle.CROSS
    CraftType.PERLER -> CellStyle.ROUND_BEAD
    CraftType.BEADING -> CellStyle.SEED_BEAD
    CraftType.CROCHET -> CellStyle.CROCHET
    CraftType.EMBROIDERY -> CellStyle.THREAD
    CraftType.PIXEL, CraftType.OTHER -> CellStyle.SQUARE
}
