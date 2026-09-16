package com.tj.questsight

object CaptureStore {
    @Volatile var latestJpeg: ByteArray? = null
    @Volatile var sharingActive: Boolean = false
    @Volatile var fullVisionEnabled: Boolean = false
    @Volatile var fullVisionStatus: String = "On-demand vision"
    @Volatile var latestObservation: String = ""

    private val observations = ArrayDeque<String>()

    @Synchronized
    fun addObservation(observation: String) {
        val clean = observation.trim()
        if (clean.isBlank()) return

        observations.addLast(clean)
        while (observations.size > 8) {
            observations.removeFirst()
        }
        latestObservation = clean
    }

    @Synchronized
    fun visualMemory(): String =
        observations.joinToString(separator = "\n")

    @Synchronized
    fun clearVisualMemory() {
        observations.clear()
        latestObservation = ""
    }
}
