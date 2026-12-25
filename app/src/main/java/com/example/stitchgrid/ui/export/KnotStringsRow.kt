package com.example.stitchgrid.ui.export

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R

/** The strings of a knot chart with their starting colors. Tapping one fixes its color, cycling through the chart's colors. */
@Composable
fun KnotStringsRow(
    strings: List<KnotStringUi>,
    anyFixed: Boolean,
    onTap: (Int) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.export_knot_strings), style = MaterialTheme.typography.bodyLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            strings.forEachIndexed { index, string ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(string.letter, style = MaterialTheme.typography.labelMedium)
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(string.argb))
                            .border(
                                width = if (string.pinned) 3.dp else 1.dp,
                                color = if (string.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(8.dp),
                            )
                            .clickable { onTap(index) },
                    )
                }
            }
        }
        Text(
            stringResource(R.string.export_knot_strings_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (anyFixed) {
            TextButton(onClick = onClear) { Text(stringResource(R.string.export_knot_strings_clear)) }
        }
    }
}
