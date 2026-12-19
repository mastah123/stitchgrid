package com.zipsync.app.data

import com.zipsync.app.model.ProjectValidator

data class MergeResult(val library: ProjectLibrary, val added: Int, val updated: Int, val skipped: List<String>)

object BackupMerger {
    /** Adds or replaces projects by id, skipping any whose folder or URL is not valid on this phone. */
    fun merge(current: ProjectLibrary, backup: Backup, storageRoot: String): MergeResult {
        var projects = current.projects
        var added = 0
        var updated = 0
        val skipped = mutableListOf<String>()
        backup.projects.forEach { incoming ->
            val problem = ProjectValidator.validate(incoming, projects, storageRoot)
            when {
                problem != null -> skipped += "${incoming.name}: $problem"
                projects.any { it.id == incoming.id } -> {
                    projects = projects.map { if (it.id == incoming.id) incoming else it }
                    updated++
                }
                else -> {
                    projects = projects + incoming
                    added++
                }
            }
        }
        return MergeResult(current.copy(projects = projects), added, updated, skipped)
    }
}
