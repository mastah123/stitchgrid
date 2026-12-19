package com.example.stitchgrid.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternRules

/** A number field for a grid width or height. Shows an error when the value is outside the allowed range. */
@Composable
fun SizeField(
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
