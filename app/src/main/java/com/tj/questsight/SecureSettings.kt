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
        private const val PREF_UI_OPACITY = "ui_opacity"

        private const val DEFAULT_MODEL = "gpt-4o-mini"
        private const val DEFAULT_TTS_VOICE = "alloy"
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

    fun saveApiKey(apiKey: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())

        val encrypted = cipher.doFinal(apiKey.toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString(PREF_CIPHERTEXT, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .putString(PREF_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()
    }

    fun getApiKey(): String? {
        val encryptedB64 = prefs.getString(PREF_CIPHERTEXT, null) ?: return null
        val ivB64 = prefs.getString(PREF_IV, null) ?: return null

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

    fun hasApiKey(): Boolean = !getApiKey().isNullOrBlank()

    fun clearApiKey() {
        prefs.edit()
            .remove(PREF_CIPHERTEXT)
            .remove(PREF_IV)
            .apply()
    }

    fun saveModel(model: String) {
        prefs.edit().putString(PREF_MODEL, model.trim()).apply()
    }

    fun getModel(): String =
        prefs.getString(PREF_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL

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

    fun saveUiOpacity(value: Float) {
        prefs.edit().putFloat(PREF_UI_OPACITY, value.coerceIn(0.55f, 1.0f)).apply()
    }

    fun getUiOpacity(): Float =
        prefs.getFloat(PREF_UI_OPACITY, 0.94f).coerceIn(0.55f, 1.0f)

}
