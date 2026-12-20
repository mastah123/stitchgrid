package com.example.stitchgrid.ui.preview

import com.example.stitchgrid.domain.CraftType

/** How the preview draws the finished pattern. */
enum class PreviewStyle {
    /** Plain colored squares. */
    FLAT,

    /** Crossed threads on fabric. */
    STITCH,

    /** Round beads on a board. */
    BEAD;

    companion object {
        /** The style that matches the craft, used when the preview opens. */
        fun forCraft(craft: CraftType): PreviewStyle = when (craft) {
            CraftType.PERLER, CraftType.BEADING -> BEAD
            CraftType.CROSS_STITCH, CraftType.EMBROIDERY, CraftType.CROCHET -> STITCH
            CraftType.PIXEL, CraftType.OTHER -> FLAT
        }
    }
}
