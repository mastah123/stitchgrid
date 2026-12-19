package com.zipsync.app.model

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.zipsync.app.build.BuildRecord
import com.zipsync.app.build.BuildState
import com.zipsync.app.build.BuildTiming

/** One finished build of a project, kept on the phone for the build history. */
data class BuildLogEntry(
    val sha: String,
    val startedAt: Long,
    val finishedAt: Long,
    val passed: Boolean,
    val sizeBytes: Long,
    val version: String?,
    val durationMs: Long?,
    val error: String?,
)

/** The saved list of finished builds, newest first. */
object BuildLog {
    const val LIMIT = 30

    /** Null while the build is still going or stopped without a result. */
    fun from(record: BuildRecord): BuildLogEntry? {
        if (record.state != BuildState.PASSED && record.state != BuildState.FAILED) return null
        return BuildLogEntry(
            sha = record.sha,
            startedAt = record.startedAt,
            finishedAt = record.finishedAt.takeIf { it > 0 } ?: record.startedAt,
            passed = record.state == BuildState.PASSED,
            sizeBytes = record.sizeBytes,
            version = record.versionName?.let { "$it (${record.versionCode})" },
            durationMs = BuildTiming.millis(record),
            error = record.failure?.errorLines?.firstOrNull { it.isNotBlank() }?.trim()?.take(200),
        )
    }

    /** Adds or replaces the entry for the same attempt, newest first, within the limit. */
    fun add(list: List<BuildLogEntry>, entry: BuildLogEntry): List<BuildLogEntry> =
        (list.filterNot { it.sha == entry.sha && it.startedAt == entry.startedAt } + entry)
            .sortedByDescending { it.finishedAt }
            .take(LIMIT)

    fun encode(list: List<BuildLogEntry>): String = JsonArray().apply {
        list.forEach { e ->
            add(JsonObject().apply {
                addProperty("sha", e.sha)
                addProperty("startedAt", e.startedAt)
                addProperty("finishedAt", e.finishedAt)
                addProperty("passed", e.passed)
                addProperty("sizeBytes", e.sizeBytes)
                e.version?.let { addProperty("version", it) }
                e.durationMs?.let { addProperty("durationMs", it) }
                e.error?.let { addProperty("error", it) }
            })
        }
    }.toString()

    /** Never throws: unreadable text gives an empty list. */
    fun decode(text: String?): List<BuildLogEntry> = runCatching {
        JsonParser.parseString(text ?: return emptyList()).asJsonArray.map {
            val o = it.asJsonObject
            BuildLogEntry(
                sha = o.get("sha").asString,
                startedAt = o.get("startedAt").asLong,
                finishedAt = o.get("finishedAt").asLong,
                passed = o.get("passed").asBoolean,
                sizeBytes = o.get("sizeBytes")?.asLong ?: 0,
                version = o.get("version")?.asString,
                durationMs = o.get("durationMs")?.asLong,
                error = o.get("error")?.asString,
            )
        }
    }.getOrDefault(emptyList())
}
