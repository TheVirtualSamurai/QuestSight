package com.tj.questsight

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.UUID

/**
 * Speaks text with the device's built-in text-to-speech engine (on Quest that
 * is the HzOS on-device voice): no API key, no network, no credits. This is
 * the free first choice for spoken replies; OpenAI speech stays as a backup
 * for devices whose built-in engine is missing or fails.
 */
class DeviceTtsPlayer(context: Context) {
    private val appContext = context.applicationContext

    private var tts: TextToSpeech? = null
    private var initDeferred: CompletableDeferred<Boolean>? = null

    @Volatile
    private var pending: CompletableDeferred<Boolean>? = null

    @Volatile
    private var pendingUtteranceId: String? = null

    private fun ensureInit(): CompletableDeferred<Boolean> {
        synchronized(this) {
            initDeferred?.let { return it }
            val deferred = CompletableDeferred<Boolean>()
            initDeferred = deferred

            val engine = TextToSpeech(appContext) { status ->
                deferred.complete(status == TextToSpeech.SUCCESS)
            }
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                }

                override fun onDone(utteranceId: String?) {
                    finishUtterance(utteranceId, success = true)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    finishUtterance(utteranceId, success = false)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    finishUtterance(utteranceId, success = false)
                }
            })
            tts = engine
            return deferred
        }
    }

    private fun finishUtterance(utteranceId: String?, success: Boolean) {
        val current = pending ?: return
        if (utteranceId != null && utteranceId != pendingUtteranceId) return
        pending = null
        pendingUtteranceId = null
        current.complete(success)
    }

    /**
     * Speaks [text] and suspends until it finishes. Returns false when no
     * usable built-in voice exists, so callers can fall back to paid speech.
     */
    suspend fun speakAndWait(text: String): Boolean {
        val clean = text.trim().take(4000)
        if (clean.isBlank()) return false

        val ready = withTimeoutOrNull(4_000) { ensureInit().await() } ?: false
        if (!ready) return false

        val engine = tts ?: return false

        val language = engine.setLanguage(Locale.US)
        if (language == TextToSpeech.LANG_NOT_SUPPORTED) {
            val fallback = engine.setLanguage(Locale.getDefault())
            if (fallback == TextToSpeech.LANG_NOT_SUPPORTED) return false
        }

        val deferred = CompletableDeferred<Boolean>()
        val utteranceId = "questsight-" + UUID.randomUUID().toString()
        synchronized(this) {
            pending = deferred
            pendingUtteranceId = utteranceId
        }

        val spoken = engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (spoken != TextToSpeech.SUCCESS) {
            synchronized(this) {
                if (pending === deferred) {
                    pending = null
                    pendingUtteranceId = null
                }
            }
            return false
        }

        return try {
            withTimeoutOrNull(120_000) { deferred.await() } ?: false
        } finally {
            synchronized(this) {
                if (pending === deferred) {
                    pending = null
                    pendingUtteranceId = null
                }
            }
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        val current = pending
        pending = null
        pendingUtteranceId = null
        current?.complete(false)
    }

    fun shutdown() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        initDeferred = null
    }
}
