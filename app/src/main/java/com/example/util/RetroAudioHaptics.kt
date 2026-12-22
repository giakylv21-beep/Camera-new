package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.exp
import kotlin.math.sin

class RetroAudioHaptics(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var lastSpokenText = ""
    private var lastSpokenTime = 0L

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun initTts() {
        if (tts != null) return
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val viLocale = Locale("vi", "VN")
                val result = tts?.setLanguage(viLocale)
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                if (!ttsReady) {
                    tts?.setLanguage(Locale.getDefault())
                    ttsReady = true
                }
            }
        }
    }

    fun speakCoachingTip(tip: String) {
        val now = System.currentTimeMillis()
        if (!ttsReady || tip == lastSpokenText || now - lastSpokenTime < 3500L) return
        lastSpokenText = tip
        lastSpokenTime = now
        tts?.speak(tip, TextToSpeech.QUEUE_FLUSH, null, "coach_tip_$now")
    }

    fun vibrateSnap() {
        val vib = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(18L)
        }
    }

    fun vibrateShutterMirrorSlap() {
        val vib = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createWaveform(longArrayOf(0L, 28L, 24L, 18L), intArrayOf(0, 220, 0, 140), -1))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(45L)
        }
    }

    fun playDialClick(enabled: Boolean) {
        if (!enabled) return
        CoroutineScope(Dispatchers.Default).launch {
            playImpulse(durationMs = 18, baseFreq = 1900.0, decay = 240.0, volume = 0.35)
        }
    }

    fun playMechanicalShutter(enabled: Boolean) {
        if (!enabled) return
        CoroutineScope(Dispatchers.Default).launch {
            playImpulse(durationMs = 65, baseFreq = 720.0, decay = 55.0, volume = 0.75, addMirrorSecondClick = true)
        }
    }

    private fun playImpulse(
        durationMs: Int,
        baseFreq: Double,
        decay: Double,
        volume: Double,
        addMirrorSecondClick: Boolean = false
    ) {
        runCatching {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val click1 = exp(-t * decay) * sin(2.0 * Math.PI * baseFreq * t)
                val click2 = if (addMirrorSecondClick && t > 0.024) {
                    val t2 = t - 0.024
                    0.75 * exp(-t2 * 85.0) * sin(2.0 * Math.PI * 1150.0 * t2)
                } else 0.0
                val mixed = ((click1 + click2) * volume).coerceIn(-1.0, 1.0)
                samples[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((durationMs + 40).toLong())
            track.release()
        }
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
