package com.example.minipiano

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import kotlin.math.pow

class NotePlayer(context: Context, soundRes: Int, onReady: () -> Unit = {}) {

    private val soundPool: SoundPool
    private val soundId: Int
    private var loaded = false
    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val activeFades = mutableMapOf<Int, Runnable>()

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attrs)
            .build()
        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) {
                loaded = true
                onReady()
            }
        }
        soundId = soundPool.load(context, soundRes, 1)
    }

    // Старый вызов для тренажёра и воспроизведения мелодий не ломается
    fun play(semitones: Int): Int {
        if (!loaded) return 0
        val rate = 2.0.pow(semitones / 12.0).toFloat()
        val vol = AppPrefs.getVolume(appContext) / 100f
        return soundPool.play(soundId, vol, vol, 1, 0, rate)
    }

    // Для клавиш пианино: держишь — медленно затухает
    fun noteOn(semitones: Int, holdDecayMs: Long = 2200L): Int {
        val streamId = play(semitones)
        if (streamId != 0) {
            startFade(streamId, durationMs = holdDecayMs, stopAtEnd = false, minFactor = 0.15f)
        }
        return streamId
    }

    // Отпустил клавишу — короткий хвост без щелчка и стоп
    fun noteOff(streamId: Int, releaseMs: Long = 140L) {
        if (streamId == 0) return
        startFade(streamId, durationMs = releaseMs, stopAtEnd = true, minFactor = 0f)
    }

    private fun startFade(
        streamId: Int,
        durationMs: Long,
        stopAtEnd: Boolean,
        minFactor: Float
    ) {
        activeFades.remove(streamId)?.let { handler.removeCallbacks(it) }

        val stepMs = 25L
        val steps = (durationMs / stepMs).coerceAtLeast(1)
        var step = 0

        val task = object : Runnable {
            override fun run() {
                step++
                val progress = (step.toFloat() / steps).coerceIn(0f, 1f)
                val baseVol = AppPrefs.getVolume(appContext) / 100f
                val factor = 1f - progress * (1f - minFactor)
                val v = baseVol * factor
                soundPool.setVolume(streamId, v, v)

                if (step < steps) {
                    handler.postDelayed(this, stepMs)
                } else {
                    activeFades.remove(streamId)
                    if (stopAtEnd) soundPool.stop(streamId)
                }
            }
        }
        activeFades[streamId] = task
        handler.postDelayed(task, stepMs)
    }

    fun release() {
        activeFades.values.forEach { handler.removeCallbacks(it) }
        activeFades.clear()
        soundPool.release()
    }
}
