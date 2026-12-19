package com.example.stitchgrid.domain.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupReminderTest {

    private val day = BackupReminder.DAY_MS

    @Test
    fun `due once the interval has passed since the last backup`() {
        assertNull(BackupReminder.dueDays(0, 0, 29 * day, 30))
        assertEquals(30, BackupReminder.dueDays(0, 0, 30 * day + 5, 30))
        assertEquals(45, BackupReminder.dueDays(100 * day, 0, 145 * day, 30))
    }

    @Test
    fun `without a backup the oldest pattern is the starting point`() {
        assertEquals(31, BackupReminder.dueDays(null, 10 * day, 41 * day, 30))
        assertNull(BackupReminder.dueDays(null, 10 * day, 20 * day, 30))
    }

    @Test
    fun `nothing is due without patterns or when reminders are off`() {
        assertNull(BackupReminder.dueDays(null, null, 1000 * day, 30))
        assertNull(BackupReminder.dueDays(0, null, 1000 * day, 30))
        assertNull(BackupReminder.dueDays(0, 0, 1000 * day, 0))
    }
}
