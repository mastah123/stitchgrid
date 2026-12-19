package com.zipsync.app.data

import com.zipsync.app.model.Project

/** Saved projects plus the tabs that are currently open. */
data class ProjectLibrary(
    val projects: List<Project> = emptyList(),
    val openIds: List<String> = emptyList(),
    val activeId: String? = null,
) {
    val openProjects: List<Project> get() = openIds.mapNotNull { find(it) }
    val active: Project? get() = activeId?.let { find(it) }

    fun find(id: String): Project? = projects.firstOrNull { it.id == id }

    fun save(project: Project): ProjectLibrary {
        val exists = find(project.id) != null
        val updated = if (exists) {
            projects.map { if (it.id == project.id) project else it }
        } else {
            projects + project
        }
        return copy(projects = updated).open(project.id)
    }

    /** Pinned projects always come first among the open tabs. */
    fun togglePin(id: String): ProjectLibrary {
        if (find(id) == null) return this
        val toggled = copy(projects = projects.map { if (it.id == id) it.copy(pinned = !it.pinned) else it })
        return toggled.copy(openIds = toggled.openIds.sortedBy { if (toggled.find(it)?.pinned == true) 0 else 1 })
    }

    fun toggleMute(id: String): ProjectLibrary =
        copy(projects = projects.map { if (it.id == id) it.copy(muted = !it.muted) else it })

    /** Moves an open tab by one place, but never across the pinned boundary. */
    fun move(id: String, offset: Int): ProjectLibrary {
        val index = openIds.indexOf(id)
        val target = index + offset
        val other = openIds.getOrNull(target) ?: return this
        if (index < 0 || find(other)?.pinned != find(id)?.pinned) return this
        return copy(openIds = openIds.toMutableList().also { java.util.Collections.swap(it, index, target) })
    }

    fun open(id: String): ProjectLibrary {
        if (find(id) == null) return this
        return copy(openIds = if (id in openIds) openIds else openIds + id, activeId = id)
    }

    fun close(id: String): ProjectLibrary {
        val index = openIds.indexOf(id)
        if (index < 0) return this
        val remaining = openIds - id
        val next = if (activeId == id) remaining.getOrNull(index.coerceAtMost(remaining.lastIndex)) else activeId
        return copy(openIds = remaining, activeId = next)
    }

    fun remove(id: String): ProjectLibrary =
        close(id).let { it.copy(projects = it.projects.filterNot { p -> p.id == id }) }
}
