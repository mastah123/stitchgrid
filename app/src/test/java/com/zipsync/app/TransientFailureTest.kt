package com.zipsync.app

import com.zipsync.app.build.FailureInfo
import com.zipsync.app.build.TransientFailure
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransientFailureTest {
    private fun failure(vararg lines: String) = FailureInfo("run / job", "Build", lines.toList(), null)

    @Test fun networkProblemsAreTransient() {
        assertTrue(TransientFailure.isTransient(failure("Could not resolve com.google.android:material:1.12.0", "Read timed out")))
        assertTrue(TransientFailure.isTransient(failure("Received status code 503 from server: Service Unavailable")))
    }

    @Test fun codeErrorsAreNotTransient() {
        assertFalse(TransientFailure.isTransient(failure("e: file:///x/A.kt:12:3 Unresolved reference: foo")))
    }

    @Test fun codeErrorWinsOverNetworkWords() {
        assertFalse(TransientFailure.isTransient(failure("Could not resolve all files", "e: file:///x/A.kt:1:1 Type mismatch")))
    }

    @Test fun unknownOrEmptyIsNotTransient() {
        assertFalse(TransientFailure.isTransient(failure()))
        assertFalse(TransientFailure.isTransient(failure("Something odd happened")))
    }
}
