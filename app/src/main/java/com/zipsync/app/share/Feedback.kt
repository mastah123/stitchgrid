package com.zipsync.app.share

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator

/** Short vibration and sound when something finishes. Every call is safe to fail silently. */
object Feedback {
    fun pushed(context: Context) {
        vibrate(context, longArrayOf(0, 40))
    }

    fun buildFinished(context: Context, passed: Boolean) {
        vibrate(context, if (passed) longArrayOf(0, 60) else longArrayOf(0, 120, 80, 120))
        tone(if (passed) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK)
    }

    private fun vibrate(context: Context, pattern: LongArray) {
        runCatching {
            context.getSystemService(Vibrator::class.java)
                ?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }

    private fun tone(type: Int) {
        runCatching {
            val generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
            generator.startTone(type, 250)
            Handler(Looper.getMainLooper()).postDelayed({ generator.release() }, 600)
        }
    }
}
