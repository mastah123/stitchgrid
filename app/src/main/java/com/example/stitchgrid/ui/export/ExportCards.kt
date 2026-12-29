package com.example.stitchgrid.ui.export

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.export.ExportPreset

/** A rounded card with a thin outline that holds a group of options. */
@Composable
internal fun ExportCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) { content() }
    }
}

/** A label on the left and a control on the right. */
@Composable
internal fun LabeledRow(label: String, enabled: Boolean = true, stacked: Boolean = false, control: @Composable () -> Unit) {
    if (stacked) {
        // A wide control gets its own line, so the label keeps its space.
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.alpha(if (enabled) 1f else 0.4f))
            control()
        }
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).alpha(if (enabled) 1f else 0.4f),
        )
        control()
    }
}

@Composable
internal fun SwitchRow(label: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    LabeledRow(label, enabled) { Switch(checked = checked, onCheckedChange = onChange, enabled = enabled) }
}

/** A row of choices of which exactly one is selected, drawn as one rounded group. */
@Composable
internal fun <T> SegmentedChoice(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(50)
    val outline = MaterialTheme.colorScheme.outline
    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .clip(shape)
            .border(1.dp, outline, shape)
            .alpha(if (enabled) 1f else 0.4f),
    ) {
        options.forEachIndexed { index, option ->
            if (index > 0) Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(outline))
            val on = option == selected
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .background(if (on) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)
                    .clickable(enabled = enabled, role = Role.RadioButton) { onSelect(option) }
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label(option), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** The saved presets as chips (tap to use, press and hold to delete) and the button that adds one. */
@Composable
internal fun PresetsRow(
    presets: List<ExportPreset>,
    onApply: (ExportPreset) -> Unit,
    onDelete: (ExportPreset) -> Unit,
    onAdd: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(onClick = onAdd) { Text(stringResource(R.string.export_preset_add)) }
        presets.forEach { preset ->
            val shape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .pointerInput(preset) {
                        detectTapGestures(onTap = { onApply(preset) }, onLongPress = { onDelete(preset) })
                    }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(preset.name, style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.width(4.dp))
    }
}
