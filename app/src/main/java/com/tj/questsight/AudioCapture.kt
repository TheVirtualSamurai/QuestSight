package com.tj.questsight

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.RandomAccessFile
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max
import kotlin.math.sqrt

object WavUtil {
    const val SAMPLE_RATE = 16_000
    const val CHANNELS = 1
    const val BITS_PER_SAMPLE = 16

    fun writeWav(file: File, pcm: ByteArray) {
        RandomAccessFile(file, "rw").use { raf ->
            raf.setLength(0)

            val byteRate = SAMPLE_RATE * CHANNELS * BITS_PER_SAMPLE / 8
            val blockAlign = CHANNELS * BITS_PER_SAMPLE / 8
            val dataSize = pcm.size
            val riffSize = 36 + dataSize

            fun writeAscii(s: String) = raf.write(s.toByteArray(Charsets.US_ASCII))
            fun writeIntLE(v: Int) {
                raf.write(v and 0xff)
                raf.write((v shr 8) and 0xff)
                raf.write((v shr 16) and 0xff)
                raf.write((v shr 24) and 0xff)
            }
            fun writeShortLE(v: Int) {
                raf.write(v and 0xff)
                raf.write((v shr 8) and 0xff)
            }

            writeAscii("RIFF")
            writeIntLE(riffSize)
            writeAscii("WAVE")
            writeAscii("fmt ")
            writeIntLE(16)
            writeShortLE(1)
            writeShortLE(CHANNELS)
            writeIntLE(SAMPLE_RATE)
            writeIntLE(byteRate)
            writeShortLE(blockAlign)
            writeShortLE(BITS_PER_SAMPLE)
            writeAscii("data")
            writeIntLE(dataSize)
            raf.write(pcm)
        }
    }

    fun shortsToBytes(samples: ShortArray, count: Int): ByteArray {
        val out = ByteArray(count * 2)
        var j = 0
        for (i in 0 until count) {
            val v = samples[i].toInt()
            out[j++] = (v and 0xff).toByte()
            out[j++] = ((v shr 8) and 0xff).toByte()
        }
        return out
    }
}

@SuppressLint("MissingPermission")
fun createQuestAudioRecord(): AudioRecord {
    val minBuffer = AudioRecord.getMinBufferSize(
        WavUtil.SAMPLE_RATE,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )

    val bufferBytes = max(minBuffer, WavUtil.SAMPLE_RATE * 2)

    val format = AudioFormat.Builder()
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setSampleRate(WavUtil.SAMPLE_RATE)
        .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
        .build()

    val preferred = AudioRecord.Builder()
        .setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
        .setAudioFormat(format)
        .setBufferSizeInBytes(bufferBytes)
        .build()

    if (preferred.state == AudioRecord.STATE_INITIALIZED) {
        return preferred
    }

    preferred.release()

    val fallback = AudioRecord.Builder()
        .setAudioSource(MediaRecorder.AudioSource.MIC)
        .setAudioFormat(format)
        .setBufferSizeInBytes(bufferBytes)
        .build()

    if (fallback.state != AudioRecord.STATE_INITIALIZED) {
        fallback.release()
        throw IllegalStateException("Quest microphone could not be initialized.")
    }

    return fallback
}

class ManualAudioRecorder(private val context: Context) {
    private var recorder: AudioRecord? = null
    private var thread: Thread? = null
    private val running = AtomicBoolean(false)
    private var pcm = ByteArrayOutputStream()

    val isRecording: Boolean
        get() = running.get()

    @Synchronized
    fun start() {
        if (running.get()) return

        pcm = ByteArrayOutputStream()
        val audioRecord = createQuestAudioRecord()
        recorder = audioRecord
        running.set(true)

        audioRecord.startRecording()

        thread = Thread {
            val buffer = ShortArray(640)
            while (running.get()) {
                val count = audioRecord.read(
                    buffer,
                    0,
                    buffer.size,
                    AudioRecord.READ_BLOCKING
                )
                if (count > 0) {
                    val bytes = WavUtil.shortsToBytes(buffer, count)
                    synchronized(pcm) {
                        pcm.write(bytes)
                    }
                }
            }
        }.apply {
            name = "QuestSightManualMic"
            start()
        }
    }

    @Synchronized
    fun stop(): File? {
        if (!running.get()) return null
        running.set(false)

        val active = recorder
        try { active?.stop() } catch (_: Exception) {}
        try { thread?.join(1500) } catch (_: Exception) {}
        try { active?.release() } catch (_: Exception) {}

        recorder = null
        thread = null

        val bytes = synchronized(pcm) { pcm.toByteArray() }

        // 16 kHz, mono, 16-bit: 0.20 seconds = 6,400 bytes.
        if (bytes.size < 6_400) {
            return null
        }

        val file = File(
            context.cacheDir,
            "questsight_manual_${System.currentTimeMillis()}.wav"
        )
        WavUtil.writeWav(file, bytes)
        return file
    }

    fun cancel() {
        if (!running.get()) return
        running.set(false)

        try { recorder?.stop() } catch (_: Exception) {}
        try { recorder?.release() } catch (_: Exception) {}
        recorder = null
        thread = null
        synchronized(pcm) { pcm.reset() }
    }
}

class SpeechSegmenter {
    private var recorder: AudioRecord? = null
    private var echoCanceler: AcousticEchoCanceler? = null
    private var noiseSuppressor: NoiseSuppressor? = null

    @SuppressLint("MissingPermission")
    fun open() {
        if (recorder != null) return
        recorder = createQuestAudioRecord().also { audioRecord ->
            try {
                if (AcousticEchoCanceler.isAvailable()) {
                    echoCanceler = AcousticEchoCanceler.create(audioRecord.audioSessionId)?.apply {
                        enabled = true
                    }
                }
            } catch (_: Exception) {
            }

            try {
                if (NoiseSuppressor.isAvailable()) {
                    noiseSuppressor = NoiseSuppressor.create(audioRecord.audioSessionId)?.apply {
                        enabled = true
                    }
                }
            } catch (_: Exception) {
            }

            audioRecord.startRecording()
        }
    }

    fun close() {
        val r = recorder
        recorder = null
        try { echoCanceler?.release() } catch (_: Exception) {}
        try { noiseSuppressor?.release() } catch (_: Exception) {}
        echoCanceler = null
        noiseSuppressor = null
        try { r?.stop() } catch (_: Exception) {}
        try { r?.release() } catch (_: Exception) {}
    }

    /**
     * Blocks until one spoken utterance is captured.
     *
     * Uses an adaptive noise floor + silence timeout. It is deliberately conservative
     * because game audio can leak into the Quest microphone.
     */
    fun nextUtterance(
        shouldAbort: () -> Boolean,
        shouldIgnore: () -> Boolean
    ): ByteArray? {
        val r = recorder ?: return null
        val frame = ShortArray(320) // 20 ms @ 16 kHz

        val preRoll = ArrayDeque<ByteArray>()
        val out = ByteArrayOutputStream()

        var noiseFloor = 250.0
        var speechFrames = 0
        var silenceFrames = 0
        var totalFrames = 0
        var inSpeech = false

        while (!shouldAbort()) {
            val count = r.read(frame, 0, frame.size, AudioRecord.READ_BLOCKING)
            if (count <= 0) continue

            if (shouldIgnore()) {
                preRoll.clear()
                out.reset()
                speechFrames = 0
                silenceFrames = 0
                totalFrames = 0
                inSpeech = false
                continue
            }

            var sum = 0.0
            for (i in 0 until count) {
                val v = frame[i].toDouble()
                sum += v * v
            }
            val rms = sqrt(sum / count.coerceAtLeast(1))

            if (!inSpeech) {
                noiseFloor = (noiseFloor * 0.97) + (rms * 0.03)
            }

            val threshold = max(700.0, noiseFloor * 2.6)
            val speech = rms >= threshold
            val bytes = WavUtil.shortsToBytes(frame, count)

            if (!inSpeech) {
                preRoll.addLast(bytes)
                while (preRoll.size > 10) preRoll.removeFirst()

                if (speech) speechFrames++ else speechFrames = 0

                if (speechFrames >= 3) {
                    inSpeech = true
                    preRoll.forEach { out.write(it) }
                    preRoll.clear()
                    out.write(bytes)
                    totalFrames = 1
                    silenceFrames = 0
                }
            } else {
                out.write(bytes)
                totalFrames++

                if (speech) silenceFrames = 0 else silenceFrames++

                val enoughSpeech = totalFrames >= 15 // 300 ms
                val ended = enoughSpeech && silenceFrames >= 35 // 700 ms silence
                val maxed = totalFrames >= 750 // 15 seconds

                if (ended || maxed) {
                    val result = out.toByteArray()
                    return if (result.size >= 8_000) result else null
                }
            }
        }

        return null
    }
}
