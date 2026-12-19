package com.example.stitchgrid.data

import android.content.Context
import com.example.stitchgrid.domain.backup.BackupReminder
import com.example.stitchgrid.domain.backup.BackupStore

/** Keeps the last backup time and reminder setting in SharedPreferences. */
class SharedPrefsBackupStore(context: Context) : BackupStore {
    private val prefs = context.getSharedPreferences("backup", Context.MODE_PRIVATE)

    override fun lastBackupAt(): Long? = if (prefs.contains(KEY_LAST)) prefs.getLong(KEY_LAST, 0L) else null

    override fun setLastBackupAt(time: Long) {
        prefs.edit().putLong(KEY_LAST, time).apply()
    }

    override fun reminderDays(): Int = prefs.getInt(KEY_DAYS, BackupReminder.DEFAULT_DAYS)

    override fun setReminderDays(days: Int) {
        prefs.edit().putInt(KEY_DAYS, days.coerceAtLeast(0)).apply()
    }

    private companion object {
        const val KEY_LAST = "last_backup_at"
        const val KEY_DAYS = "reminder_days"
    }
}
