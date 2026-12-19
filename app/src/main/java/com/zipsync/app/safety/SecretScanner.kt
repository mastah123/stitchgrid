package com.zipsync.app.safety

/** A heuristic check for credentials. It cannot find every secret. */
object SecretScanner {
    private val fileNames = Regex(
        """(?i).*\.(jks|keystore|p12|pfx|pem|key)$|^\.env(\..+)?$|^id_(rsa|ed25519|ecdsa)$|.*secrets?\.(txt|json|properties)$""",
    )
    private val contents = listOf(
        "GitHub token" to Regex("""gh[pousr]_[A-Za-z0-9]{36}|github_pat_[A-Za-z0-9_]{60,}"""),
        "private key" to Regex("""-----BEGIN [A-Z ]*PRIVATE KEY-----"""),
        "AWS access key" to Regex("""AKIA[0-9A-Z]{16}"""),
        "Google API key" to Regex("""AIza[0-9A-Za-z_-]{35}"""),
        "API secret key" to Regex("""sk-(ant-)?[A-Za-z0-9_-]{32,}"""),
        "Slack token" to Regex("""xox[abp]-[A-Za-z0-9-]{20,}"""),
    )

    /** Describes anything suspicious that this change introduces. */
    fun scan(path: String, newText: String, oldText: String): List<String> {
        val findings = mutableListOf<String>()
        if (fileNames.matches(path.substringAfterLast('/'))) findings += "$path looks like a secret file"
        contents.forEach { (label, pattern) ->
            val known = pattern.findAll(oldText).map { it.value }.toSet()
            if (pattern.findAll(newText).any { it.value !in known }) findings += "$path may contain a $label"
        }
        return findings
    }
}
