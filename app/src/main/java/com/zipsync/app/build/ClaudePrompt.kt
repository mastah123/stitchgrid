package com.zipsync.app.build

object ClaudePrompt {
    fun forFailure(record: BuildRecord): String {
        val failure = record.failure
        return buildString {
            appendLine("The GitHub Actions build failed. Fix only what this log shows.")
            appendLine("Repository: ${record.owner}/${record.repo}")
            appendLine("Commit: ${record.sha.take(7)}")
            appendLine("Job: ${failure?.job ?: "unknown"}")
            appendLine("Failed step: ${failure?.step ?: "unknown"}")
            appendLine()
            appendLine("Error lines:")
            appendLine("```")
            failure?.errorLines?.forEach(::appendLine)
            appendLine("```")
        }
    }
}
