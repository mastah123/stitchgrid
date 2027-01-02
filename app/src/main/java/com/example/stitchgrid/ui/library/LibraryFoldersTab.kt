package com.example.stitchgrid.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.library.LibraryFilter

/** One tile for every folder, with the picture of its latest pattern; a tap shows the patterns of that folder. */
@Composable
fun LibraryFoldersTab(
    patterns: List<PatternSummary>,
    extraFolders: Set<String>,
    onOpenFolder: (String) -> Unit,
    onRemoveFolder: (String) -> Unit,
    loadThumbnail: suspend (PatternSummary) -> ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    val folders = LibraryFilter.allFolders(patterns, extraFolders)
    if (folders.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.folders_empty), modifier = Modifier.padding(32.dp), style = MaterialTheme.typography.bodyLarge)
        }
        return
    }
    // Patterns without a folder come last, as "No folder".
    val tiles = folders + (if (patterns.any { it.folder.isBlank() }) listOf(LibraryFilter.UNFILED) else emptyList())
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(tiles, key = { "folder:$it" }) { folder ->
            val inside = patterns.filter { if (folder == LibraryFilter.UNFILED) it.folder.isBlank() else it.folder == folder }
            val cover = inside.maxByOrNull { it.updatedAt }
            Column(modifier = Modifier.clickable(enabled = cover != null) { onOpenFolder(folder) }) {
                if (cover != null) {
                    PatternThumbnail(
                        summary = cover,
                        load = loadThumbnail,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                        cornerRadius = 16.dp,
                    )
                } else {
                    // A folder made by hand with nothing in it yet: an empty tile with a button to remove it.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_tab_folders),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.Center).size(40.dp),
                        )
                        IconButton(onClick = { onRemoveFolder(folder) }, modifier = Modifier.align(Alignment.TopEnd)) {
                            Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.folder_remove))
                        }
                    }
                }
                Text(
                    text = if (folder == LibraryFilter.UNFILED) stringResource(R.string.library_filter_unfiled) else folder,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = if (inside.isEmpty()) stringResource(R.string.folder_empty) else pluralStringResource(R.plurals.folder_pattern_count, inside.size, inside.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
