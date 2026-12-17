package com.tj.questsight

import android.content.Context
import org.json.JSONObject
import java.time.LocalDate

data class UsageSnapshot(
    val inputTokens: Long,
    val outputTokens: Long,
    val totalTokens: Long,
    val responseRequests: Long,
    val visionRequests: Long,
    val fullVisionSamples: Long,
    val transcriptionRequests: Long,
    val transcriptionSeconds: Double,
    val ttsRequests: Long,
    val ttsCharacters: Long
)

object UsageTracker {
    private const val PREFS = "questsight_usage"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun today(): String = LocalDate.now().toString()

    private fun ensureToday(context: Context) {
        val p = prefs(context)
        val stored = p.getString("date", null)
        if (stored == today()) return

        p.edit().clear().putString("date", today()).apply()
    }

    fun recordResponse(
        context: Context,
        responseJson: JSONObject,
        hasImage: Boolean,
        fullVisionSample: Boolean
    ) {
        val usage = responseJson.optJSONObject("usage")
        // Responses/Anthropic use input_tokens/output_tokens; chat-completions
        // providers (OpenRouter, Gemini, custom gateways) use prompt/completion.
        val input = usage?.optLong("input_tokens", usage.optLong("prompt_tokens", 0L)) ?: 0L
        val output = usage?.optLong("output_tokens", usage.optLong("completion_tokens", 0L)) ?: 0L
        recordUsage(context, input, output, hasImage, fullVisionSample)
    }

    fun recordUsage(
        context: Context,
        inputTokens: Long,
        outputTokens: Long,
        hasImage: Boolean,
        fullVisionSample: Boolean
    ) {
        ensureToday(context)
        val p = prefs(context)
        val total = inputTokens + outputTokens

        p.edit()
            .putLong("input_tokens", p.getLong("input_tokens", 0L) + inputTokens)
            .putLong("output_tokens", p.getLong("output_tokens", 0L) + outputTokens)
            .putLong("total_tokens", p.getLong("total_tokens", 0L) + total)
            .putLong("response_requests", p.getLong("response_requests", 0L) + 1L)
            .putLong(
                "vision_requests",
                p.getLong("vision_requests", 0L) + if (hasImage) 1L else 0L
            )
            .putLong(
                "full_vision_samples",
                p.getLong("full_vision_samples", 0L) +
                    if (fullVisionSample) 1L else 0L
            )
            .apply()
    }

    fun recordTranscription(
        context: Context,
        responseJson: JSONObject,
        audioSeconds: Double
    ) {
        ensureToday(context)
        val p = prefs(context)
        val usage = responseJson.optJSONObject("usage")

        // Newer transcription responses may expose token usage. If present, include it.
        val input = usage?.optLong("input_tokens", 0L) ?: 0L
        val output = usage?.optLong("output_tokens", 0L) ?: 0L
        val total = usage?.optLong("total_tokens", input + output) ?: (input + output)

        p.edit()
            .putLong("input_tokens", p.getLong("input_tokens", 0L) + input)
            .putLong("output_tokens", p.getLong("output_tokens", 0L) + output)
            .putLong("total_tokens", p.getLong("total_tokens", 0L) + total)
            .putLong(
                "transcription_requests",
                p.getLong("transcription_requests", 0L) + 1L
            )
            .putLong(
                "transcription_ms",
                p.getLong("transcription_ms", 0L) +
                    (audioSeconds * 1000.0).toLong()
            )
            .apply()
    }

    fun recordSpeech(context: Context, characters: Int) {
        ensureToday(context)
        val p = prefs(context)
        p.edit()
            .putLong("tts_requests", p.getLong("tts_requests", 0L) + 1L)
            .putLong(
                "tts_characters",
                p.getLong("tts_characters", 0L) + characters.toLong()
            )
            .apply()
    }

    fun snapshot(context: Context): UsageSnapshot {
        ensureToday(context)
        val p = prefs(context)
        return UsageSnapshot(
            inputTokens = p.getLong("input_tokens", 0L),
            outputTokens = p.getLong("output_tokens", 0L),
            totalTokens = p.getLong("total_tokens", 0L),
            responseRequests = p.getLong("response_requests", 0L),
            visionRequests = p.getLong("vision_requests", 0L),
            fullVisionSamples = p.getLong("full_vision_samples", 0L),
            transcriptionRequests = p.getLong("transcription_requests", 0L),
            transcriptionSeconds = p.getLong("transcription_ms", 0L) / 1000.0,
            ttsRequests = p.getLong("tts_requests", 0L),
            ttsCharacters = p.getLong("tts_characters", 0L)
        )
    }

    fun resetToday(context: Context) {
        prefs(context).edit().clear().putString("date", today()).apply()
    }
}
