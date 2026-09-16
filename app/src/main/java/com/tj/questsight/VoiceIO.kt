package com.tj.questsight

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlin.coroutines.resume

object OpenAIVoiceApi {
    private const val TRANSCRIBE_URL = "https://api.openai.com/v1/audio/transcriptions"
    private const val SPEECH_URL = "https://api.openai.com/v1/audio/speech"

    fun transcribe(context: Context, apiKey: String, audioFile: File): String {
        val boundary = "----QuestSight${UUID.randomUUID()}"

        val connection =
            (URL(TRANSCRIBE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 90_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty(
                    "Content-Type",
                    "multipart/form-data; boundary=$boundary"
                )
            }

        BufferedOutputStream(connection.outputStream).use { out ->
            fun writeTextPart(name: String, value: String) {
                out.write("--$boundary\r\n".toByteArray())
                out.write(
                    "Content-Disposition: form-data; name=\"$name\"\r\n\r\n"
                        .toByteArray()
                )
                out.write(value.toByteArray())
                out.write("\r\n".toByteArray())
            }

            writeTextPart("model", "gpt-4o-mini-transcribe")
            writeTextPart("response_format", "json")

            out.write("--$boundary\r\n".toByteArray())
            out.write(
                (
                    "Content-Disposition: form-data; name=\"file\"; " +
                        "filename=\"voice.wav\"\r\n"
                    ).toByteArray()
            )
            out.write("Content-Type: audio/wav\r\n\r\n".toByteArray())
            audioFile.inputStream().use { input -> input.copyTo(out) }
            out.write("\r\n".toByteArray())
            out.write("--$boundary--\r\n".toByteArray())
        }

        val status = connection.responseCode
        val stream =
            if (status in 200..299) connection.inputStream
            else connection.errorStream
        val responseText =
            stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        connection.disconnect()

        if (status !in 200..299) {
            throw RuntimeException(extractError(responseText, status))
        }

        val responseJson = JSONObject(responseText)
        val audioSeconds =
            ((audioFile.length() - 44L).coerceAtLeast(0L)).toDouble() / 32000.0

        UsageTracker.recordTranscription(
            context = context,
            responseJson = responseJson,
            audioSeconds = audioSeconds
        )

        return responseJson.optString("text").trim()
    }

    fun transcribePcm(
        context: Context,
        apiKey: String,
        pcm: ByteArray
    ): String {
        val file = File(
            context.cacheDir,
            "questsight_segment_${System.currentTimeMillis()}.wav"
        )
        return try {
            WavUtil.writeWav(file, pcm)
            transcribe(context, apiKey, file)
        } finally {
            file.delete()
        }
    }

    fun synthesize(
        context: Context,
        apiKey: String,
        text: String,
        voice: String
    ): File {
        val connection =
            (URL(SPEECH_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 90_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
            }

        val body = JSONObject()
            .put("model", "gpt-4o-mini-tts")
            .put("voice", voice)
            .put("input", text.take(4000))
            .put("response_format", "mp3")

        connection.outputStream.use {
            it.write(body.toString().toByteArray(Charsets.UTF_8))
        }

        val status = connection.responseCode

        if (status !in 200..299) {
            val errorText =
                connection.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    .orEmpty()
            connection.disconnect()
            throw RuntimeException(extractError(errorText, status))
        }

        val file = File(
            context.cacheDir,
            "questsight_reply_${System.currentTimeMillis()}.mp3"
        )

        connection.inputStream.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        connection.disconnect()
        UsageTracker.recordSpeech(context, text.take(4000).length)
        return file
    }

    private fun extractError(responseText: String, status: Int): String =
        try {
            JSONObject(responseText)
                .optJSONObject("error")
                ?.optString("message")
                ?.takeIf { it.isNotBlank() }
                ?: "OpenAI returned HTTP $status"
        } catch (_: Exception) {
            responseText.ifBlank { "OpenAI returned HTTP $status" }
        }
}

class VoicePlayer(private val context: Context) {
    private var player: MediaPlayer? = null
    private var currentFile: File? = null

    fun play(file: File, onComplete: (() -> Unit)? = null) {
        stop()

        currentFile = file
        player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            setDataSource(file.absolutePath)
            setOnCompletionListener {
                stop()
                onComplete?.invoke()
            }
            setOnErrorListener { _, _, _ ->
                stop()
                onComplete?.invoke()
                true
            }
            prepare()
            start()
        }
    }

    suspend fun playAndWait(file: File) {
        suspendCancellableCoroutine { cont ->
            play(file) {
                if (cont.isActive) cont.resume(Unit)
            }

            cont.invokeOnCancellation {
                stop()
            }
        }
    }

    fun stop() {
        try { player?.stop() } catch (_: Exception) {}
        try { player?.release() } catch (_: Exception) {}
        player = null
        currentFile?.delete()
        currentFile = null
    }
}
