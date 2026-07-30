package com.example.utils

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SoundManager(private val context: Context) {

    private var toneGenerator: ToneGenerator? = null
    private var alertJob: Job? = null
    private var isPlaying = false

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME)
        } catch (e: Exception) {
            Log.e("SoundManager", "Failed to initialize ToneGenerator", e)
        }
    }

    fun playContinuousSellerAlert(
        durationMs: Long = 10000L,
        onProgress: ((Int) -> Unit)? = null,
        onFinished: (() -> Unit)? = null
    ) {
        stopAlertSound()
        isPlaying = true

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        alertJob = CoroutineScope(Dispatchers.Default).launch {
            val startTime = System.currentTimeMillis()
            val endTime = startTime + durationMs

            while (isPlaying && System.currentTimeMillis() < endTime) {
                val elapsed = System.currentTimeMillis() - startTime
                val remainingSeconds = ((durationMs - elapsed) / 1000).toInt() + 1
                
                CoroutineScope(Dispatchers.Main).launch {
                    onProgress?.invoke(remainingSeconds.coerceAtLeast(1))
                }

                try {
                    // High priority notification alert beep
                    toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 400)
                    
                    // Vibrate pattern
                    vibrator?.let {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            it.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
                        } else {
                            @Suppress("DEPRECATION")
                            it.vibrate(300)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("SoundManager", "Error playing tone", e)
                }

                delay(600)
            }

            isPlaying = false
            CoroutineScope(Dispatchers.Main).launch {
                onFinished?.invoke()
            }
        }
    }

    fun playNotificationBeep() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 200)
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    it.vibrate(150)
                }
            }
        } catch (e: Exception) {
            Log.e("SoundManager", "Error playing notification beep", e)
        }
    }

    fun stopAlertSound() {
        isPlaying = false
        alertJob?.cancel()
        alertJob = null
        try {
            toneGenerator?.stopTone()
        } catch (e: Exception) {
            Log.e("SoundManager", "Error stopping tone", e)
        }
    }

    fun release() {
        stopAlertSound()
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (e: Exception) {
            Log.e("SoundManager", "Error releasing tone generator", e)
        }
    }
}
