package com.zipsync.app.ui

import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.zipsync.app.data.AppStore
import com.zipsync.app.security.AppLock

/** Locks the screen after the app has been away for a short while. */
class LockController(private val store: AppStore) {
    var enabled by mutableStateOf(store.lockEnabled)
        private set
    var locked by mutableStateOf(store.lockEnabled)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    private var leftAt = SystemClock.elapsedRealtime()
    private var asking = false

    fun onStop() {
        leftAt = SystemClock.elapsedRealtime()
    }

    fun onStart() {
        if (enabled && !locked && SystemClock.elapsedRealtime() - leftAt > GRACE_MS) locked = true
    }

    fun unlock(context: Context) = ask(context, "Unlock ZipSync") { locked = false }

    fun enable(context: Context) {
        if (!AppLock.available(context)) {
            message = "Set up a fingerprint, PIN or pattern in Android settings first."
            return
        }
        ask(context, "Turn on app lock") {
            store.lockEnabled = true
            enabled = true
        }
    }

    fun disable(context: Context) {
        if (AppLock.available(context)) ask(context, "Turn off app lock") { turnOff() } else turnOff()
    }

    fun turnOff() {
        store.lockEnabled = false
        enabled = false
        locked = false
        message = null
    }

    private fun ask(context: Context, title: String, onSuccess: () -> Unit) {
        if (asking) return
        asking = true
        message = null
        AppLock.authenticate(context, title) { ok ->
            asking = false
            if (ok) onSuccess() else message = "Not confirmed."
        }
    }

    private companion object {
        const val GRACE_MS = 30_000L
    }
}
