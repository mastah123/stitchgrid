package com.zipsync.app.zip

/** Guesses which project a zip belongs to by comparing file paths. */
object ProjectMatcher {
    private const val MIN_PERCENT = 50
    private const val MIN_LEAD = 15

    /** 0 to 100: how much the zip and the repository share. */
    fun score(zipPaths: Set<String>, repoPaths: Set<String>): Int {
        if (zipPaths.isEmpty() || repoPaths.isEmpty()) return 0
        val shared = zipPaths.count { it in repoPaths }
        return shared * 200 / (zipPaths.size + repoPaths.size)
    }

    /** Returns a project id only when one match is both good and clearly ahead of the rest. */
    fun suggest(scores: Map<String, Int>): String? {
        val sorted = scores.entries.sortedByDescending { it.value }
        val best = sorted.firstOrNull() ?: return null
        val next = sorted.getOrNull(1)?.value ?: 0
        return best.key.takeIf { best.value >= MIN_PERCENT && best.value - next >= MIN_LEAD }
    }
}
