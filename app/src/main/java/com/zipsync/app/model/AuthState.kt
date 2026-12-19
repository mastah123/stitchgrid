package com.zipsync.app.model

/** Whether the saved token can reach a repository. */
enum class AuthState(val label: String) {
    CHECKING("AUTH"),
    OK("AUTH"),
    REJECTED("Token rejected"),
    NO_ACCESS("No access"),
    NO_TOKEN("No token"),
    UNKNOWN("AUTH ?");

    companion object {
        /** [code] is GitHub's HTTP status for the repository request, or null when GitHub could not be reached. */
        fun fromHttp(code: Int?): AuthState = when (code) {
            null -> UNKNOWN
            in 200..299 -> OK
            401 -> REJECTED
            403, 404 -> NO_ACCESS
            else -> UNKNOWN
        }
    }
}
