package com.example.stitchgrid.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.data.ThreadPalettes
import com.example.stitchgrid.domain.ThreadColor
import com.example.stitchgrid.domain.editor.MirrorMode
import com.example.stitchgrid.domain.editor.PatternEditor
import com.example.stitchgrid.domain.editor.Tool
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

class EditorViewModel(
    private val repository: PatternRepository,
    private val threadPalettes: ThreadPalettes,
    private val patternId: Long,
) : ViewModel() {

    private var editor: PatternEditor? = null
    private var name = ""
    private var selectedColor = -1
    private var tool = Tool.PENCIL
    private var toolBeforePicker = Tool.PENCIL
    private var mirror = MirrorMode.NONE
    private var filledShapes = false
    private var showSymbols = false
    private var showGrid = true

    private val _state = MutableStateFlow<EditorLoadState>(EditorLoadState.Loading)
    val state: StateFlow<EditorLoadState> = _state.asStateFlow()

    private val _threadColors = MutableStateFlow<List<ThreadColor>>(emptyList())
    val threadColors: StateFlow<List<ThreadColor>> = _threadColors.asStateFlow()

    private val messageChannel = Channel<EditorMessage>(Channel.BUFFERED)
    val messages: Flow<EditorMessage> = messageChannel.receiveAsFlow()

    private val saveMutex = Mutex()

    init {
        viewModelScope.launch {
            try {
                val pattern = repository.getPattern(patternId)
                if (pattern == null) {
                    _state.value = EditorLoadState.NotFound
                } else {
                    editor = PatternEditor(pattern)
                    name = pattern.name
                    selectedColor = if (pattern.palette.isEmpty()) -1 else 0
                    publish()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = EditorLoadState.Failed
            }
        }
    }

    // Tools and options

    fun selectTool(newTool: Tool) {
        if (newTool == Tool.EYEDROPPER && tool != Tool.EYEDROPPER) toolBeforePicker = tool
        tool = newTool
        publish()
    }

    fun selectColor(index: Int) {
        selectedColor = index
        if (tool == Tool.ERASER || tool == Tool.EYEDROPPER) tool = Tool.PENCIL
        publish()
    }

    fun cycleMirror() {
        mirror = mirror.next()
        publish()
    }

    fun toggleFilledShapes() {
        filledShapes = !filledShapes
        publish()
    }

    fun toggleSymbols() {
        showSymbols = !showSymbols
        publish()
    }

    fun toggleGrid() {
        showGrid = !showGrid
        publish()
    }

    // Drawing

    fun beginStroke(x: Int, y: Int) {
        val e = editor ?: return
        when (tool) {
            Tool.EYEDROPPER -> {
                val picked = e.colorIndexAt(x, y)
                if (picked >= 0) {
                    selectedColor = picked
                    tool = toolBeforePicker
                    publish()
                }
                return
            }
            Tool.ERASER -> Unit
            else -> if (selectedColor !in e.palette.indices) {
                messageChannel.trySend(EditorMessage.NEED_COLOR)
                return
            }
        }
        val before = e.revision
        e.beginStroke(tool, x, y, selectedColor, mirror, filledShapes)
        if (e.revision != before) publish()
    }

    fun moveStroke(x: Int, y: Int) {
        val e = editor ?: return
        val before = e.revision
        e.continueStroke(x, y)
        if (e.revision != before) publish()
    }

    fun endStroke() {
        val e = editor ?: return
        if (e.endStroke()) requestSave()
        publish()
    }

    fun cancelStroke() {
        val e = editor ?: return
        e.cancelStroke()
        publish()
    }

    fun undo() {
        val e = editor ?: return
        if (e.undo()) {
            requestSave()
            publish()
        }
    }

    fun redo() {
        val e = editor ?: return
        if (e.redo()) {
            requestSave()
            publish()
        }
    }

    // Palette

    fun addColor(argb: Int, colorName: String?, brand: String?, code: String?) {
        val e = editor ?: return
        val index = e.addColor(argb, colorName, brand, code)
        if (index < 0) {
            messageChannel.trySend(EditorMessage.PALETTE_FULL)
            return
        }
        selectedColor = index
        if (tool == Tool.ERASER || tool == Tool.EYEDROPPER) tool = Tool.PENCIL
        requestSave()
        publish()
    }

    /** Changes the color. A changed color is no longer the named thread color, so those details are cleared. */
    fun updateColor(index: Int, argb: Int) {
        val e = editor ?: return
        val current = e.palette.getOrNull(index) ?: return
        if (current.argb == argb) return
        e.updateColor(index, argb, name = null, brand = null, code = null)
        requestSave()
        publish()
    }

    fun removeColor(index: Int) {
        val e = editor ?: return
        if (!e.removeColor(index)) {
            messageChannel.trySend(EditorMessage.COLOR_IN_USE)
            return
        }
        selectedColor = when {
            e.palette.isEmpty() -> -1
            selectedColor == index -> 0
            selectedColor > index -> selectedColor - 1
            else -> selectedColor
        }
        requestSave()
        publish()
    }

    fun loadThreadColors() {
        if (_threadColors.value.isNotEmpty()) return
        viewModelScope.launch {
            try {
                _threadColors.value = threadPalettes.dmc()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                messageChannel.trySend(EditorMessage.THREADS_FAILED)
            }
        }
    }

    // Internals

    private fun publish() {
        val e = editor ?: return
        _state.value = EditorLoadState.Ready(
            EditorUiState(
                name = name,
                width = e.width,
                height = e.height,
                cells = e.cells,
                palette = e.palette,
                selectedColor = selectedColor,
                tool = tool,
                mirror = mirror,
                filledShapes = filledShapes,
                showSymbols = showSymbols,
                showGrid = showGrid,
                canUndo = e.canUndo,
                canRedo = e.canRedo,
                revision = e.revision,
            ),
        )
    }

    /** Saves a snapshot right away. Saves are queued, so the newest one is always written last. */
    private fun requestSave() {
        val snapshot = editor?.snapshot() ?: return
        // NonCancellable lets a save that started just before leaving the screen finish.
        viewModelScope.launch(NonCancellable) {
            saveMutex.withLock {
                try {
                    repository.saveDesign(
                        patternId,
                        snapshot.palette,
                        snapshot.cells,
                        snapshot.partials,
                        snapshot.backstitches,
                    )
                } catch (ex: Exception) {
                    messageChannel.trySend(EditorMessage.SAVE_FAILED)
                }
            }
        }
    }
}
