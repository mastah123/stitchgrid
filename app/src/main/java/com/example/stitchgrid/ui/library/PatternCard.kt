package com.example.stitchgrid.ui.library

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.capabilities
import com.example.stitchgrid.ui.durationText
import com.example.stitchgrid.ui.labelRes
import com.example.stitchgrid.ui.progressText
import com.example.stitchgrid.ui.sizeText

/** One pattern in the library grid: a large picture, then name, size, craft, progress, time and folder. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PatternCard(
    summary: PatternSummary,
    selected: Boolean,
    selecting: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    actions: PatternActions,
    loadThumbnail: suspend (PatternSummary) -> ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val tracking = summary.craftType.capabilities().tracking

    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClickLabel = stringResource(R.string.pattern_open_action),
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        Box {
            PatternThumbnail(
                summary = summary,
                load = loadThumbnail,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                cornerRadius = 0.dp,
            )
            if (summary.favorite && !selecting) {
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = stringResource(R.string.fav_badge),
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp).size(20.dp),
                )
            }
            if (selecting) {
                SelectionMark(selected, Modifier.align(Alignment.TopStart).padding(8.dp))
            } else {
                Box(modifier = Modifier.align(Alignment.TopEnd)) {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.pattern_menu_description, summary.name),
                        )
                    }
                    PatternMenu(menuOpen, { menuOpen = false }, summary, actions)
                }
            }
        }
        Column(
            modifier = Modifier.heightIn(min = 112.dp).padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text(
                text = summary.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    R.string.pattern_summary_format,
                    summary.sizeText(),
                    stringResource(summary.craftType.labelRes()),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (tracking) {
                if (summary.stitchCount > 0) {
                    LinearProgressIndicator(
                        progress = { summary.progressPercent / 100f },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }
                Text(
                    text = summary.progressText(),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
                if (summary.trackedMillis > 0) {
                    Text(
                        text = stringResource(R.string.track_time, durationText(summary.trackedMillis)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (summary.folder.isNotBlank()) {
                Text(
                    text = stringResource(R.string.library_in_folder, summary.folder),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
