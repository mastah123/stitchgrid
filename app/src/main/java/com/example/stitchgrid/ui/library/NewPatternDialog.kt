package com.example.stitchgrid.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CanvasPresets
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.ui.DropdownField
import com.example.stitchgrid.ui.SizeField
import com.example.stitchgrid.ui.labelRes

private const val SIZE_STANDARD = "standard"
private const val SIZE_CUSTOM = "custom"

/** Name, craft, size and (for Perler beads) board shape, each chosen from a drop-down list. */
@Composable
fun NewPatternDialog(
    initialCraft: CraftType,
    onDismiss: () -> Unit,
    onCreate: (name: String, craftType: CraftType, width: Int, height: Int, shape: PatternShape) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var craftName by rememberSaveable { mutableStateOf(initialCraft.name) }
    var shapeName by rememberSaveable { mutableStateOf(PatternShape.SQUARE.name) }
    var sizeKey by rememberSaveable { mutableStateOf(SIZE_STANDARD) }
    var widthText by rememberSaveable { mutableStateOf(initialCraft.defaultWidth.toString()) }
    var heightText by rememberSaveable { mutableStateOf(initialCraft.defaultHeight.toString()) }

    val craft = CraftType.fromName(craftName)
    // Only Perler beads come on boards of different shapes; a bracelet has its own.
    val shape = when (craft) {
        CraftType.PERLER -> PatternShape.fromName(shapeName).takeIf { it != PatternShape.BRACELET } ?: PatternShape.SQUARE
        CraftType.BRACELET -> PatternShape.BRACELET
        else -> PatternShape.SQUARE
    }
    // Square and bracelet boards take any width and height.
    val freeHeight = shape == PatternShape.SQUARE || shape == PatternShape.BRACELET
    val custom = sizeKey == SIZE_CUSTOM

    // The size before the shape is applied: the craft's standard, a square preset, or what was typed.
    val baseWidth = when {
        custom -> PatternRules.parseSize(widthText)
        sizeKey == SIZE_STANDARD -> craft.defaultWidth
        else -> sizeKey.toIntOrNull()
    }
    val baseHeight = when {
        custom && freeHeight -> PatternRules.parseSize(heightText)
        sizeKey == SIZE_STANDARD -> craft.defaultHeight
        else -> baseWidth
    }
    // A circle is as high as it is wide, a hexagon's height follows from its width.
    val width = baseWidth
    val height = when (shape) {
        PatternShape.SQUARE, PatternShape.BRACELET -> baseHeight
        else -> width?.let { shape.heightFor(it).coerceIn(PatternRules.MIN_SIZE, PatternRules.MAX_SIZE) }
    }
    val canCreate = PatternRules.isValidName(name) && width != null && height != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.new_pattern_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(PatternRules.MAX_NAME_LENGTH) },
                    label = { Text(stringResource(R.string.field_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                DropdownField(
                    label = stringResource(R.string.field_craft),
                    options = CraftType.entries,
                    selected = craft,
                    optionLabel = { stringResource(it.labelRes()) },
                    onSelect = { type ->
                        craftName = type.name
                        if (type != CraftType.PERLER) shapeName = PatternShape.SQUARE.name
                        if (type == CraftType.BRACELET) sizeKey = SIZE_STANDARD
                    },
                )
                if (craft == CraftType.PERLER) {
                    DropdownField(
                        label = stringResource(R.string.field_shape),
                        options = PatternShape.entries.filter { it != PatternShape.BRACELET },
                        selected = shape,
                        optionLabel = { stringResource(it.labelRes()) },
                        onSelect = { shapeName = it.name },
                    )
                }
                DropdownField(
                    label = stringResource(if (shape == PatternShape.CIRCLE) R.string.field_diameter else R.string.field_size),
                    options = if (shape == PatternShape.BRACELET) {
                        listOf(SIZE_STANDARD, SIZE_CUSTOM)
                    } else {
                        listOf(SIZE_STANDARD) + CanvasPresets.SIZES.map { it.toString() } + SIZE_CUSTOM
                    },
                    selected = sizeKey,
                    optionLabel = { key -> sizeLabel(key, craft, shape) },
                    onSelect = { key ->
                        if (key == SIZE_CUSTOM && sizeKey != SIZE_CUSTOM) {
                            widthText = (width ?: craft.defaultWidth).toString()
                            heightText = (baseHeight ?: craft.defaultHeight).toString()
                        }
                        sizeKey = key
                    },
                )
                if (custom) {
                    if (freeHeight) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            val bracelet = shape == PatternShape.BRACELET
                            SizeField(widthText, if (bracelet) R.string.field_sets else R.string.field_width, { widthText = it }, Modifier.weight(1f))
                            SizeField(heightText, if (bracelet) R.string.field_rows else R.string.field_height, { heightText = it }, Modifier.weight(1f))
                        }
                    } else {
                        SizeField(
                            value = widthText,
                            labelRes = if (shape == PatternShape.CIRCLE) R.string.field_diameter else R.string.field_width,
                            onValueChange = { widthText = it },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (shape == PatternShape.BRACELET && width != null) {
                    Text(
                        text = stringResource(R.string.bracelet_strings, width, width * 2),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (shape == PatternShape.HEXAGON && width != null && height != null) {
                    Text(
                        text = stringResource(R.string.shape_hexagon_size, width, height),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (width != null && height != null && PatternRules.isValidName(name)) {
                        onCreate(name, craft, width, height, shape)
                    }
                },
                enabled = canCreate,
            ) { Text(stringResource(R.string.action_create)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun sizeLabel(key: String, craft: CraftType, shape: PatternShape): String = when (key) {
    SIZE_STANDARD -> if (shape == PatternShape.BRACELET) {
        stringResource(R.string.size_standard_bracelet, craft.defaultWidth, craft.defaultHeight)
    } else {
        stringResource(R.string.size_standard, craft.defaultWidth, craft.defaultHeight)
    }
    SIZE_CUSTOM -> stringResource(R.string.size_custom)
    else -> {
        val n = key.toInt()
        if (shape == PatternShape.SQUARE) stringResource(R.string.pattern_size_format, n, n) else n.toString()
    }
}
