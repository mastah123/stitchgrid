package com.example.stitchgrid.ui.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.stitchgrid.data.backup.BackupService
import com.example.stitchgrid.data.backup.RestoreOutcome
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.backup.BackupReminder
import com.example.stitchgrid.domain.backup.BackupStore
import com.example.stitchgrid.domain.library.LibraryPrefs
import com.example.stitchgrid.domain.library.LibrarySort
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
enum class LibraryMessage { CREATED, RENAMED, DUPLICATED, DELETED, MOVED, FILE_SAVED, FILE_IMPORTED, ERROR }

class LibraryViewModel(
    private val repository: PatternRepository,
    private val backupStore: BackupStore? = null,
    private val clock: () -> Long = System::currentTimeMillis,
    private val prefs: LibraryPrefs? = null,
    private val backupService: BackupService? = null,
) : ViewModel() {

    private val _sort = MutableStateFlow(prefs?.sort() ?: LibrarySort.RECENT)
    val sort: StateFlow<LibrarySort> = _sort.asStateFlow()

    private val _gridView = MutableStateFlow(prefs?.gridView() ?: true)

    /** True for the grid of cards, false for the compact list. */
    val gridView: StateFlow<Boolean> = _gridView.asStateFlow()

    private val _extraFolders = MutableStateFlow(prefs?.emptyFolders() ?: emptySet())

    /** Folders made by hand; they are listed even while no pattern is in them. */
    val extraFolders: StateFlow<Set<String>> = _extraFolders.asStateFlow()

    /** Makes a folder named [name] (tidied up); false when the name is blank. */
    fun addFolder(name: String): Boolean {
        val folder = PatternRules.normalizeFolder(name)
        if (folder.isBlank()) return false
        _extraFolders.value = _extraFolders.value + folder
        prefs?.setEmptyFolders(_extraFolders.value)
        return true
    }

    /** Forgets a folder made by hand (its patterns, if any, keep their folder). */
    fun removeFolder(name: String) {
        _extraFolders.value = _extraFolders.value - name
        prefs?.setEmptyFolders(_extraFolders.value)
    }

    private val _selection = MutableStateFlow<Set<Long>>(emptySet())

    /** The patterns picked with a long press. Empty when the library is not in selection mode. */
    val selection: StateFlow<Set<Long>> = _selection.asStateFlow()

    fun setSort(sort: LibrarySort) {
        _sort.value = sort
        prefs?.setSort(sort)
    }

    fun setGridView(grid: Boolean) {
        _gridView.value = grid
        prefs?.setGridView(grid)
    }

    fun toggleSelected(id: Long) {
        _selection.value = _selection.value.let { if (id in it) it - id else it + id }
    }

    fun selectAll(ids: Collection<Long>) {
        _selection.value = ids.toSet()
    }

    fun clearSelection() {
        _selection.value = emptySet()
    }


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

    /** Creates an empty pattern and hands its id to [onCreated], so the caller can open it. */
    fun createPattern(
        name: String,
        craftType: CraftType,
        width: Int,
        height: Int,
        shape: PatternShape,
        onCreated: (Long) -> Unit,
    ) {
        viewModelScope.launch {
            val id = try {
                repository.create(name, craftType, width, height, shape)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            if (id != null) onCreated(id) else messageChannel.send(LibraryMessage.ERROR)
        }
    }

    /** Saves one pattern, with its progress, as a .stitchgrid file at [uri]. */
    fun exportFile(id: Long, uri: Uri) = report(LibraryMessage.FILE_SAVED) {
        val service = backupService ?: return@report false
        val pattern = repository.getPattern(id) ?: return@report false
        service.write(listOf(pattern), uri)
        true
    }

    /** Adds the patterns of a .stitchgrid file to the library. */
    fun importFile(uri: Uri) = report(LibraryMessage.FILE_IMPORTED) {
        val service = backupService ?: return@report false
        val outcome = service.restore(uri)
        outcome is RestoreOutcome.Restored && outcome.count > 0
    }

    fun rename(id: Long, name: String) =
        report(LibraryMessage.RENAMED) { repository.rename(id, name) }

    fun duplicate(id: Long, newName: String) =
        report(LibraryMessage.DUPLICATED) { repository.duplicate(id, newName) != null }

    fun moveToFolder(id: Long, folder: String) =
        report(LibraryMessage.MOVED) { repository.setFolder(id, folder) }

    fun setFavorite(id: Long, favorite: Boolean) =
        report(null) { repository.setFavorite(id, favorite) }

    /** Marks or unmarks every selected pattern, then leaves selection mode. */
    fun favoriteSelected(favorite: Boolean) {
        val ids = _selection.value
        clearSelection()
        report(null) { ids.map { repository.setFavorite(it, favorite) }.all { it } }
    }

    /** Moves every selected pattern to [folder], then leaves selection mode. */
    fun moveSelected(folder: String) {
        val ids = _selection.value
        clearSelection()
        report(LibraryMessage.MOVED) { ids.map { repository.setFolder(it, folder) }.all { it } }
    }

    /** Deletes every selected pattern, then leaves selection mode. */
    fun deleteSelected() {
        val ids = _selection.value
        clearSelection()
        report(LibraryMessage.DELETED) {
            ids.forEach { repository.delete(it) }
            true
        }
    }

    fun delete(id: Long) =
        report(LibraryMessage.DELETED) {
            repository.delete(id)
            true
        }

    /** Runs [action] and sends [success] (if any) when it returns true, or an error message otherwise. */
    private fun report(success: LibraryMessage?, action: suspend () -> Boolean) {
        viewModelScope.launch {
            val message: LibraryMessage? = try {
                if (action()) success else LibraryMessage.ERROR
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                LibraryMessage.ERROR
            }
            if (message != null) messageChannel.send(message)
        }
    }
}
