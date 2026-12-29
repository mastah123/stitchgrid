package com.example.stitchgrid.ui.track

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.data.export.KnotPicture
import com.example.stitchgrid.data.export.ThreadKnotPicture
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.KnotChart
import com.example.stitchgrid.domain.export.KnotInstructions
import com.example.stitchgrid.domain.export.KnotResult
import com.example.stitchgrid.domain.export.KnotStyle
import com.example.stitchgrid.domain.export.ThreadKnotChart
import com.example.stitchgrid.domain.editor.GridPoint
import com.example.stitchgrid.domain.tracking.RowNotes
import com.example.stitchgrid.domain.tracking.StitchTimer
import com.example.stitchgrid.domain.tracking.TrackPosition
import com.example.stitchgrid.domain.tracking.TrackingSession
import com.example.stitchgrid.domain.tracking.TrackingSettings
import com.example.stitchgrid.domain.tracking.TrackingStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class TrackViewModel(
    private val repository: PatternRepository,
    private val store: TrackingStore,
    private val patternId: Long,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private var pattern: Pattern? = null
    private var session: TrackingSession? = null
    private var settings: TrackingSettings = store.loadSettings()
    private var locked = false
    private var scrollToken = 0
    private var initialFocus: GridPoint? = null
    private val timer = StitchTimer()
    private var savedMillis = 0L
    private var rowNotes: Map<Int, String> = emptyMap()
    private var knotRows: List<String> = emptyList()
    private var knotChart: KnotChart? = null
    private var threadChart: ThreadKnotChart? = null

    private val _state = MutableStateFlow<TrackLoadState>(TrackLoadState.Loading)
    val state: StateFlow<TrackLoadState> = _state.asStateFlow()

    private val messageChannel = Channel<TrackMessage>(Channel.BUFFERED)
    val messages: Flow<TrackMessage> = messageChannel.receiveAsFlow()

    private val saveMutex = Mutex()

    init {
        viewModelScope.launch {
            try {
                val loaded = repository.getPattern(patternId)
                if (loaded == null) {
                    _state.value = TrackLoadState.NotFound
                } else {
                    val position = store.loadPosition(patternId)
                    pattern = loaded
                    savedMillis = loaded.trackedMillis
                    rowNotes = loaded.rowNotes
                    if (loaded.craftType == CraftType.BRACELET) {
                        knotChart = withContext(Dispatchers.Default) { knotChartOf(loaded) }
                        knotRows = knotChart?.let { KnotInstructions.rows(it) }.orEmpty()
                    }
                    if (loaded.craftType != CraftType.BRACELET) threadChart = ThreadKnotPicture.build(loaded)
                    session = TrackingSession(loaded, position)
                    initialFocus = position?.let { saved ->
                        val x = if (saved.lastX in 0 until loaded.width) saved.lastX else loaded.width / 2
                        GridPoint(x, saved.row.coerceIn(0, loaded.height - 1))
                    }
                    publish()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = TrackLoadState.Failed
            }
        }
    }

    /** The first knot chart (Alpha, else Normal) that can be made, or null. */
    private fun knotChartOf(p: Pattern): KnotChart? {
        for (style in KnotStyle.entries) {
            val result = KnotPicture.build(p, style)
            if (result is KnotResult.Ok) return result.chart
        }
        return null
    }

    // Ticking

    /** A tap on the grid only moves the highlight; stitches are marked with the check buttons. */
    fun select(x: Int, y: Int) {
        val s = session ?: return
        s.moveTo(x, y)
        persistPosition()
        publish()
    }

    /** Marks the highlighted cell done, or not done when it already was. */
    fun checkCell() {
        val s = session ?: return
        val x = s.lastX
        mark(TrackMessage.NO_STITCH) { s.toggle(x, s.currentRow) }
    }

    /** Marks the rest of the highlighted row done. */
    fun checkRow() {
        val s = session ?: return
        mark(TrackMessage.NOTHING_TO_MARK) { s.markRowDone(s.currentRow, s.currentRow) > 0 }
    }

    /** Marks the rest of the highlighted column done. */
    fun checkColumn() {
        val s = session ?: return
        if (s.lastX < 0) {
            messageChannel.trySend(TrackMessage.NO_STITCH)
            return
        }
        mark(TrackMessage.NOTHING_TO_MARK) { s.markColumnDone(s.lastX) > 0 }
    }

    /** Runs a marking change unless the touch lock is on; [failure] is shown when nothing changed. */
    private fun mark(failure: TrackMessage, change: () -> Boolean) {
        val s = session ?: return
        if (locked) {
            messageChannel.trySend(TrackMessage.LOCKED)
            return
        }
        val before = s.doneCount
        if (!change()) {
            messageChannel.trySend(failure)
            return
        }
        timer.onActivity(clock())
        requestSave()
        publish()
    }

    /** Unmarks every stitch of this pattern (the screen asks for confirmation first). */
    fun resetProgress() {
        val s = session ?: return
        mark(TrackMessage.NOTHING_TO_MARK) { s.reset() }
    }

    fun undo() {
        val s = session ?: return
        val rowBefore = s.currentRow
        val before = s.doneCount
        if (s.undo()) {
                timer.onActivity(clock())
            if (s.currentRow != rowBefore) scrollToken++
            requestSave()
            publish()
        }
    }

    fun redo() {
        val s = session ?: return
        val rowBefore = s.currentRow
        val before = s.doneCount
        if (s.redo()) {
                timer.onActivity(clock())
            if (s.currentRow != rowBefore) scrollToken++
            requestSave()
            publish()
        }
    }

    // Rows

    /** Moves the row highlight up or down. The canvas stays where it is. */
    fun moveRow(delta: Int) {
        val s = session ?: return
        timer.onActivity(clock())
        s.moveRow(delta)
        persistPosition()
        publish()
    }

    /** Moves the column highlight left or right. The canvas stays where it is. */
    fun moveColumn(delta: Int) {
        val s = session ?: return
        timer.onActivity(clock())
        s.moveColumn(delta)
        persistPosition()
        publish()
    }

    /** Sets the note of the current row; a blank [text] removes it. */
    fun setRowNote(text: String) {
        val s = session ?: return
        val row = s.currentRow
        rowNotes = RowNotes.with(rowNotes, row, text)
        publish()
        viewModelScope.launch(NonCancellable) {
            saveMutex.withLock {
                try {
                    repository.setRowNote(patternId, row, text)
                } catch (ex: Exception) {
                    messageChannel.trySend(TrackMessage.SAVE_FAILED)
                }
            }
        }
    }

    // Timer

    /** The tracker came on screen: start counting stitching time. */
    fun onVisible() {
        timer.onVisible(clock())
        publish()
    }

    /** The tracker left the screen: stop counting and save the time. */
    fun onHidden() {
        timer.onHidden(clock())
        flushTime()
    }

    /** Called every few seconds while on screen: saves the time counted so far and refreshes the display. */
    fun tick() {
        flushTime()
    }

    // Options

    fun toggleLock() {
        locked = !locked
        publish()
    }

    fun toggleDimDone() = updateSettings { it.copy(dimDone = !it.dimDone) }

    fun toggleKeepScreenOn() = updateSettings { it.copy(keepScreenOn = !it.keepScreenOn) }

    fun toggleKnotView() = updateSettings { it.copy(knotView = !it.knotView) }

    fun toggleSymbols() = updateSettings { it.copy(showSymbols = !it.showSymbols) }

    private fun updateSettings(change: (TrackingSettings) -> TrackingSettings) {
        settings = change(settings)
        store.saveSettings(settings)
        publish()
    }

    // Internals

    private fun publish() {
        val s = session ?: return
        val p = pattern ?: return
        val now = clock()
        val rowNumber = s.currentRow + 1
        _state.value = TrackLoadState.Ready(
            TrackUiState(
                name = p.name,
                width = s.width,
                height = s.height,
                cells = p.cells,
                palette = p.palette,
                partials = p.visiblePartials,
                backstitches = p.visibleBackstitches,
                progress = s.progress,
                doneCount = s.doneCount,
                stitchCount = s.stitchCount,
                percent = s.percent,
                currentRow = s.currentRow,
                rowNumber = rowNumber,
                lastX = s.lastX,
                settings = settings,
                locked = locked,
                canUndo = s.canUndo,
                canRedo = s.canRedo,
                scrollToken = scrollToken,
                initialFocus = initialFocus,
                revision = s.revision,
                trackedMillis = savedMillis + timer.pendingMs(now),
                timerRunning = timer.isCounting(now),
                shape = p.shape,
                rowNotes = rowNotes,
                knotRows = knotRows,
                knotChart = knotChart,
                threadChart = threadChart,
            ),
        )
    }

    /** Moves counted time into the saved total and writes it to the database. */
    private fun flushTime() {
        val millis = timer.takePending(clock())
        if (millis > 0) {
            savedMillis += millis
            viewModelScope.launch(NonCancellable) {
                saveMutex.withLock {
                    try {
                        repository.addTrackedTime(patternId, millis)
                    } catch (ex: Exception) {
                        messageChannel.trySend(TrackMessage.SAVE_FAILED)
                    }
                }
            }
        }
        publish()
    }

    private fun persistPosition() {
        val s = session ?: return
        store.savePosition(patternId, TrackPosition(s.currentRow, s.lastX, s.lastY))
    }

    /** Saves progress right away. Saves are queued, so the newest one is always written last. */
    private fun requestSave() {
        val s = session ?: return
        val bits = s.progress.copyOf()
        persistPosition()
        // NonCancellable lets a save that started just before leaving the screen finish.
        viewModelScope.launch(NonCancellable) {
            saveMutex.withLock {
                try {
                    repository.saveProgress(patternId, bits)
                } catch (ex: Exception) {
                    messageChannel.trySend(TrackMessage.SAVE_FAILED)
                }
            }
        }
    }
}
