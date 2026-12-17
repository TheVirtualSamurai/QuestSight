package com.tj.questsight

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureSettings(private val context: Context) {
    companion object {
        private const val KEY_ALIAS = "QuestSightOpenAIKey"
        private const val PREFS = "questsight_secure_settings"
        private const val PREF_CIPHERTEXT = "api_key_ciphertext"
        private const val PREF_IV = "api_key_iv"
        private const val PREF_MODEL = "model"
        private const val PREF_FULL_VISION = "full_vision"
        private const val PREF_VOICE_REPLIES = "voice_replies"
        private const val PREF_TTS_VOICE = "tts_voice"
        private const val PREF_VOICE_MODE = "voice_mode"
        private const val PREF_BARGE_IN = "barge_in"
        private const val PREF_WAKE_ACK_SOUND = "wake_ack_sound"
        private const val PREF_UI_OPACITY = "ui_opacity"
        private const val PREF_THEME = "theme"
        private const val PREF_PROVIDER = "ai_provider"
        private const val PREF_CUSTOM_BASE_URL = "custom_base_url"
        private const val PREF_MODEL_PREFIX = "model_"

        private const val DEFAULT_MODEL = "gpt-4o-mini"
        private const val DEFAULT_TTS_VOICE = "alloy"
        private const val DEFAULT_THEME = "default"
    }

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null)
        if (existing is SecretKey) return existing

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    // The legacy OpenAI key/model keep their original pref names so existing
    // installs keep working untouched; other providers get suffixed keys.
    private fun ciphertextPref(providerId: String): String =
        if (providerId == AiProviders.OPENAI) PREF_CIPHERTEXT else "${PREF_CIPHERTEXT}_$providerId"

    private fun ivPref(providerId: String): String =
        if (providerId == AiProviders.OPENAI) PREF_IV else "${PREF_IV}_$providerId"

    fun saveApiKey(providerId: String, apiKey: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())

        val encrypted = cipher.doFinal(apiKey.trim().toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString(ciphertextPref(providerId), Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .putString(ivPref(providerId), Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()
    }

    fun saveApiKey(apiKey: String) = saveApiKey(getSelectedProviderId(), apiKey)

    fun getApiKey(providerId: String): String? {
        val encryptedB64 = prefs.getString(ciphertextPref(providerId), null) ?: return null
        val ivB64 = prefs.getString(ivPref(providerId), null) ?: return null

        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateSecretKey(),
                GCMParameterSpec(128, Base64.decode(ivB64, Base64.NO_WRAP))
            )
            val plain = cipher.doFinal(Base64.decode(encryptedB64, Base64.NO_WRAP))
            String(plain, Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    fun getApiKey(): String? = getApiKey(getSelectedProviderId())

    /** OpenAI key, regardless of the selected chat provider. Voice transcription/TTS use this. */
    fun getOpenAiApiKey(): String? = getApiKey(AiProviders.OPENAI)

    fun hasApiKey(providerId: String): Boolean = !getApiKey(providerId).isNullOrBlank()

    fun hasApiKey(): Boolean = hasApiKey(getSelectedProviderId())

    fun hasOpenAiApiKey(): Boolean = hasApiKey(AiProviders.OPENAI)

    fun clearApiKey(providerId: String) {
        prefs.edit()
            .remove(ciphertextPref(providerId))
            .remove(ivPref(providerId))
            .apply()
    }

    fun clearApiKey() = clearApiKey(getSelectedProviderId())

    fun saveModel(providerId: String, model: String) {
        val value = model.trim()
        val editor = prefs.edit()
        if (providerId == AiProviders.OPENAI) {
            editor.putString(PREF_MODEL, value)
        }
        editor.putString(PREF_MODEL_PREFIX + providerId, value).apply()
    }

    fun saveModel(model: String) = saveModel(getSelectedProviderId(), model)

    fun getModel(providerId: String): String {
        val perProvider = prefs.getString(PREF_MODEL_PREFIX + providerId, null)
        if (!perProvider.isNullOrBlank()) return perProvider
        if (providerId == AiProviders.OPENAI) {
            return prefs.getString(PREF_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL
        }
        return AiProviders.byId(providerId).defaultModel
    }

    fun getModel(): String = getModel(getSelectedProviderId())

    fun saveSelectedProvider(providerId: String) {
        prefs.edit().putString(PREF_PROVIDER, providerId).apply()
    }

    fun getSelectedProviderId(): String =
        prefs.getString(PREF_PROVIDER, AiProviders.OPENAI) ?: AiProviders.OPENAI

    fun saveCustomBaseUrl(baseUrl: String) {
        prefs.edit().putString(PREF_CUSTOM_BASE_URL, baseUrl.trim()).apply()
    }

    fun getCustomBaseUrl(): String =
        prefs.getString(PREF_CUSTOM_BASE_URL, "") ?: ""

    fun getBaseUrl(providerId: String): String =
        if (providerId == AiProviders.CUSTOM) getCustomBaseUrl()
        else AiProviders.byId(providerId).defaultBaseUrl

    fun saveFullVision(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_FULL_VISION, enabled).apply()
    }

    fun getFullVision(): Boolean =
        prefs.getBoolean(PREF_FULL_VISION, false)

    fun saveVoiceReplies(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_VOICE_REPLIES, enabled).apply()
    }

    fun getVoiceReplies(): Boolean =
        prefs.getBoolean(PREF_VOICE_REPLIES, true)

    fun saveTtsVoice(voice: String) {
        prefs.edit().putString(PREF_TTS_VOICE, voice.trim()).apply()
    }

    fun getTtsVoice(): String =
        prefs.getString(PREF_TTS_VOICE, DEFAULT_TTS_VOICE) ?: DEFAULT_TTS_VOICE

    fun saveVoiceMode(mode: String) {
        prefs.edit().putString(PREF_VOICE_MODE, mode).apply()
    }

    fun getVoiceMode(): String =
        prefs.getString(PREF_VOICE_MODE, VoiceRuntime.MODE_OFF) ?: VoiceRuntime.MODE_OFF


    fun saveBargeIn(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_BARGE_IN, enabled).apply()
    }

    fun getBargeIn(): Boolean =
        prefs.getBoolean(PREF_BARGE_IN, false)

    fun saveWakeAckSound(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_WAKE_ACK_SOUND, enabled).apply()
    }

    fun getWakeAckSound(): Boolean =
        prefs.getBoolean(PREF_WAKE_ACK_SOUND, true)

    fun saveUiOpacity(value: Float) {
        prefs.edit().putFloat(PREF_UI_OPACITY, value.coerceIn(0.55f, 1.0f)).apply()
    }

    fun getUiOpacity(): Float =
        prefs.getFloat(PREF_UI_OPACITY, 0.94f).coerceIn(0.55f, 1.0f)


    fun saveTheme(themeId: String) {
        prefs.edit().putString(PREF_THEME, themeId.trim()).apply()
    }

    fun getTheme(): String =
        prefs.getString(PREF_THEME, DEFAULT_THEME) ?: DEFAULT_THEME

}
