package com.example.stitchgrid.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.library.LibrarySort
import com.example.stitchgrid.ui.labelRes

/** How the patterns are ordered (and which craft comes first) and whether they are shown as a grid or a list. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibrarySortDialog(
    sort: LibrarySort,
    onSort: (LibrarySort) -> Unit,
    craftFirst: CraftType?,
    onCraftFirst: (CraftType?) -> Unit,
    gridView: Boolean,
    onGridView: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.library_sort_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Heading(R.string.library_sort_by)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LibrarySort.entries.forEach { option ->
                        FilterChip(
                            selected = option == sort,
                            onClick = { onSort(option) },
                            label = { Text(stringResource(option.labelRes())) },
                        )
                    }
                }
                if (sort == LibrarySort.CRAFT) {
                    // Which craft comes first; the others follow in the order of the craft list.
                    Heading(R.string.library_craft_first)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = craftFirst == null,
                            onClick = { onCraftFirst(null) },
                            label = { Text(stringResource(R.string.craft_all)) },
                        )
                        CraftType.entries.forEach { type ->
                            FilterChip(
                                selected = craftFirst == type,
                                onClick = { onCraftFirst(type) },
                                label = { Text(stringResource(type.labelRes())) },
                            )
                        }
                    }
                }
                Heading(R.string.library_view)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !gridView, onClick = { onGridView(false) }, label = { Text(stringResource(R.string.view_list_short)) })
                    FilterChip(selected = gridView, onClick = { onGridView(true) }, label = { Text(stringResource(R.string.view_grid_short)) })
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.library_done)) } },
    )
}

@Composable
private fun Heading(textRes: Int) {
    Text(stringResource(textRes), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private fun LibrarySort.labelRes(): Int = when (this) {
    LibrarySort.RECENT -> R.string.sort_recent
    LibrarySort.NAME -> R.string.sort_name
    LibrarySort.PROGRESS -> R.string.sort_progress
    LibrarySort.CREATED -> R.string.sort_created
    LibrarySort.CRAFT -> R.string.sort_craft
}
