package com.zipsync.app.install

import com.zipsync.app.build.BuildHub
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import com.zipsync.app.share.FileSharing
import java.io.File

object ApkInstaller {
    /** Opens Android's installer. Android always asks the user to confirm. */
    fun install(context: Context, path: String) {
        val file = File(path)
        if (!file.isFile) {
            toast(context, "The APK is no longer available. Check the build again.")
            return
        }
        if (!context.packageManager.canRequestPackageInstalls()) {
            toast(context, "Allow ZipSync to install apps, then tap Install again.")
            val settings = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            )
            runCatching { context.startActivity(settings) }
            return
        }
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(FileSharing.uri(context, file), "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        InstallTracker.requested(path)
        BuildHub.records.value.values.firstOrNull { path in it.apks }
            ?.let { found -> BuildHub.change(found.projectId) { it.copy(installRequested = true) } }
        runCatching { context.startActivity(intent) }
            .onFailure { toast(context, "No installer could open this APK.") }
    }

    private fun toast(context: Context, text: String) = Toast.makeText(context, text, Toast.LENGTH_LONG).show()
}
