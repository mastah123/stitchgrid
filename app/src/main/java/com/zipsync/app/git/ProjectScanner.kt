package com.zipsync.app.git

import com.zipsync.app.model.Project
import com.zipsync.app.zip.ProjectMatcher
import java.io.File

object ProjectScanner {
    /** Match percentage for each project. Unreadable clones score 0. */
    fun scores(zipPaths: Set<String>, projects: List<Project>): Map<String, Int> =
        projects.associate { project ->
            project.id to runCatching { ProjectMatcher.score(zipPaths, repoPaths(File(project.folder))) }.getOrDefault(0)
        }

    private fun repoPaths(folder: File): Set<String> =
        GitAccess.open(folder).use { HeadTree.files(it.repository).keys.toSet() }
}
