package com.example.stitchgrid.domain.export

/** File names for exported and shared patterns. */
object ExportFileName {
    /** A file name without characters that file systems dislike; "pattern" when nothing is left. */
    fun base(name: String): String =
        name.trim().replace(Regex("[^A-Za-z0-9 _-]"), "_").ifBlank { "pattern" }
}
