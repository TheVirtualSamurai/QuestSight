package com.tj.questsight

enum class AiProviderKind {
    OPENAI_RESPONSES,
    OPENAI_COMPATIBLE,
    ANTHROPIC_MESSAGES
}

data class AiProvider(
    val id: String,
    val displayName: String,
    val shortName: String,
    val kind: AiProviderKind,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val suggestedModels: List<String>,
    val keyHint: String,
    val notes: String,
    val baseUrlEditable: Boolean = false,
    /** Where the user can get a (possibly free) key for this provider. */
    val keyUrl: String = "",
    /** True for providers with a genuine free tier usable without billing. */
    val freeTier: Boolean = false
)

data class AiEndpoint(
    val provider: AiProvider,
    val apiKey: String,
    val model: String,
    val baseUrl: String
) {
    fun resolvedModel(): String = model.trim().ifBlank { provider.defaultModel }
    fun resolvedBaseUrl(): String = baseUrl.trim().trimEnd('/').ifBlank { provider.defaultBaseUrl }
}

object AiProviders {
    const val OPENAI = "openai"
    const val OPENROUTER = "openrouter"
    const val ANTHROPIC = "anthropic"
    const val GEMINI = "gemini"
    const val GROQ = "groq"
    const val CUSTOM = "custom"

    /** OpenRouter models that are free to use and accept images (verified against the live catalogue). */
    val OPENROUTER_FREE_VISION_MODELS: List<String> = listOf(
        "openrouter/free",
        "google/gemma-4-31b-it:free",
        "google/gemma-4-26b-a4b-it:free",
        "nvidia/nemotron-3.5-super-vl:free"
    )

    val all: List<AiProvider> = listOf(
        AiProvider(
            id = OPENAI,
            displayName = "OpenAI (GPT)",
            shortName = "OpenAI",
            kind = AiProviderKind.OPENAI_RESPONSES,
            defaultBaseUrl = "https://api.openai.com/v1",
            defaultModel = "gpt-4o-mini",
            suggestedModels = listOf("gpt-4o-mini", "gpt-4o", "gpt-4.1-mini", "gpt-4.1"),
            keyHint = "sk-...",
            notes = "GPT models direct from OpenAI. Also used for voice transcription and spoken replies.",
            keyUrl = "https://platform.openai.com/api-keys"
        ),
        AiProvider(
            id = OPENROUTER,
            displayName = "OpenRouter",
            shortName = "OpenRouter",
            kind = AiProviderKind.OPENAI_COMPATIBLE,
            defaultBaseUrl = "https://openrouter.ai/api/v1",
            defaultModel = "openai/gpt-4o-mini",
            suggestedModels = listOf(
                "openrouter/free",
                "google/gemma-4-31b-it:free",
                "nvidia/nemotron-3.5-super-vl:free",
                "openai/gpt-4o-mini",
                "anthropic/claude-sonnet-4",
                "google/gemini-2.5-flash"
            ),
            keyHint = "sk-or-v1-...",
            notes = "One OpenRouter key for GPT, Claude, Gemini and hundreds of other models. " +
                "Models ending in :free (and openrouter/free, which auto-picks one) cost nothing " +
                "but have daily/rate limits — if one runs out, QuestSight tries the next free model.",
            keyUrl = "https://openrouter.ai/settings/keys"
        ),
        AiProvider(
            id = ANTHROPIC,
            displayName = "Anthropic (Claude direct)",
            shortName = "Anthropic",
            kind = AiProviderKind.ANTHROPIC_MESSAGES,
            defaultBaseUrl = "https://api.anthropic.com/v1",
            defaultModel = "claude-sonnet-4-5",
            suggestedModels = listOf("claude-sonnet-4-5", "claude-haiku-4-5", "claude-sonnet-4-20250514"),
            keyHint = "sk-ant-...",
            notes = "Claude models direct from Anthropic, using an Anthropic API key.",
            keyUrl = "https://console.anthropic.com/settings/keys"
        ),
        AiProvider(
            id = GEMINI,
            displayName = "Google Gemini",
            shortName = "Gemini",
            kind = AiProviderKind.OPENAI_COMPATIBLE,
            defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta/openai",
            defaultModel = "gemini-2.5-flash",
            suggestedModels = listOf(
                "gemini-2.5-flash-lite",
                "gemini-2.5-flash",
                "gemini-2.5-pro",
                "gemini-2.0-flash"
            ),
            keyHint = "AIza...",
            notes = "Gemini models direct from Google. A Google AI Studio key on the free tier " +
                "(no billing set up) works with per-minute/daily limits that reset each day — " +
                "flash-lite is the most generous free pick. If it runs out, QuestSight falls " +
                "back to your other saved free services.",
            keyUrl = "https://aistudio.google.com/apikey",
            freeTier = true
        ),
        AiProvider(
            id = GROQ,
            displayName = "Groq (free tier)",
            shortName = "Groq",
            kind = AiProviderKind.OPENAI_COMPATIBLE,
            defaultBaseUrl = "https://api.groq.com/openai/v1",
            defaultModel = "meta-llama/llama-4-scout-17b-16e-instruct",
            suggestedModels = listOf("meta-llama/llama-4-scout-17b-16e-instruct"),
            keyHint = "gsk_...",
            notes = "Very fast inference on Groq's free developer tier, including the vision " +
                "model above. Free limits apply and reset regularly; if Groq renames the model, " +
                "type the current id from the Groq console.",
            keyUrl = "https://console.groq.com/keys",
            freeTier = true
        ),
        AiProvider(
            id = CUSTOM,
            displayName = "Custom (OpenAI-compatible)",
            shortName = "Custom",
            kind = AiProviderKind.OPENAI_COMPATIBLE,
            defaultBaseUrl = "",
            defaultModel = "",
            suggestedModels = emptyList(),
            keyHint = "your gateway key (if any)",
            notes = "Any OpenAI-compatible gateway: paste its base URL (ending in /v1), key and model. Works with self-hosted or local servers reachable from the headset.",
            baseUrlEditable = true
        )
    )

    fun byId(id: String): AiProvider =
        all.firstOrNull { it.id == id } ?: all.first()

    /** Model pre-selected by the Free Starter walkthrough for each free route. */
    val FREE_STARTER_MODELS: Map<String, String> = mapOf(
        OPENROUTER to "openrouter/free",
        GEMINI to "gemini-2.5-flash-lite",
        GROQ to "meta-llama/llama-4-scout-17b-16e-instruct"
    )

    fun freeStarterModel(providerId: String): String =
        FREE_STARTER_MODELS[providerId] ?: byId(providerId).defaultModel

    /** Resolves the currently selected provider, its saved key, model and base URL. */
    fun resolve(settings: SecureSettings): AiEndpoint {
        val provider = byId(settings.getSelectedProviderId())
        return AiEndpoint(
            provider = provider,
            apiKey = settings.getApiKey(provider.id).orEmpty(),
            model = settings.getModel(provider.id),
            baseUrl = settings.getBaseUrl(provider.id)
        )
    }

    /**
     * True when this endpoint rides a free allowance: a free-tier provider, or an
     * OpenRouter free model. Only free endpoints ever auto-fall-back, so a paid
     * provider can never surprise-spend on another service.
     */
    fun isFreeEndpoint(endpoint: AiEndpoint): Boolean {
        if (endpoint.provider.freeTier) return true
        if (endpoint.provider.id != OPENROUTER) return false
        val model = endpoint.resolvedModel()
        return model == "openrouter/free" || model.endsWith(":free")
    }

    /**
     * Ordered backup endpoints to try when [primary] reports quota/rate-limit.
     * Uses only keys the user has already saved (plus other free models on the
     * same OpenRouter key). Capped at 3 so a dead quota doesn't stall a reply.
     */
    fun freeFallbacks(settings: SecureSettings, primary: AiEndpoint): List<AiEndpoint> {
        if (!isFreeEndpoint(primary)) return emptyList()

        val out = mutableListOf<AiEndpoint>()

        fun add(candidate: AiEndpoint) {
            if (candidate.apiKey.isBlank()) return
            if (
                candidate.provider.id == primary.provider.id &&
                candidate.resolvedModel() == primary.resolvedModel()
            ) return
            if (out.any {
                    it.provider.id == candidate.provider.id &&
                        it.resolvedModel() == candidate.resolvedModel()
                }
            ) return
            out.add(candidate)
        }

        if (primary.provider.id == OPENROUTER) {
            for (model in OPENROUTER_FREE_VISION_MODELS) {
                add(
                    AiEndpoint(
                        provider = primary.provider,
                        apiKey = primary.apiKey,
                        model = model,
                        baseUrl = primary.resolvedBaseUrl()
                    )
                )
            }
        }

        for (provider in all.filter { it.freeTier }) {
            if (provider.id == primary.provider.id) continue
            val key = settings.getApiKey(provider.id).orEmpty()
            if (key.isBlank()) continue
            add(
                AiEndpoint(
                    provider = provider,
                    apiKey = key,
                    model = settings.getModel(provider.id),
                    baseUrl = settings.getBaseUrl(provider.id)
                )
            )
        }

        if (primary.provider.id != OPENROUTER) {
            val openRouterKey = settings.getApiKey(OPENROUTER).orEmpty()
            if (openRouterKey.isNotBlank()) {
                val openRouter = byId(OPENROUTER)
                add(
                    AiEndpoint(
                        provider = openRouter,
                        apiKey = openRouterKey,
                        model = "openrouter/free",
                        baseUrl = openRouter.defaultBaseUrl
                    )
                )
            }
        }

        return out.take(3)
    }

    fun endpoint(
        provider: AiProvider,
        apiKey: String,
        model: String,
        customBaseUrl: String = ""
    ): AiEndpoint = AiEndpoint(
        provider = provider,
        apiKey = apiKey.trim(),
        model = model.trim(),
        baseUrl = if (provider.id == CUSTOM) customBaseUrl else provider.defaultBaseUrl
    )
}
