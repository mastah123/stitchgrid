package com.example.stitchgrid.ui.editor

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.CraftCapabilities
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.capabilities
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialKind
import androidx.compose.ui.graphics.ImageBitmap
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.export.KnotChart
import com.example.stitchgrid.domain.export.KnotKind
import com.example.stitchgrid.domain.reference.ReferenceSettings
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.editor.MirrorMode
import com.example.stitchgrid.domain.editor.Selection
import com.example.stitchgrid.domain.editor.Tool

/**
 * Everything the editor screen draws. [cells] is the editor's live array (shared, not copied),
 * so [revision] is what tells a new state apart from the previous one.
 */
data class EditorUiState(
    val name: String,
    val width: Int,
    val height: Int,
    val cells: ShortArray,
    val palette: List<PaletteColor>,
    val partials: List<PartialStitch>,
    val backstitches: List<Backstitch>,
    val partialKind: PartialKind,
    val selectedColor: Int,
    val tool: Tool,
    /** False when the tools are switched off: the grid only pans and zooms. */
    val toolActive: Boolean,
    val mirror: MirrorMode,
    /** True while "Lock canvas" is on: drawing and editing are blocked, panning and zooming still work. */
    val canvasLocked: Boolean = false,
    /** Spacing of the extra guide lines in cells; 0 is off. */
    val assistantGrid: Int = 0,
    /** True when holding a finger on a cell picks its color. */
    val longPressPick: Boolean = true,
    /** Pattern repeat across and down while drawing: 1 (off) to [com.example.stitchgrid.domain.editor.Mirror.MAX_TILES]. */
    val tiles: Int,
    val filledShapes: Boolean,
    val showSymbols: Boolean,
    val showGrid: Boolean,
    val showNumbers: Boolean,
    val selection: Selection?,
    val hasClipboard: Boolean,
    /** True when the magic wand picks every cell of a color, not only the touching ones. */
    val wandWhole: Boolean = false,
    val canUndo: Boolean,
    val canRedo: Boolean,
    val revision: Int,
    /** Size of the pencil and eraser brush, 1 to 3 cells. */
    val brushSize: Int = 1,
    /** What the craft of this pattern allows; hides functions it does not use. */
    val craft: CraftCapabilities = CraftType.CROSS_STITCH.capabilities(),
    /** The outline of the board; cells outside it are drawn as background and can not be edited. */
    val shape: PatternShape = PatternShape.SQUARE,
    /** The knot chart of a bracelet (strings and knot types), or null while it is made or when the drawing can not be knotted. */
    val knotChart: KnotChart? = null,
    /** Strings whose start color is fixed. */
    val knotPinned: Set<Int> = emptySet(),
    /** The knot type chosen in the arrow row of a bracelet, or null when the pencil or eraser is used. */
    val knotArrow: KnotKind? = null,
    /** The knot type the arrow button shows and starts with. */
    val lastKnotArrow: KnotKind = KnotKind.F,
    /** The layers, bottom first, and which one is edited. */
    val layers: List<LayerInfo> = emptyList(),
    val activeLayer: Int = 0,
    /** The reference picture behind the grid, or null when there is none. */
    val reference: ImageBitmap? = null,
    val referenceSettings: ReferenceSettings = ReferenceSettings(),
)

/** What the layer panel shows about one layer. */
/** [cells] are this layer's own stitches (0 = empty, else palette index + 1), plus its half, quarter and back stitches. */
class LayerInfo(
    val name: String,
    val visible: Boolean,
    val locked: Boolean,
    val cells: ShortArray,
    val partials: List<PartialStitch>,
    val backstitches: List<Backstitch>,
)

sealed interface EditorLoadState {
    data object Loading : EditorLoadState
    data object NotFound : EditorLoadState
    data object Failed : EditorLoadState
    data class Ready(val ui: EditorUiState) : EditorLoadState
}

/** One-off results shown to the person as a short message. */
enum class EditorMessage { PALETTE_FULL, COLOR_IN_USE, SAVE_FAILED, THREADS_FAILED, ROTATE_NO_FIT, NOTHING_TO_REPLACE, RESIZE_FAILED, REFERENCE_FAILED, LAYER_LOCKED, LAYER_LIMIT, LAYER_LAST, CANVAS_LOCKED, CENTER_NO_FIT, NOTHING_TO_CHANGE, NO_COLOR }
