package com.zipsync.app

import com.zipsync.app.model.CommitMode
import com.zipsync.app.model.ProjectSettings
import com.zipsync.app.model.SettingsSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsSummaryTest {
    @Test
    fun describesDefaults() {
        val lines = SettingsSummary.lines(ProjectSettings()).toMap()
        assertEquals("Manual review", lines["Commit mode"])
        assertEquals("On", lines["Clean extract"])
        assertEquals(".github/", lines["Keep list"])
        assertEquals("20 files or 25%", lines["Deletion limit"])
    }

    @Test
    fun describesAutoAndEmptyKeepList() {
        val lines = SettingsSummary.lines(
            ProjectSettings(commitMode = CommitMode.AUTO, cleanExtract = false, keepList = emptyList()),
        ).toMap()
        assertEquals("Auto commit", lines["Commit mode"])
        assertEquals("Off", lines["Clean extract"])
        assertEquals("Nothing", lines["Keep list"])
    }
}
