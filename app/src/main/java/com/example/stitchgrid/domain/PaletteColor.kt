package com.example.stitchgrid.domain

import kotlinx.serialization.Serializable

/**
 * One color in a pattern's palette. A color's position in the palette is its index,
 * which cells, partial stitches and backstitches refer to.
 *
 * [brand] and [code] are optional thread details (for example DMC 310).
 */
@Serializable
data class PaletteColor(
    val argb: Int,
    val symbol: String,
    val name: String? = null,
    val brand: String? = null,
    val code: String? = null,
)
