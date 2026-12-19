package com.zipsync.app.git

import com.zipsync.app.model.ProjectSettings
import com.zipsync.app.zip.KeepRules
import com.zipsync.app.zip.ZipContents
import com.zipsync.app.zip.ZipItem
import org.eclipse.jgit.dircache.DirCache
import org.eclipse.jgit.dircache.DirCacheEntry
import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.lib.FileMode
import org.eclipse.jgit.lib.Repository
import java.io.File
import java.util.zip.ZipFile

/** Works out the new commit tree from the current commit and a validated zip. */
object ChangePlanner {

    fun plan(folder: File, zip: File, contents: ZipContents, settings: ProjectSettings): ChangePlan =
        GitAccess.open(folder).use { git ->
            val repository = git.repository
            val head = HeadTree.files(repository)
            ZipFile(zip).use { archive ->
                fun bytes(item: ZipItem) = archive.getInputStream(archive.getEntry(item.entryName)).use { it.readBytes() }
                build(repository, folder, head, contents, settings, ::bytes)
            }
        }

    private fun build(
        repository: Repository,
        folder: File,
        head: Map<String, TreeFile>,
        contents: ZipContents,
        settings: ProjectSettings,
        bytes: (ZipItem) -> ByteArray,
    ): ChangePlan {
        val incoming = contents.items.associateBy { it.path }
        val keep = KeepRules(settings.keepList)
        val result = sortedMapOf<String, TreeFile>()
        head.forEach { (path, file) ->
            if (!settings.cleanExtract || path in incoming || keep.keeps(path) || file.mode == FileMode.GITLINK) {
                result[path] = file
            }
        }

        val ignores = ignoreRules(repository, result, incoming, bytes)
        val writes = mutableListOf<ZipItem>()
        val skipped = mutableListOf<String>()
        repository.newObjectInserter().use { inserter ->
            contents.items.forEach { item ->
                val old = head[item.path]
                if (old == null) {
                    // The folder is clean before planning, so an existing untracked file is an ignored one.
                    if (File(folder, item.path).isFile) {
                        skipped += item.path
                        return@forEach
                    }
                    if (ignores.isIgnored(item.path)) {
                        writes += item
                        return@forEach
                    }
                }
                if (old?.mode == FileMode.GITLINK) throw RepoException("The zip replaces a submodule: ${item.path}")
                val id = inserter.insert(Constants.OBJ_BLOB, bytes(item))
                val mode = if (item.executable || old?.mode == FileMode.EXECUTABLE_FILE) {
                    FileMode.EXECUTABLE_FILE
                } else {
                    FileMode.REGULAR_FILE
                }
                result[item.path] = TreeFile(mode, id)
                if (old == null || old.id != id) writes += item
            }
            checkCollisions(folder, head.keys, result.keys, writes)

            val index = DirCache.newInCore()
            val builder = index.builder()
            result.forEach { (path, file) ->
                builder.add(DirCacheEntry(path).apply { fileMode = file.mode; setObjectId(file.id) })
            }
            builder.finish()
            val tree = index.writeTree(inserter)
            inserter.flush()

            val base = repository.resolve(Constants.HEAD)
            val baseTree = repository.resolve("${Constants.HEAD}^{tree}")
            val diff = DiffReader.read(repository, baseTree, tree)
            return ChangePlan(
                base?.name, tree.name, diff.changes, writes, skipped,
                head.size, diff.secrets, contents.commitMessage, head.keys.toSet(),
            )
        }
    }

    private fun ignoreRules(
        repository: Repository,
        kept: Map<String, TreeFile>,
        incoming: Map<String, ZipItem>,
        bytes: (ZipItem) -> ByteArray,
    ): IgnoreRules {
        fun isIgnoreFile(path: String) = path == ".gitignore" || path.endsWith("/.gitignore")
        val files = mutableMapOf<String, ByteArray>()
        kept.filterKeys(::isIgnoreFile).forEach { (path, file) -> files[parent(path)] = repository.open(file.id).bytes }
        incoming.filterKeys(::isIgnoreFile).forEach { (path, item) -> files[parent(path)] = bytes(item) }
        val exclude = File(repository.directory, "info/exclude").takeIf { it.isFile }?.readBytes()
        return IgnoreRules(files, exclude)
    }

    private fun checkCollisions(folder: File, before: Set<String>, after: Set<String>, writes: List<ZipItem>) {
        val removed = before - after
        (after + writes.map { it.path }).forEach { path ->
            var parent = parent(path)
            while (parent.isNotEmpty()) {
                if (parent in after || (File(folder, parent).isFile && parent !in removed)) {
                    throw RepoException("\"$parent\" is a file in the project but a folder in the zip.")
                }
                parent = parent(parent)
            }
        }
        writes.forEach { item ->
            val target = File(folder, item.path)
            if (target.isDirectory && target.walk().filter { it.isFile }
                    .any { it.relativeTo(folder).invariantSeparatorsPath !in removed }
            ) {
                throw RepoException("\"${item.path}\" is a folder with files that must be kept.")
            }
        }
    }

    private fun parent(path: String) = path.substringBeforeLast('/', "")
}
