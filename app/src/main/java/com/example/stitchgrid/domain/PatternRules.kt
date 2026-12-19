package com.example.stitchgrid.domain

/** Validation limits and helpers shared by the UI and the storage layer. */
object PatternRules {
    const val MIN_SIZE = 1
    const val MAX_SIZE = 250
    const val MAX_NAME_LENGTH = 60
    const val MAX_FOLDER_LENGTH = 40

    fun isValidName(raw: String): Boolean = raw.isNotBlank()

    /** Trims whitespace and caps the length. */
    fun normalizeName(raw: String): String = raw.trim().take(MAX_NAME_LENGTH).trim()

    /** Folder names are single-line: spaces are trimmed and collapsed. Blank means "no folder". */
    fun normalizeFolder(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ").take(MAX_FOLDER_LENGTH).trim()

    /** Returns the size when [text] is a whole number within the allowed range, otherwise null. */
    fun parseSize(text: String): Int? =
        text.trim().toIntOrNull()?.takeIf { it in MIN_SIZE..MAX_SIZE }
}
