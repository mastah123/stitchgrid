package com.example.stitchgrid.domain.tracking

/** Short notes attached to rows of a pattern (row index starting at 0). Pure helpers. */
object RowNotes {
    const val MAX_LENGTH = 200

    fun normalize(text: String): String = text.trim().take(MAX_LENGTH)

    /** [notes] with the note of [row] set to [text]; a blank text removes it. */
    fun with(notes: Map<Int, String>, row: Int, text: String): Map<Int, String> {
        val clean = normalize(text)
        return if (clean.isEmpty()) notes - row else notes + (row to clean)
    }

    /** Notes moved down by [offset] rows (up when negative); notes outside 0 until [height] are dropped. */
    fun shifted(notes: Map<Int, String>, offset: Int, height: Int): Map<Int, String> =
        notes.mapKeys { it.key + offset }.filterKeys { it in 0 until height }

    /** Keeps only notes for rows 0 until [height], with cleaned-up text. Used when reading files. */
    fun sanitized(notes: Map<Int, String>, height: Int): Map<Int, String> =
        notes.mapValues { normalize(it.value) }.filter { it.key in 0 until height && it.value.isNotEmpty() }
}
