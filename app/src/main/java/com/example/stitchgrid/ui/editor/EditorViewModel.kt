package com.example.stitchgrid.ui.editor

import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.data.ReferenceImageStore
import com.example.stitchgrid.data.ThreadPalettes
import com.example.stitchgrid.domain.reference.ReferenceSettings
import com.example.stitchgrid.domain.Anchor
import com.example.stitchgrid.domain.CropMargins
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.capabilities
import com.example.stitchgrid.domain.cellStyle
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.ThreadColor
import com.example.stitchgrid.domain.editor.Mirror
import com.example.stitchgrid.domain.editor.MirrorMode
import com.example.stitchgrid.domain.editor.PatternEditor
import com.example.stitchgrid.domain.editor.SelectionController
import com.example.stitchgrid.domain.editor.SelectionResult
import com.example.stitchgrid.domain.editor.Tool
import com.example.stitchgrid.ui.grid.GridTouch
import com.example.stitchgrid.domain.editor.Brush
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class EditorViewModel(
    private val repository: PatternRepository,
    private val threadPalettes: ThreadPalettes,
    private val patternId: Long,
    private val referenceStore: ReferenceImageStore? = null,
) : ViewModel() {

    private var editor: PatternEditor? = null
    private var name = ""
    private var selectedColor = -1
    private var tool = Tool.PENCIL
    private var toolActive = true
    private var toolBeforePicker = Tool.PENCIL
    private var mirror = MirrorMode.NONE
    private var tiles = 1
    private var filledShapes = false
    private var showSymbols = false
    private var showGrid = true
    private var showNumbers = true
    private var partialKind = PartialKind.HALF_SLASH
    private var brushSize = 1
    private var craft = CraftType.OTHER
    private var shape = PatternShape.SQUARE
    private var backstitchStart: GridTouch? = null
    private var backstitchMoved = false
    private var selection: SelectionController? = null
    private var reference: ImageBitmap? = null
    private var referenceSettings = ReferenceSettings()

    /** True while the grid is being resized; edits are ignored until the new grid is loaded. */
    private var busy = false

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
                    install(pattern)
                    name = pattern.name
                    craft = pattern.craftType
                    shape = pattern.shape
                    selectedColor = if (pattern.palette.isEmpty()) -1 else 0
                    referenceStore?.let {
                        reference = try {
                            it.load(patternId)
                        } catch (e: Exception) {
                            null
                        }
                        referenceSettings = it.settings(patternId)
                    }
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

    /** Turns the tools off, so a touch on the grid only pans and zooms and can not change the pattern. */
    fun deselectTool() {
        selection?.deselect()
        toolActive = false
        publish()
    }

    fun selectTool(newTool: Tool) {
        toolActive = true
        if (newTool != Tool.SELECT) selection?.deselect()
        if (newTool == Tool.EYEDROPPER && tool != Tool.EYEDROPPER) toolBeforePicker = tool
        tool = newTool
        publish()
    }

    fun selectColor(index: Int) {
        selectedColor = index
        toolActive = true
        if (tool == Tool.ERASER || tool == Tool.EYEDROPPER) tool = Tool.PENCIL
        publish()
    }

    fun cycleMirror() {
        mirror = mirror.next()
        publish()
    }

    fun cycleTiles() {
        tiles = if (tiles >= Mirror.MAX_TILES) 1 else tiles + 1
        publish()
    }

    // Reference picture

    /** Stores the picture at [uri] as the reference for this pattern and shows it. */
    fun setReferenceImage(uri: Uri) {
        val store = referenceStore ?: return
        viewModelScope.launch {
            try {
                store.save(patternId, uri)
                reference = store.load(patternId)
                changeReference { it.copy(visible = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                messageChannel.trySend(EditorMessage.REFERENCE_FAILED)
            }
        }
    }

    fun setReferenceVisible(visible: Boolean) = changeReference { it.copy(visible = visible) }

    fun setReferenceOpacity(percent: Int) = changeReference { it.withOpacity(percent) }

    fun setReferenceStretch(stretch: Boolean) = changeReference { it.copy(stretch = stretch) }

    fun removeReference() {
        referenceStore?.delete(patternId)
        reference = null
        referenceSettings = ReferenceSettings()
        publish()
    }

    private fun changeReference(change: (ReferenceSettings) -> ReferenceSettings) {
        referenceSettings = change(referenceSettings)
        referenceStore?.saveSettings(patternId, referenceSettings)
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

    fun setBrushSize(size: Int) {
        brushSize = Brush.clamp(size)
        publish()
    }

    fun selectPartialKind(kind: PartialKind) {
        partialKind = kind
        publish()
    }

    fun toggleNumbers() {
        showNumbers = !showNumbers
        publish()
    }

    // Drawing

    fun beginStroke(touch: GridTouch) {
        val e = active() ?: return
        val x = touch.x
        val y = touch.y
        if (tool == Tool.SELECT) {
            selection?.begin(x, y)
            publish()
            return
        }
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
            // Without a color there is nothing to draw with; the touch is ignored.
            else -> if (selectedColor !in e.palette.indices) return
        }
        val before = e.revision
        if (tool == Tool.BACKSTITCH) {
            backstitchStart = touch
            backstitchMoved = false
            e.beginBackstitch(touch.cornerX, touch.cornerY, selectedColor, mirror)
        } else {
            e.beginStroke(tool, x, y, selectedColor, mirror, filledShapes, partialKind, brushSize, tiles)
        }
        if (e.revision != before) publish()
    }

    fun moveStroke(touch: GridTouch) {
        val e = active() ?: return
        if (tool == Tool.SELECT) {
            if (selection?.drag(touch.x, touch.y) == true) publish()
            return
        }
        val before = e.revision
        if (tool == Tool.BACKSTITCH) {
            val start = backstitchStart
            if (start != null && (touch.cornerX != start.cornerX || touch.cornerY != start.cornerY)) backstitchMoved = true
            e.continueBackstitch(touch.cornerX, touch.cornerY)
        } else {
            e.continueStroke(touch.x, touch.y)
        }
        if (e.revision != before) publish()
    }

    fun endStroke() {
        val e = active() ?: return
        if (tool == Tool.SELECT) {
            selection?.end()
            publish()
            return
        }
        if (tool == Tool.BACKSTITCH) {
            val start = backstitchStart
            var changed = e.endStroke()
            // A tap without dragging removes the backstitch line closest to the finger.
            if (!changed && !backstitchMoved && start != null) changed = e.removeBackstitchNear(start.fx, start.fy)
            backstitchStart = null
            if (changed) requestSave()
            publish()
            return
        }
        if (e.endStroke()) requestSave()
        publish()
    }

    fun cancelStroke() {
        val e = active() ?: return
        if (tool == Tool.SELECT) {
            selection?.deselect()
            publish()
            return
        }
        e.cancelStroke()
        publish()
    }

    fun undo() {
        val e = active() ?: return
        if (e.undo()) {
            requestSave()
            publish()
        }
    }

    fun redo() {
        val e = active() ?: return
        if (e.redo()) {
            requestSave()
            publish()
        }
    }

    // Palette

    fun addColor(argb: Int, colorName: String?, brand: String?, code: String?) {
        val e = active() ?: return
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
        val e = active() ?: return
        val current = e.palette.getOrNull(index) ?: return
        if (current.argb == argb) return
        e.updateColor(index, argb, name = null, brand = null, code = null)
        requestSave()
        publish()
    }

    fun removeColor(index: Int) {
        val e = active() ?: return
        if (!e.removeColor(index)) {
            messageChannel.trySend(EditorMessage.COLOR_IN_USE)
            return
        }
        selection?.clipboard = null // it refers to the old color numbers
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

    // Selection

    fun copySelection() = runSelection { it.copy() }

    fun cutSelection() = runSelection { it.cut() }

    fun deleteSelection() = runSelection { it.delete() }

    fun pasteClipboard() = runSelection { it.paste() }

    fun flipSelectionHorizontally() = runSelection { it.flipHorizontally() }

    fun flipSelectionVertically() = runSelection { it.flipVertically() }

    fun rotateSelection() = runSelection { it.rotate() }

    fun moveSelection(dx: Int, dy: Int) = runSelection { it.move(dx, dy) }

    fun selectAll() = runSelection { it.selectAll(); SelectionResult.NOTHING_CHANGED }

    fun deselect() = runSelection { it.deselect(); SelectionResult.NOTHING_CHANGED }

    private fun runSelection(action: (SelectionController) -> SelectionResult) {
        val e = active() ?: return
        val controller = selection ?: return
        val before = e.revision
        val result = action(controller)
        if (e.revision != before) requestSave()
        if (result == SelectionResult.DOES_NOT_FIT) messageChannel.trySend(EditorMessage.ROTATE_NO_FIT)
        publish()
    }

    // Whole-pattern changes

    fun replaceColor(from: Int, to: Int) {
        val e = active() ?: return
        if (e.replaceColor(from, to) == 0) {
            messageChannel.trySend(EditorMessage.NOTHING_TO_REPLACE)
            return
        }
        selectedColor = to
        requestSave()
        publish()
    }

    /**
     * Saves the current design, changes the grid size and reloads the editor from storage.
     * Undo history starts again because it refers to the old grid.
     */
    fun resize(newWidth: Int, newHeight: Int, anchorX: Anchor, anchorY: Anchor) =
        reshape { repository.resize(patternId, newWidth, newHeight, anchorX, anchorY) }

    /** Moves the grid edges by [margins] (see [CropMargins]); otherwise like [resize]. */
    fun crop(margins: CropMargins) = reshape { repository.crop(patternId, margins) }

    private fun reshape(change: suspend () -> Boolean) {
        val e = active() ?: return
        val snapshot = e.snapshot()
        busy = true
        viewModelScope.launch {
            try {
                // NonCancellable so leaving the screen cannot stop between the two steps.
                val updated = withContext(NonCancellable) {
                    saveMutex.withLock {
                        repository.saveDesign(patternId, snapshot.palette, snapshot.cells, snapshot.partials, snapshot.backstitches)
                        change()
                    }
                    repository.getPattern(patternId)
                }
                if (updated != null) install(updated)
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                messageChannel.trySend(EditorMessage.RESIZE_FAILED)
            } finally {
                busy = false
                publish()
            }
        }
    }

    // Internals

    private fun active(): PatternEditor? = if (busy) null else editor

    /** Starts editing [pattern]. A copied area stays available when the grid is replaced. */
    private fun install(pattern: Pattern) {
        val next = PatternEditor(pattern)
        editor = next
        selection = SelectionController(next, selection?.clipboard)
        if (selectedColor !in pattern.palette.indices) selectedColor = if (pattern.palette.isEmpty()) -1 else 0
    }

    private fun publish() {
        val e = editor ?: return
        _state.value = EditorLoadState.Ready(
            EditorUiState(
                name = name,
                width = e.width,
                height = e.height,
                cells = e.cells,
                palette = e.palette,
                partials = e.partials,
                backstitches = e.backstitches,
                partialKind = partialKind,
                selectedColor = selectedColor,
                tool = tool,
                toolActive = toolActive,
                mirror = mirror,
                tiles = tiles,
                reference = reference,
                referenceSettings = referenceSettings,
                filledShapes = filledShapes,
                showSymbols = showSymbols,
                showGrid = showGrid,
                showNumbers = showNumbers,
                selection = selection?.selection,
                hasClipboard = selection?.hasClipboard == true,
                canUndo = e.canUndo,
                canRedo = e.canRedo,
                revision = e.revision,
                brushSize = brushSize,
                craft = craft.capabilities(),
                shape = shape,
                cellStyle = craft.cellStyle(),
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
