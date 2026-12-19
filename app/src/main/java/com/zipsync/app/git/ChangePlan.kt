package com.zipsync.app.git

import com.zipsync.app.zip.ZipItem

enum class ChangeType { ADDED, CHANGED, DELETED }

data class FileChange(
    val path: String,
    val type: ChangeType,
    val linesAdded: Int,
    val linesRemoved: Int,
    val patch: String,
)

/** What committing a zip would do. Building a plan does not modify the project folder. */
data class ChangePlan(
    val baseCommit: String?,
    val treeId: String,
    val changes: List<FileChange>,
    val writes: List<ZipItem>,
    val skipped: List<String>,
    val trackedFiles: Int,
    val secrets: List<String>,
    val suggestedMessage: String?,
    /** Every file path in the last commit, so checks can tell which files the project already has. */
    val trackedPaths: Set<String> = emptySet(),
) {
    fun count(type: ChangeType): Int = changes.count { it.type == type }

    val summary: String
        get() = "${count(ChangeType.ADDED)} added, ${count(ChangeType.CHANGED)} changed, " +
            "${count(ChangeType.DELETED)} deleted · +${changes.sumOf { it.linesAdded }} " +
            "−${changes.sumOf { it.linesRemoved }} lines"
}
