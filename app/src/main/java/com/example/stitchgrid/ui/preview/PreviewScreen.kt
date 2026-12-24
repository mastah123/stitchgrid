package com.example.stitchgrid.ui.preview

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.example.stitchgrid.ui.AppTopBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.ViewStateStore
import com.example.stitchgrid.ui.grid.rememberSavedViewport

/** A full-screen, zoomable look at the finished pattern in a flat, stitched or bead style. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(viewModel: PreviewViewModel, viewStore: ViewStateStore, viewKey: String, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val ready = state as? PreviewUiState.Ready

    Scaffold(
        topBar = {
            AppTopBar(
                title = {
                    Text(
                        text = ready?.pattern?.name ?: stringResource(R.string.action_preview),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when (val current = state) {
                PreviewUiState.Loading -> CircularProgressIndicator()
                PreviewUiState.NotFound -> Text(stringResource(R.string.details_not_found))
                PreviewUiState.Failed -> Text(stringResource(R.string.load_error))
                is PreviewUiState.Ready -> PreviewContent(current, viewStore, viewKey, viewModel::setStyle)
            }
        }
    }
}

@Composable
private fun PreviewContent(
    state: PreviewUiState.Ready,
    viewStore: ViewStateStore,
    viewKey: String,
    onStyle: (PreviewStyle) -> Unit,
) {
    val pattern = state.pattern
    val viewport = rememberSavedViewport(viewStore, viewKey)
    val colors = remember(pattern.palette) { pattern.palette.map { Color(it.argb) } }

    LaunchedEffect(viewport.canvasSize, pattern.width, pattern.height) {
        viewport.settle(pattern.width, pattern.height) { viewport.fit(pattern.width, pattern.height) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .onSizeChanged { viewport.canvasSize = it }
                .pointerInput(pattern.width, pattern.height) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        viewport.transform(centroid, pan, zoom, pattern.width, pattern.height)
                    }
                }
                .pointerInput(pattern.width, pattern.height) {
                    detectTapGestures(onDoubleTap = { viewport.fit(pattern.width, pattern.height) })
                },
        ) {
            drawPreview(pattern, state.style, viewport, colors)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PreviewStyle.entries.forEach { style ->
                FilterChip(
                    selected = state.style == style,
                    onClick = { onStyle(style) },
                    label = { Text(stringResource(style.labelRes())) },
                )
            }
            OutlinedButton(onClick = { viewport.fit(pattern.width, pattern.height) }) {
                Text(stringResource(R.string.action_fit))
            }
        }
    }
}

private fun PreviewStyle.labelRes(): Int = when (this) {
    PreviewStyle.FLAT -> R.string.preview_flat
    PreviewStyle.STITCH -> R.string.preview_stitch
    PreviewStyle.BEAD -> R.string.preview_bead
}
