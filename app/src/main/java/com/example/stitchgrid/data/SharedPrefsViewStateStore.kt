package com.example.stitchgrid.data

import android.content.Context
import com.example.stitchgrid.domain.ViewState
import com.example.stitchgrid.domain.ViewStateStore

/** Keeps the zoom and scroll of each canvas in SharedPreferences. Stays on the device. */
class SharedPrefsViewStateStore(context: Context) : ViewStateStore {
    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun load(key: String): ViewState? = ViewState.decode(prefs.getString(key, null))

    override fun save(key: String, view: ViewState) {
        prefs.edit().putString(key, view.encode()).apply()
    }

    override fun clear(key: String) {
        prefs.edit().remove(key).apply()
    }

    private companion object {
        const val FILE = "stitchgrid_views"
    }
}
