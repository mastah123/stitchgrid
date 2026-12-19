package com.example.stitchgrid.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.library.LibraryFilter

/** Search box and, when any folders exist, a row of folder chips. */
@Composable
fun LibraryFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    folders: List<String>,
    selectedFolder: String?,
    onSelectFolder: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = { onQueryChange(it.take(MAX_QUERY)) },
            placeholder = { Text(stringResource(R.string.library_search_hint)) },
            singleLine = true,
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.search_clear))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        )
        if (folders.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedFolder == null,
                        onClick = { onSelectFolder(null) },
                        label = { Text(stringResource(R.string.library_filter_all)) },
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFolder == LibraryFilter.UNFILED,
                        onClick = { onSelectFolder(LibraryFilter.UNFILED) },
                        label = { Text(stringResource(R.string.library_filter_unfiled)) },
                    )
                }
                items(folders) { name ->
                    FilterChip(
                        selected = selectedFolder == name,
                        onClick = { onSelectFolder(name) },
                        label = { Text(name) },
                    )
                }
            }
        }
    }
}

private const val MAX_QUERY = 60
