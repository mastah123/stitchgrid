package com.example.stitchgrid.domain

/**
 * The symbols that can be assigned to palette colors. Letters that are easy to confuse
 * (I, O, Q) are left out, and only widely supported characters are used.
 */
object SymbolPool {
    val symbols: List<String> =
        ("ABCDEFGHJKLMNPRSTUVWXYZ" + "23456789" + "#@%&*+=?" + "abdeghnqrt").map { it.toString() } +
            listOf("●", "■", "▲", "◆", "★")

    /** The most colors a palette can hold, because every color needs its own symbol. */
    val MAX_COLORS: Int get() = symbols.size

    /** The first symbol not in [used], or null when all are taken. */
    fun nextFree(used: Collection<String>): String? = symbols.firstOrNull { it !in used }
}
