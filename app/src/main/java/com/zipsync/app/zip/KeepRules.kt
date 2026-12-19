package com.zipsync.app.zip

/** Paths that clean extraction must never delete. "dir/", "path/file" and "*" wildcards are supported. */
class KeepRules(entries: List<String>) {
    private val rules = entries.map { it.trim().removePrefix("/").removeSuffix("/") }.filter { it.isNotEmpty() }

    fun keeps(path: String): Boolean = rules.any { rule ->
        if ('*' in rule) {
            val pattern = Regex(rule.split('*').joinToString(".*") { Regex.escape(it) })
            pattern.matches(path) || ('/' !in rule && pattern.matches(path.substringAfterLast('/')))
        } else {
            path == rule || path.startsWith("$rule/")
        }
    }
}
