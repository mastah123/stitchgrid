package com.zipsync.app.git

import org.eclipse.jgit.api.ResetCommand
import org.eclipse.jgit.lib.CommitBuilder
import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.lib.PersonIdent
import org.eclipse.jgit.lib.RefUpdate
import org.eclipse.jgit.revwalk.RevWalk
import java.io.File

object Reverter {
    /**
     * Adds a commit that reverses the latest commit, then updates the files to match.
     * History is never rewritten. Returns the new commit id.
     */
    fun undoLatest(folder: File, identity: GitIdentity = GitIdentity.DEFAULT): String = GitAccess.open(folder).use { git ->
        val repository = git.repository
        if (!git.status().call().isClean) {
            throw RepoException("The folder has uncommitted changes. Import or discard them first.")
        }
        val headId = repository.resolve(Constants.HEAD) ?: throw RepoException("There is nothing to undo.")
        RevWalk(repository).use { walk ->
            val head = walk.parseCommit(headId)
            when (head.parentCount) {
                0 -> throw RepoException("The first commit can't be undone.")
                1 -> Unit
                else -> throw RepoException("Merge commits can't be undone here.")
            }
            val parent = walk.parseCommit(head.getParent(0))
            val author = PersonIdent(identity.name, identity.email)
            val revert = CommitBuilder().apply {
                setTreeId(parent.tree.id)
                setParentId(head)
                setAuthor(author)
                setCommitter(author)
                message = "Revert \"${head.shortMessage}\"\n\nThis reverts commit ${head.name}.\n"
            }
            val newId = repository.newObjectInserter().use { inserter ->
                inserter.insert(revert).also { inserter.flush() }
            }
            val update = repository.updateRef(Constants.HEAD).apply {
                setNewObjectId(newId)
                setExpectedOldObjectId(headId)
                setRefLogMessage("zipship: undo", false)
            }
            val result = update.update(walk)
            if (result != RefUpdate.Result.FAST_FORWARD) throw RepoException("Couldn't record the undo: $result")
            git.reset().setMode(ResetCommand.ResetType.HARD).call()
            newId.name
        }
    }
}
