package com.example.stitchgrid.ui.importer

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.imaging.CropRect
import com.example.stitchgrid.domain.imaging.DetectedGrid
import com.example.stitchgrid.domain.imaging.ImportResult
import com.example.stitchgrid.domain.imaging.RgbaImage

/** Everything the import screen shows once a picture is loaded. */
data class ImportReady(
    val image: RgbaImage,
    val crop: CropRect,
    val autoSize: Boolean,
    val longSide: Int,
    val autoColors: Boolean,
    val colorCount: Int,
    val matchThreads: Boolean,
    val threadsAvailable: Boolean,
    val dither: Boolean,
    val removeBackground: Boolean,
    val tolerance: Int,
    val name: String,
    val craft: CraftType,
    /** The preview; null until the first one is ready. */
    val result: ImportResult?,
    val busy: Boolean,
    val creating: Boolean,
    /** True for the pixel-art import, where the grid is found from the picture. */
    val pixelArt: Boolean = false,
    /** True when the picture is a bracelet knot chart: the knots are read from it instead of scaling it. */
    val bracelet: Boolean = false,
    /** The grid found in pixel-art mode; null when none was found or the size is set by hand. */
    val detectedGrid: DetectedGrid? = null,
)

sealed interface ImportUiState {
    /** Nothing chosen yet. */
    data object Idle : ImportUiState
    data object Loading : ImportUiState
    data object Failed : ImportUiState
    data class Ready(val ui: ImportReady) : ImportUiState
}

/** How a picture is turned into a pattern. */
enum class ImportMode { NORMAL, PIXEL_ART, BRACELET_CHART }

enum class ImportMessage { CREATE_FAILED }
