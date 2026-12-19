package com.example.stitchgrid.ui.backup

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.backup.BackupError
import com.example.stitchgrid.data.backup.BackupService
import com.example.stitchgrid.data.backup.RestoreOutcome
import com.example.stitchgrid.domain.backup.BackupStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class BackupUi(val lastBackupAt: Long?, val reminderDays: Int, val busy: Boolean)

sealed interface BackupMessage {
    data class BackedUp(val count: Int) : BackupMessage
    data class Restored(val count: Int) : BackupMessage
    data object WriteFailed : BackupMessage
    data class RestoreFailed(val error: BackupError) : BackupMessage
    data object ReadFailed : BackupMessage
}

class BackupViewModel(
    private val service: BackupService,
    private val store: BackupStore,
) : ViewModel() {

    private val _state = MutableStateFlow(BackupUi(store.lastBackupAt(), store.reminderDays(), busy = false))
    val state: StateFlow<BackupUi> = _state.asStateFlow()

    private val messageChannel = Channel<BackupMessage>(Channel.BUFFERED)
    val messages: Flow<BackupMessage> = messageChannel.receiveAsFlow()

    fun setReminderDays(days: Int) {
        store.setReminderDays(days)
        _state.value = _state.value.copy(reminderDays = store.reminderDays())
    }

    fun backupAll(uri: Uri) = run(BackupMessage.WriteFailed) { BackupMessage.BackedUp(service.backupAll(uri)) }

    fun restore(uri: Uri) = run(BackupMessage.ReadFailed) {
        when (val outcome = service.restore(uri)) {
            is RestoreOutcome.Restored -> BackupMessage.Restored(outcome.count)
            is RestoreOutcome.Failed -> BackupMessage.RestoreFailed(outcome.error)
        }
    }

    private fun run(onError: BackupMessage, action: suspend () -> BackupMessage) {
        if (_state.value.busy) return
        _state.value = _state.value.copy(busy = true)
        viewModelScope.launch {
            val message = try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError
            }
            _state.value = BackupUi(store.lastBackupAt(), store.reminderDays(), busy = false)
            messageChannel.send(message)
        }
    }
}
