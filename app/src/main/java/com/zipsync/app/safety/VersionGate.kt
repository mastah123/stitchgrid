package com.zipsync.app.safety

import com.zipsync.app.git.ChangePlan
import com.zipsync.app.git.ChangeType

/**
 * Warns when a zip looks like a release that forgot to bump its version or write a changelog entry.
 * It only applies to projects that already track `version.properties` or `CHANGELOG.md`.
 */
object VersionGate {
    private const val VERSION_FILE = "version.properties"
    private const val CHANGELOG = "CHANGELOG.md"
    private val CODE = Regex("""^[-+]\s*VERSION_CODE\s*=\s*(\d+)""")

    fun warnings(plan: ChangePlan): List<String> {
        val result = mutableListOf<String>()
        val changed = plan.changes.associateBy { it.path }
        val other = plan.changes.any { it.path != VERSION_FILE && it.path != CHANGELOG }

        if (VERSION_FILE in plan.trackedPaths) {
            val change = changed[VERSION_FILE]
            if (change == null) {
                if (other) result += "$VERSION_FILE was not changed, so the version is the same as the last push."
            } else if (change.type == ChangeType.CHANGED) {
                val old = code(change.patch, "-")
                val new = code(change.patch, "+")
                if (old != null && new != null && new <= old) {
                    result += "Version code not increased: $old to $new in $VERSION_FILE."
                }
            }
        }
        if (CHANGELOG in plan.trackedPaths) {
            val change = changed[CHANGELOG]
            if (change == null) {
                if (other) result += "$CHANGELOG has no new entry."
            } else if (change.type == ChangeType.CHANGED && change.patch.lines().none { it.startsWith("+## [") }) {
                result += "$CHANGELOG changed but has no new version heading."
            }
        }
        return result
    }

    private fun code(patch: String, sign: String): Long? =
        patch.lines().filter { it.startsWith(sign) }.mapNotNull { CODE.find(it)?.groupValues?.get(1)?.toLongOrNull() }.lastOrNull()
}
