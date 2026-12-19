package com.zipsync.app.model

/** Words for the "How to get a token" guide. */
object TokenGuideText {
    const val SIGNUP_URL = "https://github.com/signup"
    const val TOKEN_URL = "https://github.com/settings/personal-access-tokens/new"

    val permissions = listOf(
        "Contents" to "Read and write",
        "Workflows" to "Read and write",
        "Actions" to "Read-only",
        "Metadata" to "Read-only (added automatically)",
    )

    val steps = listOf(
        "Open the token page and sign in. Name the token ZipSync.",
        "Expiration: choose 30, 60 or 90 days (90 is a good choice). ZipSync shows the days left and warns you a week before.",
        "Repository access: choose Only select repositories and pick your projects, or All repositories.",
        "Permissions: tap Add permissions, tick Contents, Workflows and Actions, then set the access for each as listed below.",
        "Tap Generate token and copy it. GitHub shows it only once.",
        "Come back here, paste it into Token and tap Check and save.",
    )

    fun copyText(): String = permissions.joinToString("\n") { (name, access) -> "$name: $access" }
}
