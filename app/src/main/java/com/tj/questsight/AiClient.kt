package com.tj.questsight

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Chat/vision client for every supported provider.
 *
 * OpenAI keeps using the Responses API (unchanged behaviour). OpenRouter,
 * Gemini and custom OpenAI-compatible gateways use chat completions.
 * Anthropic uses the native Messages API. Voice transcription/TTS are not
 * handled here -- see OpenAIVoiceApi.
 */
private class AiHttpException(val status: Int, message: String) :
    RuntimeException(message)

object AiClient {

    fun ask(
        context: Context,
        endpoint: AiEndpoint,
        question: String,
        jpeg: ByteArray?,
        visualMemory: String = "",
        conversationHistory: String = "",
        fallbacks: List<AiEndpoint> = emptyList()
    ): String {
        val history = conversationHistory.trim().takeLast(5000)
        val memory = visualMemory.trim().takeLast(3000)

        val prompt = buildString {
            if (history.isNotBlank()) {
                append("Recent conversation:\n")
                append(history)
                append("\n\n")
            }
            if (memory.isNotBlank()) {
                append("Recent visual memory:\n")
                append(memory)
                append("\n\n")
            }
            append("Current user message:\n")
            append(question)
        }

        val instructions = if (jpeg != null) {
            "You are QuestSight, a concise conversational VR copilot. " +
                "The attached image is the user's CURRENT Meta Quest view. " +
                "Use it when the question refers to what the user sees. Recent visual memory " +
                "may describe immediately preceding views. Maintain the conversation naturally. " +
                "For games, help identify locations, objects, controls, doors, levers, UI and " +
                "navigation cues. Never invent visual details. Keep spoken-style answers concise."
        } else {
            "You are QuestSight, a concise conversational VR copilot. " +
                "Maintain the conversation naturally. No current image was attached to this turn, " +
                "so do not claim to see the user's current view. If they ask you to look, tell them " +
                "vision must be active. Keep spoken-style answers concise."
        }

        return withFreeFallback(context, endpoint, fallbacks) { active ->
            completeOnce(
                context = context,
                endpoint = active,
                instructions = instructions,
                prompt = prompt,
                jpeg = jpeg,
                imageDetail = "high",
                fullVisionSample = false
            )
        }
    }

    fun observe(
        context: Context,
        endpoint: AiEndpoint,
        jpeg: ByteArray,
        recentMemory: String,
        fallbacks: List<AiEndpoint> = emptyList()
    ): String {
        val memory = recentMemory.trim().takeLast(1800)
        val text = if (memory.isBlank()) {
            "Observe this headset view and record the important visual facts for short-term memory."
        } else {
            """
            Recent visual memory:
            $memory

            Observe the new headset view. Record important current visual facts and meaningful
            changes. Keep the observation compact.
            """.trimIndent()
        }

        return withFreeFallback(context, endpoint, fallbacks) { active ->
            completeOnce(
                context = context,
                endpoint = active,
                instructions = "You are the background vision system for a VR assistant. " +
                    "Return one compact factual observation, ideally under 45 words. " +
                    "Focus on scene/location, visible UI, nearby objects, text, threats, doors, " +
                    "controls, and meaningful changes. Do not address the user and do not speculate.",
                prompt = text,
                jpeg = jpeg,
                imageDetail = "low",
                fullVisionSample = true
            )
        }
    }

    fun testKey(context: Context, endpoint: AiEndpoint): String {
        completeOnce(
            context = context,
            endpoint = endpoint,
            instructions = "You are a connection test.",
            prompt = "Reply with exactly: QuestSight connected",
            jpeg = null,
            imageDetail = "low",
            fullVisionSample = false,
            recordUsage = false
        )
        return "Connected to ${endpoint.provider.shortName} (${endpoint.resolvedModel()})"
    }

    /**
     * Runs [attempt] against the primary endpoint; if it reports quota/rate-limit
     * (429/402/403) and free backups were supplied, walks them in order and, on the
     * first success, persists that endpoint as the selected provider+model so later
     * requests go straight there ("my free quota ran out, it switched for me").
     */
    private fun withFreeFallback(
        context: Context,
        primary: AiEndpoint,
        fallbacks: List<AiEndpoint>,
        attempt: (AiEndpoint) -> String
    ): String {
        try {
            return attempt(primary)
        } catch (error: AiHttpException) {
            if (fallbacks.isEmpty() || error.status !in setOf(429, 402, 403)) {
                throw error
            }

            for (backup in fallbacks) {
                try {
                    val answer = attempt(backup)
                    try {
                        val settings = SecureSettings(context)
                        settings.saveSelectedProvider(backup.provider.id)
                        settings.saveModel(backup.provider.id, backup.resolvedModel())
                    } catch (_: Exception) {
                    }
                    return answer
                } catch (_: AiHttpException) {
                    // Backup also out of quota/unavailable — try the next one.
                }
            }

            throw RuntimeException(
                error.message +
                    " Free backups also unavailable: " +
                    fallbacks.joinToString { "${it.provider.shortName} ${it.resolvedModel()}" }
            )
        }
    }

    private fun completeOnce(
        context: Context,
        endpoint: AiEndpoint,
        instructions: String,
        prompt: String,
        jpeg: ByteArray?,
        imageDetail: String,
        fullVisionSample: Boolean,
        recordUsage: Boolean = true
    ): String {
        val model = endpoint.resolvedModel()
        require(model.isNotBlank()) {
            "No model set for ${endpoint.provider.displayName}. Add one in Settings."
        }
        if (endpoint.apiKey.isBlank() && endpoint.provider.id != AiProviders.CUSTOM) {
            throw RuntimeException(
                "No API key saved for ${endpoint.provider.shortName}. Open Settings and add one."
            )
        }

        val baseUrl = endpoint.resolvedBaseUrl()
        require(baseUrl.startsWith("http://") || baseUrl.startsWith("https://")) {
            "No valid base URL for ${endpoint.provider.displayName}. Check Settings."
        }

        return when (endpoint.provider.kind) {
            AiProviderKind.OPENAI_RESPONSES -> completeViaResponses(
                context, endpoint, model, "$baseUrl/responses",
                instructions, prompt, jpeg, imageDetail, fullVisionSample, recordUsage
            )
            AiProviderKind.OPENAI_COMPATIBLE -> completeViaChatCompletions(
                context, endpoint, model, "$baseUrl/chat/completions",
                instructions, prompt, jpeg, fullVisionSample, recordUsage
            )
            AiProviderKind.ANTHROPIC_MESSAGES -> completeViaAnthropic(
                context, endpoint, model, "$baseUrl/messages",
                instructions, prompt, jpeg, fullVisionSample, recordUsage
            )
        }
    }

    private fun completeViaResponses(
        context: Context,
        endpoint: AiEndpoint,
        model: String,
        url: String,
        instructions: String,
        prompt: String,
        jpeg: ByteArray?,
        imageDetail: String,
        fullVisionSample: Boolean,
        recordUsage: Boolean
    ): String {
        val content = JSONArray().put(
            JSONObject()
                .put("type", "input_text")
                .put("text", prompt)
        )
        if (jpeg != null) {
            val imageBase64 = Base64.encodeToString(jpeg, Base64.NO_WRAP)
            content.put(
                JSONObject()
                    .put("type", "input_image")
                    .put("image_url", "data:image/jpeg;base64,$imageBase64")
                    .put("detail", imageDetail)
            )
        }

        val body = JSONObject()
            .put("model", model)
            .put("instructions", instructions)
            .put(
                "input",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", content)
                )
            )

        val (status, responseText) = postJson(
            url = url,
            headers = mapOf("Authorization" to "Bearer ${endpoint.apiKey}"),
            body = body
        )
        if (status !in 200..299) {
            throw AiHttpException(status, extractError(responseText, status, endpoint.provider))
        }

        val responseJson = JSONObject(responseText)
        if (recordUsage) {
            UsageTracker.recordResponse(
                context = context,
                responseJson = responseJson,
                hasImage = jpeg != null,
                fullVisionSample = fullVisionSample
            )
        }
        return extractResponsesText(responseJson, endpoint.provider)
    }

    private fun completeViaChatCompletions(
        context: Context,
        endpoint: AiEndpoint,
        model: String,
        url: String,
        instructions: String,
        prompt: String,
        jpeg: ByteArray?,
        fullVisionSample: Boolean,
        recordUsage: Boolean
    ): String {
        val content = JSONArray().put(
            JSONObject()
                .put("type", "text")
                .put("text", prompt)
        )
        if (jpeg != null) {
            val imageBase64 = Base64.encodeToString(jpeg, Base64.NO_WRAP)
            content.put(
                JSONObject()
                    .put("type", "image_url")
                    .put(
                        "image_url",
                        JSONObject().put("url", "data:image/jpeg;base64,$imageBase64")
                    )
            )
        }

        val body = JSONObject()
            .put("model", model)
            .put(
                "messages",
                JSONArray()
                    .put(
                        JSONObject()
                            .put("role", "system")
                            .put("content", instructions)
                    )
                    .put(
                        JSONObject()
                            .put("role", "user")
                            .put("content", content)
                    )
            )

        val headers = mutableMapOf<String, String>()
        if (endpoint.apiKey.isNotBlank()) {
            headers["Authorization"] = "Bearer ${endpoint.apiKey}"
        }
        if (endpoint.provider.id == AiProviders.OPENROUTER) {
            headers["X-Title"] = "QuestSight"
        }

        val (status, responseText) = postJson(url, headers, body)
        if (status !in 200..299) {
            throw AiHttpException(status, extractError(responseText, status, endpoint.provider))
        }

        val responseJson = JSONObject(responseText)
        if (recordUsage) {
            UsageTracker.recordResponse(
                context = context,
                responseJson = responseJson,
                hasImage = jpeg != null,
                fullVisionSample = fullVisionSample
            )
        }
        return extractChatCompletionsText(responseJson, endpoint.provider)
    }

    private fun completeViaAnthropic(
        context: Context,
        endpoint: AiEndpoint,
        model: String,
        url: String,
        instructions: String,
        prompt: String,
        jpeg: ByteArray?,
        fullVisionSample: Boolean,
        recordUsage: Boolean
    ): String {
        val content = JSONArray().put(
            JSONObject()
                .put("type", "text")
                .put("text", prompt)
        )
        if (jpeg != null) {
            val imageBase64 = Base64.encodeToString(jpeg, Base64.NO_WRAP)
            content.put(
                JSONObject()
                    .put("type", "image")
                    .put(
                        "source",
                        JSONObject()
                            .put("type", "base64")
                            .put("media_type", "image/jpeg")
                            .put("data", imageBase64)
                    )
            )
        }

        val body = JSONObject()
            .put("model", model)
            .put("max_tokens", 1024)
            .put("system", instructions)
            .put(
                "messages",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", content)
                )
            )

        val (status, responseText) = postJson(
            url = url,
            headers = mapOf(
                "x-api-key" to endpoint.apiKey,
                "anthropic-version" to "2023-06-01"
            ),
            body = body
        )
        if (status !in 200..299) {
            throw AiHttpException(status, extractError(responseText, status, endpoint.provider))
        }

        val responseJson = JSONObject(responseText)
        if (recordUsage) {
            UsageTracker.recordResponse(
                context = context,
                responseJson = responseJson,
                hasImage = jpeg != null,
                fullVisionSample = fullVisionSample
            )
        }
        return extractAnthropicText(responseJson, endpoint.provider)
    }

    private fun postJson(
        url: String,
        headers: Map<String, String>,
        body: JSONObject
    ): Pair<Int, String> {
        val connection =
            (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 90_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                headers.forEach { (name, value) -> setRequestProperty(name, value) }
            }

        connection.outputStream.use { out ->
            out.write(body.toString().toByteArray(Charsets.UTF_8))
        }

        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        connection.disconnect()
        return status to responseText
    }

    private fun extractResponsesText(json: JSONObject, provider: AiProvider): String {
        val output = json.optJSONArray("output")

        if (output != null) {
            for (i in 0 until output.length()) {
                val item = output.optJSONObject(i) ?: continue
                if (item.optString("type") != "message") continue

                val content = item.optJSONArray("content") ?: continue

                for (j in 0 until content.length()) {
                    val part = content.optJSONObject(j) ?: continue

                    if (part.optString("type") == "output_text") {
                        val text = part.optString("text")
                        if (text.isNotBlank()) return text
                    }
                }
            }
        }

        return json.optString("output_text")
            .takeIf { it.isNotBlank() }
            ?: "${provider.shortName} returned a response, but QuestSight could not find text in it."
    }

    private fun extractChatCompletionsText(json: JSONObject, provider: AiProvider): String {
        val choices = json.optJSONArray("choices")
        if (choices != null && choices.length() > 0) {
            val message = choices.optJSONObject(0)?.optJSONObject("message")
            val content = message?.opt("content")
            when (content) {
                is String -> if (content.isNotBlank()) return content
                is JSONArray -> {
                    val parts = StringBuilder()
                    for (i in 0 until content.length()) {
                        val part = content.optJSONObject(i) ?: continue
                        val text = part.optString("text")
                        if (text.isNotBlank()) parts.append(text)
                    }
                    if (parts.isNotBlank()) return parts.toString()
                }
            }
        }

        return "${provider.shortName} returned a response, but QuestSight could not find text in it."
    }

    private fun extractAnthropicText(json: JSONObject, provider: AiProvider): String {
        val content = json.optJSONArray("content")
        if (content != null) {
            val parts = StringBuilder()
            for (i in 0 until content.length()) {
                val part = content.optJSONObject(i) ?: continue
                if (part.optString("type") == "text") {
                    parts.append(part.optString("text"))
                }
            }
            if (parts.isNotBlank()) return parts.toString()
        }

        return "${provider.shortName} returned a response, but QuestSight could not find text in it."
    }

    private fun extractError(responseText: String, status: Int, provider: AiProvider): String {
        val fallback = "${provider.shortName} returned HTTP $status"
        return try {
            val json = JSONObject(responseText)
            val error = json.opt("error")
            val message = when (error) {
                is JSONObject -> error.optString("message")
                is String -> error
                else -> json.optString("message")
            }
            message.takeIf { it.isNotBlank() }
                ?: responseText.trim().take(300).takeIf { it.isNotBlank() }
                ?: fallback
        } catch (_: Exception) {
            responseText.trim().take(300).takeIf { it.isNotBlank() } ?: fallback
        }
    }
}
