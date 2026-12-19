package com.zipsync.app.build

import android.content.Context
import android.net.ConnectivityManager
import com.zipsync.app.data.AppStore

object NetworkPolicy {
    /** Downloads wait for an unmetered network unless the user allowed otherwise. */
    fun canDownload(context: Context, record: BuildRecord): Boolean =
        record.allowMetered || AppStore(context).downloadOnMobile ||
            !context.getSystemService(ConnectivityManager::class.java).isActiveNetworkMetered
}
