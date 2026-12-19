package com.zipsync.app.security

import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.CancellationSignal

/** Fingerprint, face or the phone's screen lock, using Android's own prompt. */
object AppLock {
    private const val ALLOWED = BiometricManager.Authenticators.BIOMETRIC_STRONG or
        BiometricManager.Authenticators.DEVICE_CREDENTIAL

    fun available(context: Context): Boolean =
        context.getSystemService(BiometricManager::class.java).canAuthenticate(ALLOWED) ==
            BiometricManager.BIOMETRIC_SUCCESS

    fun authenticate(context: Context, title: String, onResult: (Boolean) -> Unit) {
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onResult(true)
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) = onResult(false)
        }
        runCatching {
            BiometricPrompt.Builder(context)
                .setTitle(title)
                .setAllowedAuthenticators(ALLOWED)
                .build()
                .authenticate(CancellationSignal(), context.mainExecutor, callback)
        }.onFailure { onResult(false) }
    }
}
