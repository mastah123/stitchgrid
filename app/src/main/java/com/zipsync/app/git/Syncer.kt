package com.zipsync.app.git

import org.eclipse.jgit.api.Git
import org.eclipse.jgit.api.MergeCommand
import org.eclipse.jgit.api.ResetCommand
import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.revwalk.RevWalk
import org.eclipse.jgit.transport.RefSpec
import java.io.File

sealed interface SyncState {
    data object Ready : SyncState
    data class Uncommitted(val files: List<String>) : SyncState
    /** Local commits that GitHub does not have. [diverged] means GitHub also moved on. */
    data class Unpushed(val diverged: Boolean) : SyncState
}

/** Brings a clone up to date without ever merging or rewriting anything on its own. */
class Syncer(private val token: String?) {

    fun sync(folder: File, url: String, branch: String): SyncState = GitAccess.open(folder).use { git ->
        val repository = git.repository
        if (repository.branch != branch) {
            throw RepoException("This clone is on branch \"${repository.branch}\", not \"$branch\".")
        }
        if (repository.repositoryState != org.eclipse.jgit.lib.RepositoryState.SAFE) {
            throw RepoException("Git is in the middle of another operation (merge or rebase). Finish it first.")
        }
        git.fetch()
            .setRemote(url)
            .setRefSpecs(RefSpec("+refs/heads/*:refs/remotes/origin/*"))
            .setRemoveDeletedRefs(true)
            .setCredentialsProvider(GitAccess.credentials(token))
            .call()

        val dirty = uncommitted(git)
        if (dirty.isNotEmpty()) return SyncState.Uncommitted(dirty)

        val head = repository.resolve(Constants.HEAD)
        val remote = repository.resolve(remoteRef(branch))
        when {
            head == remote -> SyncState.Ready
            remote == null -> SyncState.Unpushed(diverged = false)
            head == null -> {
                git.reset().setMode(ResetCommand.ResetType.HARD).setRef(remote.name).call()
                SyncState.Ready
            }
            else -> RevWalk(repository).use { walk ->
                val local = walk.parseCommit(head)
                val upstream = walk.parseCommit(remote)
                if (walk.isMergedInto(local, upstream)) {
                    val result = git.merge().include(remote).setFastForward(MergeCommand.FastForwardMode.FF_ONLY).call()
                    if (!result.mergeStatus.isSuccessful) throw RepoException("Couldn't update the clone: ${result.mergeStatus}")
                    SyncState.Ready
                } else {
                    walk.reset()
                    val ahead = walk.isMergedInto(walk.parseCommit(remote), walk.parseCommit(head))
                    SyncState.Unpushed(diverged = !ahead)
                }
            }
        }
    }

    /** Destructive. Call only after the user confirms. Ignored files are left alone. */
    fun discardUncommitted(folder: File) = GitAccess.open(folder).use { git ->
        if (git.repository.resolve(Constants.HEAD) != null) {
            git.reset().setMode(ResetCommand.ResetType.HARD).call()
        } else {
            git.repository.lockDirCache().apply { clear(); write(); commit() }
        }
        git.clean().setCleanDirectories(true).setForce(true).call()
        Unit
    }

    /** Destructive. Resets the branch to GitHub's version. Call only after the user confirms. */
    fun discardLocalCommits(folder: File, branch: String) = GitAccess.open(folder).use { git ->
        val remote = git.repository.resolve(remoteRef(branch))
            ?: throw RepoException("GitHub has no \"$branch\" branch yet, so there is nothing to reset to.")
        git.reset().setMode(ResetCommand.ResetType.HARD).setRef(remote.name).call()
        Unit
    }

    private fun uncommitted(git: Git): List<String> {
        val s = git.status().call()
        return (s.added + s.changed + s.removed + s.modified + s.missing + s.untracked + s.conflicting)
            .distinct().sorted()
    }

    companion object {
        fun remoteRef(branch: String) = "refs/remotes/origin/$branch"
    }
}
