package com.tj.questsight

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object OpenAIClient {
    private const val RESPONSES_URL = "https://api.openai.com/v1/responses"

    fun ask(
        context: Context,
        apiKey: String,
        model: String,
        question: String,
        jpeg: ByteArray?,
        visualMemory: String = "",
        conversationHistory: String = ""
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

        val content = JSONArray()
            .put(
                JSONObject()
                    .put("type", "input_text")
                    .put("text", prompt)
            )

        if (jpeg != null) {
            val imageBase64 =
                Base64.encodeToString(jpeg, Base64.NO_WRAP)

            content.put(
                JSONObject()
                    .put("type", "input_image")
                    .put(
                        "image_url",
                        "data:image/jpeg;base64,$imageBase64"
                    )
                    .put("detail", "high")
            )
        }

        val input = JSONArray().put(
            JSONObject()
                .put("role", "user")
                .put("content", content)
        )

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

        val body = JSONObject()
            .put("model", model)
            .put("instructions", instructions)
            .put("input", input)

        val connection =
            (URL(RESPONSES_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 90_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
            }

        connection.outputStream.use { out ->
            out.write(body.toString().toByteArray(Charsets.UTF_8))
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
        UsageTracker.recordResponse(
            context = context,
            responseJson = responseJson,
            hasImage = jpeg != null,
            fullVisionSample = false
        )
        return extractOutputText(responseJson)
    }

    fun observe(
        context: Context,
        apiKey: String,
        model: String,
        jpeg: ByteArray,
        recentMemory: String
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

        val imageBase64 =
            Base64.encodeToString(jpeg, Base64.NO_WRAP)

        val content = JSONArray()
            .put(
                JSONObject()
                    .put("type", "input_text")
                    .put("text", text)
            )
            .put(
                JSONObject()
                    .put("type", "input_image")
                    .put(
                        "image_url",
                        "data:image/jpeg;base64,$imageBase64"
                    )
                    .put("detail", "low")
            )

        val body = JSONObject()
            .put("model", model)
            .put(
                "instructions",
                "You are the background vision system for a VR assistant. " +
                    "Return one compact factual observation, ideally under 45 words. " +
                    "Focus on scene/location, visible UI, nearby objects, text, threats, doors, " +
                    "controls, and meaningful changes. Do not address the user and do not speculate."
            )
            .put(
                "input",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", content)
                )
            )

        val connection =
            (URL(RESPONSES_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 90_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
            }

        connection.outputStream.use { out ->
            out.write(body.toString().toByteArray(Charsets.UTF_8))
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
        UsageTracker.recordResponse(
            context = context,
            responseJson = responseJson,
            hasImage = true,
            fullVisionSample = true
        )
        return extractOutputText(responseJson)
    }

    fun testKey(context: Context, apiKey: String, model: String): String {
        val connection =
            (URL(RESPONSES_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 60_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
            }

        val body = JSONObject()
            .put("model", model)
            .put("input", "Reply with exactly: QuestSight connected")

        connection.outputStream.use {
            it.write(body.toString().toByteArray(Charsets.UTF_8))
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

        return "Connected"
    }

    private fun extractOutputText(json: JSONObject): String {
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
            ?: "OpenAI returned a response, but QuestSight could not find text in it."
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
