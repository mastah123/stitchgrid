package com.example.stitchgrid.ui.editor

import android.content.Context
import androidx.annotation.StringRes
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.Layers
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.SymbolPool
import com.example.stitchgrid.domain.editor.MirrorMode
import com.example.stitchgrid.domain.editor.Tool

@StringRes
fun Tool.labelRes(): Int = when (this) {
    Tool.PENCIL -> R.string.tool_pencil
    Tool.ERASER -> R.string.tool_eraser
    Tool.FILL -> R.string.tool_fill
    Tool.EYEDROPPER -> R.string.tool_picker
    Tool.LINE -> R.string.tool_line
    Tool.RECTANGLE -> R.string.tool_rectangle
    Tool.CIRCLE -> R.string.tool_circle
    Tool.ELLIPSE -> R.string.tool_ellipse
    Tool.SELECT -> R.string.tool_box
    Tool.LASSO -> R.string.tool_lasso
    Tool.LASSO_LINE -> R.string.tool_lasso_line
    Tool.WAND -> R.string.tool_wand
    Tool.PARTIAL -> R.string.tool_partial
    Tool.BACKSTITCH -> R.string.tool_backstitch
}

@StringRes
fun PartialKind.labelRes(): Int = when (this) {
    PartialKind.HALF_SLASH -> R.string.partial_half_slash
    PartialKind.HALF_BACKSLASH -> R.string.partial_half_backslash
    PartialKind.QUARTER_TOP_LEFT -> R.string.partial_quarter_top_left
    PartialKind.QUARTER_TOP_RIGHT -> R.string.partial_quarter_top_right
    PartialKind.QUARTER_BOTTOM_LEFT -> R.string.partial_quarter_bottom_left
    PartialKind.QUARTER_BOTTOM_RIGHT -> R.string.partial_quarter_bottom_right
}

@StringRes
fun MirrorMode.labelRes(): Int = when (this) {
    MirrorMode.NONE -> R.string.mirror_off
    MirrorMode.LEFT_RIGHT -> R.string.mirror_left_right
    MirrorMode.TOP_BOTTOM -> R.string.mirror_top_bottom
    MirrorMode.BOTH -> R.string.mirror_both
    MirrorMode.DIAGONAL -> R.string.mirror_diagonal
    MirrorMode.ROTATE -> R.string.mirror_rotate
}

fun EditorMessage.text(context: Context): String = when (this) {
    EditorMessage.PALETTE_FULL -> context.getString(R.string.message_palette_full, SymbolPool.MAX_COLORS)
    EditorMessage.COLOR_IN_USE -> context.getString(R.string.message_color_in_use)
    EditorMessage.SAVE_FAILED -> context.getString(R.string.message_save_failed)
    EditorMessage.THREADS_FAILED -> context.getString(R.string.message_threads_failed)
    EditorMessage.ROTATE_NO_FIT -> context.getString(R.string.message_rotate_no_fit)
    EditorMessage.NOTHING_TO_REPLACE -> context.getString(R.string.message_replace_nothing)
    EditorMessage.RESIZE_FAILED -> context.getString(R.string.message_resize_failed)
    EditorMessage.REFERENCE_FAILED -> context.getString(R.string.message_reference_failed)
    EditorMessage.LAYER_LOCKED -> context.getString(R.string.message_layer_locked)
    EditorMessage.LAYER_LIMIT -> context.getString(R.string.message_layer_limit, Layers.MAX_LAYERS)
    EditorMessage.LAYER_LAST -> context.getString(R.string.message_layer_last)
    EditorMessage.CANVAS_LOCKED -> context.getString(R.string.message_canvas_locked)
    EditorMessage.CENTER_NO_FIT -> context.getString(R.string.message_center_no_fit)
    EditorMessage.NO_COLOR -> context.getString(R.string.message_no_color)
    EditorMessage.KNOT_PINS_FAILED -> context.getString(R.string.message_knot_pins_failed)
    EditorMessage.NOTHING_TO_CHANGE -> context.getString(R.string.message_nothing_to_change)
}
