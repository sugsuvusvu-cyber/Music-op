package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import com.example.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.sin

class NeonAudioEngine(private val context: Context) {

    private val sampleRate = 44100
    private var audioTrack: AudioTrack? = null
    private var mediaPlayer: MediaPlayer? = null
    private var synthJob: Job? = null
    private val isRunning = AtomicBoolean(false)
    private var isPaused = false

    var volume: Float = 0.85f
        set(value) {
            field = value.coerceIn(0f, 1f)
            audioTrack?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    it.setVolume(field)
                }
            }
            mediaPlayer?.setVolume(field, field)
        }

    // Callback for progress update (currentSec, totalSec)
    var onProgressUpdate: ((Int, Int) -> Unit)? = null
    // Callback for real-time equalizer amplitude bars (8 values from 0f to 1f)
    var onSpectrumUpdate: ((FloatArray) -> Unit)? = null
    // Callback when track finishes
    var onTrackCompleted: (() -> Unit)? = null

    private var currentSong: Song? = null
    private var currentPlayheadMs: Long = 0
    private var totalDurationMs: Long = 0

    init {
        initAudioTrack()
    }

    private fun initAudioTrack() {
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = (minBufferSize * 4).coerceAtLeast(sampleRate / 4)

            audioTrack = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } else {
                @Suppress("DEPRECATION")
                AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize,
                    AudioTrack.MODE_STREAM
                )
            }
            audioTrack?.setVolume(volume)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun play(song: Song, startPositionMs: Long = 0L, scope: CoroutineScope) {
        stop()
        currentSong = song
        currentPlayheadMs = startPositionMs
        totalDurationMs = song.durationSeconds * 1000L
        isPaused = false

        if (song.audioUri != null) {
            playCustomUri(song.audioUri, startPositionMs, scope)
        } else {
            playSynthesizer(song, startPositionMs, scope)
        }
    }

    private fun playCustomUri(uriString: String, startPositionMs: Long, scope: CoroutineScope) {
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, Uri.parse(uriString))
                prepare()
                seekTo(startPositionMs.toInt())
                setVolume(this@NeonAudioEngine.volume, this@NeonAudioEngine.volume)
                setOnCompletionListener {
                    onTrackCompleted?.invoke()
                }
                start()
            }

            scope.launch(Dispatchers.Default) {
                val bands = FloatArray(8)
                while (mediaPlayer?.isPlaying == true) {
                    val currentPos = mediaPlayer?.currentPosition ?: 0
                    val duration = mediaPlayer?.duration ?: (currentSong?.durationSeconds?.times(1000) ?: 1000)
                    onProgressUpdate?.invoke(currentPos / 1000, duration / 1000)

                    // Simulated live spectrum pulse
                    val time = System.currentTimeMillis() / 150.0
                    for (i in 0 until 8) {
                        val base = ((sin(time * (i + 1) * 0.4) + 1.0) / 2.0).toFloat()
                        bands[i] = (0.25f + base * 0.75f).coerceIn(0.1f, 1f)
                    }
                    onSpectrumUpdate?.invoke(bands)
                    delay(50)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to synthesizer
            currentSong?.let { playSynthesizer(it, startPositionMs, scope) }
        }
    }

    private fun playSynthesizer(song: Song, startPositionMs: Long, scope: CoroutineScope) {
        if (audioTrack == null || audioTrack?.state != AudioTrack.STATE_INITIALIZED) {
            initAudioTrack()
        }

        try {
            audioTrack?.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        isRunning.set(true)
        synthJob = scope.launch(Dispatchers.Default) {
            val bufferSize = 2048
            val audioBuffer = ShortArray(bufferSize * 2) // Stereo
            var sampleIndex = (startPositionMs * sampleRate / 1000).toLong()
            val totalSamples = song.durationSeconds.toLong() * sampleRate
            val spectrumBands = FloatArray(8)

            val bpm = song.bpm
            val samplesPerBeat = (sampleRate * 60.0 / bpm).toInt()
            val samplesPer16th = samplesPerBeat / 4

            // Chord frequencies for musical progression
            val chordProgressions = when (song.synthPreset) {
                "CHILLWAVE" -> listOf(
                    listOf(220.0, 261.63, 329.63, 392.0), // Am7
                    listOf(174.61, 220.0, 261.63, 329.63), // Fmaj7
                    listOf(261.63, 329.63, 392.0, 493.88), // Cmaj7
                    listOf(196.0, 246.94, 293.66, 349.23)  // G7
                )
                "TOKYO_DRIFT" -> listOf(
                    listOf(146.83, 220.0, 293.66, 369.99), // D5 / F#
                    listOf(164.81, 246.94, 329.63, 392.0),  // Em7
                    listOf(196.0, 293.66, 392.0, 440.0),   // G
                    listOf(220.0, 329.63, 440.0, 523.25)   // A
                )
                "PIXEL" -> listOf(
                    listOf(261.63, 329.63, 392.0, 523.25), // C
                    listOf(220.0, 261.63, 329.63, 440.0),  // Am
                    listOf(174.61, 220.0, 261.63, 349.23), // F
                    listOf(196.0, 246.94, 293.66, 392.0)   // G
                )
                "ELECTRO" -> listOf(
                    listOf(130.81, 196.0, 261.63, 311.13), // C5
                    listOf(116.54, 174.61, 233.08, 277.18), // Bb
                    listOf(103.83, 155.56, 207.65, 261.63), // Ab
                    listOf(116.54, 174.61, 233.08, 293.66)  // Bb
                )
                "AMBIENT" -> listOf(
                    listOf(164.81, 246.94, 329.63, 493.88), // Em9
                    listOf(146.83, 220.0, 293.66, 440.0),   // Dsus2
                    listOf(130.81, 196.0, 261.63, 392.0),   // Cadd9
                    listOf(146.83, 220.0, 293.66, 369.99)   // D
                )
                else -> listOf( // SYNTHWAVE Outrun
                    listOf(220.0, 261.63, 329.63, 440.0), // Am
                    listOf(174.61, 220.0, 261.63, 349.23), // F
                    listOf(130.81, 164.81, 196.0, 261.63), // C
                    listOf(196.0, 246.94, 293.66, 392.0)  // G
                )
            }

            var frameCount = 0
            while (isActive && isRunning.get() && sampleIndex < totalSamples) {
                if (isPaused) {
                    delay(50)
                    continue
                }

                // Render PCM block
                var blockEnergy = DoubleArray(8)

                for (i in 0 until bufferSize) {
                    val currentSample = sampleIndex + i
                    val beatIndex = (currentSample / samplesPerBeat).toInt()
                    val sixteenthIndex = (currentSample / samplesPer16th).toInt()
                    val chordIdx = (beatIndex / 4) % chordProgressions.size
                    val chord = chordProgressions[chordIdx]

                    val posInBeat = (currentSample % samplesPerBeat).toDouble() / samplesPerBeat
                    val posIn16th = (currentSample % samplesPer16th).toDouble() / samplesPer16th

                    // 1. Kick Drum (on beats 0, 1, 2, 3)
                    var kick = 0.0
                    if (posInBeat < 0.25) {
                        val kickEnv = (1.0 - posInBeat / 0.25) * (1.0 - posInBeat / 0.25)
                        val kickFreq = 45.0 + kickEnv * 110.0
                        kick = sin(2.0 * PI * kickFreq * (posInBeat * 0.25)) * kickEnv * 0.45
                    }

                    // 2. Hi-hat (on 16th notes)
                    var hihat = 0.0
                    if (posIn16th < 0.1) {
                        val hatEnv = 1.0 - (posIn16th / 0.1)
                        val noise = (Math.random() * 2.0 - 1.0)
                        hihat = noise * hatEnv * 0.12
                    }

                    // 3. Arpeggiator Lead
                    val arpStep = (sixteenthIndex % 4)
                    val noteFreq = chord[arpStep % chord.size] * (if (arpStep == 2) 2.0 else 1.0)
                    val arpEnv = (1.0 - posIn16th * 0.8).coerceIn(0.0, 1.0)
                    val phaseArp = 2.0 * PI * noteFreq * currentSample / sampleRate
                    // Warm synthesizer timbre with subtle harmonics
                    val synthLead = (sin(phaseArp) * 0.6 + sin(phaseArp * 2.0) * 0.25 + sin(phaseArp * 3.0) * 0.15) * arpEnv * 0.25

                    // 4. Bassline (Pulsing 8th-note Sawtooth/Sine)
                    val bassFreq = chord[0] / 2.0
                    val bassPhase = 2.0 * PI * bassFreq * currentSample / sampleRate
                    val bassEnv = 0.6 + 0.4 * sin(2.0 * PI * 2.0 * posInBeat)
                    val bass = (sin(bassPhase) * 0.7 + sin(bassPhase * 2.0) * 0.3) * bassEnv * 0.35

                    // 5. Ambient Pad Harmony
                    val padPhase1 = 2.0 * PI * chord[1] * currentSample / sampleRate
                    val padPhase2 = 2.0 * PI * chord[2] * currentSample / sampleRate
                    val pad = (sin(padPhase1) + sin(padPhase2)) * 0.12

                    val mixed = (kick + hihat + synthLead + bass + pad).coerceIn(-1.0, 1.0)
                    val sampleVal = (mixed * 32767 * volume).toInt().coerceIn(-32768, 32767).toShort()

                    // Stereo panning / width
                    audioBuffer[i * 2] = sampleVal
                    audioBuffer[i * 2 + 1] = sampleVal

                    // Frequency energy estimation for visualizer
                    blockEnergy[0] += Math.abs(kick)
                    blockEnergy[1] += Math.abs(bass)
                    blockEnergy[2] += Math.abs(chord[0] * synthLead)
                    blockEnergy[3] += Math.abs(synthLead)
                    blockEnergy[4] += Math.abs(chord[1] * pad)
                    blockEnergy[5] += Math.abs(pad)
                    blockEnergy[6] += Math.abs(hihat * 2.0)
                    blockEnergy[7] += Math.abs(hihat * 4.0)
                }

                audioTrack?.write(audioBuffer, 0, audioBuffer.size)
                sampleIndex += bufferSize
                currentPlayheadMs = (sampleIndex * 1000L / sampleRate)

                frameCount++
                if (frameCount % 6 == 0) {
                    val curSec = (currentPlayheadMs / 1000).toInt()
                    val totalSec = song.durationSeconds
                    onProgressUpdate?.invoke(curSec, totalSec)

                    // Normalize visualizer bands
                    for (b in 0 until 8) {
                        val norm = (blockEnergy[b] / bufferSize * 4.0).toFloat().coerceIn(0.12f, 1.0f)
                        spectrumBands[b] = spectrumBands[b] * 0.4f + norm * 0.6f
                    }
                    onSpectrumUpdate?.invoke(spectrumBands.clone())
                }
            }

            if (sampleIndex >= totalSamples) {
                onTrackCompleted?.invoke()
            }
        }
    }

    fun pause() {
        isPaused = true
        mediaPlayer?.pause()
        try {
            audioTrack?.pause()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun resume() {
        isPaused = false
        mediaPlayer?.start()
        try {
            audioTrack?.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun seekTo(positionSeconds: Int, scope: CoroutineScope) {
        val targetMs = positionSeconds * 1000L
        currentPlayheadMs = targetMs
        mediaPlayer?.seekTo(targetMs.toInt())
        if (currentSong?.audioUri == null && currentSong != null) {
            currentSong?.let { playSynthesizer(it, targetMs, scope) }
        }
    }

    fun stop() {
        isRunning.set(false)
        synthJob?.cancel()
        synthJob = null
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
        try {
            audioTrack?.pause()
            audioTrack?.flush()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun release() {
        stop()
        try {
            audioTrack?.release()
            audioTrack = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
