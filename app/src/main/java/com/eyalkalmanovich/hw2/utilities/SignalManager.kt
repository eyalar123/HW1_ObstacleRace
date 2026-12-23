package com.eyalkalmanovich.hw2.utilities

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import com.eyalkalmanovich.hw2.R

/**
 * Toast + vibration + sounds.
 * One instance for the whole app, so the last crash sound isn't cut when the game screen closes.
 */
class SignalManager private constructor(private val appContext: Context) {

    companion object {
        @SuppressLint("StaticFieldLeak") // holds the application context only
        private var instance: SignalManager? = null

        fun getInstance(context: Context): SignalManager =
            instance ?: SignalManager(context.applicationContext).also { instance = it }
    }

    private var lastToast: Toast? = null

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val crashSound = soundPool.load(appContext, R.raw.crash, 1)
    private val coinSound = soundPool.load(appContext, R.raw.coin, 1)

    fun toast(text: String) {
        lastToast?.cancel()
        lastToast = Toast.makeText(appContext, text, Toast.LENGTH_SHORT).also { it.show() }
    }

    fun playCrash() = play(crashSound)

    fun playCoin() = play(coinSound)

    private fun play(soundId: Int) {
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
    }

    fun vibrate(durationMs: Long = Constants.Signals.VIBRATION_MS) {
        val vibrator: Vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                manager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
        vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
