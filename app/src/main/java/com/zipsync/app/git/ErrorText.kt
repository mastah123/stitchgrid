package com.zipsync.app.git

object ErrorText {
    /** Turns a Git or network failure into a readable message that never contains the token. */
    fun describe(error: Throwable, token: String?): String {
        val chain = generateSequence(error) { it.cause }.toList()
        val raw = chain.mapNotNull { it.message }.distinct().joinToString("\n")
        val text = when {
            chain.any { it is java.net.UnknownHostException } -> "No connection to GitHub. Check your internet."
            raw.contains("not authorized", true) || raw.contains("Authentication is required", true) ->
                "GitHub refused access. Check the token and that it includes this repository."
            raw.isBlank() -> error.javaClass.simpleName
            else -> raw
        }
        return if (token.isNullOrEmpty()) text else text.replace(token, "***")
    }
}
