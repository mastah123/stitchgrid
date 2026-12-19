package com.zipsync.app.share

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.zipsync.app.MainActivity
import com.zipsync.app.R
import com.zipsync.app.data.ProjectLibrary

/** Publishes projects as shortcuts that can appear directly in the Android share sheet. */
object ShareTargets {
    private const val CATEGORY = "com.zipsync.app.ZIP_TARGET"
    private const val LIMIT = 3
    private const val LAST_ID = "last"

    fun publish(context: Context, library: ProjectLibrary) {
        val ordered = (listOfNotNull(library.active) + library.openProjects + library.projects).distinctBy { it.id }
        val shortcuts = ordered.take(LIMIT).mapIndexed { rank, project ->
            val intent = Intent(context, MainActivity::class.java)
                .setAction(Intent.ACTION_VIEW)
                .putExtra(IntentReader.EXTRA_PROJECT, project.id)
            ShortcutInfoCompat.Builder(context, project.id)
                .setShortLabel(project.name)
                .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
                .setCategories(setOf(CATEGORY))
                .setIntent(intent)
                .setLongLived(true)
                .setRank(rank)
                .build()
        }
        // A launcher shortcut that opens the project used last. It is not a share target.
        val last = library.active?.let { project ->
            ShortcutInfoCompat.Builder(context, LAST_ID)
                .setShortLabel("Last project")
                .setLongLabel("Open ${project.name}")
                .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
                .setIntent(
                    Intent(context, MainActivity::class.java)
                        .setAction(Intent.ACTION_VIEW)
                        .putExtra(IntentReader.EXTRA_PROJECT, project.id),
                )
                .setRank(0)
                .build()
        }
        runCatching { ShortcutManagerCompat.setDynamicShortcuts(context, listOfNotNull(last) + shortcuts) }
    }
}
