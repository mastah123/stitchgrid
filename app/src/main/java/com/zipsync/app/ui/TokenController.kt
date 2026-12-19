package com.zipsync.app.ui

import com.zipsync.app.git.GitIdentity
import com.zipsync.app.data.AppStore
import com.zipsync.app.model.TokenExpiry
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.zipsync.app.data.TokenVault
import com.zipsync.app.git.ErrorText
import com.zipsync.app.github.GitHubApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TokenController(
    private val vault: TokenVault,
    private val scope: CoroutineScope,
    private val appStore: AppStore,
) {
    var saved by mutableStateOf(vault.hasToken())
        private set
    var identity by mutableStateOf(if (appStore.hasIdentity) appStore.identity else null)
        private set
    var expiresAt by mutableStateOf(appStore.tokenExpiresAt)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    /** Saves the token only after GitHub accepts it. */
    fun save(token: String) {
        val clean = token.trim()
        if (clean.isEmpty()) {
            message = "Paste a token first."
            return
        }
        scope.launch { verify(clean, store = true) }
    }

    suspend fun check() {
        val token = vault.load() ?: return
        verify(token, store = false)
    }

    fun remove() {
        vault.clear()
        appStore.clearIdentity()
        appStore.clearTokenExpiry()
        expiresAt = 0L
        identity = null
        saved = false
        message = "Token removed."
    }

    private suspend fun verify(token: String, store: Boolean) {
        if (busy) return
        busy = true
        message = null
        try {
            val info = withContext(Dispatchers.IO) { GitHubApi(token).tokenInfo() }
            if (store) {
                vault.save(token)
                saved = true
            }
            appStore.identity = GitIdentity.forAccount(info.login, info.id)
            identity = appStore.identity
            appStore.tokenExpiresAt = TokenExpiry.parse(info.expires) ?: 0L
            expiresAt = appStore.tokenExpiresAt
            message = "Token works for ${info.login}."
        } catch (e: Exception) {
            message = ErrorText.describe(e, token)
        } finally {
            busy = false
        }
    }
}
