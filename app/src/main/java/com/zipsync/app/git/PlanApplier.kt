package com.zipsync.app.git

import com.zipsync.app.zip.ZipItem
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.lib.ObjectId
import org.eclipse.jgit.lib.PersonIdent
import java.io.File
import java.util.zip.ZipFile

/** Writes an approved plan into the project folder and commits it. */
object PlanApplier {
    fun commit(
        folder: File,
        zip: File,
        plan: ChangePlan,
        message: String,
        identity: GitIdentity = GitIdentity.DEFAULT,
        onStep: (String) -> Unit = {},
    ): String =
        GitAccess.open(folder).use { git ->
            if (git.repository.resolve(Constants.HEAD)?.name != plan.baseCommit || !git.status().call().isClean) {
                throw RepoException("The project folder changed after the review. Start the import again.")
            }
            val deletions = plan.changes.filter { it.type == ChangeType.DELETED }.map { it.path }
            val created = plan.writes.map { it.path }.filterNot { File(folder, it).exists() }
            try {
                onStep("Deleting old files…")
                deletions.forEach { delete(folder, it) }
                onStep("Extracting…")
                write(folder, zip, plan.writes)
                onStep("Committing…")
                updateIndex(git, folder, ObjectId.fromString(plan.treeId))
                val author = PersonIdent(identity.name, identity.email)
                git.commit().setMessage(message).setAuthor(author).setCommitter(author).setSign(false).call().name
            } catch (e: Throwable) {
                rollBack(git, folder, plan, created)
                throw e
            }
        }

    private fun delete(folder: File, path: String) {
        val file = File(folder, path)
        if (file.exists() && !file.delete()) throw RepoException("Couldn't delete $path")
        var parent = file.parentFile
        while (parent != null && parent != folder && parent.list()?.isEmpty() == true) {
            parent.delete()
            parent = parent.parentFile
        }
    }

    private fun write(folder: File, zip: File, items: List<ZipItem>) {
        val root = folder.canonicalPath + File.separator
        ZipFile(zip).use { archive ->
            items.forEach { item ->
                val target = File(folder, item.path)
                if (!target.canonicalPath.startsWith(root)) throw RepoException("Unsafe path: ${item.path}")
                if (target.isDirectory) target.walkBottomUp().filter { it.isDirectory }.forEach { it.delete() }
                target.parentFile?.mkdirs()
                archive.getInputStream(archive.getEntry(item.entryName)).use { input ->
                    target.outputStream().use { input.copyTo(it) }
                }
            }
        }
    }

    private fun updateIndex(git: Git, folder: File, tree: ObjectId) {
        val repository = git.repository
        val index = repository.lockDirCache()
        try {
            val builder = index.builder()
            repository.newObjectReader().use { builder.addTree(ByteArray(0), 0, it, tree) }
            builder.finish()
            for (i in 0 until index.entryCount) {
                val entry = index.getEntry(i)
                val file = File(folder, entry.pathString)
                if (file.isFile) {
                    entry.setLength(file.length())
                    entry.setLastModified(java.nio.file.Files.getLastModifiedTime(file.toPath()).toInstant())
                }
            }
            index.write()
            if (!index.commit()) throw RepoException("Couldn't update the Git index.")
        } finally {
            index.unlock()
        }
    }

    /** The folder was clean before applying, so restoring HEAD only undoes this attempt. */
    private fun rollBack(git: Git, folder: File, plan: ChangePlan, created: List<String>) {
        runCatching {
            created.forEach { delete(folder, it) }
            if (plan.baseCommit == null) {
                git.repository.lockDirCache().apply { clear(); write(); commit() }
            } else {
                git.reset().setMode(org.eclipse.jgit.api.ResetCommand.ResetType.HARD).call()
            }
        }
    }
}
