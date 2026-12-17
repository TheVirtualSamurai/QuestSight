package com.tj.questsight

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.IBinder
import kotlinx.coroutines.*
import java.util.Locale

class VoiceAssistantService : Service() {
    companion object {
        const val ACTION_START_WAKE = "START_WAKE"
        const val ACTION_START_LIVE = "START_LIVE"
        const val ACTION_STOP = "STOP_VOICE"
        private const val CHANNEL_ID = "voice_assistant"
        private const val NOTIFICATION_ID = 22
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var listeningJob: Job? = null
    private var speechJob: Job? = null
    private var segmenter: SpeechSegmenter? = null
    private var player: VoicePlayer? = null
    private var deviceTts: DeviceTtsPlayer? = null
    private var acknowledgementPlayer: MediaPlayer? = null

    @Volatile
    private var abortListening = false

    @Volatile
    private var ignoreMicUntilMs = 0L

    @Volatile
    private var acknowledgementIgnoreUntilMs = 0L

    private var awaitingWakeFollowupUntilMs = 0L
    private var lastSpokenText = ""
    private var speechEndedAtMs = 0L
    @Volatile private var speechSerial = 0L

    override fun onCreate() {
        super.onCreate()
        player = VoicePlayer(this)
        deviceTts = DeviceTtsPlayer(this)

        // The acknowledgement chime is created on demand with MediaPlayer.
        // This is more reliable on Quest than SoundPool for this short effect.


        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopVoice()
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_START_WAKE -> {
                startForeground(
                    NOTIFICATION_ID,
                    buildNotification("Hey GPT mode — listening")
                )
                startMode(VoiceRuntime.MODE_WAKE)
            }

            ACTION_START_LIVE -> {
                startForeground(
                    NOTIFICATION_ID,
                    buildNotification("Live conversation — listening")
                )
                startMode(VoiceRuntime.MODE_LIVE)
            }

            else -> {
                val savedMode = SecureSettings(this).getVoiceMode()

                if (
                    savedMode == VoiceRuntime.MODE_WAKE ||
                    savedMode == VoiceRuntime.MODE_LIVE
                ) {
                    startForeground(
                        NOTIFICATION_ID,
                        buildNotification(
                            if (savedMode == VoiceRuntime.MODE_WAKE) {
                                "Hey GPT mode — listening"
                            } else {
                                "Live conversation — listening"
                            }
                        )
                    )
                    startMode(savedMode)
                } else {
                    stopSelf()
                }
            }
        }

        return START_STICKY
    }

    private fun startMode(mode: String) {
        val settings = SecureSettings(this)
        settings.saveVoiceMode(mode)

        VoiceRuntime.mode = mode
        restoreListeningStatus()

        abortListening = true
        listeningJob?.cancel()
        segmenter?.close()

        abortListening = false
        segmenter = SpeechSegmenter()

        listeningJob = scope.launch {
            try {
                segmenter?.open()

                while (isActive && !abortListening) {
                    val currentSettings = SecureSettings(this@VoiceAssistantService)
                    val bargeIn = currentSettings.getBargeIn()

                    val pcm = segmenter?.nextUtterance(
                        shouldAbort = {
                            abortListening || !isActive
                        },
                        shouldIgnore = {
                            val now = System.currentTimeMillis()
                            val voiceOutputActive =
                                VoiceRuntime.isSpeaking ||
                                    speechJob?.isActive == true

                            now < acknowledgementIgnoreUntilMs ||
                                (!bargeIn && voiceOutputActive) ||
                                (!bargeIn && now < ignoreMicUntilMs)
                        }
                    ) ?: continue

                    processUtterance(pcm)
                }
            } catch (e: Exception) {
                VoiceRuntime.status =
                    "Microphone error: ${e.message ?: "capture failed"}"
            } finally {
                segmenter?.close()
            }
        }
    }

    private suspend fun processUtterance(pcm: ByteArray) {
        val settings = SecureSettings(this)
        val endpoint = AiProviders.resolve(settings)
        // Transcription/TTS are OpenAI services; chat/vision use the selected provider.
        val voiceKey = settings.getOpenAiApiKey()

        if (voiceKey.isNullOrBlank()) {
            VoiceRuntime.status =
                if (endpoint.apiKey.isBlank() && endpoint.resolvedModel().isBlank()) {
                    "No API key saved"
                } else {
                    "Voice needs an OpenAI key (save one under OpenAI in Settings); " +
                        "typed chat uses ${endpoint.provider.shortName}"
                }
            return
        }

        VoiceRuntime.status = "Hearing you…"

        val transcript = try {
            OpenAIVoiceApi.transcribePcm(
                context = this,
                apiKey = voiceKey,
                pcm = pcm
            ).trim()
        } catch (e: Exception) {
            VoiceRuntime.status =
                "Transcription error: ${e.message ?: "failed"}"
            return
        }

        if (transcript.isBlank()) {
            restoreListeningStatus()
            return
        }

        val now = System.currentTimeMillis()
        val nearRecentSpeech =
            VoiceRuntime.isSpeaking ||
                speechJob?.isActive == true ||
                now - speechEndedAtMs < 4_000L

        // AEC removes most speaker feedback. This second filter catches the common
        // case where our own spoken answer is still transcribed by the headset mic.
        if (
            nearRecentSpeech &&
            looksLikeEcho(transcript, lastSpokenText)
        ) {
            if (!VoiceRuntime.isSpeaking) {
                restoreListeningStatus()
            }
            return
        }

        val bargeIn = settings.getBargeIn()
        val voiceOutputActive =
            VoiceRuntime.isSpeaking ||
                speechJob?.isActive == true

        if (voiceOutputActive) {
            if (!bargeIn) {
                return
            }

            interruptSpeech()
            VoiceRuntime.status = "Interrupted • thinking…"
        }

        VoiceRuntime.lastTranscript = transcript

        val mode = VoiceRuntime.mode
        var userMessage = transcript

        if (mode == VoiceRuntime.MODE_WAKE) {
            val stripped = stripWakePhrase(transcript)

            if (stripped != null) {
                if (stripped.isBlank()) {
                    if (settings.getWakeAckSound()) {
                        playWakeAcknowledgement()
                    }
                    awaitingWakeFollowupUntilMs = now + 9_000L
                    VoiceRuntime.status =
                        "Received • listening for your question…"
                    return
                }

                userMessage = stripped
                awaitingWakeFollowupUntilMs = 0L
            } else if (now <= awaitingWakeFollowupUntilMs) {
                userMessage = transcript
                awaitingWakeFollowupUntilMs = 0L
            } else {
                VoiceRuntime.status = "Listening for “Hey GPT”"
                return
            }

            if (settings.getWakeAckSound()) {
                playWakeAcknowledgement()
            }
            VoiceRuntime.status = "Received • thinking…"
        }

        answerUser(
            userMessage = userMessage,
            settings = settings,
            endpoint = endpoint,
            voiceKey = voiceKey,
            mode = mode
        )
    }

    private suspend fun answerUser(
        userMessage: String,
        settings: SecureSettings,
        endpoint: AiEndpoint,
        voiceKey: String,
        mode: String
    ) {
        VoiceRuntime.status = "Thinking…"

        val explicitVision = asksToLook(userMessage)

        val shouldAttachVision =
            CaptureStore.sharingActive &&
                (
                    mode == VoiceRuntime.MODE_WAKE ||
                        explicitVision ||
                        settings.getFullVision()
                    )

        val frame =
            if (shouldAttachVision) {
                CaptureStore.latestJpeg?.copyOf()
            } else {
                null
            }

        val answer = try {
            AiClient.ask(
                context = this,
                endpoint = endpoint,
                fallbacks = AiProviders.freeFallbacks(settings, endpoint),
                question = userMessage,
                jpeg = frame,
                visualMemory =
                    if (settings.getFullVision()) {
                        CaptureStore.visualMemory()
                    } else {
                        ""
                    },
                conversationHistory =
                    ConversationStore.promptHistory()
            )
        } catch (e: Exception) {
            VoiceRuntime.status =
                "Answer error: ${e.message ?: "request failed"}"
            return
        }

        ConversationStore.add(userMessage, answer)
        VoiceRuntime.lastAnswer = answer

        if (!settings.getVoiceReplies()) {
            restoreListeningStatus()
            return
        }

        lastSpokenText = answer

        speechJob?.cancel()
        player?.stop()

        speechSerial += 1L
        val mySpeechSerial = speechSerial

        speechJob = scope.launch {
            try {
                VoiceRuntime.status = "Preparing voice…"
                VoiceRuntime.isSpeaking = true
                VoiceRuntime.status =
                    if (settings.getBargeIn()) {
                        "Speaking • barge-in ready"
                    } else {
                        "Speaking…"
                    }

                // Free first: the headset's built-in on-device voice. It
                // speaks (and can be stopped by barge-in) with no credits;
                // paid OpenAI speech is only the backup if it is unavailable.
                val spokenFree = try {
                    deviceTts?.speakAndWait(answer) ?: false
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    false
                }

                if (!spokenFree) {
                    val speechFile = OpenAIVoiceApi.synthesize(
                        context = this@VoiceAssistantService,
                        apiKey = voiceKey,
                        text = answer,
                        voice = settings.getTtsVoice()
                    )

                    player?.playAndWait(speechFile)
                }
            } catch (_: CancellationException) {
                // Expected when the user barges in.
            } catch (e: Exception) {
                VoiceRuntime.status =
                    "Voice reply error: ${e.message ?: "failed"}"
            } finally {
                VoiceRuntime.isSpeaking = false
                speechEndedAtMs = System.currentTimeMillis()

                ignoreMicUntilMs =
                    if (settings.getBargeIn()) {
                        speechEndedAtMs + 150L
                    } else {
                        speechEndedAtMs + 650L
                    }

                if (mySpeechSerial == speechSerial) {
                    restoreListeningStatus()
                }
            }
        }
    }

    private fun playWakeAcknowledgement() {
        acknowledgementIgnoreUntilMs =
            System.currentTimeMillis() + 760L

        try {
            try {
                acknowledgementPlayer?.stop()
            } catch (_: Exception) {
            }

            try {
                acknowledgementPlayer?.release()
            } catch (_: Exception) {
            }

            acknowledgementPlayer = null

            val descriptor =
                resources.openRawResourceFd(R.raw.hey_gpt_ack)
                    ?: return

            val player =
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(
                                AudioAttributes.CONTENT_TYPE_SONIFICATION
                            )
                            .build()
                    )

                    setDataSource(
                        descriptor.fileDescriptor,
                        descriptor.startOffset,
                        descriptor.length
                    )
                    descriptor.close()

                    setVolume(0.45f, 0.45f)

                    setOnCompletionListener { completed ->
                        try {
                            completed.release()
                        } catch (_: Exception) {
                        }

                        if (acknowledgementPlayer === completed) {
                            acknowledgementPlayer = null
                        }
                    }

                    setOnErrorListener { failed, _, _ ->
                        try {
                            failed.release()
                        } catch (_: Exception) {
                        }

                        if (acknowledgementPlayer === failed) {
                            acknowledgementPlayer = null
                        }

                        true
                    }

                    prepare()
                    start()
                }

            acknowledgementPlayer = player
        } catch (_: Exception) {
            // The acknowledgement sound must never block voice processing.
        }
    }

    private fun interruptSpeech() {
        speechSerial += 1L
        speechJob?.cancel()
        speechJob = null
        player?.stop()
        deviceTts?.stop()
        VoiceRuntime.isSpeaking = false
        speechEndedAtMs = System.currentTimeMillis()
        ignoreMicUntilMs = speechEndedAtMs + 100L
    }

    private fun looksLikeEcho(
        transcript: String,
        spokenAnswer: String
    ): Boolean {
        if (spokenAnswer.isBlank()) return false

        fun normalize(s: String): List<String> =
            s.lowercase(Locale.US)
                .replace(Regex("[^a-z0-9' ]"), " ")
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }

        val heard = normalize(transcript)
        val spoken = normalize(spokenAnswer)

        if (heard.isEmpty() || spoken.isEmpty()) return false

        val heardText = heard.joinToString(" ")
        val spokenText = spoken.joinToString(" ")

        if (heard.size >= 3 && spokenText.contains(heardText)) {
            return true
        }

        if (heard.size < 4) return false

        val spokenSet = spoken.toSet()
        val overlap =
            heard.count { it in spokenSet }.toDouble() /
                heard.size.toDouble()

        return overlap >= 0.80
    }

    private fun stripWakePhrase(text: String): String? {
        val source = text.trim()

        val patterns = listOf(
            Regex(
                """(?i)^\s*(?:hey|okay|ok)\s+(?:chat\s*)?gpt[\s,.:;!?-]*(.*)$"""
            ),
            Regex(
                """(?i)^\s*(?:chat\s*)?gpt[\s,.:;!?-]+(.*)$"""
            )
        )

        for (pattern in patterns) {
            val match = pattern.find(source) ?: continue
            return match.groupValues
                .getOrElse(1) { "" }
                .trim()
        }

        return null
    }

    private fun asksToLook(text: String): Boolean {
        val t = text.lowercase(Locale.US)

        val cues = listOf(
            "look",
            "see",
            "screen",
            "what is this",
            "what's this",
            "whats this",
            "what am i looking",
            "where am i",
            "where is",
            "which way",
            "in front of me",
            "this door",
            "this lever",
            "this room",
            "this menu",
            "this map",
            "over there",
            "right here"
        )

        return cues.any { t.contains(it) }
    }

    private fun restoreListeningStatus() {
        VoiceRuntime.status =
            when (VoiceRuntime.mode) {
                VoiceRuntime.MODE_WAKE ->
                    "Listening for “Hey GPT”"

                VoiceRuntime.MODE_LIVE ->
                    "Live conversation listening"

                else ->
                    "Voice standby"
            }
    }

    private fun stopVoice() {
        abortListening = true

        listeningJob?.cancel()
        listeningJob = null

        interruptSpeech()

        segmenter?.close()
        segmenter = null

        VoiceRuntime.isSpeaking = false
        VoiceRuntime.mode = VoiceRuntime.MODE_OFF
        VoiceRuntime.status = "Voice standby"

        SecureSettings(this)
            .saveVoiceMode(VoiceRuntime.MODE_OFF)
    }

    override fun onDestroy() {
        stopVoice()

        try {
            acknowledgementPlayer?.stop()
        } catch (_: Exception) {
        }

        try {
            acknowledgementPlayer?.release()
        } catch (_: Exception) {
        }

        acknowledgementPlayer = null
        deviceTts?.shutdown()
        deviceTts = null
        scope.cancel()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        val manager =
            getSystemService(NotificationManager::class.java)

        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "QuestSight hands-free voice",
                NotificationManager.IMPORTANCE_LOW
            )
        )
    }

    private fun buildNotification(text: String): Notification {
        val launchIntent =
            packageManager.getLaunchIntentForPackage(packageName)

        val contentIntent =
            PendingIntent.getActivity(
                this,
                30,
                launchIntent,
                PendingIntent.FLAG_IMMUTABLE or
                    PendingIntent.FLAG_UPDATE_CURRENT
            )

        val stopIntent =
            Intent(
                this,
                VoiceAssistantService::class.java
            ).setAction(ACTION_STOP)

        val stopPendingIntent =
            PendingIntent.getService(
                this,
                31,
                stopIntent,
                PendingIntent.FLAG_IMMUTABLE or
                    PendingIntent.FLAG_UPDATE_CURRENT
            )

        return Notification.Builder(
            this,
            CHANNEL_ID
        )
            .setContentTitle("QuestSight")
            .setContentText(text)
            .setSmallIcon(
                android.R.drawable.ic_btn_speak_now
            )
            .setContentIntent(contentIntent)
            .addAction(
                Notification.Action.Builder(
                    null,
                    "Stop listening",
                    stopPendingIntent
                ).build()
            )
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
