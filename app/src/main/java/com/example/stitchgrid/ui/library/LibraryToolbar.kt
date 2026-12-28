package com.example.stitchgrid.ui.library

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.library.LibrarySort
import com.example.stitchgrid.ui.labelRes

/** Sort order, the favorites filter (when there are favorites) and the grid/list switch. */
@Composable
fun LibraryToolbar(
    sort: LibrarySort,
    onSort: (LibrarySort) -> Unit,
    craftFirst: CraftType?,
    onCraftFirst: (CraftType?) -> Unit,
    hasFavorites: Boolean,
    favoritesOnly: Boolean,
    onFavoritesOnly: (Boolean) -> Unit,
    gridView: Boolean,
    onGridView: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortOpen by remember { mutableStateOf(false) }
    var craftOpen by remember { mutableStateOf(false) }
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box {
                AssistChip(
                    onClick = { sortOpen = true },
                    label = { Text(stringResource(R.string.sort_label, stringResource(sort.labelRes()))) },
                )
                DropdownMenu(expanded = sortOpen, onDismissRequest = { sortOpen = false }) {
                    LibrarySort.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(stringResource(option.labelRes())) },
                            onClick = {
                                sortOpen = false
                                onSort(option)
                            },
                        )
                    }
                }
            }
            if (sort == LibrarySort.CRAFT) {
                // Which craft comes first; the others follow in the order of the craft list.
                Box {
                    AssistChip(
                        onClick = { craftOpen = true },
                        label = { Text(stringResource(craftFirst?.labelRes() ?: R.string.craft_all)) },
                    )
                    DropdownMenu(expanded = craftOpen, onDismissRequest = { craftOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.craft_all)) },
                            onClick = {
                                craftOpen = false
                                onCraftFirst(null)
                            },
                        )
                        CraftType.entries.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(stringResource(type.labelRes())) },
                                onClick = {
                                    craftOpen = false
                                    onCraftFirst(type)
                                },
                            )
                        }
                    }
                }
            }
            if (hasFavorites) {
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { onFavoritesOnly(!favoritesOnly) },
                    label = { Text(stringResource(R.string.library_favorites)) },
                    leadingIcon = {
                        Icon(painterResource(R.drawable.ic_star), contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                )
            }
        }
        IconButton(onClick = { onGridView(!gridView) }) {
            Icon(
                painter = painterResource(if (gridView) R.drawable.ic_view_list else R.drawable.ic_view_grid),
                contentDescription = stringResource(if (gridView) R.string.view_list else R.string.view_grid),
            )
        }
    }
}

private fun LibrarySort.labelRes(): Int = when (this) {
    LibrarySort.RECENT -> R.string.sort_recent
    LibrarySort.NAME -> R.string.sort_name
    LibrarySort.PROGRESS -> R.string.sort_progress
    LibrarySort.CREATED -> R.string.sort_created
    LibrarySort.CRAFT -> R.string.sort_craft
}
