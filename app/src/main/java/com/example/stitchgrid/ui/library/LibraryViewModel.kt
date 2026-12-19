package com.example.stitchgrid.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.backup.BackupReminder
import com.example.stitchgrid.domain.backup.BackupStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface LibraryUiState {
    data object Loading : LibraryUiState
    data object Failed : LibraryUiState
    data class Loaded(val patterns: List<PatternSummary>) : LibraryUiState
}

/** One-off results shown to the person as a short message. */
enum class LibraryMessage { CREATED, RENAMED, DUPLICATED, DELETED, MOVED, ERROR }

class LibraryViewModel(
    private val repository: PatternRepository,
    private val backupStore: BackupStore? = null,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    val uiState: StateFlow<LibraryUiState> = repository.observeSummaries()
        .map<List<PatternSummary>, LibraryUiState> { LibraryUiState.Loaded(it) }
        .catch { emit(LibraryUiState.Failed) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState.Loading)

    private val reminderRefresh = MutableStateFlow(0)
    private val reminderDismissed = MutableStateFlow(false)

    /** Days since the last backup when a reminder is due and not dismissed, otherwise null. */
    val backupReminderDays: StateFlow<Int?> = combine(uiState, reminderRefresh, reminderDismissed) { state, _, dismissed ->
        val store = backupStore
        val patterns = (state as? LibraryUiState.Loaded)?.patterns
        if (store == null || patterns == null || dismissed) {
            null
        } else {
            BackupReminder.dueDays(store.lastBackupAt(), patterns.minOfOrNull { it.createdAt }, clock(), store.reminderDays())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Checks again (for example after coming back from the backup screen). */
    fun refreshReminder() {
        reminderRefresh.value++
    }

    /** Hides the reminder until the app is opened again. */
    fun dismissReminder() {
        reminderDismissed.value = true
    }

    private val messageChannel = Channel<LibraryMessage>(Channel.BUFFERED)
    val messages: Flow<LibraryMessage> = messageChannel.receiveAsFlow()

    fun createPattern(name: String, craftType: CraftType, width: Int, height: Int, shape: PatternShape) =
        report(LibraryMessage.CREATED) {
            repository.create(name, craftType, width, height, shape)
            true
        }

    fun rename(id: Long, name: String) =
        report(LibraryMessage.RENAMED) { repository.rename(id, name) }

    fun duplicate(id: Long, newName: String) =
        report(LibraryMessage.DUPLICATED) { repository.duplicate(id, newName) != null }

    fun moveToFolder(id: Long, folder: String) =
        report(LibraryMessage.MOVED) { repository.setFolder(id, folder) }

    fun delete(id: Long) =
        report(LibraryMessage.DELETED) {
            repository.delete(id)
            true
        }

    /** Runs [action] and sends [success] when it returns true, or an error message otherwise. */
    private fun report(success: LibraryMessage, action: suspend () -> Boolean) {
        viewModelScope.launch {
            val message = try {
                if (action()) success else LibraryMessage.ERROR
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                LibraryMessage.ERROR
            }
            messageChannel.send(message)
        }
    }
}
