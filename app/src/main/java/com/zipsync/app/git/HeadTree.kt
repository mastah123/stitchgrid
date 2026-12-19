package com.zipsync.app.git

import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.lib.FileMode
import org.eclipse.jgit.lib.ObjectId
import org.eclipse.jgit.lib.Repository
import org.eclipse.jgit.revwalk.RevWalk
import org.eclipse.jgit.treewalk.TreeWalk

data class TreeFile(val mode: FileMode, val id: ObjectId)

object HeadTree {
    /** Every file in the current commit; empty for a repository without commits. */
    fun files(repository: Repository): Map<String, TreeFile> {
        val head = repository.resolve(Constants.HEAD) ?: return emptyMap()
        val files = linkedMapOf<String, TreeFile>()
        RevWalk(repository).use { walk ->
            TreeWalk(repository).use { tree ->
                tree.addTree(walk.parseCommit(head).tree)
                tree.isRecursive = true
                while (tree.next()) files[tree.pathString] = TreeFile(tree.getFileMode(0), tree.getObjectId(0))
            }
        }
        return files
    }
}
