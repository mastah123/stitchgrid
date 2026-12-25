package com.example.stitchgrid.domain

/**
 * Which functions a craft offers. Each craft only shows the functions that make sense for it,
 * so a pixel picture is not cluttered with stitching tools.
 */
data class CraftCapabilities(
    /** Half and quarter stitches. */
    val halfAndQuarterStitches: Boolean,
    /** Backstitch lines. */
    val backstitch: Boolean,
    /** Tick-off tracking, progress, time and speed. */
    val tracking: Boolean,
    /** Showing a symbol on each color. */
    val symbols: Boolean,
)

fun CraftType.capabilities(): CraftCapabilities = when (this) {
    CraftType.CROSS_STITCH -> CraftCapabilities(
        halfAndQuarterStitches = true,
        backstitch = true,
        tracking = true,
        symbols = true,
    )
    CraftType.PIXEL -> CraftCapabilities(
        halfAndQuarterStitches = false,
        backstitch = false,
        tracking = false,
        symbols = false,
    )
    CraftType.CROCHET, CraftType.BEADING, CraftType.BRACELET, CraftType.PERLER, CraftType.EMBROIDERY, CraftType.OTHER -> CraftCapabilities(
        halfAndQuarterStitches = false,
        backstitch = false,
        tracking = true,
        symbols = true,
    )
}
