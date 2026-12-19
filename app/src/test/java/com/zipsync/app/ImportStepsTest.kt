package com.zipsync.app

import com.zipsync.app.model.ImportSteps
import org.junit.Assert.assertEquals
import org.junit.Test

class ImportStepsTest {
    @Test
    fun progressLinesMapToSteps() {
        assertEquals(0, ImportSteps.forProgress("Checking zip…"))
        assertEquals(1, ImportSteps.forProgress("Syncing with GitHub…"))
        assertEquals(2, ImportSteps.forProgress("Scanning for changes…"))
        assertEquals(ImportSteps.PUSH, ImportSteps.forProgress("Committing…"))
        assertEquals(ImportSteps.PUSH, ImportSteps.forProgress("Pushing…"))
    }

    @Test
    fun stepsAreInOrder() {
        assertEquals(listOf("Check zip", "Sync", "Scan", "Review", "Push"), ImportSteps.names)
        assertEquals("Review", ImportSteps.names[ImportSteps.REVIEW])
    }
}
