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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.ui.labelRes

@Composable
fun NewPatternDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, craftType: CraftType, width: Int, height: Int) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var craftName by rememberSaveable { mutableStateOf(CraftType.CROSS_STITCH.name) }
    var widthText by rememberSaveable { mutableStateOf(CraftType.CROSS_STITCH.defaultWidth.toString()) }
    var heightText by rememberSaveable { mutableStateOf(CraftType.CROSS_STITCH.defaultHeight.toString()) }

    val craft = CraftType.fromName(craftName)
    val width = PatternRules.parseSize(widthText)
    val height = PatternRules.parseSize(heightText)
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
                Text(
                    text = stringResource(R.string.field_craft),
                    style = MaterialTheme.typography.labelLarge,
                )
                Column(modifier = Modifier.selectableGroup()) {
                    CraftType.entries.forEach { type ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .selectable(
                                    selected = type == craft,
                                    onClick = {
                                        craftName = type.name
                                        widthText = type.defaultWidth.toString()
                                        heightText = type.defaultHeight.toString()
                                    },
                                    role = Role.RadioButton,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = type == craft, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(type.labelRes()))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (width != null && height != null && PatternRules.isValidName(name)) {
                        onCreate(name, craft, width, height)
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
private fun SizeField(
    value: String,
    labelRes: Int,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit).take(3)) },
        label = { Text(stringResource(labelRes)) },
        supportingText = { Text(stringResource(R.string.field_size_hint, PatternRules.MAX_SIZE)) },
        isError = PatternRules.parseSize(value) == null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}
