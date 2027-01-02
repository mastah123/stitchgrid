package com.example.stitchgrid.domain.library

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternSummary

/** Searching and folder filtering for the library list. */
object LibraryFilter {
    /** The folder filter value that means "patterns that are not in a folder". */
    const val UNFILED = ""

    /** The folder names in use, sorted without regard to case. */
    fun folders(patterns: List<PatternSummary>): List<String> =
        patterns.map { it.folder }
            .filter { it.isNotBlank() }
            .distinct()
            .sortedWith(String.CASE_INSENSITIVE_ORDER)

    /** The folders of [patterns] and the hand-made [extra] ones, each once, sorted without regard to case. */
    fun allFolders(patterns: List<PatternSummary>, extra: Set<String>): List<String> =
        (folders(patterns) + extra.filter { it.isNotBlank() }).distinct().sortedWith(String.CASE_INSENSITIVE_ORDER)

    /**
     * Patterns whose name or folder contains every word of [query] (ignoring case), limited to
     * favorites when [favoritesOnly] is set, to the [crafts] (all when empty) and to [folder]: null for all patterns, [UNFILED] for those without a folder, otherwise that folder.
     */
    fun apply(
        patterns: List<PatternSummary>,
        query: String,
        folder: String?,
        favoritesOnly: Boolean = false,
        crafts: Set<CraftType> = emptySet(),
    ): List<PatternSummary> {
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return patterns.filter { p ->
            val inFolder = when (folder) {
                null -> true
                UNFILED -> p.folder.isBlank()
                else -> p.folder == folder
            }
            (!favoritesOnly || p.favorite) && (crafts.isEmpty() || p.craftType in crafts) && inFolder && words.all { w -> p.name.lowercase().contains(w) || p.folder.lowercase().contains(w) }
        }
    }

    /** [selected] when it still exists, otherwise null (show everything). */
    fun validFolder(selected: String?, patterns: List<PatternSummary>): String? = when (selected) {
        null -> null
        UNFILED -> if (patterns.any { it.folder.isBlank() } && patterns.any { it.folder.isNotBlank() }) UNFILED else null
        else -> if (patterns.any { it.folder == selected }) selected else null
    }
}
