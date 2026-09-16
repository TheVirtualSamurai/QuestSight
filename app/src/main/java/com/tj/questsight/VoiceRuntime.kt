package com.tj.questsight

object VoiceRuntime {
    const val MODE_OFF = "off"
    const val MODE_WAKE = "wake"
    const val MODE_LIVE = "live"

    @Volatile var mode: String = MODE_OFF
    @Volatile var status: String = "Voice standby"
    @Volatile var lastTranscript: String = ""
    @Volatile var lastAnswer: String = ""
    @Volatile var isSpeaking: Boolean = false
}

data class ConversationTurn(
    val user: String,
    val assistant: String
)

object ConversationStore {
    private val turns = ArrayDeque<ConversationTurn>()

    @Synchronized
    fun add(user: String, assistant: String) {
        turns.addLast(ConversationTurn(user.trim(), assistant.trim()))
        while (turns.size > 6) {
            turns.removeFirst()
        }
    }

    @Synchronized
    fun promptHistory(): String =
        turns.joinToString("\n\n") {
            "User: ${it.user}\nAssistant: ${it.assistant}"
        }

    @Synchronized
    fun clear() {
        turns.clear()
    }
}
