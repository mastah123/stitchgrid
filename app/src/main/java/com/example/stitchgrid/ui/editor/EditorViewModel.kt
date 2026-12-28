package com.example.stitchgrid.ui.editor

import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.data.ReferenceImageStore
import com.example.stitchgrid.data.ThreadPalettes
import com.example.stitchgrid.domain.reference.ReferenceSettings
import com.example.stitchgrid.domain.Layer
import com.example.stitchgrid.domain.Layers
import com.example.stitchgrid.domain.editor.DesignSnapshot
import com.example.stitchgrid.domain.editor.LayerOps
import com.example.stitchgrid.domain.editor.LayerStack
import com.example.stitchgrid.domain.CropMargins
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.capabilities
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.BraceletKinds
import com.example.stitchgrid.domain.BraceletTriangles
import com.example.stitchgrid.domain.export.KnotKind
import com.example.stitchgrid.domain.export.KnotChart
import com.example.stitchgrid.domain.export.KnotChartBuilder
import com.example.stitchgrid.domain.export.KnotProblem
import com.example.stitchgrid.domain.export.KnotResult
import com.example.stitchgrid.domain.export.KnotStyle
import com.example.stitchgrid.domain.ThreadColor
import com.example.stitchgrid.domain.editor.Mirror
import com.example.stitchgrid.domain.editor.MirrorMode
import com.example.stitchgrid.domain.editor.PatternEditor
import com.example.stitchgrid.domain.editor.SelectionController
import com.example.stitchgrid.domain.editor.SelectionResult
import com.example.stitchgrid.ui.grid.nextAssistantGrid
import com.example.stitchgrid.domain.editor.Tool
import com.example.stitchgrid.domain.settings.AppSettings
import com.example.stitchgrid.domain.settings.StartTool
import com.example.stitchgrid.ui.grid.GridTouch
import com.example.stitchgrid.ui.grid.braceletKnots
import com.example.stitchgrid.domain.editor.Brush
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
    private val settings: AppSettings = AppSettings(),
) : ViewModel() {

    /** Whether the color strip starts expanded (a setting). */
    val startWithStripOpen: Boolean = settings.colorStripOpen


    private var editor: PatternEditor? = null

    /** All layers, bottom first. The cells of the active one are stale: the editor holds them. */
    private var layers: List<Layer> = emptyList()
    private var knotChart: KnotChart? = null

    /** The knot type chosen in the arrow row of a bracelet; null when the pencil or eraser is used. */
    private var knotArrow: KnotKind? = null
    private var knotPins: Map<Int, Int> = emptyMap()
    private var knotJob: Job? = null
    private var knotKey: Triple<Int, Int, Map<Int, Int>>? = null
    private var activeLayer = 0
    private var name = ""
    private var selectedColor = -1
    private var tool = if (settings.startTool == StartTool.ERASER) Tool.ERASER else Tool.PENCIL
    private var toolActive = settings.startTool != StartTool.NONE
    private var toolBeforePicker = Tool.PENCIL
    private var wandWhole = false
    private var canvasLocked = false
    private var assistantGrid = 0
    private var longPressPick = true
    private var mirror = MirrorMode.NONE
    private var tiles = 1
    private var filledShapes = false
    private var showSymbols = false
    private var showGrid = settings.showGrid
    private var showNumbers = settings.showNumbers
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
        if (!newTool.isSelect) selection?.deselect()
        if (newTool == Tool.EYEDROPPER && tool != Tool.EYEDROPPER) toolBeforePicker = tool
        tool = newTool
        knotArrow = null
        publish()
    }

    fun selectColor(index: Int) {
        selectedColor = index
        knotArrow = null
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
        if (knotArrow != null && shape == PatternShape.BRACELET) {
            setKnotKind(touch.x, touch.y)
            return
        }
        if (!tool.isSelect && tool != Tool.EYEDROPPER && !canEdit()) return
        val x = touch.x
        val y = touch.y
        if (tool.isSelect) {
            when (tool) {
                Tool.WAND -> if (wandWhole) selection?.toggleColor(x, y) else selection?.toggleRegion(x, y)
                Tool.LASSO -> selection?.lassoBegin(x, y, filled = true)
                Tool.LASSO_LINE -> selection?.lassoBegin(x, y, filled = false)
                else -> selection?.begin(x, y)
            }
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
            // A bracelet is drawn one knot at a time with the pencil or the eraser: no brush sizes, fills or mirrors.
            val bracelet = shape == PatternShape.BRACELET
            val strokeTool = if (bracelet && tool != Tool.ERASER && tool != Tool.EYEDROPPER) Tool.PENCIL else tool
            e.beginStroke(
                strokeTool, x, y, selectedColor, if (bracelet) MirrorMode.NONE else mirror, filledShapes, partialKind,
                if (bracelet) 1 else brushSize, if (bracelet) 1 else tiles,
            )
        }
        if (e.revision != before) publish()
    }

    fun moveStroke(touch: GridTouch) {
        val e = active() ?: return
        if (tool.isSelect) {
            val changed = when (tool) {
                Tool.SELECT -> selection?.drag(touch.x, touch.y) == true
                Tool.LASSO, Tool.LASSO_LINE -> selection?.lassoDrag(touch.x, touch.y) == true
                else -> false
            }
            if (changed) publish()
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
        if (tool.isSelect) {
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
        if (tool.isSelect) {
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
        if (Layers.usesColor(layers, activeLayer, index) || !e.removeColor(index)) {
            messageChannel.trySend(EditorMessage.COLOR_IN_USE)
            return
        }
        afterColorRemoved(e, index)
        requestSave()
        publish()
    }

    /** Removes every palette color that no stitch, partial stitch or backstitch on any layer uses. */
    fun removeUnusedColors() {
        val e = active() ?: return
        if (!canEdit()) return
        if (dropUnusedColors(e) == 0) {
            messageChannel.trySend(EditorMessage.NOTHING_TO_CHANGE)
            return
        }
        requestSave()
        publish()
    }

    private fun afterColorRemoved(e: PatternEditor, index: Int) {
        layers = Layers.removeColor(layers, activeLayer, index)
        selection?.clipboard = null // it refers to the old color numbers
        selectedColor = when {
            e.palette.isEmpty() -> -1
            selectedColor == index -> 0
            selectedColor > index -> selectedColor - 1
            else -> selectedColor
        }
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

    fun copySelection() = runSelection(mutates = false) { it.copy() }


    fun deleteSelection() = runSelection { it.delete() }

    fun pasteClipboard() = runSelection { it.paste() }

    fun flipSelectionHorizontally() = runSelection { it.flipHorizontally() }

    fun flipSelectionVertically() = runSelection { it.flipVertically() }

    fun rotateSelection() = runSelection { it.rotate() }

    fun moveSelection(dx: Int, dy: Int) = runSelection { it.move(dx, dy) }

    fun selectAll() = runSelection(mutates = false) { it.selectAll(); SelectionResult.NOTHING_CHANGED }

    fun invertSelection() = runSelection(mutates = false) { it.invert(); SelectionResult.NOTHING_CHANGED }

    /** Chooses what the magic wand picks: the touching cells of one color, or every cell of that color. */
    fun setWandWhole(whole: Boolean) {
        wandWhole = whole
        publish()
    }

    fun deselect() = runSelection(mutates = false) { it.deselect(); SelectionResult.NOTHING_CHANGED }

    private fun runSelection(mutates: Boolean = true, action: (SelectionController) -> SelectionResult) {
        val e = active() ?: return
        if (mutates && !canEdit()) return
        val controller = selection ?: return
        val before = e.revision
        val result = action(controller)
        if (e.revision != before) requestSave()
        if (result == SelectionResult.DOES_NOT_FIT) messageChannel.trySend(EditorMessage.ROTATE_NO_FIT)
        publish()
    }

    // Whole-pattern changes

    /** Locks or unlocks the canvas: while locked nothing can be drawn or changed, but it can still be moved and zoomed. */
    fun toggleCanvasLock() {
        canvasLocked = !canvasLocked
        if (canvasLocked) cancelStroke()
        publish()
    }

    /** Steps the assistant grid through its spacings (off, 2, 3, 4, 5, 6, 8). */
    fun cycleAssistantGrid() {
        assistantGrid = nextAssistantGrid(assistantGrid)
        publish()
    }

    fun toggleLongPressPick() {
        longPressPick = !longPressPick
        publish()
    }

    /** Picks the color of the cell under a held finger; the tool stays as it is. */
    fun pickColorAt(touch: GridTouch) {
        val e = active() ?: return
        val picked = e.colorIndexAt(touch.x, touch.y)
        if (picked < 0) return
        selectedColor = picked
        publish()
    }

    /** Draws a one-cell outline in the selected color around the drawing on the selected layer. Can be undone. */
    fun outlineSubject() {
        val e = active() ?: return
        if (!canEdit()) return
        if (selectedColor !in e.palette.indices) {
            messageChannel.trySend(EditorMessage.NO_COLOR)
            return
        }
        if (!e.outline(selectedColor)) {
            messageChannel.trySend(EditorMessage.NOTHING_TO_CHANGE)
            return
        }
        requestSave()
        publish()
    }

    /** Removes everything on the selected layer. Can be undone. */
    fun clearLayer() {
        val e = active() ?: return
        if (!canEdit()) return
        if (!e.clearLayer()) {
            messageChannel.trySend(EditorMessage.NOTHING_TO_CHANGE)
            return
        }
        selection?.deselect()
        requestSave()
        publish()
    }

    /** Moves everything on the selected layer to the middle of the canvas. Can be undone. */
    fun centerContent() {
        val e = active() ?: return
        if (!canEdit()) return
        when (e.centerContent()) {
            SelectionResult.DONE -> {
                selection?.deselect()
                requestSave()
                publish()
            }
            SelectionResult.DOES_NOT_FIT -> messageChannel.trySend(EditorMessage.CENTER_NO_FIT)
            else -> messageChannel.trySend(EditorMessage.NOTHING_TO_CHANGE)
        }
    }

    fun replaceColor(from: Int, to: Int) {
        val e = active() ?: return
        if (!canEdit()) return
        if (e.replaceColor(from, to) == 0) {
            messageChannel.trySend(EditorMessage.NOTHING_TO_REPLACE)
            return
        }
        selectedColor = to
        requestSave()
        publish()
    }

    /** Adds [argb] to the palette and replaces every stitch of color [from] with it. */
    fun replaceWithNewColor(from: Int, argb: Int) {
        val e = active() ?: return
        if (!canEdit()) return
        val to = e.addColor(argb, null, null, null)
        if (to < 0) {
            messageChannel.trySend(EditorMessage.PALETTE_FULL)
            return
        }
        if (e.replaceColor(from, to) == 0) {
            messageChannel.trySend(EditorMessage.NOTHING_TO_REPLACE)
            publish()
            return
        }
        selectedColor = to
        requestSave()
        publish()
    }

    /** Moves the grid edges by [margins] (see [CropMargins]); saves the current design first, changes the grid and reloads the editor from storage. Undo history starts again because it refers to the old grid. */
    fun crop(margins: CropMargins) = reshape { repository.crop(patternId, margins) }

    private fun reshape(change: suspend () -> Boolean) {
        val e = active() ?: return
        val pending = pending(e)
        busy = true
        viewModelScope.launch {
            try {
                // NonCancellable so leaving the screen cannot stop between the two steps.
                val updated = withContext(NonCancellable) {
                    saveMutex.withLock {
                        write(pending)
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
        layers = pattern.layers.ifEmpty { listOf(Layer(Layers.defaultName(1), cells = pattern.cells.copyOf())) }
        activeLayer = activeLayer.coerceIn(layers.indices)
        val next = PatternEditor(pattern, layers[activeLayer].cells)
        next.drawLayer = activeLayer
        editor = next
        selection = SelectionController(next, selection?.clipboard)
        if (pattern.shape == PatternShape.BRACELET) dropUnusedColors(next)
        if (selectedColor !in pattern.palette.indices) selectedColor = if (pattern.palette.isEmpty()) -1 else 0
    }

    /** A bracelet keeps only the colors it really uses. Returns how many were removed. */
    private fun dropUnusedColors(e: PatternEditor): Int {
        var removed = 0
        for (index in e.palette.indices.reversed()) {
            if (Layers.usesColor(layers, activeLayer, index) || !e.removeColor(index)) continue
            afterColorRemoved(e, index)
            removed++
        }
        return removed
    }

    /** Makes the knot chart of a bracelet in the background, a moment after the last change. */
    private fun scheduleKnotChart(e: PatternEditor) {
        val cells = displayCells(e).copyOf()
        val palette = e.palette
        val kindPins = BraceletKinds.pins(Layers.visiblePartials(e.partials, layers), e.width, e.height)
        val key = Triple(cells.contentHashCode(), (palette.hashCode() * 31 + e.width * 1000 + e.height) * 31 + kindPins.hashCode(), knotPins)
        if (key == knotKey) return
        knotJob?.cancel()
        val width = e.width
        val height = e.height
        val pins = knotPins
        knotJob = viewModelScope.launch {
            delay(KNOT_DELAY_MS)
            val chart = withContext(Dispatchers.Default) {
                // Nothing drawn yet: show the bare chart, so that the strings and the finished look can be used.
                if (cells.all { it.toInt() == 0 }) return@withContext KnotChartBuilder.blank(width, height, WHITE)
                var result: KnotResult = KnotResult.Failed(KnotProblem.Empty)
                for (style in KnotStyle.entries) {
                    result = KnotChartBuilder.build(cells, width, height, style, pins, kindPins) { v ->
                        if (v.toInt() == 0) WHITE else palette[v - 1].argb
                    }
                    if (result is KnotResult.Ok) break
                }
                (result as? KnotResult.Ok)?.chart
            }
            if (chart == null && pins.isNotEmpty() && pins == knotPins) {
                // The fixed strings no longer fit the drawing (after a drawing change, undo or redo): let the
                // strings be chosen again, so that every color of the drawing is used.
                knotPins = emptyMap()
                knotKey = null
                publish()
                return@launch
            }
            knotChart = chart
            knotKey = key
            publish()
        }
    }

    /**
     * Sets the start color of string [index] to the selected palette color. The strings are the source of the
     * picture: every knot that gets its color from this string, through the knots as they are tied, changes to
     * the new color, as one undoable edit. All strings are then kept at their colors, so none of them moves.
     */
    /**
     * Colors only the edge triangle of [row] (on the right side or the left) with the selected color, or, with the
     * eraser, gives it back the color of its string. One undoable edit; the string and the knots stay as they are.
     */
    fun setKnotEdge(row: Int, right: Boolean) {
        val e = active() ?: return
        if (!canEdit()) return
        if (row !in 0 until e.height) return
        val erase = tool == Tool.ERASER
        if (!erase && selectedColor !in e.palette.indices) {
            messageChannel.trySend(EditorMessage.NO_COLOR)
            return
        }
        val next = BraceletTriangles.with(e.partials, e.width, row, right, if (erase) null else selectedColor, activeLayer)
        if (e.commit(emptyMap(), newPartials = next)) requestSave()
        publish()
    }

    /** The knot type that arrow mode starts with: the last one chosen, the forward knot at first. */
    private var lastKnotArrow: KnotKind = KnotKind.F

    /** Starts arrow mode with the last chosen knot type. */
    fun activateKnotArrow() {
        knotArrow = lastKnotArrow
        toolActive = true
        publish()
    }

    /** Chooses one of the four knot types and starts arrow mode. */
    fun chooseKnotArrow(kind: KnotKind) {
        lastKnotArrow = kind
        knotArrow = kind
        toolActive = true
        publish()
    }

    /** Ends arrow mode, like deselecting any tool. */
    fun deselectKnotArrow() {
        knotArrow = null
        toolActive = false
        publish()
    }

    /**
     * Ties the knot at ([x], [y]) as the chosen arrow says. The strings and the other knots stay, so the colors
     * of this knot and of every knot the changed route reaches are worked out again: one undoable edit. The type
     * is also stored, so the chart keeps it.
     */
    private fun setKnotKind(x: Int, y: Int) {
        val e = active() ?: return
        if (!canEdit()) return
        val chart = knotChart ?: return
        val kind = knotArrow ?: return
        if (y !in 0 until e.height || x !in 0 until braceletKnots(e.width, y)) return
        val slot = if (y % 2 == 0) 2 * x else 2 * x + 1
        val index = chart.knots.indexOfFirst { it.row == y && it.slot == slot }
        if (index < 0) return
        val argbs = e.palette.map { it.argb }
        val shown = chart.shownWith(chart.stringColors) { if (it == index) kind else chart.knots[it].kind }
        val changes = HashMap<Int, Short>()
        for ((i, k) in chart.knots.withIndex()) {
            val kx = if (k.row % 2 == 0) k.slot / 2 else (k.slot - 1) / 2
            changes[k.row * e.width + kx] = (argbs.indexOf(shown[i]) + 1).toShort()
        }
        val next = BraceletKinds.with(e.partials, x, y, kind, activeLayer)
        knotPins = chart.stringColors.indices.associateWith { chart.stringColors[it] }
        if (!e.commit(changes, newPartials = next)) return
        // Show the new chart at once, so that the next touch works on it and not on the old one.
        knotChart = KnotChart(
            chart.strings, chart.rows, if (kind.swaps) chart.style else KnotStyle.NORMAL, chart.stringColors,
            chart.knots.mapIndexed { i, k -> KnotChart.Knot(k.row, k.slot, shown[i], if (i == index) kind else k.kind) },
        )
        requestSave()
        publish()
    }

    fun setKnotString(index: Int) {
        val e = active() ?: return
        if (!canEdit()) return
        val chart = knotChart ?: return
        val argbs = e.palette.map { it.argb }
        if (index !in chart.stringColors.indices) return
        if (selectedColor !in argbs.indices) {
            messageChannel.trySend(EditorMessage.NO_COLOR)
            return
        }
        val colors = chart.stringColors.copyOf()
        if (colors[index] == argbs[selectedColor]) return
        colors[index] = argbs[selectedColor]
        val shown = chart.shownWith(colors)
        val changes = HashMap<Int, Short>()
        for ((i, k) in chart.knots.withIndex()) {
            val x = if (k.row % 2 == 0) k.slot / 2 else (k.slot - 1) / 2
            // A color that is not in the palette is the blank knot.
            changes[k.row * e.width + x] = (argbs.indexOf(shown[i]) + 1).toShort()
        }
        knotPins = colors.indices.associateWith { colors[it] }
        if (e.commit(changes)) requestSave()
        publish()
    }

    private fun publish() {
        val e = editor ?: return
        if (shape == PatternShape.BRACELET) scheduleKnotChart(e)
        _state.value = EditorLoadState.Ready(
            EditorUiState(
                name = name,
                width = e.width,
                height = e.height,
                cells = displayCells(e),
                palette = e.palette,
                partials = Layers.visiblePartials(e.partials, layers),
                backstitches = Layers.visibleBackstitches(e.backstitches, layers),
                partialKind = partialKind,
                selectedColor = selectedColor,
                tool = tool,
                toolActive = toolActive,
                mirror = mirror,
                canvasLocked = canvasLocked,
                assistantGrid = assistantGrid,
                longPressPick = longPressPick,
                tiles = tiles,
                reference = reference,
                referenceSettings = referenceSettings,
                filledShapes = filledShapes,
                showSymbols = showSymbols,
                showGrid = showGrid,
                showNumbers = showNumbers,
                selection = selection?.selection,
                wandWhole = wandWhole,
                hasClipboard = selection?.hasClipboard == true,
                canUndo = e.canUndo,
                canRedo = e.canRedo,
                revision = e.revision,
                brushSize = brushSize,
                craft = craft.capabilities(),
                shape = shape,
                knotChart = knotChart,
                knotPinned = emptySet(),
                knotArrow = knotArrow,
                lastKnotArrow = lastKnotArrow,
                layers = layers.mapIndexed { i, l ->
                    LayerInfo(
                        l.name,
                        l.visible,
                        l.locked,
                        if (i == activeLayer) e.cells else l.cells,
                        e.partials.filter { it.layer == i },
                        e.backstitches.filter { it.layer == i },
                    )
                },
                activeLayer = activeLayer,
            ),
        )
    }

    /** The cells to show: the editor's own when there is one layer, else the composite of all layers. */
    private fun displayCells(e: PatternEditor): ShortArray =
        if (layers.size <= 1 && layers.firstOrNull()?.visible != false) e.cells else Layers.composite(currentLayers(e), e.cells.size)

    /** The layers with the active one taken from the editor. */
    private fun currentLayers(e: PatternEditor): List<Layer> =
        layers.mapIndexed { i, layer -> if (i == activeLayer) layer.copy(cells = e.cells.copyOf()) else layer }

    /** Everything that has to be written for the current design. */
    private class Pending(val snapshot: DesignSnapshot, val cells: ShortArray, val layers: List<Layer>)

    /** [stitchLayer] says where half, quarter and back stitches go when layers are deleted or moved. */
    private fun pending(e: PatternEditor, stack: List<Layer> = currentLayers(e), stitchLayer: ((Int) -> Int?)? = null): Pending {
        var snapshot = e.snapshot()
        if (stitchLayer != null) {
            snapshot = DesignSnapshot(
                snapshot.palette,
                snapshot.cells,
                snapshot.partials.mapNotNull { p -> stitchLayer(p.layer)?.let { p.copy(layer = it) } },
                snapshot.backstitches.mapNotNull { b -> stitchLayer(b.layer)?.let { b.copy(layer = it) } },
            )
        }
        return Pending(snapshot, Layers.composite(stack, e.cells.size), Layers.storable(stack))
    }

    private suspend fun write(p: Pending): Boolean =
        repository.saveDesign(patternId, p.snapshot.palette, p.cells, p.snapshot.partials, p.snapshot.backstitches, p.layers)

    /** Saves a snapshot right away. Saves are queued, so the newest one is always written last. */
    private fun requestSave() {
        val e = editor ?: return
        val pending = pending(e)
        // NonCancellable lets a save that started just before leaving the screen finish.
        viewModelScope.launch(NonCancellable) {
            saveMutex.withLock {
                try {
                    write(pending)
                } catch (ex: Exception) {
                    messageChannel.trySend(EditorMessage.SAVE_FAILED)
                }
            }
        }
    }

    // Layers

    private fun canEdit(): Boolean {
        if (canvasLocked) {
            messageChannel.trySend(EditorMessage.CANVAS_LOCKED)
            return false
        }
        val layer = layers.getOrNull(activeLayer) ?: return true
        if (layer.locked || !layer.visible) {
            messageChannel.trySend(EditorMessage.LAYER_LOCKED)
            return false
        }
        return true
    }

    fun selectLayer(index: Int) {
        val e = active() ?: return
        if (index == activeLayer || index !in layers.indices) return
        restack(LayerStack(currentLayers(e), index))
    }

    fun addLayer() {
        val e = active() ?: return
        val next = LayerOps.add(LayerStack(currentLayers(e), activeLayer), e.cells.size)
        if (next == null) messageChannel.trySend(EditorMessage.LAYER_LIMIT) else restack(next)
    }

    fun deleteLayer(index: Int) {
        val e = active() ?: return
        val next = LayerOps.delete(LayerStack(currentLayers(e), activeLayer), index)
        if (next == null) messageChannel.trySend(EditorMessage.LAYER_LAST) else restack(next, LayerOps.layerAfterDelete(index))
    }

    fun moveLayer(index: Int, delta: Int) {
        val e = active() ?: return
        LayerOps.move(LayerStack(currentLayers(e), activeLayer), index, delta)?.let { restack(it, LayerOps.layerAfterMove(index, index + delta)) }
    }

    fun toggleLayerVisible(index: Int) = changeLayer(index) { it.copy(visible = !it.visible) }

    fun toggleLayerLocked(index: Int) = changeLayer(index) { it.copy(locked = !it.locked) }

    fun renameLayer(index: Int, name: String) =
        changeLayer(index) { it.copy(name = Layers.cleanName(name, it.name)) }

    /** Changes a layer's name, visibility or lock. Undo history stays, because the cells do not change. */
    private fun changeLayer(index: Int, change: (Layer) -> Layer) {
        val e = active() ?: return
        if (index !in layers.indices) return
        layers = currentLayers(e).mapIndexed { i, layer -> if (i == index) change(layer) else layer }
        requestSave()
        publish()
    }

    /**
     * Saves a new stack, then reloads the editor on its active layer. Undo history starts again,
     * because it belongs to the cells of one layer.
     */
    private fun restack(next: LayerStack, stitchLayer: ((Int) -> Int?)? = null) {
        val e = active() ?: return
        val pending = pending(e, next.layers, stitchLayer)
        busy = true
        viewModelScope.launch {
            try {
                val updated = withContext(NonCancellable) {
                    saveMutex.withLock { write(pending) }
                    repository.getPattern(patternId)
                }
                activeLayer = next.active
                if (updated != null) install(updated)
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                messageChannel.trySend(EditorMessage.SAVE_FAILED)
            } finally {
                busy = false
                publish()
            }
        }
    }
}

/** How long the editor waits after the last change before it works out the strings of a bracelet. */
private const val KNOT_DELAY_MS = 200L
private const val WHITE = 0xFFFFFFFF.toInt()
