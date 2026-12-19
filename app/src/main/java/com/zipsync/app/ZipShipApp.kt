package com.zipsync.app

import com.zipsync.app.net.NetworkMonitor
import com.zipsync.app.data.AppStore
import com.zipsync.app.build.Recheck
import android.app.Application
import com.zipsync.app.build.BuildHub
import com.zipsync.app.build.BuildNotifications
import com.zipsync.app.git.GitEnvironment

class ZipSyncApp : Application() {
    override fun onCreate() {
        super.onCreate()
        GitEnvironment.prepare(filesDir)
        BuildHub.init(this)
        BuildNotifications.createChannels(this)
        NetworkMonitor.listen(this) { if (AppStore(this).autoRecheck) Recheck.resumeBuilds(this) }
    }
}
