package com.example.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class HapticsEngine(context: Context) {
  @Volatile
  var enabled: Boolean = true

  private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
    manager?.defaultVibrator
  } else {
    @Suppress("DEPRECATION")
    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
  }

  fun tick() {
    if (!enabled) return
    vibrateOneShot(durationMs = 8L, amplitude = 50)
  }

  fun pickup() {
    if (!enabled) return
    vibrateOneShot(durationMs = 12L, amplitude = 85)
  }

  fun place() {
    if (!enabled) return
    vibrateOneShot(durationMs = 20L, amplitude = 140)
  }

  fun clear(combo: Int) {
    if (!enabled) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val amp = (140 + combo * 22).coerceAtMost(255)
      val timings = longArrayOf(0L, 22L, 36L, 32L)
      val amplitudes = intArrayOf(0, amp / 2, 0, amp)
      runCatching {
        vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
      }
    } else {
      @Suppress("DEPRECATION")
      runCatching { vibrator?.vibrate(longArrayOf(0L, 20L, 35L, 30L), -1) }
    }
  }

  fun allClear() {
    if (!enabled) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val timings = longArrayOf(0L, 24L, 35L, 24L, 35L, 46L)
      val amplitudes = intArrayOf(0, 140, 0, 190, 0, 255)
      runCatching {
        vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
      }
    } else {
      @Suppress("DEPRECATION")
      runCatching { vibrator?.vibrate(120L) }
    }
  }

  fun gameOver() {
    if (!enabled) return
    vibrateOneShot(durationMs = 45L, amplitude = 120)
  }

  private fun vibrateOneShot(durationMs: Long, amplitude: Int) {
    val vib = vibrator ?: return
    if (!vib.hasVibrator()) return
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
      } else {
        @Suppress("DEPRECATION")
        vib.vibrate(durationMs)
      }
    }
  }
}
