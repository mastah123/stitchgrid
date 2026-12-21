package com.example.stitchgrid.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.stitchgrid.R

/** The choices behind the floating + , centered right above the button. */
@Composable
fun AddMenuPopup(
    onDismiss: () -> Unit,
    onImage: () -> Unit,
    onPattern: () -> Unit,
    onSourceFile: () -> Unit,
) {
    val lift = with(LocalDensity.current) { 64.dp.roundToPx() }
    Popup(
        alignment = Alignment.BottomCenter,
        offset = IntOffset(0, -lift),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Surface(shape = MaterialTheme.shapes.medium, shadowElevation = 8.dp, tonalElevation = 3.dp) {
            Column(modifier = Modifier.width(220.dp)) {
                AddRow(stringResource(R.string.add_image), onImage)
                AddRow(stringResource(R.string.add_pattern), onPattern)
                AddRow(stringResource(R.string.add_source_file), onSourceFile)
            }
        }
    }
}

@Composable
private fun AddRow(text: String, onClick: () -> Unit) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 16.dp),
    )
}
