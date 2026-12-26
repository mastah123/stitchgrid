package com.example.stitchgrid.domain

/** The craft a pattern is made for. Each craft carries sensible default grid sizes. */
enum class CraftType(val defaultWidth: Int, val defaultHeight: Int) {
    PIXEL(32, 32),
    CROSS_STITCH(50, 50),
    PERLER(29, 29),
    CROCHET(60, 60),
    BEADING(30, 60),
    BRACELET(2, 30),
    EMBROIDERY(50, 50),
    OTHER(32, 32),
    ;

    companion object {
        /** Unknown or missing names fall back to [OTHER] so old data never crashes the app. */
        fun fromName(name: String): CraftType = entries.firstOrNull { it.name == name } ?: OTHER
    }
}
