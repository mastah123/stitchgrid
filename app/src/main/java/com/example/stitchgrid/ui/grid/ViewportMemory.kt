package com.example.stitchgrid.ui.grid

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.stitchgrid.domain.ViewStateStore

/** The key under which the tracker remembers where pattern [id] was left. */
fun trackViewKey(id: Long) = "track:$id"

/** The key under which the preview remembers where pattern [id] was left. */
fun previewViewKey(id: Long) = "preview:$id"

/** The key under which the editor remembers where pattern [id] was left. */
fun editorViewKey(id: Long) = "editor:$id"

/**
 * A [Viewport] that starts where it was left last time and saves its position when the screen is
 * stopped or closed.
 */
@Composable
fun rememberSavedViewport(store: ViewStateStore, key: String): Viewport {
    val viewport = remember(key) { Viewport().also { it.setPending(store.load(key)) } }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(viewport, lifecycle) {
        val save = { viewport.snapshot()?.let { store.save(key, it) } }
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) save() }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            save()
        }
    }
    return viewport
}
