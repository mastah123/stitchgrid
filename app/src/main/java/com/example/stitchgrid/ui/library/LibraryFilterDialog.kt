package com.example.stitchgrid.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.ui.labelRes

/** "All", then "Only show" with the crafts (and favorites, when there are any) to pick from. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryFilterDialog(
    crafts: Set<CraftType>,
    favoritesOnly: Boolean,
    hasFavorites: Boolean,
    onDismiss: () -> Unit,
    onApply: (Set<CraftType>, Boolean) -> Unit,
) {
    var picked by remember { mutableStateOf(crafts) }
    var favorites by remember { mutableStateOf(favoritesOnly && hasFavorites) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.library_filter_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = picked.isEmpty() && !favorites,
                    onClick = {
                        picked = emptySet()
                        favorites = false
                    },
                    label = { Text(stringResource(R.string.library_filter_all)) },
                )
                Text(
                    stringResource(R.string.library_filter_only),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CraftType.entries.forEach { type ->
                        FilterChip(
                            selected = type in picked,
                            onClick = { picked = if (type in picked) picked - type else picked + type },
                            label = { Text(stringResource(type.labelRes())) },
                        )
                    }
                    if (hasFavorites) {
                        FilterChip(
                            selected = favorites,
                            onClick = { favorites = !favorites },
                            label = { Text(stringResource(R.string.library_favorites)) },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onApply(picked, favorites) }) { Text(stringResource(R.string.library_ok)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
