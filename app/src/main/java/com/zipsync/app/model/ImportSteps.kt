package com.zipsync.app.model

/** The five steps of an import, in order, and which one a progress line belongs to. */
object ImportSteps {
    val names = listOf("Check zip", "Sync", "Scan", "Review", "Push")
    const val REVIEW = 3
    const val PUSH = 4

    /** Index of the step a progress line such as "Syncing with GitHub…" belongs to. */
    fun forProgress(text: String): Int = when {
        text.startsWith("Checking") -> 0
        text.startsWith("Syncing") -> 1
        text.startsWith("Scanning") -> 2
        else -> PUSH // Extracting, Committing, Pushing and Discarding all happen after the review.
    }
}
