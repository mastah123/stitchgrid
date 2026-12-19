package com.zipsync.app.model

import com.google.gson.JsonObject
import com.google.gson.JsonParser

/** How the Projects list is ordered. Pinned projects always stay on top. */
enum class ProjectSort(val label: String) {
    NAME("Name A to Z"),
    RECENT("Recently used");

    fun apply(projects: List<Project>, openedAt: Map<String, Long>): List<Project> {
        val byName = compareBy<Project> { it.name.lowercase() }
        val order = when (this) {
            NAME -> byName
            RECENT -> compareByDescending<Project> { openedAt[it.id] ?: 0L }.then(byName)
        }
        return projects.sortedWith(compareByDescending<Project> { it.pinned }.then(order))
    }

    companion object {
        fun fromName(name: String?): ProjectSort = entries.firstOrNull { it.name == name } ?: RECENT

        fun encodeOpened(map: Map<String, Long>): String = JsonObject().apply { map.forEach { (k, v) -> addProperty(k, v) } }.toString()

        fun decodeOpened(text: String?): Map<String, Long> {
            if (text.isNullOrBlank()) return emptyMap()
            return try {
                JsonParser.parseString(text).asJsonObject.entrySet().associate { it.key to it.value.asLong }
            } catch (e: Exception) {
                emptyMap()
            }
        }
    }
}
