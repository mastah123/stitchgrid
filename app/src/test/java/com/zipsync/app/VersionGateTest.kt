package com.zipsync.app

import com.zipsync.app.git.ChangePlan
import com.zipsync.app.git.ChangeType
import com.zipsync.app.git.FileChange
import com.zipsync.app.safety.VersionGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionGateTest {
    private fun plan(tracked: Set<String>, vararg changes: FileChange) =
        ChangePlan("base", "tree", changes.toList(), emptyList(), emptyList(), tracked.size, emptyList(), null, tracked)

    private fun change(path: String, patch: String = "", type: ChangeType = ChangeType.CHANGED) = FileChange(path, type, 1, 1, patch)
    private val tracked = setOf("version.properties", "CHANGELOG.md", "a.kt")

    @Test fun higherVersionAndNewEntryGiveNoWarnings() {
        val p = plan(
            tracked,
            change("version.properties", "-VERSION_CODE=5\n+VERSION_CODE=6\n"),
            change("CHANGELOG.md", "+## [0.2.0] - 2026\n"),
            change("a.kt"),
        )
        assertTrue(VersionGate.warnings(p).isEmpty())
    }

    @Test fun sameOrLowerCodeWarns() {
        val p = plan(tracked, change("version.properties", "-VERSION_CODE=5\n+VERSION_CODE=5\n"), change("CHANGELOG.md", "+## [1.0.0]\n"), change("a.kt"))
        assertTrue(VersionGate.warnings(p).single().contains("5 to 5"))
    }

    @Test fun untouchedVersionAndChangelogWarnWhenOtherFilesChange() {
        val warnings = VersionGate.warnings(plan(tracked, change("a.kt")))
        assertEquals(2, warnings.size)
    }

    @Test fun changelogWithoutNewHeadingWarns() {
        val p = plan(tracked, change("version.properties", "-VERSION_CODE=1\n+VERSION_CODE=2\n"), change("CHANGELOG.md", "+typo\n"))
        assertTrue(VersionGate.warnings(p).single().contains("no new version heading"))
    }

    @Test fun projectsWithoutThoseFilesAreNotChecked() {
        assertTrue(VersionGate.warnings(plan(setOf("a.kt"), change("a.kt"))).isEmpty())
        assertTrue(VersionGate.warnings(plan(tracked)).isEmpty())
    }
}
