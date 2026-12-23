package com.example.traptales.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SfxType {
  JUMP,
  LAND,
  TRAP_POP,
  CRUMBLE,
  SPRING,
  SWITCH,
  CHECKPOINT,
  DEATH,
  LEVEL_CLEAR,
  DOOR_TROLL,
  UI_CLICK,
}

/**
 * Procedural 8-bit chiptune sound effects + seamless looping background music.
 * Pure Kotlin PCM synthesis using Android AudioTrack (MODE_STATIC).
 */
class ChipAudio(initiallyMuted: Boolean = false) {
  @Volatile var muted: Boolean = initiallyMuted
    private set
  @Volatile var sfxEnabled: Boolean = !initiallyMuted
    private set
  @Volatile var musicEnabled: Boolean = !initiallyMuted
    private set

  private val sampleRate = 22050
  private val sfxBuffers = mapOf(
    SfxType.JUMP to synthSquareSweep(240.0, 580.0, 0.12, 0.22),
    SfxType.LAND to synthNoiseBurst(0.055, 0.14),
    SfxType.TRAP_POP to synthNoiseAndTone(160.0, 720.0, 0.11, 0.26),
    SfxType.CRUMBLE to synthNoiseBurst(0.14, 0.20),
    SfxType.SPRING to synthSquareSweep(210.0, 860.0, 0.19, 0.22),
    SfxType.SWITCH to synthArp(doubleArrayOf(440.0, 659.25), 0.12, 0.24, square = true),
    SfxType.CHECKPOINT to synthArp(doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 0.34, 0.24, square = false),
    SfxType.DEATH to synthArp(doubleArrayOf(392.0, 349.23, 293.66, 196.0), 0.34, 0.26, square = true),
    SfxType.LEVEL_CLEAR to synthArp(doubleArrayOf(523.25, 659.25, 783.99, 659.25, 1046.5), 0.56, 0.25, square = false),
    SfxType.DOOR_TROLL to synthArp(doubleArrayOf(330.0, 260.0, 392.0), 0.20, 0.23, square = true),
    SfxType.UI_CLICK to synthSquareSweep(520.0, 760.0, 0.04, 0.14),
  )

  private val sfxTracks = HashMap<SfxType, AudioTrack>(SfxType.entries.size)
  private val audioExecutor = Executors.newSingleThreadExecutor { r ->
    Thread(r, "traptales-audio").apply { isDaemon = true }
  }
  @Volatile private var released = false
  private var musicTrack: AudioTrack? = null
  @Volatile private var musicPlaying = false

  init {
    // Pre-warm static AudioTracks off the UI thread so jumps/traps never cause frame drops
    audioExecutor.execute {
      if (released) return@execute
      prewarmSfxTracks()
    }
  }

  private fun prewarmSfxTracks() {
    for ((type, pcm) in sfxBuffers) {
      if (released) return
      try {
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
          .setBufferSizeInBytes(pcm.size * 2)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()
        track.write(pcm, 0, pcm.size)
        synchronized(sfxTracks) {
          if (released) {
            runCatching { track.release() }
          } else {
            sfxTracks[type] = track
          }
        }
      } catch (_: Throwable) {
        // Headless / Robolectric safeguard
      }
    }
  }

  fun setMuted(value: Boolean) {
    muted = value
    sfxEnabled = !value
    musicEnabled = !value
    if (muted) {
      pauseMusic()
    } else if (musicPlaying) {
      startMusic()
    }
  }

  fun setSfxEnabled(value: Boolean) {
    sfxEnabled = value
    muted = !sfxEnabled && !musicEnabled
  }

  fun setMusicEnabled(value: Boolean) {
    musicEnabled = value
    muted = !sfxEnabled && !musicEnabled
    if (!musicEnabled) {
      pauseMusic()
    } else if (musicPlaying) {
      startMusic()
    }
  }

  fun toggleMute(): Boolean {
    setMuted(!muted)
    return muted
  }

  fun play(type: SfxType) {
    if (!sfxEnabled || muted || released) return
    audioExecutor.execute {
      if (!sfxEnabled || muted || released) return@execute
      val track = synchronized(sfxTracks) { sfxTracks[type] } ?: return@execute
      try {
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
          track.stop()
        }
        track.reloadStaticData()
        track.play()
      } catch (_: Throwable) {
        // Headless / restricted audio safeguard
      }
    }
  }

  fun startMusic() {
    musicPlaying = true
    if (!musicEnabled || muted || released) return
    audioExecutor.execute {
      if (!musicPlaying || !musicEnabled || muted || released) return@execute
      try {
        if (musicTrack == null) {
          val pcm = buildLoopingMelody()
          val track = AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            )
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
          track.write(pcm, 0, pcm.size)
          track.setLoopPoints(0, pcm.size, -1)
          musicTrack = track
        }
        musicTrack?.play()
      } catch (_: Throwable) {
        // Ignore safely
      }
    }
  }

  fun pauseMusic() {
    if (released) return
    audioExecutor.execute {
      runCatching { musicTrack?.pause() }
    }
  }

  fun release() {
    released = true
    musicPlaying = false
    audioExecutor.shutdownNow()
    runCatching {
      musicTrack?.stop()
      musicTrack?.release()
    }
    musicTrack = null
    synchronized(sfxTracks) {
      for (t in sfxTracks.values) {
        runCatching {
          t.stop()
          t.release()
        }
      }
      sfxTracks.clear()
    }
  }

  private fun squareWave(phase: Double): Double = if (sin(phase) >= 0.0) 1.0 else -1.0

  private fun triangleWave(phase: Double): Double {
    val norm = (phase / (2.0 * PI)) % 1.0
    val p = if (norm < 0.0) norm + 1.0 else norm
    return if (p < 0.5) (p * 4.0 - 1.0) else (3.0 - p * 4.0)
  }

  private fun synthSquareSweep(startHz: Double, endHz: Double, duration: Double, volume: Double): ShortArray {
    val count = (sampleRate * duration).toInt()
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val u = i.toDouble() / count
      val hz = startHz + (endHz - startHz) * u
      phase += 2.0 * PI * hz / sampleRate
      val env = (1.0 - u) * (1.0 - exp(-u * 45.0))
      out[i] = (squareWave(phase) * env * volume * 0.6 * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthArp(freqs: DoubleArray, duration: Double, volume: Double, square: Boolean): ShortArray {
    val count = (sampleRate * duration).toInt()
    val out = ShortArray(count)
    val seg = (count / freqs.size).coerceAtLeast(1)
    for (i in 0 until count) {
      val idx = (i / seg).coerceIn(0, freqs.lastIndex)
      val localT = (i % seg).toDouble() / sampleRate
      val env = exp(-localT * 10.0) * (1.0 - exp(-localT * 300.0))
      val phase = 2.0 * PI * freqs[idx] * localT
      val w = if (square) squareWave(phase) * 0.55 + sin(phase) * 0.45 else triangleWave(phase) * 0.7 + sin(phase * 2.0) * 0.3
      out[i] = (w * env * volume * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthNoiseAndTone(startHz: Double, endHz: Double, duration: Double, volume: Double): ShortArray {
    val count = (sampleRate * duration).toInt()
    val out = ShortArray(count)
    val rng = Random(12)
    var phase = 0.0
    for (i in 0 until count) {
      val u = i.toDouble() / count
      val hz = startHz + (endHz - startHz) * u
      phase += 2.0 * PI * hz / sampleRate
      val env = 1.0 - u
      val s = squareWave(phase) * 0.55 + (rng.nextDouble() * 2.0 - 1.0) * 0.45
      out[i] = (s * env * volume * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthNoiseBurst(duration: Double, volume: Double): ShortArray {
    val count = (sampleRate * duration).toInt()
    val out = ShortArray(count)
    val rng = Random(99)
    var prev = 0.0
    for (i in 0 until count) {
      val u = i.toDouble() / count
      val n = rng.nextDouble() * 2.0 - 1.0
      prev = prev * 0.5 + n * 0.5
      val env = (1.0 - u) * (1.0 - u)
      out[i] = (prev * env * volume * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  /**
   * Quirky, upbeat 4-bar chiptune platformer loop (~4.8 seconds).
   */
  private fun buildLoopingMelody(): ShortArray {
    val bpm = 132.0
    val stepSec = 60.0 / bpm / 2.0 // Eighth notes
    val lead = doubleArrayOf(
      523.25, 0.0, 659.25, 783.99, 659.25, 0.0, 587.33, 523.25,
      440.0, 0.0, 523.25, 659.25, 587.33, 0.0, 493.88, 0.0,
      523.25, 659.25, 783.99, 0.0, 880.0, 783.99, 659.25, 587.33,
      523.25, 0.0, 587.33, 493.88, 523.25, 0.0, 0.0, 0.0,
    )
    val bass = doubleArrayOf(
      130.81, 0.0, 196.0, 0.0, 130.81, 0.0, 196.0, 0.0,
      110.0, 0.0, 164.81, 0.0, 146.83, 0.0, 196.0, 0.0,
      130.81, 0.0, 196.0, 0.0, 174.61, 0.0, 196.0, 0.0,
      146.83, 0.0, 196.0, 0.0, 130.81, 0.0, 130.81, 0.0,
    )

    val stepSamples = (sampleRate * stepSec).toInt()
    val total = stepSamples * lead.size
    val out = ShortArray(total)

    for (s in lead.indices) {
      val leadHz = lead[s]
      val bassHz = bass[s]
      val start = s * stepSamples
      for (i in 0 until stepSamples) {
        val t = i.toDouble() / sampleRate
        val u = i.toDouble() / stepSamples
        val leadSample = if (leadHz > 0.0) {
          val env = exp(-u * 3.8) * (1.0 - exp(-u * 40.0))
          triangleWave(2.0 * PI * leadHz * t) * 0.65 * env + squareWave(2.0 * PI * leadHz * t) * 0.12 * env
        } else 0.0
        val bassSample = if (bassHz > 0.0) {
          val env = exp(-u * 5.0)
          squareWave(2.0 * PI * bassHz * t) * 0.25 * env
        } else 0.0
        val mix = (leadSample + bassSample) * 0.09
        out[start + i] = (mix * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
      }
    }
    return out
  }
}
