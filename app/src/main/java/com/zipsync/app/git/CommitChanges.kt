package com.zipsync.app.git

import org.eclipse.jgit.revwalk.RevWalk
import java.io.File

/** The files a single commit changed, with line counts and diffs, compared with its first parent. */
object CommitChanges {
    fun read(folder: File, commitId: String): List<FileChange> = GitAccess.open(folder).use { git ->
        val repository = git.repository
        val id = repository.resolve(commitId) ?: throw RepoException("This commit is no longer in the clone.")
        RevWalk(repository).use { walk ->
            val commit = walk.parseCommit(id)
            val parentTree = if (commit.parentCount > 0) walk.parseCommit(commit.getParent(0).id).tree.id else null
            DiffReader.read(repository, parentTree, commit.tree.id).changes
        }
    }
}
