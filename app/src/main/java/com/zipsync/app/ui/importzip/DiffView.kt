package com.zipsync.app.ui.importzip

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.zipsync.app.model.DiffNav
import kotlinx.coroutines.launch

private const val MAX_LINES = 5_000

/** A diff with a Wrap switch, a changes-only view and a button that jumps to the next change. */
@Composable
fun DiffView(lines: List<String>, modifier: Modifier = Modifier) {
    var wrap by remember { mutableStateOf(true) }
    var changesOnly by remember { mutableStateOf(false) }
    val shown = remember(lines, changesOnly) {
        (if (changesOnly) DiffNav.changesOnly(lines) else lines).take(MAX_LINES)
    }
    val starts = remember(shown) { DiffNav.changeStarts(shown) }
    var current by remember(shown) { mutableIntStateOf(-1) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(selected = wrap, onClick = { wrap = !wrap }, label = { Text("Wrap") })
            FilterChip(selected = changesOnly, onClick = { changesOnly = !changesOnly }, label = { Text("Changes only") })
            TextButton(
                enabled = starts.isNotEmpty(),
                onClick = {
                    val target = DiffNav.next(starts, current)
                    if (target >= 0) {
                        current = target
                        scope.launch { listState.animateScrollToItem(target) }
                    }
                },
            ) {
                val position = starts.indexOf(current) + 1
                Text(if (starts.isEmpty()) "No changes" else "Next change ($position/${starts.size})")
            }
        }
        if (wrap) {
            DiffLines(shown, listState, wrap = true, Modifier.fillMaxSize())
        } else {
            // Without wrapping every line gets the width of the longest one, so the tint is even.
            val measurer = rememberTextMeasurer()
            val style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
            val density = LocalDensity.current
            val charPx = remember(style) { measurer.measure("M", style).size.width }
            val longest = shown.maxOfOrNull { it.length } ?: 0
            val width = with(density) { (longest * charPx).toDp() } + 32.dp
            Box(Modifier.fillMaxSize().horizontalScroll(rememberScrollState())) {
                DiffLines(shown, listState, wrap = false, Modifier.width(width).fillMaxHeight())
            }
        }
    }
}

@Composable
private fun DiffLines(
    lines: List<String>,
    state: androidx.compose.foundation.lazy.LazyListState,
    wrap: Boolean,
    modifier: Modifier,
) {
    LazyColumn(modifier, state = state) {
        itemsIndexed(lines) { _, line -> DiffLine(line, wrap) }
    }
}
