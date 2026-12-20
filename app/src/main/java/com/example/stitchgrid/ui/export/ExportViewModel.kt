package com.example.stitchgrid.ui.export

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.data.backup.BackupService
import com.example.stitchgrid.data.export.PatternExporter
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.ShoppingItem
import com.example.stitchgrid.domain.export.ShoppingList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.io.File

data class ExportUi(
    val name: String,
    val width: Int,
    val height: Int,
    val items: List<ShoppingItem>,
    val shoppingText: String,
    val showSymbols: Boolean,
    val showGrid: Boolean,
    val busy: Boolean,
)

sealed interface ExportLoadState {
    data object Loading : ExportLoadState
    data object NotFound : ExportLoadState
    data object Failed : ExportLoadState
    data class Ready(val ui: ExportUi) : ExportLoadState
}

enum class ExportMessage { SAVED, FAILED }

/** A temporary file is ready to be handed to the share sheet or the print dialog. */
sealed interface ExportEvent {
    data class Share(val file: File, val mime: String) : ExportEvent
    data class Print(val file: File, val jobName: String) : ExportEvent
}

class ExportViewModel(
    private val repository: PatternRepository,
    private val exporter: PatternExporter,
    private val backupService: BackupService,
    private val patternId: Long,
) : ViewModel() {

    private var pattern: Pattern? = null
    private var items: List<ShoppingItem> = emptyList()
    private var text = ""
    private var showSymbols = true
    private var showGrid = true
    private var busy = false

    private val _state = MutableStateFlow<ExportLoadState>(ExportLoadState.Loading)
    val state: StateFlow<ExportLoadState> = _state.asStateFlow()

    private val messageChannel = Channel<ExportMessage>(Channel.BUFFERED)
    val messages: Flow<ExportMessage> = messageChannel.receiveAsFlow()

    private val eventChannel = Channel<ExportEvent>(Channel.BUFFERED)
    val events: Flow<ExportEvent> = eventChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                val loaded = repository.getPattern(patternId)
                if (loaded == null) {
                    _state.value = ExportLoadState.NotFound
                } else {
                    pattern = loaded
                    items = ShoppingList.build(loaded)
                    text = ShoppingList.toText(loaded.name, loaded.width, loaded.height, items)
                    publish()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = ExportLoadState.Failed
            }
        }
    }

    fun setShowSymbols(on: Boolean) {
        showSymbols = on
        publish()
    }

    fun setShowGrid(on: Boolean) {
        showGrid = on
        publish()
    }

    fun savePng(uri: Uri) = save { exporter.writePng(it, uri, showSymbols, showGrid) }

    fun savePdf(uri: Uri) = save { exporter.writePdf(it, uri) }

    fun saveShoppingList(uri: Uri) = save { exporter.writeText(text, uri) }

    fun sharePng() = prepare { p ->
        ExportEvent.Share(exporter.cachePng(p, showSymbols, showGrid), "image/png")
    }

    fun sharePdf() = prepare { p -> ExportEvent.Share(exporter.cachePdf(p), "application/pdf") }

    fun print() = prepare { p -> ExportEvent.Print(exporter.cachePdf(p), p.name) }

    fun saveBackup(uri: Uri) = save { backupService.write(listOf(it), uri) }

    /** Makes the temporary file for sharing or printing, then reports it; shows an error if that fails. */
    private fun prepare(action: suspend (Pattern) -> ExportEvent) {
        val current = pattern ?: return
        if (busy) return
        busy = true
        publish()
        viewModelScope.launch {
            try {
                eventChannel.send(action(current))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                messageChannel.send(ExportMessage.FAILED)
            } finally {
                busy = false
                publish()
            }
        }
    }

    private fun save(action: suspend (Pattern) -> Unit) {
        val current = pattern ?: return
        if (busy) return
        busy = true
        publish()
        viewModelScope.launch {
            val message = try {
                action(current)
                ExportMessage.SAVED
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ExportMessage.FAILED
            }
            busy = false
            publish()
            messageChannel.send(message)
        }
    }

    private fun publish() {
        val p = pattern ?: return
        _state.value = ExportLoadState.Ready(
            ExportUi(p.name, p.width, p.height, items, text, showSymbols, showGrid, busy),
        )
    }
}
