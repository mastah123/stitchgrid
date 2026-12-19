package com.example.stitchgrid.domain.backup

/** Remembers when the last backup was made and how often to remind. */
interface BackupStore {
    fun lastBackupAt(): Long?

    fun setLastBackupAt(time: Long)

    /** Days between reminders; 0 means never remind. */
    fun reminderDays(): Int

    fun setReminderDays(days: Int)
}

object BackupReminder {
    const val DEFAULT_DAYS = 30
    const val DAY_MS = 24L * 60 * 60 * 1000

    /**
     * How many whole days it has been since the last backup, or null when no reminder is due.
     * Without a backup yet, the oldest pattern's creation time is used as the starting point.
     * Nothing is due when there are no patterns, or reminders are off ([intervalDays] <= 0).
     */
    fun dueDays(lastBackupAt: Long?, oldestPatternAt: Long?, now: Long, intervalDays: Int): Int? {
        if (intervalDays <= 0) return null
        val since = lastBackupAt ?: oldestPatternAt ?: return null
        if (oldestPatternAt == null) return null
        val days = ((now - since) / DAY_MS).toInt()
        return if (days >= intervalDays) days else null
    }
}
