package com.tj.questsight

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Parchment = Color(0xFFE8D7B2)
private val ParchmentLight = Color(0xFFF3E7CA)
private val ParchmentDark = Color(0xFFC4A979)
private val MapInk = Color(0xFF5B472C)
private val MapInkSoft = Color(0xFF806A48)
private val CyberBg = Color(0xFF0B0710)
private val CyberPanel = Color(0xFF140C1B)
private val CyberCyan = Color(0xFF40F5FF)
private val CyberPink = Color(0xFFFF2FCF)
private val CyberYellow = Color(0xFFFFE550)
private val PipBlack = Color(0xFF061006)
private val PipPanel = Color(0xFF0A180A)
private val PipGreen = Color(0xFF9CFF75)
private val PipGreenDim = Color(0xFF55A44A)
private val SamuraiBlack = Color(0xFF08070D)
private val SamuraiPanel = Color(0xFF11101A)
private val SamuraiCyan = Color(0xFF2AF2F2)
private val SamuraiPink = Color(0xFFFF2FDB)
private val SamuraiPurple = Color(0xFF7A4CFF)
private val ArcaneBg = Color(0xFF0C0712)
private val ArcanePanel = Color(0xFF171020)
private val ArcaneLavender = Color(0xFFD7B7FF)
private val ArcaneViolet = Color(0xFF8E62FF)
private val ArcaneGold = Color(0xFFD7B86D)
private val SciBg = Color(0xFF061017)
private val SciPanel = Color(0xFF0A1822)
private val SciCyan = Color(0xFF6CE7FF)
private val SciBlue = Color(0xFF2C8BFF)
private val SciDim = Color(0xFF315463)
private val MinimalBlack = Color(0xFF070707)
private val MinimalPanel = Color(0xFF111111)
private val MinimalLine = Color(0xFF2B2B2B)
private val MinimalText = Color(0xFFF4F4F4)
private val MinimalSoft = Color(0xFF9B9B9B)

private val TornParchmentShape = GenericShape { size, _ ->
    val x0 = 7f
    val y0 = 7f
    moveTo(22f, y0)
    lineTo(size.width * 0.16f, 3f)
    lineTo(size.width * 0.31f, 10f)
    lineTo(size.width * 0.49f, 4f)
    lineTo(size.width * 0.65f, 9f)
    lineTo(size.width * 0.82f, 2f)
    lineTo(size.width - 28f, 8f)
    lineTo(size.width - 5f, 25f)
    lineTo(size.width - 9f, size.height * 0.18f)
    lineTo(size.width - 3f, size.height * 0.36f)
    lineTo(size.width - 10f, size.height * 0.54f)
    lineTo(size.width - 4f, size.height * 0.73f)
    lineTo(size.width - 11f, size.height - 28f)
    lineTo(size.width - 27f, size.height - 6f)
    lineTo(size.width * 0.83f, size.height - 10f)
    lineTo(size.width * 0.67f, size.height - 4f)
    lineTo(size.width * 0.49f, size.height - 11f)
    lineTo(size.width * 0.31f, size.height - 4f)
    lineTo(size.width * 0.16f, size.height - 10f)
    lineTo(24f, size.height - 5f)
    lineTo(6f, size.height - 28f)
    lineTo(10f, size.height * 0.76f)
    lineTo(3f, size.height * 0.58f)
    lineTo(9f, size.height * 0.39f)
    lineTo(4f, size.height * 0.20f)
    lineTo(x0, 26f)
    close()
}

private val CyberPanelShape = GenericShape { size, _ ->
    moveTo(18f, 0f)
    lineTo(size.width - 62f, 0f)
    lineTo(size.width - 38f, 22f)
    lineTo(size.width, 22f)
    lineTo(size.width, size.height - 32f)
    lineTo(size.width - 28f, size.height)
    lineTo(42f, size.height)
    lineTo(0f, size.height - 42f)
    lineTo(0f, 18f)
    close()
}

private data class BespokePalette(
    val bg: Color,
    val panel: Color,
    val text: Color,
    val secondary: Color,
    val accent: Color,
    val accent2: Color
)

@Composable
fun BespokeMainUi(
    themeId: String,
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot,
    opacity: Float,
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit,
    onStartVision: () -> Unit,
    onStopVision: () -> Unit,
    voiceRuntimeStatus: String,
    visionStatus: String,
    latestObservation: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
  Column(modifier = Modifier.fillMaxSize()) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
    ) {
    when (themeId) {
        "nordic" -> SkyrimUi(
            activePage, onPage, onSettings, sharing, usage, opacity,
            fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
            voiceReplies, onVoiceReplies, bargeIn, onBargeIn,
            onStartVision, onStopVision, voiceRuntimeStatus,
            visionStatus, latestObservation, manualStatus, manualRecording,
            busy, onManualTalk, messages, question, onQuestion, onSend, manualEnabled
        )
        "cyberpunk" -> CyberpunkUi(
            activePage, onPage, onSettings, sharing, usage, opacity,
            fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
            voiceReplies, onVoiceReplies, bargeIn, onBargeIn,
            onStartVision, onStopVision, voiceRuntimeStatus,
            visionStatus, latestObservation, manualStatus, manualRecording,
            busy, onManualTalk, messages, question, onQuestion, onSend, manualEnabled
        )
        "wasteland" -> PipBoyUi(
            activePage, onPage, onSettings, sharing, usage, opacity,
            fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
            voiceReplies, onVoiceReplies, bargeIn, onBargeIn,
            onStartVision, onStopVision, voiceRuntimeStatus,
            visionStatus, latestObservation, manualStatus, manualRecording,
            busy, onManualTalk, messages, question, onQuestion, onSend, manualEnabled
        )
        "virtualsamurai" -> VirtualSamuraiUi(
            activePage, onPage, onSettings, sharing, usage, opacity,
            fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
            voiceReplies, onVoiceReplies, bargeIn, onBargeIn,
            onStartVision, onStopVision, voiceRuntimeStatus,
            visionStatus, latestObservation, manualStatus, manualRecording,
            busy, onManualTalk, messages, question, onQuestion, onSend, manualEnabled
        )
        "arcane" -> ArcaneUi(
            activePage, onPage, onSettings, sharing, usage, opacity,
            fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
            voiceReplies, onVoiceReplies, bargeIn, onBargeIn,
            onStartVision, onStopVision, voiceRuntimeStatus,
            visionStatus, latestObservation, manualStatus, manualRecording,
            busy, onManualTalk, messages, question, onQuestion, onSend, manualEnabled
        )
        "scifi" -> SciFiUi(
            activePage, onPage, onSettings, sharing, usage, opacity,
            fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
            voiceReplies, onVoiceReplies, bargeIn, onBargeIn,
            onStartVision, onStopVision, voiceRuntimeStatus,
            visionStatus, latestObservation, manualStatus, manualRecording,
            busy, onManualTalk, messages, question, onQuestion, onSend, manualEnabled
        )
        else -> MinimalDarkUi(
            activePage, onPage, onSettings, sharing, usage, opacity,
            fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
            voiceReplies, onVoiceReplies, bargeIn, onBargeIn,
            onStartVision, onStopVision, voiceRuntimeStatus,
            visionStatus, latestObservation, manualStatus, manualRecording,
            busy, onManualTalk, messages, question, onQuestion, onSend, manualEnabled
        )
    }
    }

    // Same live credit warning as the default theme's top bar, so FULL
    // Vision / Live Conversation can't burn API credits unnoticed here either.
    ApiCostWarning(
        fullVision = fullVision,
        voiceMode = voiceMode,
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    )
  }
}

@Composable
private fun SkyrimUi(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot,
    opacity: Float,
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit,
    onStartVision: () -> Unit,
    onStopVision: () -> Unit,
    voiceRuntimeStatus: String,
    visionStatus: String,
    latestObservation: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .clip(TornParchmentShape)
            .background(Parchment.copy(alpha = opacity))
    ) {
        ThemeBackdrop("nordic", Modifier.matchParentSize(), opacity)
        SkyrimPaperTexture(Modifier.matchParentSize())

        Row(Modifier.fillMaxSize()) {
            SkyrimSidebar(
                activePage = activePage,
                onPage = onPage,
                onSettings = onSettings,
                sharing = sharing,
                usage = usage
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 12.dp, end = 20.dp, top = 16.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "QuestSight Field Journal",
                            color = MapInk,
                            fontFamily = FontFamily.Cursive,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp
                        )
                        Text(
                            "Notes from the road",
                            color = MapInkSoft,
                            fontFamily = FontFamily.Serif,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        if (sharing) "VISION MARKED" else "VISION DORMANT",
                        color = if (sharing) Color(0xFF35623A) else MapInkSoft,
                        fontFamily = FontFamily.Serif,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                SkyrimControls(
                    fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
                    voiceReplies, onVoiceReplies, bargeIn, onBargeIn
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkyrimInkButton(if (sharing) "Vision Active" else "Start Vision", onStartVision, true)
                    SkyrimInkButton("Stop Vision", onStopVision, sharing)
                    if (voiceMode != VoiceRuntime.MODE_OFF) {
                        SkyrimSmallNote(voiceRuntimeStatus)
                    }
                }

                SkyrimPage(
                    modifier = Modifier.weight(1f),
                    page = activePage,
                    sharing = sharing,
                    fullVision = fullVision,
                    visionStatus = visionStatus,
                    latestObservation = latestObservation,
                    voiceMode = voiceMode,
                    voiceRuntimeStatus = voiceRuntimeStatus,
                    manualStatus = manualStatus,
                    manualRecording = manualRecording,
                    busy = busy,
                    bargeIn = bargeIn,
                    onManualTalk = onManualTalk,
                    messages = messages,
                    question = question,
                    onQuestion = onQuestion,
                    onSend = onSend,
                    manualEnabled = manualEnabled
                )
            }
        }
    }
}

@Composable
private fun SkyrimPaperTexture(modifier: Modifier) {
    Canvas(modifier = modifier) {
        for (i in 0..54) {
            val y = size.height * i / 54f
            drawLine(
                color = Color(0xFF7A6545).copy(alpha = 0.035f),
                start = androidx.compose.ui.geometry.Offset(0f, y),
                end = androidx.compose.ui.geometry.Offset(size.width, y + (i % 3 - 1) * 4f),
                strokeWidth = 1f
            )
        }
        for (i in 0..11) {
            val x = size.width * (0.12f + i * 0.07f)
            drawCircle(
                color = Color(0xFF755A36).copy(alpha = 0.025f),
                radius = 18f + (i % 4) * 9f,
                center = androidx.compose.ui.geometry.Offset(x, size.height * (0.15f + (i % 5) * 0.16f))
            )
        }
    }
}

@Composable
private fun SkyrimSidebar(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot
) {
    Column(
        modifier = Modifier
            .width(205.dp)
            .fillMaxHeight()
            .background(ParchmentDark.copy(alpha = 0.28f))
            .padding(start = 24.dp, end = 14.dp, top = 28.dp, bottom = 20.dp)
    ) {
        Text(
            "QUESTSIGHT",
            color = MapInk,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            letterSpacing = 1.2.sp
        )
        Text(
            "traveler's journal",
            color = MapInkSoft,
            fontFamily = FontFamily.Cursive,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(28.dp))

        SkyrimMenuItem("Chat", activePage == "Chat") { onPage("Chat") }
        SkyrimMenuItem("Sight", activePage == "Vision") { onPage("Vision") }
        SkyrimMenuItem("Voice", activePage == "Voice") { onPage("Voice") }
        SkyrimMenuItem("Guide", activePage == "Help") { onPage("Help") }
        SkyrimMenuItem("Settings", false, onSettings)

        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = MapInk.copy(alpha = 0.25f))
        Spacer(Modifier.height(10.dp))
        Text(
            if (sharing) "◈ sight is awake" else "◇ sight sleeps",
            color = if (sharing) Color(0xFF416946) else MapInkSoft,
            fontFamily = FontFamily.Cursive,
            fontSize = 12.sp
        )
        Text(
            "${formatBespoke(usage.totalTokens)} tokens today",
            color = MapInkSoft,
            fontFamily = FontFamily.Serif,
            fontSize = 10.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "v0.16.0 • The Virtual Samurai",
            color = MapInkSoft.copy(alpha = 0.85f),
            fontFamily = FontFamily.Serif,
            fontSize = 8.sp
        )
    }
}

@Composable
private fun SkyrimMenuItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (selected) "✦" else "·",
            color = MapInk,
            fontSize = 14.sp,
            modifier = Modifier.width(22.dp)
        )
        Text(
            label,
            color = if (selected) MapInk else MapInkSoft,
            fontFamily = FontFamily.Cursive,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (selected) 19.sp else 17.sp
        )
    }
}

@Composable
private fun SkyrimControls(
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SkyrimToggleNote("Sight", if (fullVision) "Full" else "Asked", fullVision, onFullVision)
        SkyrimToggleNote("Hey GPT", "Wake", voiceMode == VoiceRuntime.MODE_WAKE, onWakeMode)
        SkyrimToggleNote("Live", "Talk", voiceMode == VoiceRuntime.MODE_LIVE, onLiveMode)
        SkyrimToggleNote("Replies", "Spoken", voiceReplies, onVoiceReplies)
        SkyrimToggleNote("Interrupt", "Barge", bargeIn, onBargeIn)
    }
}

@Composable
private fun SkyrimToggleNote(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(ParchmentLight.copy(alpha = 0.75f))
            .border(1.dp, MapInk.copy(alpha = 0.20f), RoundedCornerShape(4.dp))
            .clickable { onChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(title, color = MapInk, fontFamily = FontFamily.Cursive, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(
            (if (checked) "☒ " else "☐ ") + subtitle,
            color = MapInkSoft,
            fontFamily = FontFamily.Serif,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun SkyrimInkButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    TextButton(enabled = enabled, onClick = onClick) {
        Text(
            "[ $text ]",
            color = if (enabled) MapInk else MapInkSoft.copy(alpha = 0.5f),
            fontFamily = FontFamily.Cursive,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun SkyrimSmallNote(text: String) {
    Text(
        text,
        modifier = Modifier
            .background(ParchmentLight.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        color = Color(0xFF416946),
        fontFamily = FontFamily.Serif,
        fontSize = 9.sp
    )
}

@Composable
private fun SkyrimPage(
    modifier: Modifier,
    page: String,
    sharing: Boolean,
    fullVision: Boolean,
    visionStatus: String,
    latestObservation: String,
    voiceMode: String,
    voiceRuntimeStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    bargeIn: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(TornParchmentShape)
            .background(ParchmentLight.copy(alpha = 0.78f))
            .border(1.dp, MapInk.copy(alpha = 0.18f), TornParchmentShape)
            .padding(18.dp)
    ) {
        when (page) {
            "Vision" -> SkyrimTextPage(
                "Sight Notes",
                listOf(
                    if (sharing) "The sight spell is active." else "The sight spell is dormant. Start Vision above.",
                    if (fullVision) "Full Sight: the scene is sampled repeatedly." else "Asked Sight: the current scene is examined only when needed.",
                    "Status: $visionStatus",
                    if (latestObservation.isNotBlank()) "Latest memory: $latestObservation" else "No visual memory written yet."
                )
            )
            "Voice" -> SkyrimVoicePage(voiceMode, voiceRuntimeStatus, manualStatus, manualRecording, busy, bargeIn, onManualTalk)
            "Help" -> SkyrimHelpPage()
            else -> SkyrimChatPage(messages, question, onQuestion, onSend, onManualTalk, manualRecording, busy, manualEnabled)
        }
    }
}

@Composable
private fun SkyrimTextPage(title: String, lines: List<String>) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Text(title, color = MapInk, fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold, fontSize = 25.sp)
        HorizontalDivider(color = MapInk.copy(alpha = 0.22f))
        lines.forEach {
            Text("• $it", color = MapInkSoft, fontFamily = FontFamily.Serif, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun SkyrimChatPage(
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    onTalk: () -> Unit,
    manualRecording: Boolean,
    busy: Boolean,
    manualEnabled: Boolean
) {
    Column(Modifier.fillMaxSize()) {
        Text("Conversation Notes", color = MapInk, fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            messages.forEach { msg ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth(if (msg.fromUser) 0.78f else 0.92f)
                        .align(if (msg.fromUser) Alignment.End else Alignment.Start)
                        .padding(vertical = 3.dp)
                ) {
                    Text(
                        if (msg.fromUser) "You wrote:" else "QuestSight wrote:",
                        color = MapInk,
                        fontFamily = FontFamily.Cursive,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(msg.text, color = MapInkSoft, fontFamily = FontFamily.Serif, fontSize = 14.sp)
                    HorizontalDivider(color = MapInk.copy(alpha = 0.10f))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = question,
            onValueChange = onQuestion,
            placeholder = { Text("Write a question in the margin…", fontFamily = FontFamily.Cursive) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MapInk,
                unfocusedTextColor = MapInk,
                focusedBorderColor = MapInk,
                unfocusedBorderColor = MapInkSoft.copy(alpha = 0.4f),
                cursorColor = MapInk
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkyrimInkButton(if (manualRecording) "Stop & Ask" else "Speak", onTalk, manualEnabled && (!busy || manualRecording))
            SkyrimInkButton("Send Note", onSend, !busy && question.isNotBlank())
        }
    }
}

@Composable
private fun SkyrimVoicePage(
    voiceMode: String,
    voiceRuntimeStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    bargeIn: Boolean,
    onManualTalk: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Voice Rune", color = MapInk, fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold, fontSize = 25.sp)
        Text(
            when (voiceMode) {
                VoiceRuntime.MODE_WAKE -> "Wake phrase is bound: say Hey GPT."
                VoiceRuntime.MODE_LIVE -> "Live conversation is bound."
                else -> "No hands-free voice rune is active."
            },
            color = MapInkSoft,
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp
        )
        Text(if (voiceMode == VoiceRuntime.MODE_OFF) manualStatus.ifBlank { "Use the Speak note below." } else voiceRuntimeStatus, color = MapInk, fontFamily = FontFamily.Serif)
        SkyrimInkButton(if (manualRecording) "Stop & Ask" else "Speak Now", onManualTalk, voiceMode == VoiceRuntime.MODE_OFF && (!busy || manualRecording))
        Text(
            if (bargeIn) "Interruptions are allowed while QuestSight speaks." else "QuestSight finishes speaking before listening again.",
            color = MapInkSoft,
            fontFamily = FontFamily.Serif
        )
    }
}

@Composable
private fun SkyrimHelpPage() {
    SkyrimTextPage(
        "Traveler's Guide",
        listOf(
            "Start Vision and approve the headset capture prompt.",
            "Use Asked Sight for occasional scene questions or Full Sight for recurring scene memory.",
            "Hey GPT uses a wake phrase. Live mode listens for natural conversational turns.",
            "Voice Replies speaks answers through the headset.",
            "Interrupt lets you cut off a spoken answer by talking.",
            "Settings contains your API key, model, transparency, theme and usage information."
        )
    )
}

@Composable
private fun CyberpunkUi(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot,
    opacity: Float,
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit,
    onStartVision: () -> Unit,
    onStopVision: () -> Unit,
    voiceRuntimeStatus: String,
    visionStatus: String,
    latestObservation: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .clip(CyberPanelShape)
            .background(CyberBg.copy(alpha = opacity))
    ) {
        ThemeBackdrop("cyberpunk", Modifier.matchParentSize(), opacity)
        CyberGrid(Modifier.matchParentSize())
        CyberNeonFrame(Modifier.matchParentSize())

        Row(Modifier.fillMaxSize()) {
            CyberSidebar(activePage, onPage, onSettings, sharing, usage)

            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("QUESTSIGHT // NEURAL INTERFACE", color = CyberCyan, fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 1.4.sp)
                        Text("VR ASSIST SYSTEM 0.14", color = CyberPink.copy(alpha = 0.78f), fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                    Text(if (sharing) "● OPTICS ONLINE" else "○ OPTICS OFFLINE", color = if (sharing) CyberCyan else CyberPink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                CyberControls(
                    fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
                    voiceReplies, onVoiceReplies, bargeIn, onBargeIn
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CyberButton(if (sharing) "OPTICS ACTIVE" else "START OPTICS", onStartVision, true, CyberCyan)
                    CyberButton("CUT FEED", onStopVision, sharing, CyberPink)
                    if (voiceMode != VoiceRuntime.MODE_OFF) CyberChip(voiceRuntimeStatus, CyberYellow)
                }

                CyberPage(
                    modifier = Modifier.weight(1f),
                    page = activePage,
                    sharing = sharing,
                    fullVision = fullVision,
                    visionStatus = visionStatus,
                    latestObservation = latestObservation,
                    voiceMode = voiceMode,
                    voiceRuntimeStatus = voiceRuntimeStatus,
                    manualStatus = manualStatus,
                    manualRecording = manualRecording,
                    busy = busy,
                    bargeIn = bargeIn,
                    onManualTalk = onManualTalk,
                    messages = messages,
                    question = question,
                    onQuestion = onQuestion,
                    onSend = onSend,
                    manualEnabled = manualEnabled
                )
            }
        }
    }
}

@Composable
private fun CyberGrid(modifier: Modifier) {
    Canvas(modifier) {
        val grid = CyberCyan.copy(alpha = 0.035f)
        var x = 0f
        while (x < size.width) {
            drawLine(grid, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, size.height), 1f)
            x += 42f
        }
        var y = 0f
        while (y < size.height) {
            drawLine(grid, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1f)
            y += 42f
        }
    }
}

@Composable
private fun CyberNeonFrame(modifier: Modifier) {
    Canvas(modifier) {
        drawLine(CyberCyan.copy(alpha = 0.30f), androidx.compose.ui.geometry.Offset(18f, 12f), androidx.compose.ui.geometry.Offset(size.width * 0.55f, 12f), 4f)
        drawLine(CyberPink.copy(alpha = 0.30f), androidx.compose.ui.geometry.Offset(size.width * 0.55f, 12f), androidx.compose.ui.geometry.Offset(size.width - 50f, 12f), 4f)
        drawLine(CyberPink.copy(alpha = 0.25f), androidx.compose.ui.geometry.Offset(12f, size.height - 18f), androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height - 18f), 3f)
        drawLine(CyberCyan.copy(alpha = 0.25f), androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height - 18f), androidx.compose.ui.geometry.Offset(size.width - 28f, size.height - 18f), 3f)
    }
}

@Composable
private fun CyberSidebar(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot
) {
    Column(
        modifier = Modifier
            .width(190.dp)
            .fillMaxHeight()
            .background(Color.Black.copy(alpha = 0.48f))
            .border(1.dp, CyberCyan.copy(alpha = 0.18f))
            .padding(14.dp)
    ) {
        Text("QS//", color = CyberYellow, fontWeight = FontWeight.Black, fontSize = 28.sp)
        Text("ACCESS PANEL", color = CyberCyan, fontSize = 9.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(24.dp))
        CyberNav("CHAT", "01", activePage == "Chat") { onPage("Chat") }
        CyberNav("VISION", "02", activePage == "Vision") { onPage("Vision") }
        CyberNav("VOICE", "03", activePage == "Voice") { onPage("Voice") }
        CyberNav("HELP", "04", activePage == "Help") { onPage("Help") }
        CyberNav("SETTINGS", "05", false, onSettings)
        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = CyberCyan.copy(alpha = 0.20f))
        Spacer(Modifier.height(10.dp))
        Text(if (sharing) "OPTICS//LIVE" else "OPTICS//NULL", color = if (sharing) CyberCyan else CyberPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text("TOKENS ${formatBespoke(usage.totalTokens)}", color = Color.White.copy(alpha = 0.56f), fontSize = 9.sp)
        Text("V0.14 // VIRTUAL SAMURAI", color = CyberPink.copy(alpha = 0.55f), fontSize = 8.sp)
    }
}

@Composable
private fun CyberNav(label: String, code: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(CyberPanelShape)
            .background(if (selected) CyberCyan.copy(alpha = 0.13f) else Color.Transparent)
            .border(1.dp, if (selected) CyberCyan.copy(alpha = 0.55f) else CyberPink.copy(alpha = 0.12f), CyberPanelShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = if (selected) CyberCyan else Color.White.copy(alpha = 0.70f), fontWeight = if (selected) FontWeight.Black else FontWeight.Medium, fontSize = 12.sp, letterSpacing = 1.sp)
        Text(code, color = CyberPink.copy(alpha = 0.70f), fontSize = 9.sp)
    }
}

@Composable
private fun CyberControls(
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        CyberToggle("OPTICS", if (fullVision) "FULL" else "ASK", fullVision, onFullVision)
        CyberToggle("WAKE", "HEY GPT", voiceMode == VoiceRuntime.MODE_WAKE, onWakeMode)
        CyberToggle("LIVE", "CONVO", voiceMode == VoiceRuntime.MODE_LIVE, onLiveMode)
        CyberToggle("AUDIO", "REPLY", voiceReplies, onVoiceReplies)
        CyberToggle("BREAK", "BARGE", bargeIn, onBargeIn)
    }
}

@Composable
private fun CyberToggle(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Column(
        modifier = Modifier
            .clip(CyberPanelShape)
            .background(CyberPanel.copy(alpha = 0.90f))
            .border(1.dp, if (checked) CyberCyan.copy(alpha = 0.75f) else CyberPink.copy(alpha = 0.22f), CyberPanelShape)
            .clickable { onChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(title, color = if (checked) CyberCyan else Color.White.copy(alpha = 0.64f), fontWeight = FontWeight.Black, fontSize = 10.sp, letterSpacing = 1.2.sp)
        Text((if (checked) "■ " else "□ ") + sub, color = if (checked) CyberPink else Color.White.copy(alpha = 0.42f), fontSize = 8.sp)
    }
}

@Composable
private fun CyberButton(text: String, onClick: () -> Unit, enabled: Boolean, accent: Color) {
    TextButton(enabled = enabled, onClick = onClick) {
        Text(
            "// $text //",
            color = if (enabled) accent else accent.copy(alpha = 0.35f),
            fontWeight = FontWeight.Black,
            fontSize = 10.sp,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun CyberChip(text: String, color: Color) {
    Text(
        text,
        color = color,
        modifier = Modifier.border(1.dp, color.copy(alpha = 0.45f), CyberPanelShape).padding(horizontal = 9.dp, vertical = 6.dp),
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun CyberPage(
    modifier: Modifier,
    page: String,
    sharing: Boolean,
    fullVision: Boolean,
    visionStatus: String,
    latestObservation: String,
    voiceMode: String,
    voiceRuntimeStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    bargeIn: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(CyberPanelShape)
            .background(CyberPanel.copy(alpha = 0.88f))
            .border(1.dp, CyberCyan.copy(alpha = 0.30f), CyberPanelShape)
            .padding(16.dp)
    ) {
        when (page) {
            "Vision" -> CyberTextPage("OPTICS // VISION", listOf(
                if (sharing) "HEADSET CAPTURE: ONLINE" else "HEADSET CAPTURE: OFFLINE",
                if (fullVision) "SCAN MODE: FULL / RECURRING" else "SCAN MODE: ASK / ON DEMAND",
                "STATUS: $visionStatus",
                if (latestObservation.isNotBlank()) "LATEST MEMORY: $latestObservation" else "LATEST MEMORY: NONE"
            ))
            "Voice" -> CyberVoicePage(voiceMode, voiceRuntimeStatus, manualStatus, manualRecording, busy, bargeIn, onManualTalk)
            "Help" -> CyberTextPage("SYSTEM // HELP", listOf(
                "START OPTICS to authorize headset screen capture.",
                "OPTICS FULL samples the scene repeatedly; ASK sends vision only when needed.",
                "WAKE uses Hey GPT. LIVE listens for normal conversational turns.",
                "AUDIO REPLY speaks responses. BREAK / BARGE interrupts spoken output.",
                "SETTINGS stores the API key, model, transparency and theme."
            ))
            else -> CyberChatPage(messages, question, onQuestion, onSend, onManualTalk, manualRecording, busy, manualEnabled)
        }
    }
}

@Composable
private fun CyberTextPage(title: String, lines: List<String>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = CyberCyan, fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 1.5.sp)
        HorizontalDivider(color = CyberPink.copy(alpha = 0.35f))
        lines.forEachIndexed { i, line ->
            Text("${(i + 1).toString().padStart(2, '0')}  $line", color = if (i % 2 == 0) Color.White.copy(alpha = 0.78f) else CyberCyan.copy(alpha = 0.80f), fontSize = 12.sp, letterSpacing = 0.6.sp)
        }
    }
}

@Composable
private fun CyberChatPage(
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    onTalk: () -> Unit,
    manualRecording: Boolean,
    busy: Boolean,
    manualEnabled: Boolean
) {
    Column(Modifier.fillMaxSize()) {
        Text("CHAT // NEURAL LOG", color = CyberCyan, fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            messages.forEach { msg ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth(if (msg.fromUser) 0.78f else 0.92f)
                        .align(if (msg.fromUser) Alignment.End else Alignment.Start)
                        .clip(CyberPanelShape)
                        .background(if (msg.fromUser) CyberPink.copy(alpha = 0.10f) else CyberCyan.copy(alpha = 0.08f))
                        .border(1.dp, if (msg.fromUser) CyberPink.copy(alpha = 0.28f) else CyberCyan.copy(alpha = 0.26f), CyberPanelShape)
                        .padding(10.dp)
                ) {
                    Text(if (msg.fromUser) "USER //" else "QUESTSIGHT //", color = if (msg.fromUser) CyberPink else CyberCyan, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    Text(msg.text, color = Color.White.copy(alpha = 0.84f), fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = question,
            onValueChange = onQuestion,
            placeholder = { Text("ENTER QUERY...", color = Color.White.copy(alpha = 0.35f)) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberPink.copy(alpha = 0.35f),
                cursorColor = CyberCyan
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CyberButton(if (manualRecording) "STOP MIC" else "MIC LINK", onTalk, manualEnabled && (!busy || manualRecording), CyberPink)
            CyberButton("SEND QUERY", onSend, !busy && question.isNotBlank(), CyberCyan)
        }
    }
}

@Composable
private fun CyberVoicePage(
    voiceMode: String,
    voiceRuntimeStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    bargeIn: Boolean,
    onManualTalk: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("VOICE // AUDIO BUS", color = CyberCyan, fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 1.5.sp)
        Text(
            when (voiceMode) {
                VoiceRuntime.MODE_WAKE -> "WAKE LISTENER: ACTIVE"
                VoiceRuntime.MODE_LIVE -> "LIVE CONVERSATION: ACTIVE"
                else -> "HANDS-FREE: DISABLED"
            },
            color = CyberPink,
            fontWeight = FontWeight.Bold
        )
        Text(if (voiceMode == VoiceRuntime.MODE_OFF) manualStatus.ifBlank { "MANUAL MIC READY" } else voiceRuntimeStatus, color = Color.White.copy(alpha = 0.72f))
        CyberButton(if (manualRecording) "STOP + TRANSMIT" else "OPEN MIC", onManualTalk, voiceMode == VoiceRuntime.MODE_OFF && (!busy || manualRecording), CyberCyan)
        Text(if (bargeIn) "BARGE-IN INTERRUPT: ARMED" else "BARGE-IN INTERRUPT: DISARMED", color = if (bargeIn) CyberYellow else Color.White.copy(alpha = 0.42f), fontSize = 11.sp)
    }
}

@Composable
private fun PipBoyUi(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot,
    opacity: Float,
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit,
    onStartVision: () -> Unit,
    onStopVision: () -> Unit,
    voiceRuntimeStatus: String,
    visionStatus: String,
    latestObservation: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0xFF1C2418))
            .border(8.dp, Color(0xFF39452F), RoundedCornerShape(30.dp))
            .padding(9.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(PipBlack.copy(alpha = opacity))
    ) {
        PipScanlines(Modifier.matchParentSize())
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("QUESTSIGHT PERSONAL ASSIST TERMINAL", color = PipGreen, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(if (sharing) "VIS:ON" else "VIS:OFF", color = PipGreen, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
            }

            PipTabs(activePage, onPage, onSettings)
            HorizontalDivider(color = PipGreen.copy(alpha = 0.50f))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PipControls(
                        fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
                        voiceReplies, onVoiceReplies, bargeIn, onBargeIn
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PipButton(if (sharing) "VISION ACTIVE" else "START VISION", onStartVision, true)
                        PipButton("STOP VISION", onStopVision, sharing)
                        if (voiceMode != VoiceRuntime.MODE_OFF) PipStatus(voiceRuntimeStatus)
                    }
                }
                Column(
                    modifier = Modifier.width(145.dp).border(1.dp, PipGreen.copy(alpha = 0.35f)).padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("STATUS", color = PipGreen, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    Text("TOK ${formatBespoke(usage.totalTokens)}", color = PipGreenDim, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    Text("RSP ${usage.responseRequests}", color = PipGreenDim, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    Text("VIS ${usage.fullVisionSamples}", color = PipGreenDim, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    Text("V0.14", color = PipGreenDim, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                }
            }

            PipPage(
                modifier = Modifier.weight(1f),
                page = activePage,
                sharing = sharing,
                fullVision = fullVision,
                visionStatus = visionStatus,
                latestObservation = latestObservation,
                voiceMode = voiceMode,
                voiceRuntimeStatus = voiceRuntimeStatus,
                manualStatus = manualStatus,
                manualRecording = manualRecording,
                busy = busy,
                bargeIn = bargeIn,
                onManualTalk = onManualTalk,
                messages = messages,
                question = question,
                onQuestion = onQuestion,
                onSend = onSend,
                manualEnabled = manualEnabled
            )
        }
    }
}

@Composable
private fun PipScanlines(modifier: Modifier) {
    Canvas(modifier) {
        var y = 0f
        while (y < size.height) {
            drawLine(Color.Black.copy(alpha = 0.16f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1f)
            y += 4f
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(PipGreen.copy(alpha = 0.035f), Color.Transparent)),
            radius = size.minDimension * 0.56f,
            center = center
        )
    }
}

@Composable
private fun PipTabs(activePage: String, onPage: (String) -> Unit, onSettings: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        PipTab("CHAT", activePage == "Chat") { onPage("Chat") }
        PipTab("VISION", activePage == "Vision") { onPage("Vision") }
        PipTab("VOICE", activePage == "Voice") { onPage("Voice") }
        PipTab("HELP", activePage == "Help") { onPage("Help") }
        PipTab("SET", false, onSettings)
    }
}

@Composable
private fun PipTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        if (selected) "[$label]" else label,
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = 3.dp),
        color = if (selected) PipGreen else PipGreenDim,
        fontFamily = FontFamily.Monospace,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        fontSize = 11.sp
    )
}

@Composable
private fun PipControls(
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PipToggle("VIS", if (fullVision) "FULL" else "ASK", fullVision, onFullVision)
        PipToggle("WAKE", "GPT", voiceMode == VoiceRuntime.MODE_WAKE, onWakeMode)
        PipToggle("LIVE", "CONV", voiceMode == VoiceRuntime.MODE_LIVE, onLiveMode)
        PipToggle("VOICE", "OUT", voiceReplies, onVoiceReplies)
        PipToggle("INT", "BARGE", bargeIn, onBargeIn)
    }
}

@Composable
private fun PipToggle(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Text(
        "$title:${if (checked) "ON" else "OFF"} $sub",
        modifier = Modifier
            .border(1.dp, PipGreen.copy(alpha = if (checked) 0.75f else 0.30f))
            .clickable { onChange(!checked) }
            .padding(horizontal = 9.dp, vertical = 6.dp),
        color = if (checked) PipGreen else PipGreenDim,
        fontFamily = FontFamily.Monospace,
        fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
        fontSize = 9.sp
    )
}

@Composable
private fun PipButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    TextButton(enabled = enabled, onClick = onClick) {
        Text(
            "> $text",
            color = if (enabled) PipGreen else PipGreenDim.copy(alpha = 0.45f),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun PipStatus(text: String) {
    Text(
        text,
        color = PipGreen,
        modifier = Modifier.border(1.dp, PipGreen.copy(alpha = 0.35f)).padding(horizontal = 8.dp, vertical = 5.dp),
        fontFamily = FontFamily.Monospace,
        fontSize = 9.sp
    )
}

@Composable
private fun PipPage(
    modifier: Modifier,
    page: String,
    sharing: Boolean,
    fullVision: Boolean,
    visionStatus: String,
    latestObservation: String,
    voiceMode: String,
    voiceRuntimeStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    bargeIn: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = modifier.fillMaxWidth().border(1.dp, PipGreen.copy(alpha = 0.45f)).background(PipPanel.copy(alpha = 0.72f)).padding(12.dp)
    ) {
        when (page) {
            "Vision" -> PipTextPage("VISION DIAGNOSTICS", listOf(
                "CAPTURE.......${if (sharing) "ONLINE" else "OFFLINE"}",
                "SCAN MODE.....${if (fullVision) "FULL" else "ASK"}",
                "STATUS........$visionStatus",
                "MEMORY........${if (latestObservation.isBlank()) "NONE" else latestObservation}"
            ))
            "Voice" -> PipVoicePage(voiceMode, voiceRuntimeStatus, manualStatus, manualRecording, busy, bargeIn, onManualTalk)
            "Help" -> PipTextPage("HELP DATABASE", listOf(
                "START VISION = AUTHORIZE HEADSET CAPTURE",
                "VIS:FULL = RECURRING SCENE MEMORY",
                "WAKE = HEY GPT MODE",
                "LIVE = NATURAL CONVERSATION MODE",
                "VOICE:OUT = SPOKEN ANSWERS",
                "INT:BARGE = INTERRUPT SPOKEN OUTPUT",
                "SET = API KEY / MODEL / THEME / USAGE"
            ))
            else -> PipChatPage(messages, question, onQuestion, onSend, onManualTalk, manualRecording, busy, manualEnabled)
        }
    }
}

@Composable
private fun PipTextPage(title: String, lines: List<String>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = PipGreen, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text("----------------------------------------", color = PipGreenDim, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
        lines.forEach { Text(it, color = PipGreen, fontFamily = FontFamily.Monospace, fontSize = 11.sp) }
    }
}

@Composable
private fun PipChatPage(
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    onTalk: () -> Unit,
    manualRecording: Boolean,
    busy: Boolean,
    manualEnabled: Boolean
) {
    Column(Modifier.fillMaxSize()) {
        Text("CHAT LOG", color = PipGreen, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(6.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            messages.forEach { msg ->
                Text(
                    (if (msg.fromUser) ">USER: " else ">QS: ") + msg.text,
                    color = if (msg.fromUser) PipGreen else PipGreen.copy(alpha = 0.82f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp
                )
            }
        }
        OutlinedTextField(
            value = question,
            onValueChange = onQuestion,
            placeholder = { Text("ENTER COMMAND", color = PipGreenDim, fontFamily = FontFamily.Monospace) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = PipGreen,
                unfocusedTextColor = PipGreen,
                focusedBorderColor = PipGreen,
                unfocusedBorderColor = PipGreenDim,
                cursorColor = PipGreen
            ),
            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PipButton(if (manualRecording) "STOP MIC" else "MIC", onTalk, manualEnabled && (!busy || manualRecording))
            PipButton("EXECUTE", onSend, !busy && question.isNotBlank())
        }
    }
}

@Composable
private fun PipVoicePage(
    voiceMode: String,
    voiceRuntimeStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    bargeIn: Boolean,
    onManualTalk: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text("AUDIO SUBSYSTEM", color = PipGreen, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(
            when (voiceMode) {
                VoiceRuntime.MODE_WAKE -> "WAKE LISTENER....ONLINE"
                VoiceRuntime.MODE_LIVE -> "LIVE CONV.......ONLINE"
                else -> "HANDS FREE......OFFLINE"
            },
            color = PipGreen,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp
        )
        Text(if (voiceMode == VoiceRuntime.MODE_OFF) manualStatus.ifBlank { "MANUAL MIC......READY" } else voiceRuntimeStatus, color = PipGreenDim, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
        PipButton(if (manualRecording) "STOP + PROCESS" else "OPEN MIC", onManualTalk, voiceMode == VoiceRuntime.MODE_OFF && (!busy || manualRecording))
        Text("BARGE-IN.......${if (bargeIn) "ARMED" else "DISARMED"}", color = PipGreen, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
    }
}

@Composable
private fun VirtualSamuraiUi(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot,
    opacity: Float,
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit,
    onStartVision: () -> Unit,
    onStopVision: () -> Unit,
    voiceRuntimeStatus: String,
    visionStatus: String,
    latestObservation: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .clip(CyberPanelShape)
            .background(SamuraiBlack.copy(alpha = opacity))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF141126),
                            SamuraiBlack,
                            Color(0xFF120916)
                        )
                    )
                )
        )

        Image(
            painter = painterResource(R.drawable.virtual_samurai_sun),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .fillMaxHeight(0.58f)
                .alpha(0.24f),
            contentScale = ContentScale.Fit
        )
        Image(
            painter = painterResource(R.drawable.virtual_samurai_wavy),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .alpha(0.30f),
            contentScale = ContentScale.FillWidth
        )
        Image(
            painter = painterResource(R.drawable.virtual_samurai_palms),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxHeight(0.45f)
                .alpha(0.22f),
            contentScale = ContentScale.FillHeight
        )
        SamuraiGrid(Modifier.matchParentSize())

        Row(Modifier.fillMaxSize()) {
            SamuraiSidebar(activePage, onPage, onSettings, sharing, usage)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 14.dp, end = 20.dp, top = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "VIRTUAL SAMURAI // QUESTSIGHT",
                            color = SamuraiCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            letterSpacing = 1.8.sp
                        )
                        Text(
                            "VR ASSIST SYSTEM // SYNTHWAVE EDITION",
                            color = SamuraiPink.copy(alpha = 0.82f),
                            fontSize = 9.sp,
                            letterSpacing = 1.2.sp
                        )
                    }
                    SamuraiChip(if (sharing) "VISION ONLINE" else "VISION OFF", if (sharing) SamuraiCyan else SamuraiPink)
                }

                SamuraiControls(
                    fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode,
                    voiceReplies, onVoiceReplies, bargeIn, onBargeIn
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SamuraiButton(if (sharing) "VISION ACTIVE" else "START VISION", onStartVision, true, SamuraiCyan)
                    SamuraiButton("STOP", onStopVision, sharing, SamuraiPink)
                    if (voiceMode != VoiceRuntime.MODE_OFF) {
                        SamuraiChip(voiceRuntimeStatus, SamuraiPurple)
                    }
                }

                SamuraiPage(
                    modifier = Modifier.weight(1f),
                    page = activePage,
                    sharing = sharing,
                    fullVision = fullVision,
                    visionStatus = visionStatus,
                    latestObservation = latestObservation,
                    voiceMode = voiceMode,
                    voiceRuntimeStatus = voiceRuntimeStatus,
                    manualStatus = manualStatus,
                    manualRecording = manualRecording,
                    busy = busy,
                    bargeIn = bargeIn,
                    onManualTalk = onManualTalk,
                    messages = messages,
                    question = question,
                    onQuestion = onQuestion,
                    onSend = onSend,
                    manualEnabled = manualEnabled
                )
            }
        }
    }
}

@Composable
private fun SamuraiGrid(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        for (i in 0..11) {
            val y = h * (0.56f + i * 0.04f)
            drawLine(
                color = SamuraiCyan.copy(alpha = 0.08f),
                start = androidx.compose.ui.geometry.Offset(w * 0.18f, y),
                end = androidx.compose.ui.geometry.Offset(w, y),
                strokeWidth = 1f
            )
        }
        for (i in 0..13) {
            val x = w * (0.22f + i * 0.06f)
            drawLine(
                color = SamuraiPink.copy(alpha = 0.055f),
                start = androidx.compose.ui.geometry.Offset(x, h * 0.54f),
                end = androidx.compose.ui.geometry.Offset(x + (x - w * 0.59f) * 0.35f, h),
                strokeWidth = 1f
            )
        }
    }
}

@Composable
private fun SamuraiSidebar(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot
) {
    Column(
        modifier = Modifier
            .width(208.dp)
            .fillMaxHeight()
            .background(SamuraiPanel.copy(alpha = 0.92f))
            .border(1.dp, SamuraiCyan.copy(alpha = 0.26f))
            .padding(16.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.virtual_samurai_text),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp),
            contentScale = ContentScale.Fit
        )
        Text(
            "QUESTSIGHT INTERFACE",
            color = SamuraiCyan.copy(alpha = 0.75f),
            fontSize = 8.sp,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(20.dp))

        SamuraiNav("CHAT", "01", activePage == "Chat") { onPage("Chat") }
        SamuraiNav("VISION", "02", activePage == "Vision") { onPage("Vision") }
        SamuraiNav("VOICE", "03", activePage == "Voice") { onPage("Voice") }
        SamuraiNav("HELP", "04", activePage == "Help") { onPage("Help") }
        SamuraiNav("SETTINGS", "05", false, onSettings)

        Spacer(Modifier.weight(1f))
        Image(
            painter = painterResource(R.drawable.virtual_samurai_shape),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .alpha(0.65f),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (sharing) "● OPTICS LINKED" else "○ OPTICS IDLE",
            color = if (sharing) SamuraiCyan else SamuraiPink,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "${formatBespoke(usage.totalTokens)} TOKENS // TODAY",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 8.sp
        )
    }
}

@Composable
private fun SamuraiNav(label: String, code: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (selected) SamuraiCyan.copy(alpha = 0.12f) else Color.Transparent)
            .border(
                1.dp,
                if (selected) SamuraiCyan.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.07f),
                RoundedCornerShape(3.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = if (selected) SamuraiCyan else Color.White.copy(alpha = 0.80f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(code, color = if (selected) SamuraiPink else Color.White.copy(alpha = 0.30f), fontSize = 8.sp)
    }
}

@Composable
private fun SamuraiControls(
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        SamuraiToggle("VISION", if (fullVision) "FULL" else "ASK", fullVision, onFullVision, SamuraiCyan)
        SamuraiToggle("HEY GPT", "WAKE", voiceMode == VoiceRuntime.MODE_WAKE, onWakeMode, SamuraiPink)
        SamuraiToggle("LIVE", "CONV", voiceMode == VoiceRuntime.MODE_LIVE, onLiveMode, SamuraiCyan)
        SamuraiToggle("VOICE", "OUT", voiceReplies, onVoiceReplies, SamuraiPink)
        SamuraiToggle("BARGE", "INT", bargeIn, onBargeIn, SamuraiPurple)
    }
}

@Composable
private fun SamuraiToggle(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit, accent: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(SamuraiPanel.copy(alpha = 0.82f))
            .border(1.dp, accent.copy(alpha = if (checked) 0.85f else 0.22f), RoundedCornerShape(5.dp))
            .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column {
            Text(title, color = if (checked) accent else Color.White.copy(alpha = 0.72f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = Color.White.copy(alpha = 0.38f), fontSize = 7.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = accent,
                uncheckedThumbColor = Color.White.copy(alpha = 0.75f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.15f),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun SamuraiButton(text: String, onClick: () -> Unit, enabled: Boolean, accent: Color) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(3.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = if (enabled) 0.88f else 0.25f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = accent)
    ) {
        Text(text, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
    }
}

@Composable
private fun SamuraiChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(color.copy(alpha = 0.10f))
            .border(1.dp, color.copy(alpha = 0.50f), RoundedCornerShape(3.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(text, color = color, fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun SamuraiPage(
    modifier: Modifier,
    page: String,
    sharing: Boolean,
    fullVision: Boolean,
    visionStatus: String,
    latestObservation: String,
    voiceMode: String,
    voiceRuntimeStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    bargeIn: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(CyberPanelShape)
            .background(SamuraiPanel.copy(alpha = 0.88f))
            .border(1.dp, SamuraiCyan.copy(alpha = 0.34f), CyberPanelShape)
            .padding(15.dp)
    ) {
        when (page) {
            "Vision" -> SamuraiTextPage("OPTICS // SCENE ANALYSIS", listOf(
                "Capture link: ${if (sharing) "ONLINE" else "OFFLINE"}",
                "Scene sampling: ${if (fullVision) "FULL VISION" else "ON REQUEST"}",
                "Status: $visionStatus",
                "Scene memory: ${latestObservation.ifBlank { "No scene stored yet." }}"
            ))
            "Voice" -> SamuraiTextPage("VOICE // AUDIO LINK", listOf(
                "Mode: ${when (voiceMode) { VoiceRuntime.MODE_WAKE -> "HEY GPT"; VoiceRuntime.MODE_LIVE -> "LIVE CONVERSATION"; else -> "MANUAL" }}",
                "Runtime: ${if (voiceMode == VoiceRuntime.MODE_OFF) manualStatus.ifBlank { "Manual mic ready" } else voiceRuntimeStatus}",
                "Barge-in: ${if (bargeIn) "ARMED" else "OFF"}",
                "Use the MIC control below to speak manually when hands-free mode is off."
            ), action = if (manualRecording) "STOP + ASK" else "MIC", actionEnabled = voiceMode == VoiceRuntime.MODE_OFF && (!busy || manualRecording), onAction = onManualTalk)
            "Help" -> SamuraiTextPage("SYSTEM // QUICK GUIDE", listOf(
                "START VISION authorizes headset capture.",
                "FULL VISION samples the scene repeatedly.",
                "HEY GPT waits for the wake phrase.",
                "LIVE keeps the conversation flowing.",
                "VOICE OUT speaks responses.",
                "BARGE IN lets you interrupt spoken replies.",
                "Settings contains API key, model, theme and usage."
            ))
            else -> SamuraiChatPage(messages, question, onQuestion, onSend, onManualTalk, manualRecording, busy, manualEnabled)
        }
    }
}

@Composable
private fun SamuraiTextPage(
    title: String,
    lines: List<String>,
    action: String? = null,
    actionEnabled: Boolean = false,
    onAction: (() -> Unit)? = null
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = SamuraiCyan, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        HorizontalDivider(color = SamuraiPink.copy(alpha = 0.28f))
        lines.forEach { Text(it, color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp) }
        if (action != null && onAction != null) SamuraiButton(action, onAction, actionEnabled, SamuraiPink)
    }
}

@Composable
private fun SamuraiChatPage(
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    onTalk: () -> Unit,
    manualRecording: Boolean,
    busy: Boolean,
    manualEnabled: Boolean
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("COMMS // AI LINK", color = SamuraiCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("SECURE CHANNEL", color = SamuraiPink.copy(alpha = 0.75f), fontSize = 8.sp)
        }
        Spacer(Modifier.height(8.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            messages.forEach { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (msg.fromUser) SamuraiPurple.copy(alpha = 0.08f) else SamuraiCyan.copy(alpha = 0.06f))
                        .border(1.dp, if (msg.fromUser) SamuraiPink.copy(alpha = 0.25f) else SamuraiCyan.copy(alpha = 0.22f))
                        .padding(9.dp)
                ) {
                    Text((if (msg.fromUser) "YOU // " else "QS // ") + msg.text, color = Color.White.copy(alpha = 0.84f), fontSize = 10.sp)
                }
            }
        }
        OutlinedTextField(
            value = question,
            onValueChange = onQuestion,
            placeholder = { Text("Transmit question…", color = Color.White.copy(alpha = 0.36f)) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = SamuraiCyan,
                unfocusedBorderColor = SamuraiPurple.copy(alpha = 0.5f),
                cursorColor = SamuraiPink
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SamuraiButton(if (manualRecording) "STOP MIC" else "MIC", onTalk, manualEnabled && (!busy || manualRecording), SamuraiPink)
            SamuraiButton("SEND", onSend, !busy && question.isNotBlank(), SamuraiCyan)
        }
    }
}

@Composable
private fun ArcaneUi(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot,
    opacity: Float,
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit,
    onStartVision: () -> Unit,
    onStopVision: () -> Unit,
    voiceRuntimeStatus: String,
    visionStatus: String,
    latestObservation: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(ArcaneBg.copy(alpha = opacity))
            .border(1.dp, ArcaneGold.copy(alpha = 0.38f), RoundedCornerShape(26.dp))
    ) {
        ArcaneSigils(Modifier.matchParentSize())
        Row(Modifier.fillMaxSize()) {
            ArcaneSidebar(activePage, onPage, onSettings, sharing, usage)
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("The QuestSight Grimoire", color = ArcaneLavender, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                        Text("an enchanted lens for the world beyond", color = ArcaneGold.copy(alpha = 0.72f), fontFamily = FontFamily.Cursive, fontSize = 11.sp)
                    }
                    ArcaneRune(if (sharing) "SIGHT BOUND" else "SIGHT UNBOUND")
                }
                ArcaneControls(fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode, voiceReplies, onVoiceReplies, bargeIn, onBargeIn)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ArcaneButton(if (sharing) "Sight Bound" else "Bind Sight", onStartVision, true)
                    ArcaneButton("Release Sight", onStopVision, sharing)
                    if (voiceMode != VoiceRuntime.MODE_OFF) ArcaneRune(voiceRuntimeStatus)
                }
                ArcanePage(
                    Modifier.weight(1f), activePage, sharing, fullVision, visionStatus,
                    latestObservation, voiceMode, voiceRuntimeStatus, manualStatus,
                    manualRecording, busy, bargeIn, onManualTalk, messages, question,
                    onQuestion, onSend, manualEnabled
                )
            }
        }
    }
}

@Composable
private fun ArcaneSigils(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.82f
        val cy = size.height * 0.22f
        drawCircle(ArcaneViolet.copy(alpha = 0.10f), size.height * 0.17f, androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(2.4f))
        drawCircle(ArcaneGold.copy(alpha = 0.08f), size.height * 0.11f, androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(1.8f))
        for (i in 0..11) {
            val a = Math.toRadians((i * 30.0) - 90.0)
            val x1 = cx + kotlin.math.cos(a).toFloat() * size.height * 0.06f
            val y1 = cy + kotlin.math.sin(a).toFloat() * size.height * 0.06f
            val x2 = cx + kotlin.math.cos(a).toFloat() * size.height * 0.17f
            val y2 = cy + kotlin.math.sin(a).toFloat() * size.height * 0.17f
            drawLine(ArcaneLavender.copy(alpha = 0.08f), androidx.compose.ui.geometry.Offset(x1,y1), androidx.compose.ui.geometry.Offset(x2,y2), 1.2f)
        }
    }
}

@Composable
private fun ArcaneSidebar(activePage: String, onPage: (String) -> Unit, onSettings: () -> Unit, sharing: Boolean, usage: UsageSnapshot) {
    Column(
        modifier = Modifier
            .width(205.dp)
            .fillMaxHeight()
            .background(ArcanePanel.copy(alpha = 0.92f))
            .border(1.dp, ArcaneViolet.copy(alpha = 0.32f))
            .padding(18.dp)
    ) {
        Text("GRIMOIRE INDEX", color = ArcaneGold, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("QuestSight", color = ArcaneLavender, fontFamily = FontFamily.Cursive, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        ArcaneNav("The Dialogue", activePage == "Chat") { onPage("Chat") }
        ArcaneNav("The Sight", activePage == "Vision") { onPage("Vision") }
        ArcaneNav("The Voice", activePage == "Voice") { onPage("Voice") }
        ArcaneNav("The Codex", activePage == "Help") { onPage("Help") }
        ArcaneNav("The Seal", false, onSettings)
        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = ArcaneGold.copy(alpha = 0.22f))
        Spacer(Modifier.height(10.dp))
        Text(if (sharing) "✦ sight enchantment active" else "◇ sight enchantment dormant", color = if (sharing) ArcaneLavender else ArcaneGold.copy(alpha = 0.55f), fontFamily = FontFamily.Serif, fontSize = 10.sp)
        Text("${formatBespoke(usage.totalTokens)} glyphs recorded", color = ArcaneLavender.copy(alpha = 0.45f), fontSize = 8.sp)
    }
}

@Composable
private fun ArcaneNav(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) ArcaneViolet.copy(alpha = 0.16f) else Color.Transparent)
            .border(1.dp, if (selected) ArcaneGold.copy(alpha = 0.42f) else Color.Transparent, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(if (selected) "✦" else "·", color = ArcaneGold, fontSize = 10.sp)
        Spacer(Modifier.width(9.dp))
        Text(label, color = if (selected) ArcaneLavender else ArcaneLavender.copy(alpha = 0.62f), fontFamily = FontFamily.Serif, fontSize = 11.sp)
    }
}

@Composable
private fun ArcaneControls(
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        ArcaneToggle("Sight", if (fullVision) "Everwatch" else "When Called", fullVision, onFullVision)
        ArcaneToggle("Wake Word", "Hey GPT", voiceMode == VoiceRuntime.MODE_WAKE, onWakeMode)
        ArcaneToggle("Communion", "Live", voiceMode == VoiceRuntime.MODE_LIVE, onLiveMode)
        ArcaneToggle("Oracle Voice", "Speak", voiceReplies, onVoiceReplies)
        ArcaneToggle("Interruption", "Barge", bargeIn, onBargeIn)
    }
}

@Composable
private fun ArcaneToggle(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(ArcanePanel.copy(alpha = 0.82f))
            .border(1.dp, if (checked) ArcaneGold.copy(alpha = 0.50f) else ArcaneViolet.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .padding(start = 11.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Column {
            Text(title, color = if (checked) ArcaneGold else ArcaneLavender.copy(alpha = 0.68f), fontFamily = FontFamily.Serif, fontSize = 10.sp)
            Text(sub, color = ArcaneLavender.copy(alpha = 0.40f), fontSize = 8.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ArcaneBg,
                checkedTrackColor = ArcaneGold,
                uncheckedThumbColor = ArcaneLavender,
                uncheckedTrackColor = ArcaneViolet.copy(alpha = 0.20f),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun ArcaneButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ArcaneGold.copy(alpha = if (enabled) 0.58f else 0.20f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcaneLavender)
    ) { Text(text, fontFamily = FontFamily.Serif, fontSize = 10.sp) }
}

@Composable
private fun ArcaneRune(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ArcaneViolet.copy(alpha = 0.10f))
            .border(1.dp, ArcaneGold.copy(alpha = 0.34f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) { Text(text, color = ArcaneGold, fontFamily = FontFamily.Serif, fontSize = 8.sp, maxLines = 1) }
}

@Composable
private fun ArcanePage(
    modifier: Modifier,
    page: String,
    sharing: Boolean,
    fullVision: Boolean,
    visionStatus: String,
    latestObservation: String,
    voiceMode: String,
    voiceRuntimeStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    bargeIn: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ArcanePanel.copy(alpha = 0.86f),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ArcaneViolet.copy(alpha = 0.38f))
    ) {
        Box(Modifier.fillMaxSize().padding(16.dp)) {
            when (page) {
                "Vision" -> ArcaneTextPage("The Sight", listOf(
                    "Binding: ${if (sharing) "active" else "dormant"}",
                    "Watchfulness: ${if (fullVision) "everwatch" else "called only"}",
                    "Omen: $visionStatus",
                    "Last vision: ${latestObservation.ifBlank { "none recorded" }}"
                ))
                "Voice" -> ArcaneTextPage("The Voice", listOf(
                    "Communion: ${when (voiceMode) { VoiceRuntime.MODE_WAKE -> "wake-word listening"; VoiceRuntime.MODE_LIVE -> "live communion"; else -> "manual invocation" }}",
                    "State: ${if (voiceMode == VoiceRuntime.MODE_OFF) manualStatus.ifBlank { "ready" } else voiceRuntimeStatus}",
                    "Interruption ward: ${if (bargeIn) "open" else "sealed"}"
                ), action = if (manualRecording) "Complete Invocation" else "Invoke Voice", actionEnabled = voiceMode == VoiceRuntime.MODE_OFF && (!busy || manualRecording), onAction = onManualTalk)
                "Help" -> ArcaneTextPage("The Codex", listOf(
                    "Bind Sight to authorize the headset view.",
                    "Everwatch remembers recurring scene observations.",
                    "Hey GPT listens for the wake phrase.",
                    "Live Communion keeps conversation active.",
                    "Oracle Voice speaks answers aloud.",
                    "The Seal opens ordinary QuestSight settings."
                ))
                else -> ArcaneChatPage(messages, question, onQuestion, onSend, onManualTalk, manualRecording, busy, manualEnabled)
            }
        }
    }
}

@Composable
private fun ArcaneTextPage(title: String, lines: List<String>, action: String? = null, actionEnabled: Boolean = false, onAction: (() -> Unit)? = null) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = ArcaneGold, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        HorizontalDivider(color = ArcaneViolet.copy(alpha = 0.32f))
        lines.forEach { Text(it, color = ArcaneLavender.copy(alpha = 0.80f), fontFamily = FontFamily.Serif, fontSize = 11.sp) }
        if (action != null && onAction != null) ArcaneButton(action, onAction, actionEnabled)
    }
}

@Composable
private fun ArcaneChatPage(
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    onTalk: () -> Unit,
    manualRecording: Boolean,
    busy: Boolean,
    manualEnabled: Boolean
) {
    Column(Modifier.fillMaxSize()) {
        Text("Dialogue with the Oracle", color = ArcaneGold, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            messages.forEach { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth().background(if (msg.fromUser) ArcaneViolet.copy(alpha = 0.08f) else ArcaneGold.copy(alpha = 0.05f)).padding(9.dp)
                ) {
                    Text(if (msg.fromUser) "Traveler" else "Oracle", color = if (msg.fromUser) ArcaneLavender else ArcaneGold, fontFamily = FontFamily.Cursive, fontSize = 10.sp)
                    Text(msg.text, color = ArcaneLavender.copy(alpha = 0.82f), fontFamily = FontFamily.Serif, fontSize = 10.sp)
                }
            }
        }
        OutlinedTextField(
            value = question,
            onValueChange = onQuestion,
            placeholder = { Text("Write your question in the margin…", color = ArcaneLavender.copy(alpha = 0.36f), fontFamily = FontFamily.Cursive) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ArcaneLavender,
                unfocusedTextColor = ArcaneLavender,
                focusedBorderColor = ArcaneGold,
                unfocusedBorderColor = ArcaneViolet.copy(alpha = 0.5f),
                cursorColor = ArcaneGold
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ArcaneButton(if (manualRecording) "Finish Voice" else "Speak", onTalk, manualEnabled && (!busy || manualRecording))
            ArcaneButton("Send to Oracle", onSend, !busy && question.isNotBlank())
        }
    }
}

@Composable
private fun SciFiUi(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot,
    opacity: Float,
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit,
    onStartVision: () -> Unit,
    onStopVision: () -> Unit,
    voiceRuntimeStatus: String,
    visionStatus: String,
    latestObservation: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .clip(CyberPanelShape)
            .background(SciBg.copy(alpha = opacity))
            .border(1.dp, SciCyan.copy(alpha = 0.35f), CyberPanelShape)
    ) {
        SciHudGrid(Modifier.matchParentSize())
        Row(Modifier.fillMaxSize()) {
            SciSidebar(activePage, onPage, onSettings, sharing, usage)
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("QUESTSIGHT // TACTICAL ASSIST", color = SciCyan, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                        Text("HEADSET SYSTEMS INTERFACE", color = SciCyan.copy(alpha = 0.46f), fontSize = 8.sp, letterSpacing = 1.4.sp)
                    }
                    SciStatus(if (sharing) "OPTICS ONLINE" else "OPTICS STANDBY")
                }
                SciControls(fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode, voiceReplies, onVoiceReplies, bargeIn, onBargeIn)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    SciButton(if (sharing) "CAPTURE ACTIVE" else "ENGAGE OPTICS", onStartVision, true)
                    SciButton("DISENGAGE", onStopVision, sharing)
                    if (voiceMode != VoiceRuntime.MODE_OFF) SciStatus(voiceRuntimeStatus)
                }
                SciPage(
                    Modifier.weight(1f), activePage, sharing, fullVision, visionStatus,
                    latestObservation, voiceMode, voiceRuntimeStatus, manualStatus,
                    manualRecording, busy, bargeIn, onManualTalk, messages, question,
                    onQuestion, onSend, manualEnabled
                )
            }
        }
    }
}

@Composable
private fun SciHudGrid(modifier: Modifier) {
    Canvas(modifier = modifier) {
        for (i in 0..18) {
            val x = size.width * i / 18f
            drawLine(SciCyan.copy(alpha = 0.025f), androidx.compose.ui.geometry.Offset(x,0f), androidx.compose.ui.geometry.Offset(x,size.height), 1f)
        }
        for (i in 0..12) {
            val y = size.height * i / 12f
            drawLine(SciCyan.copy(alpha = 0.025f), androidx.compose.ui.geometry.Offset(0f,y), androidx.compose.ui.geometry.Offset(size.width,y), 1f)
        }
        val center = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.21f)
        drawCircle(SciCyan.copy(alpha = 0.09f), size.height * 0.13f, center, style = Stroke(2f))
        drawCircle(SciBlue.copy(alpha = 0.07f), size.height * 0.08f, center, style = Stroke(1.3f))
        drawLine(SciCyan.copy(alpha = 0.07f), androidx.compose.ui.geometry.Offset(center.x - size.height * 0.13f, center.y), androidx.compose.ui.geometry.Offset(center.x + size.height * 0.13f, center.y), 1f)
        drawLine(SciCyan.copy(alpha = 0.07f), androidx.compose.ui.geometry.Offset(center.x, center.y - size.height * 0.13f), androidx.compose.ui.geometry.Offset(center.x, center.y + size.height * 0.13f), 1f)
    }
}

@Composable
private fun SciSidebar(activePage: String, onPage: (String) -> Unit, onSettings: () -> Unit, sharing: Boolean, usage: UsageSnapshot) {
    Column(
        modifier = Modifier.width(205.dp).fillMaxHeight().background(SciPanel.copy(alpha = 0.94f)).border(1.dp, SciCyan.copy(alpha = 0.22f)).padding(15.dp)
    ) {
        Text("QS-15", color = SciCyan, fontWeight = FontWeight.Black, fontSize = 24.sp)
        Text("TACTICAL LENS", color = SciCyan.copy(alpha = 0.45f), fontSize = 8.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(22.dp))
        SciNav("COMMS", "CHAT", activePage == "Chat") { onPage("Chat") }
        SciNav("OPTICS", "VISION", activePage == "Vision") { onPage("Vision") }
        SciNav("AUDIO", "VOICE", activePage == "Voice") { onPage("Voice") }
        SciNav("MANUAL", "HELP", activePage == "Help") { onPage("Help") }
        SciNav("CONFIG", "SET", false, onSettings)
        Spacer(Modifier.weight(1f))
        Text(if (sharing) "LINK: ACTIVE" else "LINK: IDLE", color = if (sharing) SciCyan else SciDim, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text("TOKENS ${formatBespoke(usage.totalTokens)}", color = SciCyan.copy(alpha = 0.45f), fontSize = 8.sp)
    }
}

@Composable
private fun SciNav(code: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(2.dp)).background(if (selected) SciCyan.copy(alpha = 0.10f) else Color.Transparent).border(1.dp, if (selected) SciCyan.copy(alpha = 0.44f) else SciDim.copy(alpha = 0.18f), RoundedCornerShape(2.dp)).clickable(onClick = onClick).padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(code, color = if (selected) SciCyan else SciCyan.copy(alpha = 0.62f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(label, color = SciCyan.copy(alpha = 0.34f), fontSize = 7.sp)
    }
}

@Composable
private fun SciControls(
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        SciToggle("OPTICS", if (fullVision) "FULL" else "ASK", fullVision, onFullVision)
        SciToggle("WAKE", "GPT", voiceMode == VoiceRuntime.MODE_WAKE, onWakeMode)
        SciToggle("LIVE", "LINK", voiceMode == VoiceRuntime.MODE_LIVE, onLiveMode)
        SciToggle("VOICE", "OUT", voiceReplies, onVoiceReplies)
        SciToggle("BARGE", "INT", bargeIn, onBargeIn)
    }
}

@Composable
private fun SciToggle(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.clip(RoundedCornerShape(2.dp)).background(SciPanel.copy(alpha = 0.88f)).border(1.dp, if (checked) SciCyan.copy(alpha = 0.58f) else SciDim.copy(alpha = 0.28f), RoundedCornerShape(2.dp)).padding(start = 9.dp, end = 3.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column {
            Text(title, color = if (checked) SciCyan else SciCyan.copy(alpha = 0.60f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = SciCyan.copy(alpha = 0.32f), fontSize = 7.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SciBg,
                checkedTrackColor = SciCyan,
                uncheckedThumbColor = SciCyan.copy(alpha = 0.60f),
                uncheckedTrackColor = SciDim.copy(alpha = 0.35f),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun SciButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SciCyan.copy(alpha = if (enabled) 0.65f else 0.18f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = SciCyan)
    ) { Text(text, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp) }
}

@Composable
private fun SciStatus(text: String) {
    Box(Modifier.background(SciCyan.copy(alpha = 0.07f)).border(1.dp, SciCyan.copy(alpha = 0.28f)).padding(horizontal = 9.dp, vertical = 5.dp)) {
        Text(text, color = SciCyan, fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun SciPage(
    modifier: Modifier,
    page: String,
    sharing: Boolean,
    fullVision: Boolean,
    visionStatus: String,
    latestObservation: String,
    voiceMode: String,
    voiceRuntimeStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    bargeIn: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = modifier.fillMaxWidth().clip(CyberPanelShape).background(SciPanel.copy(alpha = 0.86f)).border(1.dp, SciCyan.copy(alpha = 0.27f), CyberPanelShape).padding(14.dp)
    ) {
        when (page) {
            "Vision" -> SciTextPage("OPTICS DIAGNOSTICS", listOf(
                "CAPTURE LINK   ${if (sharing) "ONLINE" else "OFFLINE"}",
                "SCAN MODE      ${if (fullVision) "CONTINUOUS" else "QUERY"}",
                "STATUS         $visionStatus",
                "LAST SCENE     ${latestObservation.ifBlank { "NO DATA" }}"
            ))
            "Voice" -> SciTextPage("AUDIO SUBSYSTEM", listOf(
                "MODE           ${when (voiceMode) { VoiceRuntime.MODE_WAKE -> "WAKE"; VoiceRuntime.MODE_LIVE -> "LIVE"; else -> "MANUAL" }}",
                "RUNTIME        ${if (voiceMode == VoiceRuntime.MODE_OFF) manualStatus.ifBlank { "READY" } else voiceRuntimeStatus}",
                "BARGE-IN       ${if (bargeIn) "ENABLED" else "DISABLED"}"
            ), action = if (manualRecording) "STOP + PROCESS" else "OPEN MIC", actionEnabled = voiceMode == VoiceRuntime.MODE_OFF && (!busy || manualRecording), onAction = onManualTalk)
            "Help" -> SciTextPage("FIELD MANUAL", listOf(
                "ENGAGE OPTICS authorizes headset capture.",
                "FULL scan stores recurring observations.",
                "WAKE enables Hey GPT.",
                "LIVE enables continuous conversation.",
                "VOICE OUT speaks responses.",
                "BARGE permits spoken interruption.",
                "CONFIG opens API and appearance settings."
            ))
            else -> SciChatPage(messages, question, onQuestion, onSend, onManualTalk, manualRecording, busy, manualEnabled)
        }
    }
}

@Composable
private fun SciTextPage(title: String, lines: List<String>, action: String? = null, actionEnabled: Boolean = false, onAction: (() -> Unit)? = null) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = SciCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        HorizontalDivider(color = SciCyan.copy(alpha = 0.22f))
        lines.forEach { Text(it, color = SciCyan.copy(alpha = 0.76f), fontFamily = FontFamily.Monospace, fontSize = 9.sp) }
        if (action != null && onAction != null) SciButton(action, onAction, actionEnabled)
    }
}

@Composable
private fun SciChatPage(
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    onTalk: () -> Unit,
    manualRecording: Boolean,
    busy: Boolean,
    manualEnabled: Boolean
) {
    Column(Modifier.fillMaxSize()) {
        Text("COMMS CHANNEL // QS-AI", color = SciCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(7.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            messages.forEach { msg ->
                Row(Modifier.fillMaxWidth()) {
                    Text(if (msg.fromUser) "USR > " else "QS  > ", color = if (msg.fromUser) SciBlue else SciCyan, fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(msg.text, color = SciCyan.copy(alpha = 0.75f), fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                }
            }
        }
        OutlinedTextField(
            value = question,
            onValueChange = onQuestion,
            placeholder = { Text("ENTER QUERY", color = SciCyan.copy(alpha = 0.28f), fontFamily = FontFamily.Monospace) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = SciCyan,
                unfocusedTextColor = SciCyan,
                focusedBorderColor = SciCyan,
                unfocusedBorderColor = SciDim,
                cursorColor = SciCyan
            ),
            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            SciButton(if (manualRecording) "STOP MIC" else "MIC", onTalk, manualEnabled && (!busy || manualRecording))
            SciButton("TRANSMIT", onSend, !busy && question.isNotBlank())
        }
    }
}

@Composable
private fun MinimalDarkUi(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot,
    opacity: Float,
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit,
    onStartVision: () -> Unit,
    onStopVision: () -> Unit,
    voiceRuntimeStatus: String,
    visionStatus: String,
    latestObservation: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MinimalBlack.copy(alpha = opacity))
            .border(1.dp, MinimalLine, RoundedCornerShape(24.dp))
    ) {
        Row(Modifier.fillMaxSize()) {
            MinimalSidebar(activePage, onPage, onSettings, sharing, usage)
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("QuestSight", color = MinimalText, fontWeight = FontWeight.SemiBold, fontSize = 22.sp)
                        Text("Minimal interface", color = MinimalSoft, fontSize = 10.sp)
                    }
                    Text(if (sharing) "Vision on" else "Vision off", color = if (sharing) MinimalText else MinimalSoft, fontSize = 10.sp)
                }
                MinimalControls(fullVision, onFullVision, voiceMode, onWakeMode, onLiveMode, voiceReplies, onVoiceReplies, bargeIn, onBargeIn)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MinimalButton(if (sharing) "Vision active" else "Start vision", onStartVision, true)
                    MinimalButton("Stop", onStopVision, sharing)
                    if (voiceMode != VoiceRuntime.MODE_OFF) Text(voiceRuntimeStatus, color = MinimalSoft, fontSize = 9.sp, modifier = Modifier.align(Alignment.CenterVertically))
                }
                MinimalPage(
                    Modifier.weight(1f), activePage, sharing, fullVision, visionStatus,
                    latestObservation, voiceMode, voiceRuntimeStatus, manualStatus,
                    manualRecording, busy, bargeIn, onManualTalk, messages, question,
                    onQuestion, onSend, manualEnabled
                )
            }
        }
    }
}

@Composable
private fun MinimalSidebar(activePage: String, onPage: (String) -> Unit, onSettings: () -> Unit, sharing: Boolean, usage: UsageSnapshot) {
    Column(
        modifier = Modifier.width(188.dp).fillMaxHeight().background(MinimalPanel).padding(18.dp)
    ) {
        Text("QS", color = MinimalText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(30.dp))
        MinimalNav("Chat", activePage == "Chat") { onPage("Chat") }
        MinimalNav("Vision", activePage == "Vision") { onPage("Vision") }
        MinimalNav("Voice", activePage == "Voice") { onPage("Voice") }
        MinimalNav("Help", activePage == "Help") { onPage("Help") }
        MinimalNav("Settings", false, onSettings)
        Spacer(Modifier.weight(1f))
        Text(if (sharing) "● Connected" else "○ Not connected", color = if (sharing) MinimalText else MinimalSoft, fontSize = 9.sp)
        Text("${formatBespoke(usage.totalTokens)} tokens", color = MinimalSoft, fontSize = 8.sp)
    }
}

@Composable
private fun MinimalNav(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(2.dp).height(18.dp).background(if (selected) MinimalText else Color.Transparent))
        Spacer(Modifier.width(10.dp))
        Text(label, color = if (selected) MinimalText else MinimalSoft, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@Composable
private fun MinimalControls(
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        MinimalToggle("Vision", if (fullVision) "Full" else "Ask", fullVision, onFullVision)
        MinimalToggle("Hey GPT", "Wake", voiceMode == VoiceRuntime.MODE_WAKE, onWakeMode)
        MinimalToggle("Live", "Conversation", voiceMode == VoiceRuntime.MODE_LIVE, onLiveMode)
        MinimalToggle("Voice", "Replies", voiceReplies, onVoiceReplies)
        MinimalToggle("Barge", "Interrupt", bargeIn, onBargeIn)
    }
}

@Composable
private fun MinimalToggle(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(MinimalPanel).border(1.dp, if (checked) Color(0xFF555555) else MinimalLine, RoundedCornerShape(12.dp)).padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Column {
            Text(title, color = MinimalText, fontSize = 9.sp)
            Text(sub, color = MinimalSoft, fontSize = 7.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MinimalBlack,
                checkedTrackColor = MinimalText,
                uncheckedThumbColor = MinimalSoft,
                uncheckedTrackColor = MinimalLine,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun MinimalButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (enabled) Color(0xFF555555) else MinimalLine),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MinimalText)
    ) { Text(text, fontSize = 9.sp) }
}

@Composable
private fun MinimalPage(
    modifier: Modifier,
    page: String,
    sharing: Boolean,
    fullVision: Boolean,
    visionStatus: String,
    latestObservation: String,
    voiceMode: String,
    voiceRuntimeStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    bargeIn: Boolean,
    onManualTalk: () -> Unit,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    manualEnabled: Boolean
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MinimalPanel,
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MinimalLine)
    ) {
        Box(Modifier.fillMaxSize().padding(16.dp)) {
            when (page) {
                "Vision" -> MinimalTextPage("Vision", listOf(
                    "Capture: ${if (sharing) "On" else "Off"}",
                    "Mode: ${if (fullVision) "Full vision" else "When asked"}",
                    "Status: $visionStatus",
                    "Latest: ${latestObservation.ifBlank { "No observation yet" }}"
                ))
                "Voice" -> MinimalTextPage("Voice", listOf(
                    "Mode: ${when (voiceMode) { VoiceRuntime.MODE_WAKE -> "Hey GPT"; VoiceRuntime.MODE_LIVE -> "Live conversation"; else -> "Manual" }}",
                    "Status: ${if (voiceMode == VoiceRuntime.MODE_OFF) manualStatus.ifBlank { "Ready" } else voiceRuntimeStatus}",
                    "Barge in: ${if (bargeIn) "On" else "Off"}"
                ), action = if (manualRecording) "Stop + ask" else "Talk", actionEnabled = voiceMode == VoiceRuntime.MODE_OFF && (!busy || manualRecording), onAction = onManualTalk)
                "Help" -> MinimalTextPage("Help", listOf(
                    "Start vision to let QuestSight see the headset view.",
                    "Full vision samples the scene repeatedly.",
                    "Hey GPT enables the wake phrase.",
                    "Live conversation stays listening between turns.",
                    "Voice replies speaks answers.",
                    "Settings contains API and appearance options."
                ))
                else -> MinimalChatPage(messages, question, onQuestion, onSend, onManualTalk, manualRecording, busy, manualEnabled)
            }
        }
    }
}

@Composable
private fun MinimalTextPage(title: String, lines: List<String>, action: String? = null, actionEnabled: Boolean = false, onAction: (() -> Unit)? = null) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(title, color = MinimalText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        HorizontalDivider(color = MinimalLine)
        lines.forEach { Text(it, color = MinimalSoft, fontSize = 11.sp) }
        if (action != null && onAction != null) MinimalButton(action, onAction, actionEnabled)
    }
}

@Composable
private fun MinimalChatPage(
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    onSend: () -> Unit,
    onTalk: () -> Unit,
    manualRecording: Boolean,
    busy: Boolean,
    manualEnabled: Boolean
) {
    Column(Modifier.fillMaxSize()) {
        Text("Chat", color = MinimalText, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            messages.forEach { msg ->
                Column(Modifier.fillMaxWidth()) {
                    Text(if (msg.fromUser) "You" else "QuestSight", color = MinimalSoft, fontSize = 8.sp)
                    Text(msg.text, color = MinimalText.copy(alpha = 0.88f), fontSize = 10.sp)
                }
            }
        }
        OutlinedTextField(
            value = question,
            onValueChange = onQuestion,
            placeholder = { Text("Ask anything…", color = MinimalSoft) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MinimalText,
                unfocusedTextColor = MinimalText,
                focusedBorderColor = Color(0xFF555555),
                unfocusedBorderColor = MinimalLine,
                cursorColor = MinimalText
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MinimalButton(if (manualRecording) "Stop" else "Talk", onTalk, manualEnabled && (!busy || manualRecording))
            MinimalButton("Send", onSend, !busy && question.isNotBlank())
        }
    }
}

private fun formatBespoke(value: Long): String = when {
    value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000.0)
    value >= 1_000 -> String.format("%.1fK", value / 1_000.0)
    else -> value.toString()
}
