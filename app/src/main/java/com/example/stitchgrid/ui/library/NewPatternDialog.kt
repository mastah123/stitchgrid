package com.example.stitchgrid.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.ui.SizeField
import com.example.stitchgrid.ui.labelRes

@Composable
fun NewPatternDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, craftType: CraftType, width: Int, height: Int, shape: PatternShape) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var craftName by rememberSaveable { mutableStateOf(CraftType.CROSS_STITCH.name) }
    var shapeName by rememberSaveable { mutableStateOf(PatternShape.SQUARE.name) }
    var widthText by rememberSaveable { mutableStateOf(CraftType.CROSS_STITCH.defaultWidth.toString()) }
    var heightText by rememberSaveable { mutableStateOf(CraftType.CROSS_STITCH.defaultHeight.toString()) }

    val craft = CraftType.fromName(craftName)
    // Only Perler beads come on boards of different shapes.
    val shape = if (craft == CraftType.PERLER) PatternShape.fromName(shapeName) else PatternShape.SQUARE
    val width = PatternRules.parseSize(widthText)
    // A circle is as high as it is wide, a hexagon's height follows from its width.
    val height = when (shape) {
        PatternShape.SQUARE -> PatternRules.parseSize(heightText)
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
                if (shape == PatternShape.SQUARE) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SizeField(
                            value = widthText,
                            labelRes = R.string.field_width,
                            onValueChange = { widthText = it },
                            modifier = Modifier.weight(1f),
                        )
                        SizeField(
                            value = heightText,
                            labelRes = R.string.field_height,
                            onValueChange = { heightText = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    SizeField(
                        value = widthText,
                        labelRes = if (shape == PatternShape.CIRCLE) R.string.field_diameter else R.string.field_width,
                        onValueChange = { widthText = it },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (shape == PatternShape.HEXAGON && width != null && height != null) {
                        Text(
                            text = stringResource(R.string.shape_hexagon_size, width, height),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.field_craft),
                    style = MaterialTheme.typography.labelLarge,
                )
                OptionGroup(
                    options = CraftType.entries,
                    selected = craft,
                    label = { stringResource(it.labelRes()) },
                    onSelect = { type ->
                        craftName = type.name
                        widthText = type.defaultWidth.toString()
                        heightText = type.defaultHeight.toString()
                        if (type != CraftType.PERLER) shapeName = PatternShape.SQUARE.name
                    },
                )
                if (craft == CraftType.PERLER) {
                    Text(
                        text = stringResource(R.string.field_shape),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    OptionGroup(
                        options = PatternShape.entries,
                        selected = shape,
                        label = { stringResource(it.labelRes()) },
                        onSelect = { shapeName = it.name },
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

/** A group of radio buttons, one per option. */
@Composable
private fun <T> OptionGroup(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    Column(modifier = Modifier.selectableGroup()) {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(selected = option == selected, onClick = { onSelect(option) }, role = Role.RadioButton),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = option == selected, onClick = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(label(option))
            }
        }
    }
}
