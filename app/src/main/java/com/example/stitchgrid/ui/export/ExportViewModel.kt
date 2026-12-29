package com.example.stitchgrid.ui.export

import androidx.lifecycle.ViewModel
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.data.backup.BackupService
import com.example.stitchgrid.data.export.ChartPicture
import com.example.stitchgrid.data.export.KnotPicture
import com.example.stitchgrid.data.export.ThreadKnotPicture
import com.example.stitchgrid.data.export.PatternExporter
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.ExportFormat
import com.example.stitchgrid.domain.export.ExportLayout
import com.example.stitchgrid.domain.export.KnotChart
import com.example.stitchgrid.domain.export.KnotInstructions
import com.example.stitchgrid.domain.export.KnotProblem
import com.example.stitchgrid.domain.export.KnotStyle
import com.example.stitchgrid.domain.export.KnotResult
import com.example.stitchgrid.domain.export.ExportOptions
import com.example.stitchgrid.domain.export.ExportPreset
import com.example.stitchgrid.domain.export.ExportPresetStore
import com.example.stitchgrid.domain.export.ExportPresets
import com.example.stitchgrid.domain.export.ShoppingItem
import com.example.stitchgrid.domain.export.ShoppingList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class ExportUi(
    val name: String,
    val width: Int,
    val height: Int,
    val items: List<ShoppingItem>,
    val shoppingText: String,
    val options: ExportOptions,
    val presets: List<ExportPreset>,
    /** The picture as it will be exported (smaller), or null while it is being drawn. */
    val preview: Bitmap?,
    val busy: Boolean,
    /** Why there is no knot chart while the Knots layout is chosen; null otherwise. */
    val knotProblem: KnotProblem? = null,
    /** The strings of the knot chart, left to right; empty unless a knot chart is shown. */
    val knotStrings: List<KnotStringUi> = emptyList(),
    /** A bracelet only has its knot chart: no layout, type, presets, shopping list or string colors. */
    val bracelet: Boolean = false,
)

/** One string of a knot chart: its letter, its starting color, and whether the person fixed that color. */
data class KnotStringUi(val letter: String, val argb: Int, val pinned: Boolean)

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
    private val presetStore: ExportPresetStore,
    private val patternId: Long,
) : ViewModel() {

    private var pattern: Pattern? = null
    private var items: List<ShoppingItem> = emptyList()
    private var text = ""
    private var options = ExportOptions()
    private var presets: List<ExportPreset> = emptyList()
    private var preview: Bitmap? = null
    private var previewJob: Job? = null
    private var knotProblem: KnotProblem? = null
    private val knotResults = java.util.concurrent.ConcurrentHashMap<Pair<KnotStyle, Map<Int, Int>>, KnotResult>()
    private var knotChart: KnotChart? = null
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
                    // A bracelet is made of knots, so its chart starts as a knot chart.
                    if (loaded.craftType == CraftType.BRACELET) options = options.copy(layout = ExportLayout.KNOTS)
                    knotResults.clear()
                    items = ShoppingList.build(loaded)
                    text = ShoppingList.toText(loaded.name, loaded.width, loaded.height, items)
                    presets = presetStore.load()
                    publish()
                    redraw()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = ExportLoadState.Failed
            }
        }
    }

    /** Changes the options and draws the preview again. */
    fun update(change: (ExportOptions) -> ExportOptions) {
        options = change(options)
        publish()
        redraw()
    }

    fun applyPreset(preset: ExportPreset) = update { preset.options }

    /** Saves the current options under [rawName]. Returns false when the name is empty or the list is full. */
    fun addPreset(rawName: String): Boolean {
        val name = ExportPresets.cleanName(rawName) ?: return false
        val next = ExportPresets.with(presets, ExportPreset(name, options)) ?: return false
        presets = next
        presetStore.save(next)
        publish()
        return true
    }

    fun deletePreset(preset: ExportPreset) {
        presets = presets.filterNot { it.name == preset.name }
        presetStore.save(presets)
        publish()
    }

    /** Saves the picture or the PDF chart, by the chosen format. */
    fun saveChart(uri: Uri) = save {
        if (options.format == ExportFormat.PDF) exporter.writePdf(it, uri, options) else exporter.writePng(it, uri, options)
    }

    fun saveShoppingList(uri: Uri) = save { exporter.writeText(text, uri) }

    /** Shares the picture or the PDF chart, by the chosen format. */
    fun share() = prepare { p ->
        val mime = if (options.format == ExportFormat.PDF) "application/pdf" else "image/png"
        ExportEvent.Share(exporter.cacheFile(p, options), mime)
    }

    fun print() = prepare { p -> ExportEvent.Print(exporter.cacheFile(p, options.copy(format = ExportFormat.PDF)), p.name) }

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

    /** Draws the preview for the current options; an older drawing that is still running is dropped. */
    private fun redraw() {
        val p = pattern ?: return
        val wanted = options
        previewJob?.cancel()
        previewJob = viewModelScope.launch {
            try {
                val knots = wanted.layout == ExportLayout.KNOTS
                val bitmap = withContext(Dispatchers.Default) {
                    if (knots && p.craftType != CraftType.BRACELET) {
                        knotChart = null
                        val chart = ThreadKnotPicture.build(p)
                        knotProblem = if (chart == null) KnotProblem.Empty else null
                        chart?.let { ThreadKnotPicture.renderChart(p.name, it, wanted, PREVIEW_SIDE) }
                    } else if (knots) {
                        val result = knotResults.getOrPut(wanted.knotStyle to wanted.knotPins) {
                            // A bracelet is exported as the chart its editor shows.
                            if (p.craftType == CraftType.BRACELET) KnotPicture.buildLikeEditor(p, wanted.knotPins) else KnotPicture.build(p, wanted.knotStyle, wanted.knotPins)
                        }
                        when (result) {
                            is KnotResult.Failed -> {
                                knotProblem = result.problem
                                knotChart = null
                                null
                            }
                            is KnotResult.Ok -> {
                                knotProblem = null
                                knotChart = result.chart
                                KnotPicture.renderChart(p.name, result.chart, wanted, PREVIEW_SIDE)
                            }
                        }
                    } else {
                        knotProblem = null
                        knotChart = null
                        ChartPicture.render(p, wanted, PREVIEW_SIDE)
                    }
                }
                preview = bitmap
                publish()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // No preview, but exporting may still work.
            }
        }
    }

    /** The strings of the current knot chart with their starting colors, or empty when there is none. */
    private fun knotStrings(): List<KnotStringUi> {
        val chart = knotChart ?: return emptyList()
        if (options.layout != ExportLayout.KNOTS) return emptyList()
        return chart.stringColors.mapIndexed { i, argb ->
            KnotStringUi(KnotInstructions.stringLetter(i), argb, options.knotPins.containsKey(i))
        }
    }

    /**
     * Fixes the starting color of string [index] to the next color of the chart, or frees it again after the last.
     * The knots keep their colors; the strings and knot types adjust.
     */
    fun cycleKnotString(index: Int) {
        if (knotChart == null) return
        val colors = (pattern?.palette ?: return).map { it.argb }.distinct()
        val current = options.knotPins[index]
        val next = if (current == null) colors.firstOrNull() else colors.getOrNull(colors.indexOf(current) + 1)
        update { o ->
            o.copy(knotPins = if (next == null) o.knotPins - index else o.knotPins + (index to next))
        }
    }

    fun clearKnotPins() = update { it.copy(knotPins = emptyMap()) }

    private fun publish() {
        val p = pattern ?: return
        _state.value = ExportLoadState.Ready(
            ExportUi(p.name, p.width, p.height, items, text, options, presets, preview, busy, knotProblem, knotStrings(), p.craftType == CraftType.BRACELET),
        )
    }

    private companion object {
        const val PREVIEW_SIDE = 1400
    }
}
