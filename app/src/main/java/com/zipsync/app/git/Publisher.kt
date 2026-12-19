package com.zipsync.app.git

import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.transport.RefSpec
import org.eclipse.jgit.transport.RemoteRefUpdate
import java.io.File

class Publisher(private val token: String?) {

    /** Pushes the branch. Never forces. Returns the pushed commit id. */
    fun push(folder: File, url: String, branch: String): String = GitAccess.open(folder).use { git ->
        val head = git.repository.resolve(Constants.HEAD) ?: throw RepoException("There is nothing to push.")
        val ref = Constants.R_HEADS + branch
        val updates = git.push()
            .setRemote(url)
            .setRefSpecs(RefSpec("$ref:$ref"))
            .setForce(false)
            .setCredentialsProvider(GitAccess.credentials(token))
            .call()
            .flatMap { it.remoteUpdates }
        val failed = updates.firstOrNull {
            it.status != RemoteRefUpdate.Status.OK && it.status != RemoteRefUpdate.Status.UP_TO_DATE
        }
        if (failed != null) {
            throw RepoException(
                if (failed.status == RemoteRefUpdate.Status.REJECTED_NONFASTFORWARD) {
                    "Push rejected: GitHub has newer commits."
                } else {
                    "Push rejected: ${failed.message ?: failed.status.name}"
                },
            )
        }
        if (updates.isEmpty()) throw RepoException("GitHub did not confirm the push.")
        git.repository.updateRef(Syncer.remoteRef(branch)).apply { setNewObjectId(head); forceUpdate() }
        head.name
    }
}
