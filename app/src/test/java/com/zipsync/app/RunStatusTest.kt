package com.zipsync.app

import com.zipsync.app.build.RunStatus
import com.zipsync.app.install.InstallTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RunStatusTest {
    @Test
    fun runsMapToFourStates() {
        assertEquals(RunStatus.PASSED, RunStatus.of("completed", "success"))
        assertEquals(RunStatus.FAILED, RunStatus.of("completed", "failure"))
        assertEquals(RunStatus.FAILED, RunStatus.of("completed", "cancelled"))
        assertEquals(RunStatus.RUNNING, RunStatus.of("in_progress", null))
        assertEquals(RunStatus.WAITING, RunStatus.of("queued", null))
        assertEquals(RunStatus.WAITING, RunStatus.of("completed", "skipped"))
    }

    @Test
    fun installTrackerHandsOutTheRequestOnce() {
        assertNull(InstallTracker.take())
        InstallTracker.requested("/a/app.apk")
        assertEquals("/a/app.apk", InstallTracker.take())
        assertNull(InstallTracker.take())
    }
}
