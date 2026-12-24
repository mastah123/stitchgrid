package com.example.stitchgrid.ui.grid

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.stitchgrid.domain.ViewStateStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/** The key under which the tracker remembers where pattern [id] was left. */
fun trackViewKey(id: Long) = "track:$id"

/** The key under which the preview remembers where pattern [id] was left. */
fun previewViewKey(id: Long) = "preview:$id"

/** The key under which the editor remembers where pattern [id] was left. */
fun editorViewKey(id: Long) = "editor:$id"

private const val SAVE_DELAY_MS = 300L

/**
 * A [Viewport] that starts where it was left last time. The position is saved shortly after every
 * zoom or move, and again when the screen is paused, stopped or closed, so it never depends on the
 * screen being closed in a clean way.
 */
@Composable
fun rememberSavedViewport(store: ViewStateStore, key: String): Viewport {
    val viewport = remember(key) { Viewport().also { it.setPending(store.load(key)) } }
    LaunchedEffect(viewport) {
        snapshotFlow { if (viewport.isPlaced) viewport.snapshot() else null }.collectLatest { view ->
            if (view != null) {
                delay(SAVE_DELAY_MS)
                store.save(key, view)
            }
        }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(viewport, lifecycle) {
        val save = { if (viewport.isPlaced) viewport.snapshot()?.let { store.save(key, it) } }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) save()
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            save()
        }
    }
    return viewport
}
