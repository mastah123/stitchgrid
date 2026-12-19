package com.zipsync.app.net

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import java.util.concurrent.CopyOnWriteArrayList

/** Tells listeners when the phone gets a working internet connection (again). */
object NetworkMonitor {
    private val listeners = CopyOnWriteArrayList<() -> Unit>()
    private var registered = false
    private var working = false

    /** Calls [listener] on each return of the connection. Returns a function that stops listening. */
    fun listen(context: Context, listener: () -> Unit): () -> Unit {
        listeners += listener
        register(context.applicationContext)
        return { listeners -= listener }
    }

    @Synchronized
    private fun register(context: Context) {
        if (registered) return
        registered = true
        val manager = context.getSystemService(ConnectivityManager::class.java)
        runCatching {
            manager.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                    val ok = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    val returned = ok && !working
                    working = ok
                    if (returned) listeners.forEach { it() }
                }

                override fun onLost(network: Network) {
                    working = false
                }
            })
        }
    }
}
