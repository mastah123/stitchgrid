package com.zipsync.app.share

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat

data class IntentRequest(val zip: Uri?, val projectId: String?)

object IntentReader {
    const val EXTRA_PROJECT = "com.zipsync.app.PROJECT"

    fun read(intent: Intent): IntentRequest? {
        val uri = when (intent.action) {
            Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            Intent.ACTION_VIEW -> intent.data
            else -> null
        }
        // Only content URIs: a file path from another app could point at private data.
        val zip = uri?.takeIf { it.scheme == ContentResolver.SCHEME_CONTENT }
        val project = intent.getStringExtra(EXTRA_PROJECT) ?: intent.getStringExtra(Intent.EXTRA_SHORTCUT_ID)
        return if (zip == null && project == null) null else IntentRequest(zip, project)
    }
}
