package com.zipsync.app.model

data class RepoUrl(val owner: String, val repo: String) {
    val cloneUrl: String get() = "https://github.com/$owner/$repo.git"

    fun matches(other: RepoUrl): Boolean =
        owner.equals(other.owner, ignoreCase = true) && repo.equals(other.repo, ignoreCase = true)

    companion object {
        private val pattern =
            Regex("""^(?:https://(?:www\.)?github\.com/|git@github\.com:)([A-Za-z0-9-]+)/([A-Za-z0-9._-]+?)(?:\.git)?/?$""")

        fun parse(text: String): RepoUrl? {
            val match = pattern.matchEntire(text.trim()) ?: return null
            val (owner, repo) = match.destructured
            if (repo == "." || repo == "..") return null
            return RepoUrl(owner, repo)
        }
    }
}
