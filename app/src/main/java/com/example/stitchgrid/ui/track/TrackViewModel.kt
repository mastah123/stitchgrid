package com.example.stitchgrid.ui.track

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.domain.cellStyle
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.editor.GridPoint
import com.example.stitchgrid.domain.tracking.ReadingOrder
import com.example.stitchgrid.domain.tracking.RowNotes
import com.example.stitchgrid.domain.tracking.StitchTimer
import com.example.stitchgrid.domain.tracking.StitchLog
import com.example.stitchgrid.domain.tracking.StitchLogStore
import com.example.stitchgrid.domain.tracking.TrackPosition
import com.example.stitchgrid.domain.tracking.TrackingSession
import com.example.stitchgrid.domain.tracking.TrackingSettings
import com.example.stitchgrid.domain.tracking.TrackingStore
import kotlinx.coroutines.CancellationException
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
import java.util.TimeZone

class TrackViewModel(
    private val repository: PatternRepository,
    private val store: TrackingStore,
    private val patternId: Long,
    private val clock: () -> Long = System::currentTimeMillis,
    private val stitchLog: StitchLogStore? = null,
    private val zoneOffset: (Long) -> Long = { TimeZone.getDefault().getOffset(it).toLong() },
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

    // Ticking

    /** A tap on the grid. Ignored while the touch lock is on. */
    fun tap(x: Int, y: Int) {
        val s = session ?: return
        if (locked) return
        val before = s.doneCount
        if (s.toggle(x, y)) {
            record(before)
            timer.onActivity(clock())
            requestSave()
            publish()
        }
    }

    fun undo() {
        val s = session ?: return
        val rowBefore = s.currentRow
        val before = s.doneCount
        if (s.undo()) {
            record(before)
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
            record(before)
            timer.onActivity(clock())
            if (s.currentRow != rowBefore) scrollToken++
            requestSave()
            publish()
        }
    }

    // Rows

    fun nextRow() = moveRow(forward = true)

    fun previousRow() = moveRow(forward = false)

    private fun moveRow(forward: Boolean) {
        val s = session ?: return
        val fromBottom = settings.startFromBottom
        timer.onActivity(clock())
        s.setRow(
            if (forward) {
                ReadingOrder.nextRow(s.currentRow, s.height, fromBottom)
            } else {
                ReadingOrder.previousRow(s.currentRow, s.height, fromBottom)
            },
        )
        scrollToken++
        persistPosition()
        publish()
    }

    /** Ticks the rest of the current row and moves on to the next row. */
    fun markRowDone() {
        val s = session ?: return
        val next = ReadingOrder.nextRow(s.currentRow, s.height, settings.startFromBottom)
        val before = s.doneCount
        if (s.markRowDone(s.currentRow, next) == 0) {
            messageChannel.trySend(TrackMessage.NOTHING_TO_MARK)
            return
        }
        record(before)
        timer.onActivity(clock())
        scrollToken++
        requestSave()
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

    // Daily goal

    /** Sets the daily goal in stitches; 0 turns it off. */
    fun setGoal(goal: Int) {
        stitchLog?.setGoal(goal.coerceIn(0, StitchLog.MAX_GOAL))
        publish()
    }

    /** Adds the change in done stitches since [before] to today's count. */
    private fun record(before: Int) {
        val s = session ?: return
        val delta = s.doneCount - before
        if (delta != 0) stitchLog?.add(today(), delta)
    }

    private fun today(): Long {
        val now = clock()
        return StitchLog.dayOf(now, zoneOffset(now))
    }

    // Options

    fun toggleLock() {
        locked = !locked
        publish()
    }

    fun cycleHighlight() = updateSettings { it.copy(highlight = it.highlight.next()) }

    fun toggleDimDone() = updateSettings { it.copy(dimDone = !it.dimDone) }

    fun cycleDirection() = updateSettings { it.copy(direction = it.direction.next()) }

    fun toggleStartFromBottom() = updateSettings { it.copy(startFromBottom = !it.startFromBottom) }

    fun toggleKeepScreenOn() = updateSettings { it.copy(keepScreenOn = !it.keepScreenOn) }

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
        val rowNumber = ReadingOrder.rowNumber(s.currentRow, s.height, settings.startFromBottom)
        _state.value = TrackLoadState.Ready(
            TrackUiState(
                name = p.name,
                width = s.width,
                height = s.height,
                cells = p.cells,
                palette = p.palette,
                partials = p.partials,
                backstitches = p.backstitches,
                progress = s.progress,
                doneCount = s.doneCount,
                stitchCount = s.stitchCount,
                percent = s.percent,
                currentRow = s.currentRow,
                rowNumber = rowNumber,
                movesRight = ReadingOrder.movesRight(rowNumber, settings.direction),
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
                cellStyle = p.craftType.cellStyle(),
                rowNotes = rowNotes,
                todayCount = stitchLog?.counts()?.get(today()) ?: 0,
                goal = stitchLog?.goal() ?: 0,
                streak = stitchLog?.let { StitchLog.streak(it.counts(), today(), it.goal()) } ?: 0,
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
