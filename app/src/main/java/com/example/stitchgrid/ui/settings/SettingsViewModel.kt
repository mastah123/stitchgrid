package com.example.stitchgrid.ui.settings

import androidx.lifecycle.ViewModel
import com.example.stitchgrid.data.SettingsRepository
import com.example.stitchgrid.domain.backup.BackupStore
import com.example.stitchgrid.domain.settings.AppSettings
import com.example.stitchgrid.domain.tracking.ReadingDirection
import com.example.stitchgrid.domain.tracking.StitchLogStore
import com.example.stitchgrid.domain.tracking.TrackingSettings
import com.example.stitchgrid.domain.tracking.TrackingStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Everything the Settings screen shows. */
data class SettingsUiState(
    val app: AppSettings,
    val tracking: TrackingSettings,
    val dailyGoal: Int,
    val reminderDays: Int,
)

/**
 * Edits the app settings and the options that already live elsewhere (tracker defaults, daily goal,
 * backup reminder), so a value changed here and a value changed inside the tracker are the same one.
 */
class SettingsViewModel(
    private val settings: SettingsRepository,
    private val trackingStore: TrackingStore,
    private val stitchLog: StitchLogStore,
    private val backupStore: BackupStore,
) : ViewModel() {
    private val _state = MutableStateFlow(read())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private fun read() = SettingsUiState(
        app = settings.settings.value,
        tracking = trackingStore.loadSettings(),
        dailyGoal = stitchLog.goal(),
        reminderDays = backupStore.reminderDays(),
    )

    fun updateApp(change: (AppSettings) -> AppSettings) {
        settings.update(change)
        _state.value = read()
    }

    fun updateTracking(change: (TrackingSettings) -> TrackingSettings) {
        trackingStore.saveSettings(change(trackingStore.loadSettings()))
        _state.value = read()
    }

    fun setDirection(direction: ReadingDirection) = updateTracking { it.copy(direction = direction) }

    fun setDailyGoal(goal: Int) {
        stitchLog.setGoal(goal.coerceAtLeast(0))
        _state.value = read()
    }

    fun setReminderDays(days: Int) {
        backupStore.setReminderDays(days)
        _state.value = read()
    }
}
