package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SoundEngine {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private val sampleRate = 22050

  @Volatile
  var enabled: Boolean = true

  private val pickupPcm: ShortArray by lazy { synthesizeWoodTap(freq = 540.0, durationMs = 42, decay = 52.0, gain = 0.24) }
  private val tickPcm: ShortArray by lazy { synthesizeWoodTap(freq = 920.0, durationMs = 16, decay = 105.0, gain = 0.11) }
  private val rotatePcm: ShortArray by lazy { synthesizeWoodTap(freq = 680.0, durationMs = 36, decay = 65.0, gain = 0.20) }
  private val placePcm: ShortArray by lazy { synthesizeWoodTap(freq = 285.0, durationMs = 68, decay = 36.0, gain = 0.34) }
  private val gameOverPcm: ShortArray by lazy {
    synthesizeChord(listOf(392.0, 329.63, 261.63), durationMs = 340, staggerMs = 95, gain = 0.26)
  }
  private val allClearPcm: ShortArray by lazy {
    synthesizeChord(listOf(523.25, 659.25, 783.99, 1046.5), durationMs = 420, staggerMs = 55, gain = 0.32)
  }
  private val prismBlastPcm: ShortArray by lazy {
    synthesizeChord(listOf(440.0, 554.37, 659.25, 880.0, 1108.73), durationMs = 440, staggerMs = 35, gain = 0.34)
  }
  private val levelWinPcm: ShortArray by lazy {
    synthesizeChord(listOf(523.25, 659.25, 783.99, 987.77, 1046.5), durationMs = 520, staggerMs = 70, gain = 0.34)
  }
  private val unlockPcm: ShortArray by lazy {
    synthesizeChord(listOf(587.33, 739.99, 880.0, 1174.66), durationMs = 400, staggerMs = 50, gain = 0.30)
  }

  private val pentatonic = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.5, 1174.66)
  private val clearCache = mutableMapOf<Int, ShortArray>()

  fun playPickup() = playAsync(pickupPcm)
  fun playTick() = playAsync(tickPcm)
  fun playRotate() = playAsync(rotatePcm)
  fun playPlace() = playAsync(placePcm)
  fun playAllClear() = playAsync(allClearPcm)
  fun playPrismBlast() = playAsync(prismBlastPcm)
  fun playLevelWin() = playAsync(levelWinPcm)
  fun playGameOver() = playAsync(gameOverPcm)
  fun playUnlock() = playAsync(unlockPcm)

  fun playClear(comboLevel: Int, zonesCount: Int) {
    if (!enabled) return
    val idx = (comboLevel - 1).coerceIn(0, pentatonic.lastIndex)
    val pcm = synchronized(clearCache) {
      clearCache.getOrPut(idx * 10 + zonesCount.coerceAtMost(4)) {
        val baseFreq = pentatonic[idx]
        val notes = if (zonesCount >= 2) {
          listOf(baseFreq, baseFreq * 1.25, baseFreq * 1.5)
        } else {
          listOf(baseFreq, baseFreq * 1.5)
        }
        synthesizeChord(notes, durationMs = 240, staggerMs = 32, gain = 0.31)
      }
    }
    playAsync(pcm)
  }

  private fun playAsync(pcm: ShortArray) {
    if (!enabled) return
    scope.launch {
      runCatching {
        val bufferBytes = pcm.size * 2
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
          .setBufferSizeInBytes(bufferBytes)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        val durationMs = (pcm.size * 1000L) / sampleRate + 60L
        delay(durationMs)
        track.stop()
        track.release()
      }
    }
  }

  private fun synthesizeWoodTap(
    freq: Double,
    durationMs: Int,
    decay: Double,
    gain: Double,
  ): ShortArray {
    val count = (sampleRate * durationMs) / 1000
    val out = ShortArray(count)
    for (i in 0 until count) {
      val t = i.toDouble() / sampleRate
      val env = exp(-t * decay)
      val wave = sin(2.0 * PI * freq * t) * 0.78 + sin(2.0 * PI * (freq * 2.0) * t) * 0.22
      val attack = if (i < 40) i / 40.0 else 1.0
      val sample = (wave * env * attack * gain * Short.MAX_VALUE).toInt()
        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
      out[i] = sample.toShort()
    }
    return out
  }

  private fun synthesizeChord(
    freqs: List<Double>,
    durationMs: Int,
    staggerMs: Int,
    gain: Double,
  ): ShortArray {
    val totalCount = (sampleRate * durationMs) / 1000
    val acc = DoubleArray(totalCount)
    freqs.forEachIndexed { idx, freq ->
      val startSample = (sampleRate * idx * staggerMs) / 1000
      for (i in startSample until totalCount) {
        val localT = (i - startSample).toDouble() / sampleRate
        val env = exp(-localT * 14.0)
        val attack = if (i - startSample < 50) (i - startSample) / 50.0 else 1.0
        val tone = sin(2.0 * PI * freq * localT) * 0.8 + sin(2.0 * PI * (freq * 2.0) * localT) * 0.2
        acc[i] += tone * env * attack * (gain / freqs.size.coerceAtLeast(1) * 1.6)
      }
    }
    return ShortArray(totalCount) { i ->
      (acc[i] * Short.MAX_VALUE).toInt()
        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
        .toShort()
    }
  }
}
