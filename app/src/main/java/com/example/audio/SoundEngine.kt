package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Offline synthesized audio engine using Android AudioTrack PCM tones.
 * Produces zero-dependency cheerful cartoon pops, chimes, and victory fanfare.
 * Disabled by default until explicitly enabled by the user.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var musicJob: Job? = null

    @Volatile
    var soundEnabled: Boolean = false

    @Volatile
    var musicEnabled: Boolean = false
        set(value) {
            field = value
            if (value) startGentleLoop() else stopGentleLoop()
        }

    fun playTap() {
        if (!soundEnabled) return
        scope.launch { playNotes(listOf(523.25 to 60)) }
    }

    fun playCorrect() {
        if (!soundEnabled) return
        scope.launch { playNotes(listOf(523.25 to 75, 659.25 to 75, 783.99 to 120)) }
    }

    fun playWrong() {
        if (!soundEnabled) return
        scope.launch { playNotes(listOf(293.66 to 110, 220.0 to 140)) }
    }

    fun playVictory() {
        if (!soundEnabled) return
        scope.launch {
            playNotes(
                listOf(
                    523.25 to 90,
                    659.25 to 90,
                    783.99 to 90,
                    1046.50 to 260,
                )
            )
        }
    }

    private fun startGentleLoop() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val melody = listOf(
                392.00 to 260,
                440.00 to 260,
                523.25 to 360,
                440.00 to 260,
                392.00 to 260,
                329.63 to 360,
            )
            while (isActive && musicEnabled) {
                for ((freq, ms) in melody) {
                    if (!musicEnabled) break
                    playTone(freq, ms, amplitude = 0.06f)
                    delay(140)
                }
                delay(900)
            }
        }
    }

    private fun stopGentleLoop() {
        musicJob?.cancel()
        musicJob = null
    }

    fun release() {
        stopGentleLoop()
    }

    private fun playNotes(notes: List<Pair<Double, Int>>) {
        for ((freq, ms) in notes) {
            playTone(freq, ms, amplitude = 0.22f)
        }
    }

    private fun playTone(frequencyHz: Double, durationMs: Int, amplitude: Float) {
        val sampleRate = 22050
        val count = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            // Smooth envelope to avoid clicks
            val attack = (i.toFloat() / (sampleRate * 0.01f)).coerceAtMost(1f)
            val release = ((count - i).toFloat() / (sampleRate * 0.025f)).coerceAtMost(1f)
            val env = attack * release
            val sample = sin(2.0 * PI * frequencyHz * t) * amplitude * env
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        try {
            val minBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes(maxOf(minBytes, buffer.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 20L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless or muted devices
        }
    }
}
