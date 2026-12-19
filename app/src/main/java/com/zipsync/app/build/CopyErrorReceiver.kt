package com.zipsync.app.build

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.zipsync.app.share.FileSharing
import com.zipsync.app.share.IntentReader

/** The "Copy error" button of the failed-build notification: puts the same text on the clipboard as the Build pop-up. */
class CopyErrorReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val record = intent.getStringExtra(IntentReader.EXTRA_PROJECT)?.let(BuildHub::record)
        if (record?.failure == null) {
            Toast.makeText(context, "That error is no longer available.", Toast.LENGTH_SHORT).show()
            return
        }
        FileSharing.copy(context, ClaudePrompt.forFailure(record))
        Toast.makeText(context, "Error copied.", Toast.LENGTH_SHORT).show()
    }
}
