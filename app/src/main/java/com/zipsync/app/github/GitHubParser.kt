package com.zipsync.app.github

import com.google.gson.JsonParser

data class Account(val login: String, val id: Long)

data class GitHubRepo(val fullName: String, val cloneUrl: String, val defaultBranch: String, val isPrivate: Boolean)

object GitHubParser {
    fun account(body: String): Account {
        val user = JsonParser.parseString(body).asJsonObject
        return Account(user.get("login").asString, user.get("id").asLong)
    }

    fun repos(body: String): List<GitHubRepo> = JsonParser.parseString(body).asJsonArray.map { element ->
        val o = element.asJsonObject
        GitHubRepo(
            fullName = o.get("full_name").asString,
            cloneUrl = o.get("clone_url").asString,
            defaultBranch = o.get("default_branch").asString,
            isPrivate = o.get("private").asBoolean,
        )
    }
}
