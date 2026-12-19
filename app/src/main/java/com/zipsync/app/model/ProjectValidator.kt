package com.zipsync.app.model

import java.io.File

object ProjectValidator {
    /** Returns a message describing the first problem, or null when the project can be saved. */
    fun validate(project: Project, others: List<Project>, storageRoot: String): String? {
        if (project.name.isBlank()) return "Enter a project name."
        if (RepoUrl.parse(project.repoUrl) == null) {
            return "Enter a GitHub URL such as https://github.com/owner/repo"
        }
        if (!isValidBranch(project.branch)) return "Enter a valid branch name."
        if (project.folder.isBlank()) return "Choose a folder."

        val folder = File(project.folder).canonicalFile
        val root = File(storageRoot).canonicalFile
        if (folder == root || !folder.isInside(root)) {
            return "Choose a folder inside phone storage, not the storage root."
        }
        if (folder.isInside(File(root, "Android"))) return "Android system folders can't be used."

        val clash = others.filter { it.id != project.id }.firstOrNull {
            val other = File(it.folder).canonicalFile
            folder == other || folder.isInside(other) || other.isInside(folder)
        }
        return clash?.let { "This folder overlaps with the project \"${it.name}\"." }
    }

    fun isValidBranch(branch: String): Boolean =
        branch.isNotBlank() &&
            !branch.startsWith("-") && !branch.startsWith("/") &&
            !branch.endsWith("/") && !branch.endsWith(".") && !branch.endsWith(".lock") &&
            !branch.contains("..") && !branch.contains("//") && !branch.contains("@{") &&
            branch.none { it.isWhitespace() || it.isISOControl() || it in "~^:?*[\\" }

    private fun File.isInside(parent: File): Boolean = path.startsWith(parent.path + File.separator)
}
