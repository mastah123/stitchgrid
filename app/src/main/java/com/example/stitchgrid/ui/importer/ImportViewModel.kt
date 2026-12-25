package com.example.stitchgrid.ui.importer

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.ImageFileLoader
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.data.ThreadPalettes
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.ThreadColor
import com.example.stitchgrid.domain.imaging.CropRect
import com.example.stitchgrid.domain.imaging.DetectedGrid
import com.example.stitchgrid.domain.imaging.ImageImporter
import com.example.stitchgrid.domain.imaging.ImportOptions
import com.example.stitchgrid.domain.imaging.KnotChartReader
import com.example.stitchgrid.domain.imaging.PixelGridDetector
import com.example.stitchgrid.domain.imaging.RgbaImage
import com.example.stitchgrid.domain.SymbolPool
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ImportViewModel(
    private val repository: PatternRepository,
    private val threadPalettes: ThreadPalettes,
    private val loader: ImageFileLoader,
    private val defaultName: String,
    private val mode: ImportMode = ImportMode.NORMAL,
) : ViewModel() {

    private val _state = MutableStateFlow<ImportUiState>(ImportUiState.Idle)
    val state: StateFlow<ImportUiState> = _state.asStateFlow()

    private val messageChannel = Channel<ImportMessage>(Channel.BUFFERED)
    val messages: Flow<ImportMessage> = messageChannel.receiveAsFlow()

    private val createdChannel = Channel<CreatedPattern>(Channel.BUFFERED)

    /** The id of a pattern that was just created. */
    val created: Flow<CreatedPattern> = createdChannel.receiveAsFlow()

    private val pixelArt = mode == ImportMode.PIXEL_ART
    private val braceletChart = mode == ImportMode.BRACELET_CHART
    private var threads: List<ThreadColor> = emptyList()
    private var recomputeJob: Job? = null
    private var gridCache: GridCache? = null

    init {
        viewModelScope.launch {
            try {
                threads = threadPalettes.dmc()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                threads = emptyList()
            }
            if (threads.isNotEmpty() && ready() != null) {
                change(refresh = true) { it.copy(threadsAvailable = true, matchThreads = !pixelArt && !braceletChart) }
            }
        }
    }

    // Loading

    fun load(uri: Uri) {
        _state.value = ImportUiState.Loading
        viewModelScope.launch {
            try {
                val image = loader.load(uri)
                _state.value = ImportUiState.Ready(
                    ImportReady(
                        image = image,
                        crop = CropRect.full(image.width, image.height),
                        autoSize = true,
                        longSide = ImageImporter.AUTO_LONG_SIDE,
                        autoColors = !pixelArt,
                        colorCount = if (pixelArt) SymbolPool.MAX_COLORS else ImageImporter.AUTO_COLORS,
                        matchThreads = threads.isNotEmpty() && !pixelArt && !braceletChart,
                        threadsAvailable = threads.isNotEmpty(),
                        dither = false,
                        removeBackground = false,
                        tolerance = ImportOptions.DEFAULT_TOLERANCE.toInt(),
                        name = defaultName,
                        craft = when {
                            braceletChart -> CraftType.BRACELET
                            pixelArt -> CraftType.PIXEL
                            else -> CraftType.CROSS_STITCH
                        },
                        result = null,
                        busy = true,
                        creating = false,
                        pixelArt = pixelArt,
                        bracelet = braceletChart,
                    ),
                )
                recompute(immediately = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = ImportUiState.Failed
            }
        }
    }

    /** No app on the phone could show a picture chooser. */
    fun pickUnavailable() {
        _state.value = ImportUiState.Failed
    }

    /** The picker was closed without a choice. Keeps a picture that is already open. */
    fun pickCancelled() {
        if (_state.value is ImportUiState.Loading || _state.value is ImportUiState.Failed) {
            _state.value = ImportUiState.Idle
        }
    }

    // Options

    fun setCrop(rect: CropRect) = change(refresh = true) { it.copy(crop = rect) }

    fun resetCrop() = change(refresh = true) { it.copy(crop = CropRect.full(it.image.width, it.image.height)) }

    fun setAutoSize(auto: Boolean) = change(refresh = true) { it.copy(autoSize = auto) }

    fun setLongSide(value: Int) =
        change(refresh = true) { it.copy(autoSize = false, longSide = value.coerceIn(MIN_SIDE, PatternRules.MAX_SIZE)) }

    fun setAutoColors(auto: Boolean) = change(refresh = true) { it.copy(autoColors = auto) }

    fun setColorCount(value: Int) =
        change(refresh = true) { it.copy(autoColors = false, colorCount = value.coerceIn(MIN_COLORS, SymbolPool.MAX_COLORS)) }

    fun setMatchThreads(on: Boolean) = change(refresh = true) { it.copy(matchThreads = on && threads.isNotEmpty()) }

    fun setDither(on: Boolean) = change(refresh = true) { it.copy(dither = on) }

    fun setRemoveBackground(on: Boolean) = change(refresh = true) { it.copy(removeBackground = on) }

    fun setTolerance(value: Int) = change(refresh = true) { it.copy(tolerance = value.coerceIn(1, MAX_TOLERANCE)) }

    fun setName(value: String) = change(refresh = false) { it.copy(name = value.take(PatternRules.MAX_NAME_LENGTH)) }

    fun setCraft(craft: CraftType) = change(refresh = false) { it.copy(craft = craft) }

    // Creating

    fun create() {
        val current = ready() ?: return
        val result = current.result ?: return
        if (current.creating || !PatternRules.isValidName(current.name) || result.palette.isEmpty()) return
        change(refresh = false) { it.copy(creating = true) }
        viewModelScope.launch {
            try {
                val id = repository.createFromImport(
                    current.name, current.craft, result.width, result.height, result.palette, result.cells,
                    if (current.bracelet) PatternShape.BRACELET else PatternShape.SQUARE,
                )
                createdChannel.send(CreatedPattern(id))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                messageChannel.trySend(ImportMessage.CREATE_FAILED)
            } finally {
                change(refresh = false) { it.copy(creating = false) }
            }
        }
    }

    // Internals

    private fun ready(): ImportReady? = (_state.value as? ImportUiState.Ready)?.ui

    private fun change(refresh: Boolean, update: (ImportReady) -> ImportReady) {
        val current = ready() ?: return
        _state.value = ImportUiState.Ready(update(current).let { if (refresh) it.copy(busy = true) else it })
        if (refresh) recompute(immediately = false)
    }

    /** Rebuilds the preview in the background. A newer change cancels the one still running. */
    private fun recompute(immediately: Boolean) {
        recomputeJob?.cancel()
        recomputeJob = viewModelScope.launch {
            if (!immediately) delay(DEBOUNCE_MS)
            val snapshot = ready() ?: return@launch
            var cropped = snapshot.image.cropped(snapshot.crop)
            var grid: DetectedGrid? = null
            if (snapshot.pixelArt && snapshot.autoSize) {
                val found = detectGrid(snapshot.image, snapshot.crop, cropped)
                grid = found?.first
                if (found != null) cropped = found.second
            }
            val options = ImportOptions(
                longSide = if (snapshot.autoSize) null else snapshot.longSide,
                colorCount = if (snapshot.autoColors) null else snapshot.colorCount,
                threads = if (snapshot.matchThreads) threads else null,
                dither = snapshot.dither,
                removeBackground = snapshot.removeBackground,
                backgroundTolerance = snapshot.tolerance.toDouble(),
                gridSize = grid?.let { it.columns to it.rows },
            )
            val result = try {
                withContext(Dispatchers.Default) {
                    if (snapshot.bracelet) KnotChartReader.read(cropped) else ImageImporter.import(cropped, options)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            val latest = ready() ?: return@launch
            _state.value = ImportUiState.Ready(
                latest.copy(result = if (latest.bracelet) result else result ?: latest.result, detectedGrid = grid, busy = false),
            )
        }
    }

    /** The grid of the cropped picture and one pixel per cell. Remembered until the picture or crop changes. */
    private suspend fun detectGrid(image: RgbaImage, crop: CropRect, cropped: RgbaImage): Pair<DetectedGrid, RgbaImage>? {
        val cache = gridCache
        if (cache != null && cache.image === image && cache.crop == crop) return cache.found
        val found = try {
            withContext(Dispatchers.Default) {
                PixelGridDetector.detect(cropped)?.let { it to PixelGridDetector.sample(cropped, it) }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        gridCache = GridCache(image, crop, found)
        return found
    }

    private class GridCache(val image: RgbaImage, val crop: CropRect, val found: Pair<DetectedGrid, RgbaImage>?)

    companion object {
        const val MIN_SIDE = 8
        const val MIN_COLORS = 2
        const val MAX_TOLERANCE = 60
        private const val DEBOUNCE_MS = 150L

    }
}

/** A pattern made by the import. */
data class CreatedPattern(val id: Long)
