package com.zipsync.app.git

import com.zipsync.app.safety.SecretScanner
import org.eclipse.jgit.diff.DiffEntry
import org.eclipse.jgit.diff.DiffFormatter
import org.eclipse.jgit.diff.RawText
import org.eclipse.jgit.lib.ObjectId
import org.eclipse.jgit.lib.Repository
import org.eclipse.jgit.treewalk.AbstractTreeIterator
import org.eclipse.jgit.treewalk.CanonicalTreeParser
import org.eclipse.jgit.treewalk.EmptyTreeIterator
import java.io.ByteArrayOutputStream

data class DiffResult(val changes: List<FileChange>, val secrets: List<String>)

object DiffReader {
    private const val MAX_SHOWN = 512 * 1024
    private const val MAX_SCANNED = 2 * 1024 * 1024

    fun read(repository: Repository, oldTree: ObjectId?, newTree: ObjectId): DiffResult {
        val output = ByteArrayOutputStream()
        val secrets = mutableListOf<String>()
        DiffFormatter(output).use { formatter ->
            formatter.setRepository(repository)
            val changes = formatter.scan(iterator(repository, oldTree), iterator(repository, newTree)).map { entry ->
                val deleted = entry.changeType == DiffEntry.ChangeType.DELETE
                val added = entry.changeType == DiffEntry.ChangeType.ADD
                val path = if (deleted) entry.oldPath else entry.newPath
                val oldBytes = if (added) ByteArray(0) else load(repository, entry.oldId.toObjectId())
                val newBytes = if (deleted) ByteArray(0) else load(repository, entry.newId.toObjectId())
                if (!deleted) {
                    secrets += SecretScanner.scan(path, newBytes.decodeToString(), oldBytes.decodeToString())
                }

                var plus = 0
                var minus = 0
                val patch = if (maxOf(oldBytes.size, newBytes.size) > MAX_SHOWN) {
                    "File too large to show."
                } else if (RawText.isBinary(oldBytes) || RawText.isBinary(newBytes)) {
                    "Binary file."
                } else {
                    formatter.toFileHeader(entry).toEditList().forEach { plus += it.lengthB; minus += it.lengthA }
                    output.reset()
                    formatter.format(entry)
                    formatter.flush()
                    output.toByteArray().decodeToString()
                }
                val type = when {
                    added -> ChangeType.ADDED
                    deleted -> ChangeType.DELETED
                    else -> ChangeType.CHANGED
                }
                FileChange(path, type, plus, minus, patch)
            }
            return DiffResult(changes, secrets)
        }
    }

    private fun iterator(repository: Repository, tree: ObjectId?): AbstractTreeIterator =
        if (tree == null) EmptyTreeIterator()
        else repository.newObjectReader().use { CanonicalTreeParser(null, it, tree) }

    private fun load(repository: Repository, id: ObjectId): ByteArray {
        val loader = repository.open(id)
        return if (loader.size > MAX_SCANNED) ByteArray(0) else loader.bytes
    }
}
