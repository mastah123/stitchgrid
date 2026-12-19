package com.zipsync.app.model

/** Fills a project's commit message template. Placeholders: {message}, {project}, {date}. */
object MessageTemplate {
    val presets = listOf("", "feat: {message}", "fix: {message}", "[{project}] {message}", "{message} ({date})")

    fun apply(template: String, message: String, project: String, date: String): String {
        val pattern = template.trim()
        if (pattern.isEmpty()) return message
        val filled = pattern.replace("{project}", project).replace("{date}", date)
        return if ("{message}" in filled) filled.replace("{message}", message) else "$filled $message"
    }
}
