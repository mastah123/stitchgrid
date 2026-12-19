package com.zipsync.app.git

import org.eclipse.jgit.ignore.IgnoreNode
import java.io.ByteArrayInputStream

/** Evaluates .gitignore files for paths that may not exist on disk yet. */
class IgnoreRules(gitignores: Map<String, ByteArray>, exclude: ByteArray?) {
    private val nodes = gitignores.mapValues { parse(it.value) }
    private val excludeNode = exclude?.let(::parse)

    fun isIgnored(path: String): Boolean {
        val parts = path.split('/')
        return parts.indices.any { matches(parts.subList(0, it + 1), directory = it < parts.lastIndex) }
    }

    private fun matches(parts: List<String>, directory: Boolean): Boolean {
        for (depth in parts.size - 1 downTo 0) {
            val node = nodes[parts.take(depth).joinToString("/")] ?: continue
            when (node.isIgnored(parts.drop(depth).joinToString("/"), directory)) {
                IgnoreNode.MatchResult.IGNORED -> return true
                IgnoreNode.MatchResult.NOT_IGNORED -> return false
                else -> Unit
            }
        }
        return excludeNode?.isIgnored(parts.joinToString("/"), directory) == IgnoreNode.MatchResult.IGNORED
    }

    private fun parse(bytes: ByteArray) = IgnoreNode().apply { parse(ByteArrayInputStream(bytes)) }
}
