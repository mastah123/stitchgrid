package com.zipsync.app.github

import java.io.EOFException
import java.io.InterruptedIOException
import java.net.SocketException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/** Tells a lost or missing connection apart from an answer GitHub gave on purpose (wrong token, not found). */
object NetworkErrors {
    private const val MAX_DEPTH = 8

    fun isConnection(error: Throwable?): Boolean {
        var current = error
        var depth = 0
        while (current != null && depth < MAX_DEPTH) {
            if (current is GitHubError) return false
            if (current is UnknownHostException || current is SocketException || current is InterruptedIOException ||
                current is SSLException || current is EOFException
            ) return true
            current = current.cause
            depth++
        }
        return false
    }
}
