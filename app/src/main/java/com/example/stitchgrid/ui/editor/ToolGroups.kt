package com.example.stitchgrid.ui.editor

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.editor.Tool

/**
 * The tool buttons in the bottom bar. A button stands for a group of tools: its options row lets
 * you switch to the other tools of the group, and the button shows the tool that is active.
 */
enum class ToolGroup(
    val tools: List<Tool>,
    @DrawableRes val icon: Int,
    @StringRes val label: Int,
    val hasOptions: Boolean,
) {
    DRAW(listOf(Tool.PENCIL, Tool.FILL, Tool.PARTIAL), R.drawable.ic_tool_pencil, R.string.tool_pencil, true),
    ERASE(listOf(Tool.ERASER), R.drawable.ic_tool_eraser, R.string.tool_eraser, true),
    PICK(listOf(Tool.EYEDROPPER), R.drawable.ic_tool_picker, R.string.tool_picker, false),
    SHAPE(listOf(Tool.LINE, Tool.RECTANGLE, Tool.CIRCLE, Tool.ELLIPSE, Tool.BACKSTITCH), R.drawable.ic_tool_line, R.string.tool_line, true),
    AREA(listOf(Tool.WAND, Tool.LASSO_LINE, Tool.LASSO, Tool.SELECT), R.drawable.ic_tool_area, R.string.tool_select, true),
}

fun Tool.group(): ToolGroup = ToolGroup.entries.first { this in it.tools }

@DrawableRes
fun Tool.iconRes(): Int = when (this) {
    Tool.PENCIL -> R.drawable.ic_tool_pencil
    Tool.ERASER -> R.drawable.ic_tool_eraser
    Tool.FILL -> R.drawable.ic_tool_bucket
    Tool.EYEDROPPER -> R.drawable.ic_tool_picker
    Tool.LINE -> R.drawable.ic_tool_line
    Tool.RECTANGLE -> R.drawable.ic_tool_rectangle
    Tool.CIRCLE -> R.drawable.ic_tool_circle
    Tool.ELLIPSE -> R.drawable.ic_tool_ellipse
    Tool.SELECT -> R.drawable.ic_tool_area
    Tool.LASSO -> R.drawable.ic_tool_lasso_fill
    Tool.LASSO_LINE -> R.drawable.ic_tool_lasso
    Tool.WAND -> R.drawable.ic_tool_wand
    Tool.PARTIAL -> R.drawable.ic_tool_partial
    Tool.BACKSTITCH -> R.drawable.ic_tool_backstitch
}
