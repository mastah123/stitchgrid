package com.zipsync.app.model

/** Helpers for moving around a diff. */
object DiffNav {
    private fun changed(line: String) =
        (line.startsWith("+") && !line.startsWith("+++")) || (line.startsWith("-") && !line.startsWith("---"))

    /** Indexes of the first line of each block of changed lines. */
    fun changeStarts(lines: List<String>): List<Int> =
        lines.indices.filter { changed(lines[it]) && (it == 0 || !changed(lines[it - 1])) }

    /** The next block start after [current], wrapping to the first; -1 when there are no changes. */
    fun next(starts: List<Int>, current: Int): Int =
        starts.firstOrNull { it > current } ?: starts.firstOrNull() ?: -1

    /** Only the changed lines and the @@ headers. */
    fun changesOnly(lines: List<String>): List<String> =
        lines.filter { changed(it) || it.startsWith("@@") }
}
