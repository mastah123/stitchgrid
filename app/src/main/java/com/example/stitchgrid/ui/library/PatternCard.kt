package com.example.stitchgrid.ui.library

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.capabilities
import com.example.stitchgrid.ui.Dimens

/** One pattern in the three-column library grid: a square picture, then the name and a menu button. */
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
    val shape = RoundedCornerShape(8.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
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
                cornerRadius = 8.dp,
            )
            if (summary.favorite && !selecting) {
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = stringResource(R.string.fav_badge),
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp).size(18.dp),
                )
            }
            if (selecting) SelectionMark(selected, Modifier.align(Alignment.TopStart).padding(6.dp))
        }
        if (tracking && summary.stitchCount > 0) {
            LinearProgressIndicator(
                progress = { summary.progressPercent / 100f },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = summary.name,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            if (!selecting) {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(Dimens.CardMenuButton)) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.pattern_menu_description, summary.name),
                    )
                }
                PatternMenu(menuOpen, { menuOpen = false }, summary, actions)
            }
        }
    }
}
