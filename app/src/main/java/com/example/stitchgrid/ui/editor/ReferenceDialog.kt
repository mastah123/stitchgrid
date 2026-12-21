package com.example.stitchgrid.ui.editor

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.reference.ReferenceSettings

/** Choose, show, fade and remove the faded picture behind the grid that you can trace over. */
@Composable
fun ReferenceDialog(
    hasImage: Boolean,
    settings: ReferenceSettings,
    onPick: (Uri) -> Unit,
    onVisible: (Boolean) -> Unit,
    onOpacity: (Int) -> Unit,
    onStretch: (Boolean) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onPick(uri)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.menu_reference)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.reference_hint), style = MaterialTheme.typography.bodyMedium)
                if (hasImage) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(stringResource(R.string.reference_show))
                        Switch(checked = settings.visible, onCheckedChange = onVisible)
                    }
                    Text(stringResource(R.string.reference_strength, settings.opacityPercent))
                    Slider(
                        value = settings.opacityPercent.toFloat(),
                        onValueChange = { onOpacity(it.toInt()) },
                        valueRange = ReferenceSettings.MIN_OPACITY.toFloat()..ReferenceSettings.MAX_OPACITY.toFloat(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !settings.stretch,
                            onClick = { onStretch(false) },
                            label = { Text(stringResource(R.string.reference_fit)) },
                        )
                        FilterChip(
                            selected = settings.stretch,
                            onClick = { onStretch(true) },
                            label = { Text(stringResource(R.string.reference_stretch)) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { picker.launch("image/*") }) {
                        Text(stringResource(if (hasImage) R.string.reference_replace else R.string.reference_choose))
                    }
                    if (hasImage) {
                        OutlinedButton(onClick = onRemove) { Text(stringResource(R.string.reference_remove)) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
}
