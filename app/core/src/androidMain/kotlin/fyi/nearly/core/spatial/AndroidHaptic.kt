package fyi.nearly.core.spatial

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import fyi.nearly.core.ble.NearlyContext

/**
 * Android haptics via [Vibrator] plus a short, quiet audible tick via
 * [ToneGenerator]. Pulses stay brief and light so tracking cues without a
 * continuous buzz. All calls are defensively wrapped so a missing vibrator
 * or audio focus can never crash tracking.
 */
internal class AndroidHaptic(context: Context) : Haptic {

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }.getOrNull()

    private val tone: ToneGenerator? =
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 28) }.getOrNull()

    @Volatile private var soundOn = true
    @Volatile private var vibrateOn = true
    @Volatile private var lastPulseAt = 0L

    override fun setSoundEnabled(enabled: Boolean) { soundOn = enabled }

    override fun setVibrationEnabled(enabled: Boolean) { vibrateOn = enabled }

    override fun pulse(intensity: Float) {
        val now = System.currentTimeMillis()
        // Drop overlapping ticks if a caller fires faster than the cadence floor.
        if (now - lastPulseAt < 280L) return
        lastPulseAt = now
        val amp = (18 + 72 * intensity).toInt().coerceIn(1, 96)
        if (vibrateOn) runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(12, amp))
            } else {
                @Suppress("DEPRECATION") vibrator?.vibrate(12)
            }
        }
        if (soundOn) runCatching { tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 12) }
    }

    override fun success() {
        if (vibrateOn) runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(28, 80))
            } else {
                @Suppress("DEPRECATION") vibrator?.vibrate(28)
            }
        }
        if (soundOn) runCatching { tone?.startTone(ToneGenerator.TONE_PROP_ACK, 90) }
    }

    override fun release() {
        runCatching { tone?.release() }
    }
}

actual fun createHaptic(): Haptic =
    NearlyContext.app?.let { AndroidHaptic(it) } ?: NoHaptic
