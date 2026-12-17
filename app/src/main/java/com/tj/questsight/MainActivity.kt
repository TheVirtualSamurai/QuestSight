package com.tj.questsight

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

val Ink = Color(0xFF111111)
val SoftInk = Color(0xFF5E5E5E)
val Hairline = Color(0xFFD8D8D8)
val Cloud = Color(0xFFF4F4F4)
val PureWhite = Color.White
val StatusGreen = Color(0xFF10A37F)

private val QuestSightColors = lightColorScheme(
    primary = Ink,
    onPrimary = PureWhite,
    background = Color.Transparent,
    onBackground = Ink,
    surface = PureWhite,
    onSurface = Ink,
    surfaceVariant = Cloud,
    onSurfaceVariant = SoftInk,
    outline = Hairline
)

private val SlantedPanelShape = GenericShape { size, _ ->
    val r = minOf(size.width, size.height) * 0.025f
    val topCut = size.width * 0.035f

    moveTo(r, 0f)
    lineTo(size.width - topCut, 0f)
    lineTo(size.width, size.height - r)
    quadraticBezierTo(
        size.width,
        size.height,
        size.width - r,
        size.height
    )
    lineTo(r, size.height)
    quadraticBezierTo(0f, size.height, 0f, size.height - r)
    lineTo(0f, r)
    quadraticBezierTo(0f, 0f, r, 0f)
    close()
}

data class ChatMessage(
    val fromUser: Boolean,
    val text: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setDimAmount(0f)

        setContent {
            MaterialTheme(colorScheme = QuestSightColors) {
                QuestSightApp(this)
            }
        }
    }
}

@Composable
fun QuestSightApp(activity: Activity) {
    val settings = remember { SecureSettings(activity) }
    var configured by remember { mutableStateOf(settings.hasApiKey()) }
    var showSettings by remember { mutableStateOf(!configured) }

    if (showSettings) {
        SettingsScreen(
            activity = activity,
            settings = settings,
            firstRun = !configured,
            onSaved = {
                configured = true
                showSettings = false
            },
            onCancel = {
                if (configured) showSettings = false
            }
        )
    } else {
        MainScreen(
            activity = activity,
            settings = settings,
            onSettings = { showSettings = true }
        )
    }
}

@Composable
private fun SettingsScreen(
    activity: Activity,
    settings: SecureSettings,
    firstRun: Boolean,
    onSaved: () -> Unit,
    onCancel: () -> Unit
) {
    var apiKey by remember { mutableStateOf("") }
    var providerId by remember { mutableStateOf(settings.getSelectedProviderId()) }
    var customBaseUrl by remember { mutableStateOf(settings.getCustomBaseUrl()) }
    var model by remember { mutableStateOf(settings.getModel(providerId)) }
    val provider = AiProviders.byId(providerId)

    fun currentEndpoint(): AiEndpoint {
        val key = apiKey.ifBlank { settings.getApiKey(providerId).orEmpty() }
        return AiProviders.endpoint(provider, key, model, customBaseUrl)
    }

    fun selectProvider(option: AiProvider) {
        providerId = option.id
        apiKey = ""
        model = settings.getModel(option.id)
        customBaseUrl = settings.getCustomBaseUrl()
    }
    var showKey by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var opacity by remember { mutableStateOf(settings.getUiOpacity()) }
    var themeId by remember { mutableStateOf(settings.getTheme()) }
    var wakeAckSound by remember { mutableStateOf(settings.getWakeAckSound()) }
    var usage by remember { mutableStateOf(UsageTracker.snapshot(activity)) }
    var wizardProviderId by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            usage = UsageTracker.snapshot(activity)
            delay(1000)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(SlantedPanelShape)
                .background(ThemePanelBaseColor(themeId, opacity))
        ) {
            ThemeBackdrop(
                themeId = themeId,
                modifier = Modifier.matchParentSize(),
                opacity = opacity
            )

            ThemeFrameOverlay(
                themeId = themeId,
                modifier = Modifier.matchParentSize(),
                opacity = opacity
            )

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Persistent header: stays visible even when the settings/about content is scrolled.
                Surface(
                    color = PureWhite.copy(
                        alpha = (opacity * 0.96f).coerceIn(0.60f, 1f)
                    ),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 22.dp,
                                vertical = 14.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (!firstRun) {
                                Button(
                                    onClick = onCancel,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Ink
                                    ),
                                    contentPadding = PaddingValues(
                                        horizontal = 15.dp,
                                        vertical = 10.dp
                                    )
                                ) {
                                    Text(
                                        "←  Back to QuestSight",
                                        color = PureWhite,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            BrandHeader(
                                title =
                                    if (firstRun) "Set up QuestSight"
                                    else "Settings & About",
                                subtitle =
                                    if (firstRun) {
                                        "Complete setup to continue"
                                    } else {
                                        "QuestSight controls, usage, privacy and app information"
                                    }
                            )
                        }

                        Text(
                            "v0.22.0",
                            color = SoftInk,
                            fontSize = 11.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = 28.dp,
                            end = 28.dp,
                            top = 18.dp,
                            bottom = 28.dp
                        )
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    GlassCard(opacity) {
                        Text(
                            "Free starter — no credits needed",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            "Vision-capable models you can use for free (limited quotas). " +
                                "Tap one and QuestSight walks you through it step by step — " +
                                "free account, free key, paste, test, done. If a free quota " +
                                "runs out later, QuestSight automatically switches to your " +
                                "other saved free services. Spoken replies use your Quest's " +
                                "built-in voice for free (see Voice replies in Help).",
                            color = SoftInk,
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        Button(
                            onClick = { wizardProviderId = AiProviders.OPENROUTER },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Ink
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Walk me through OpenRouter free setup")
                        }

                        Spacer(Modifier.height(8.dp))

                        Button(
                            onClick = { wizardProviderId = AiProviders.GEMINI },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Ink
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Walk me through Gemini free setup")
                        }

                        Spacer(Modifier.height(8.dp))

                        Button(
                            onClick = { wizardProviderId = AiProviders.GROQ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Ink
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Walk me through Groq free setup")
                        }
                    }

                    GlassCard(opacity) {
                        Text(
                            "AI provider & connection",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            "Bring your own key and model. Pick the service you want QuestSight " +
                                "to use for chat and vision — GPT, Claude, Gemini, all of them via " +
                                "OpenRouter, or any OpenAI-compatible gateway.",
                            color = SoftInk,
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        AiProviders.all.forEach { option ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectProvider(option) }
                                    .padding(vertical = 4.dp)
                            ) {
                                RadioButton(
                                    selected = providerId == option.id,
                                    onClick = { selectProvider(option) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        option.displayName,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        option.notes,
                                        color = SoftInk,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it.trim() },
                            label = {
                                Text(
                                    if (
                                        settings.hasApiKey(providerId) &&
                                        apiKey.isBlank()
                                    ) {
                                        "API key — saved for ${provider.shortName}"
                                    } else {
                                        "${provider.shortName} API key"
                                    }
                                )
                            },
                            placeholder = { Text(provider.keyHint) },
                            visualTransformation =
                                if (showKey) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                            keyboardOptions =
                                KeyboardOptions(
                                    keyboardType = KeyboardType.Password
                                ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = { showKey = !showKey }
                            ) {
                                Text(
                                    if (showKey) "Hide key" else "Show key",
                                    color = Ink
                                )
                            }

                            if (settings.hasApiKey(providerId)) {
                                TextButton(
                                    onClick = {
                                        settings.clearApiKey(providerId)
                                        apiKey = ""
                                        message =
                                            "Saved ${provider.shortName} key cleared."
                                    }
                                ) {
                                    Text("Clear key", color = Ink)
                                }
                            }
                        }

                        if (provider.baseUrlEditable) {
                            OutlinedTextField(
                                value = customBaseUrl,
                                onValueChange = { customBaseUrl = it.trim() },
                                label = { Text("Base URL") },
                                placeholder = {
                                    Text("https://your-gateway.example.com/v1")
                                },
                                supportingText = {
                                    Text("OpenAI-compatible endpoint, usually ending in /v1. Chat is sent to <base URL>/chat/completions.")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Spacer(Modifier.height(8.dp))
                        }

                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it.trim() },
                            label = { Text("Vision / chat model") },
                            supportingText = {
                                Text(
                                    "Provider default: " +
                                        provider.defaultModel.ifBlank { "<enter a model id>" }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (provider.suggestedModels.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                provider.suggestedModels.forEach { suggestion ->
                                    val selected = model == suggestion
                                    Button(
                                        onClick = { model = suggestion },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selected) Ink else Cloud,
                                            contentColor = if (selected) PureWhite else Ink
                                        ),
                                        contentPadding = PaddingValues(
                                            horizontal = 12.dp,
                                            vertical = 6.dp
                                        )
                                    ) {
                                        Text(suggestion, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            if (provider.id == AiProviders.OPENAI) {
                                "Spoken replies first use your Quest's built-in voice (free, on-device); " +
                                    "this OpenAI key is the backup voice and covers voice transcription."
                            } else {
                                "Chat & vision use ${provider.shortName}. Spoken replies use your " +
                                    "Quest's built-in voice for free (OpenAI speech is only a backup). " +
                                    "Microphone transcription (Talk / Hey GPT / Live) still needs an " +
                                    "OpenAI key — save one under OpenAI above, then switch back. " +
                                    "Typed questions and vision work without it."
                            },
                            color = SoftInk,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                enabled =
                                    !busy &&
                                        (
                                            apiKey.isNotBlank() ||
                                                settings.hasApiKey(providerId) ||
                                                provider.id == AiProviders.CUSTOM
                                            ),
                                onClick = {
                                    busy = true
                                    message = "Testing…"

                                    val endpointToTest = currentEndpoint()

                                    scope.launch {
                                        message = try {
                                            withContext(Dispatchers.IO) {
                                                AiClient.testKey(
                                                    context = activity,
                                                    endpoint = endpointToTest
                                                )
                                            }
                                        } catch (e: Exception) {
                                            "Test failed: ${e.message}"
                                        }

                                        busy = false
                                    }
                                },
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = Ink
                                    )
                            ) {
                                Text("Test connection")
                            }

                            Button(
                                enabled =
                                    !busy &&
                                        (
                                            apiKey.isNotBlank() ||
                                                settings.hasApiKey(providerId) ||
                                                provider.id == AiProviders.CUSTOM
                                            ),
                                onClick = {
                                    if (apiKey.isNotBlank()) {
                                        settings.saveApiKey(providerId, apiKey)
                                    }

                                    settings.saveSelectedProvider(providerId)
                                    settings.saveModel(
                                        providerId,
                                        model.ifBlank { provider.defaultModel }
                                    )
                                    if (provider.baseUrlEditable) {
                                        settings.saveCustomBaseUrl(customBaseUrl)
                                    }
                                    settings.saveUiOpacity(opacity)
                                    onSaved()
                                },
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = Ink
                                    )
                            ) {
                                Text("Save")
                            }
                        }

                        if (message.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(message, color = SoftInk)
                        }
                    }

                    GlassCard(opacity) {
                        Text(
                            "Window transparency",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "UI opacity ${(opacity * 100).roundToInt()}%",
                            color = SoftInk
                        )

                        Slider(
                            value = opacity,
                            onValueChange = {
                                opacity = it
                                settings.saveUiOpacity(it)
                            },
                            valueRange = 0.55f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = Ink,
                                activeTrackColor = Ink,
                                inactiveTrackColor = Hairline
                            )
                        )

                        Text(
                            "Lower it to let more of the VR game show through the floating QuestSight panel.",
                            color = SoftInk,
                            fontSize = 13.sp
                        )
                    }

                    ThemePickerCard(
                        selectedThemeId = themeId,
                        onSelectTheme = {
                            themeId = it
                            settings.saveTheme(it)
                        },
                        opacity = opacity
                    )

                    GlassCard(opacity) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Hey GPT acknowledgement sound",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Plays a louder two-note soft confirmation chime confirmation after QuestSight accepts a Hey GPT request, before it starts answering.",
                                    color = SoftInk,
                                    fontSize = 12.sp
                                )
                            }

                            Switch(
                                checked = wakeAckSound,
                                onCheckedChange = { enabled ->
                                    wakeAckSound = enabled
                                    settings.saveWakeAckSound(enabled)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PureWhite,
                                    checkedTrackColor = Ink,
                                    uncheckedThumbColor = PureWhite,
                                    uncheckedTrackColor = Color(0xFFCFCFCF),
                                    uncheckedBorderColor = Color.Transparent
                                )
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (wakeAckSound) "Default: On • soft confirmation chime confirmation enabled" else "Confirmation sound disabled",
                            color = SoftInk,
                            fontSize = 11.sp
                        )
                    }

                    GlassCard(opacity) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "QuestSight usage today",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp
                            )

                            TextButton(
                                onClick = {
                                    UsageTracker.resetToday(activity)
                                    usage = UsageTracker.snapshot(activity)
                                }
                            ) {
                                Text("Reset local meter", color = Ink)
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        UsageGrid(usage)

                        Spacer(Modifier.height(10.dp))

                        Text(
                            "This meter records API usage generated by this QuestSight install. " +
                                "It does not include requests made by other apps or devices using the same API key.",
                            color = SoftInk,
                            fontSize = 12.sp
                        )

                        if (provider.id == AiProviders.OPENAI) {
                            TextButton(
                                onClick = {
                                    activity.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://platform.openai.com/usage")
                                        )
                                    )
                                }
                            ) {
                                Text("Open OpenAI account usage", color = Ink)
                            }
                        }
                    }

                    GlassCard(opacity) {
                        Text(
                            "About QuestSight",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        AboutLine("App", "QuestSight")
                        AboutLine("Version", "0.22.0")
                        AboutLine("Created by", "The Virtual Samurai")
                        AboutLine("Theme", QuestSightThemes.byId(themeId).name)
                        AboutLine("Platform", "Meta Quest / Horizon OS")
                        AboutLine("AI service", provider.displayName)

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(color = Hairline)
                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Independence & trademarks",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "QuestSight is an independent third-party application. It is not ChatGPT " +
                                "and is not affiliated with, endorsed by, sponsored by, or an official " +
                                "application of OpenAI or Meta. OpenAI, ChatGPT, GPT and related OpenAI " +
                                "marks are trademarks of OpenAI. Meta, Meta Quest and Horizon OS are " +
                                "trademarks of their respective owner(s).",
                            color = SoftInk,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(14.dp))

                        Text(
                            "Privacy & data handling",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "QuestSight connects directly from your headset to the AI provider you " +
                                "select (OpenAI, OpenRouter, Anthropic, Google Gemini, or a custom " +
                                "gateway) using the API key you save for that provider. Your API keys " +
                                "are encrypted locally with Android Keystore. The Virtual Samurai does " +
                                "not operate a separate QuestSight server that receives your API keys, " +
                                "voice recordings, screenshots, or conversations in this build.",
                            color = SoftInk,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "When voice features are used, microphone audio is sent to OpenAI for " +
                                "transcription and spoken replies are generated by OpenAI. When vision " +
                                "is used, headset frames may be sent to your selected provider to answer " +
                                "visual questions. Full Vision sends recurring visual samples while it " +
                                "is enabled. The local usage meter is stored on the headset.",
                            color = SoftInk,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(14.dp))

                        Text(
                            "Important notices",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Usage of the provider and model you select may incur charges on the account " +
                                "associated with your key. AI-generated responses can be incomplete or incorrect. Do not rely " +
                                "on QuestSight for emergency, medical, legal, financial, physical-safety, " +
                                "or other high-stakes decisions. Screen and microphone capture can include " +
                                "private or sensitive information; disable Vision or voice modes when they " +
                                "are not needed.",
                            color = SoftInk,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(14.dp))

                        Text(
                            "Public release privacy policy",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "A publicly hosted QuestSight privacy policy URL must be configured in the " +
                                "Meta developer listing before store release. Keep the published policy " +
                                "updated whenever QuestSight's data handling changes.",
                            color = SoftInk,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    activity.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://openai.com/policies/")
                                        )
                                    )
                                }
                            ) {
                                Text("OpenAI policies", color = Ink)
                            }

                            TextButton(
                                onClick = {
                                    activity.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://developers.meta.com/horizon/policy/")
                                        )
                                    )
                                }
                            ) {
                                Text("Meta policies", color = Ink)
                            }
                        }
                    }

                    Text(
                        "QuestSight is an independent app. Bring your own API key for OpenAI, " +
                            "Claude, Gemini, OpenRouter, or another compatible provider. Your API " +
                            "keys remain encrypted on this headset with Android Keystore.",
                        color = SoftInk,
                        fontSize = 12.sp
                    )
                }
            }

            // Free-setup walkthrough, opened from the Free Starter card.
            if (wizardProviderId != null) {
                val wizardProvider = AiProviders.byId(wizardProviderId!!)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ThemePanelBaseColor(themeId, 1f))
                        .padding(14.dp)
                ) {
                    FreeSetupWizard(
                        activity = activity,
                        settings = settings,
                        provider = wizardProvider,
                        starterModel = AiProviders.freeStarterModel(wizardProvider.id),
                        opacity = opacity,
                        onClose = { wizardProviderId = null },
                        onDone = {
                            wizardProviderId = null
                            onSaved()
                        }
                    )
                }
            }
        }
    }
}

/**
 * Step-by-step free-tier setup walkthrough, opened from the Free Starter
 * card. The account/key creation happens on the provider's own site (an app
 * cannot create accounts for the user), but everything else — picking the
 * free model, testing the key, saving it encrypted — happens right here.
 */
@Composable
private fun FreeSetupWizard(
    activity: Activity,
    settings: SecureSettings,
    provider: AiProvider,
    starterModel: String,
    opacity: Float,
    onClose: () -> Unit,
    onDone: () -> Unit
) {
    var key by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val whatFree: String
    val step1Body: String
    val step1Button: String
    val step2Body: String
    when (provider.id) {
        AiProviders.OPENROUTER -> {
            whatFree =
                "Free models that can see your screen: “openrouter/free” automatically picks " +
                    "a free vision model, and QuestSight also presets other free vision models " +
                    "(Gemma, Nemotron-VL) as fallbacks. Free models have daily/rate limits and " +
                    "need no billing — a free account + key is all it takes."
            step1Body =
                "Tap the button below to open OpenRouter, then sign up free (Google, GitHub, " +
                    "or email — no card needed for free models)."
            step1Button = "Open OpenRouter — free signup / keys"
            step2Body =
                "On the keys page, tap “Create key”, name it QuestSight, and copy the key " +
                    "(it starts with sk-or-v1-). Paste it into Step 3 below. The key is stored " +
                    "only on this headset, encrypted."
        }
        AiProviders.GEMINI -> {
            whatFree =
                "Gemini vision models on Google AI Studio's free tier — no billing set up " +
                    "required. The preset model (flash-lite) is the most generous free pick. " +
                    "Free limits are per-minute and per-day and reset daily."
            step1Body =
                "Tap the button below to open Google AI Studio, then sign in with a free " +
                    "Google account."
            step1Button = "Open Google AI Studio — free API key"
            step2Body =
                "Tap “Create API key” (default project is fine) and copy the key (it starts " +
                    "with AIza). Paste it into Step 3 below. The key is stored only on this " +
                    "headset, encrypted."
        }
        AiProviders.GROQ -> {
            whatFree =
                "Groq's free developer tier runs the Llama 4 Scout vision model very fast, " +
                    "for free. Free limits apply and reset regularly — if Groq ever renames " +
                    "the model, you can type the new id in Settings."
            step1Body =
                "Tap the button below to open the Groq Console, then sign up free (no card " +
                    "needed for the free tier)."
            step1Button = "Open Groq Console — free signup / keys"
            step2Body =
                "Go to API Keys, tap “Create API Key”, and copy it (it starts with gsk_). " +
                    "Paste it into Step 3 below. The key is stored only on this headset, encrypted."
        }
        else -> {
            whatFree = provider.notes
            step1Body = "Tap the button below to open ${provider.shortName} and create a free account."
            step1Button = "Open ${provider.shortName} — get a free key"
            step2Body = "Create an API key there and copy it, then paste it into Step 3 below."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = onClose) {
                Text("← Back")
            }
            Text(
                "Free setup: ${provider.shortName}",
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            )
        }

        GlassCard(opacity) {
            Text(
                "What you get free",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(whatFree, color = SoftInk, fontSize = 13.sp)
        }

        GlassCard(opacity) {
            Text(
                "Step 1 — create your free account",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(step1Body, color = SoftInk, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    try {
                        activity.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(provider.keyUrl))
                        )
                    } catch (e: Exception) {
                        message = "Couldn't open the browser: ${e.message}. Visit ${provider.keyUrl}"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Ink),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(step1Button)
            }
        }

        GlassCard(opacity) {
            Text(
                "Step 2 — create & copy the key",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(step2Body, color = SoftInk, fontSize = 13.sp)
        }

        GlassCard(opacity) {
            Text(
                "Step 3 — paste it here",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = key,
                onValueChange = { key = it.trim() },
                label = { Text("${provider.shortName} API key") },
                placeholder = { Text(provider.keyHint) },
                supportingText = {
                    Text("Model saved with this key: $starterModel (changeable later in Settings)")
                },
                visualTransformation =
                    if (showKey) VisualTransformation.None
                    else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            TextButton(onClick = { showKey = !showKey }) {
                Text(if (showKey) "Hide key" else "Show key", color = Ink)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    enabled = !busy && key.isNotBlank(),
                    onClick = {
                        busy = true
                        message = "Testing…"
                        val endpoint = AiProviders.endpoint(
                            provider = provider,
                            apiKey = key,
                            model = starterModel
                        )
                        scope.launch {
                            message = try {
                                withContext(Dispatchers.IO) {
                                    AiClient.testKey(activity, endpoint)
                                } + " — now tap Save & use."
                            } catch (e: Exception) {
                                "Test failed: ${e.message}"
                            }
                            busy = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ink)
                ) {
                    Text("Test connection")
                }

                Button(
                    enabled = !busy && key.isNotBlank(),
                    onClick = {
                        settings.saveApiKey(provider.id, key)
                        settings.saveSelectedProvider(provider.id)
                        settings.saveModel(provider.id, starterModel)
                        onDone()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ink)
                ) {
                    Text("Save & use ${provider.shortName} free")
                }
            }

            if (message.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(message, color = SoftInk)
            }
        }

        Text(
            "If this free quota ever runs out, QuestSight automatically switches to your " +
                "other saved free services (repeat this walkthrough for each one). " +
                "Spoken replies use your Quest's built-in voice for free either way.",
            color = SoftInk,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun MainScreen(
    activity: Activity,
    settings: SecureSettings,
    onSettings: () -> Unit
) {
    var activePage by remember { mutableStateOf("Chat") }
    var question by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    var fullVision by remember {
        mutableStateOf(settings.getFullVision())
    }

    var voiceReplies by remember {
        mutableStateOf(settings.getVoiceReplies())
    }

    var bargeIn by remember {
        mutableStateOf(settings.getBargeIn())
    }

    var voiceMode by remember {
        mutableStateOf(settings.getVoiceMode())
    }

    val themeId = settings.getTheme()

    var sharing by remember {
        mutableStateOf(CaptureStore.sharingActive)
    }

    var manualRecording by remember { mutableStateOf(false) }
    var manualStatus by remember { mutableStateOf("") }

    val opacity = remember { settings.getUiOpacity() }

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                false,
                "QuestSight is ready. Start Vision once, then use chat, Hey GPT, or Live Conversation while you're in the game."
            )
        )
    }

    val scope = rememberCoroutineScope()
    val manualRecorder = remember { ManualAudioRecorder(activity) }
    val player = remember { VoicePlayer(activity) }
    val deviceTts = remember { DeviceTtsPlayer(activity) }

    var visionStatus by remember {
        mutableStateOf(CaptureStore.fullVisionStatus)
    }

    var latestObservation by remember {
        mutableStateOf(CaptureStore.latestObservation)
    }

    var voiceRuntimeStatus by remember {
        mutableStateOf(VoiceRuntime.status)
    }

    var lastRuntimeTranscript by remember {
        mutableStateOf("")
    }

    var lastRuntimeAnswer by remember {
        mutableStateOf("")
    }

    var usage by remember {
        mutableStateOf(UsageTracker.snapshot(activity))
    }

    LaunchedEffect(Unit) {
        while (true) {
            sharing = CaptureStore.sharingActive
            visionStatus = CaptureStore.fullVisionStatus
            latestObservation = CaptureStore.latestObservation
            voiceRuntimeStatus = VoiceRuntime.status
            usage = UsageTracker.snapshot(activity)

            if (
                VoiceRuntime.lastTranscript.isNotBlank() &&
                VoiceRuntime.lastTranscript != lastRuntimeTranscript
            ) {
                lastRuntimeTranscript =
                    VoiceRuntime.lastTranscript

                messages.add(
                    ChatMessage(
                        true,
                        VoiceRuntime.lastTranscript
                    )
                )
            }

            if (
                VoiceRuntime.lastAnswer.isNotBlank() &&
                VoiceRuntime.lastAnswer != lastRuntimeAnswer
            ) {
                lastRuntimeAnswer =
                    VoiceRuntime.lastAnswer

                messages.add(
                    ChatMessage(
                        false,
                        VoiceRuntime.lastAnswer
                    )
                )
            }

            delay(500)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            manualRecorder.cancel()
            player.stop()
            deviceTts.stop()
        }
    }

    fun speakIfEnabled(text: String) {
        if (!voiceReplies) return

        scope.launch {
            // Free first: the Quest's built-in on-device voice needs no key
            // and no credits. Paid OpenAI speech is only the backup.
            val spokenFree = try {
                deviceTts.speakAndWait(text)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            if (spokenFree) return@launch

            val voiceKey = settings.getOpenAiApiKey()
            if (voiceKey.isNullOrBlank()) {
                manualStatus =
                    "No voice available: built-in speech is unavailable on this device " +
                        "and no OpenAI key is saved (save one under OpenAI in Settings " +
                        "to use spoken replies)."
                return@launch
            }

            try {
                val audioFile =
                    withContext(Dispatchers.IO) {
                        OpenAIVoiceApi.synthesize(
                            context = activity,
                            apiKey = voiceKey,
                            text = text,
                            voice = settings.getTtsVoice()
                        )
                    }

                player.play(audioFile)
            } catch (e: Exception) {
                manualStatus =
                    "Voice reply failed: ${e.message}"
            }
        }
    }

    fun submitQuestion(text: String) {
        val clean = text.trim()
        if (clean.isBlank() || busy) return

        val endpoint = AiProviders.resolve(settings)

        val frame =
            if (CaptureStore.sharingActive) {
                CaptureStore.latestJpeg?.copyOf()
            } else {
                null
            }

        if (
            endpoint.apiKey.isBlank() &&
            endpoint.provider.id != AiProviders.CUSTOM
        ) {
            messages.add(
                ChatMessage(
                    false,
                    "No API key is saved for ${endpoint.provider.shortName}. Open Settings."
                )
            )
            return
        }

        question = ""
        messages.add(ChatMessage(true, clean))
        busy = true
        messages.add(ChatMessage(false, "Looking…"))

        scope.launch {
            val answer = try {
                withContext(Dispatchers.IO) {
                    AiClient.ask(
                        context = activity,
                        endpoint = endpoint,
                        fallbacks = AiProviders.freeFallbacks(settings, endpoint),
                        question = clean,
                        jpeg = frame,
                        visualMemory =
                            if (fullVision) {
                                CaptureStore.visualMemory()
                            } else {
                                ""
                            },
                        conversationHistory =
                            ConversationStore.promptHistory()
                    )
                }
            } catch (e: Exception) {
                "Error: ${e.message}"
            }

            if (
                messages.isNotEmpty() &&
                !messages.last().fromUser &&
                messages.last().text == "Looking…"
            ) {
                messages.removeAt(messages.lastIndex)
            }

            messages.add(ChatMessage(false, answer))
            busy = false

            if (!answer.startsWith("Error:")) {
                ConversationStore.add(clean, answer)
                speakIfEnabled(answer)
            }
        }
    }

    val projectionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (
                result.resultCode == Activity.RESULT_OK &&
                result.data != null
            ) {
                val intent =
                    Intent(
                        activity,
                        CaptureService::class.java
                    ).apply {
                        putExtra(
                            CaptureService.EXTRA_RESULT_CODE,
                            result.resultCode
                        )
                        putExtra(
                            CaptureService.EXTRA_RESULT_DATA,
                            result.data
                        )
                    }

                ContextCompat.startForegroundService(
                    activity,
                    intent
                )

                sharing = true
                CaptureStore.fullVisionEnabled = fullVision
            }
        }

    fun actuallyStartVoiceMode(mode: String) {
        if (manualRecording) {
            manualRecorder.cancel()
            manualRecording = false
        }

        val action =
            if (mode == VoiceRuntime.MODE_WAKE) {
                VoiceAssistantService.ACTION_START_WAKE
            } else {
                VoiceAssistantService.ACTION_START_LIVE
            }

        val intent =
            Intent(
                activity,
                VoiceAssistantService::class.java
            ).setAction(action)

        ContextCompat.startForegroundService(
            activity,
            intent
        )

        voiceMode = mode
        settings.saveVoiceMode(mode)
    }

    val micPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (!granted) {
                manualStatus =
                    "Microphone permission is required for voice."
            }
        }

    fun ensureMicPermissionThen(block: () -> Unit) {
        if (
            ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            block()
        } else {
            micPermissionLauncher.launch(
                Manifest.permission.RECORD_AUDIO
            )
            manualStatus =
                "Approve microphone permission, then turn the voice mode on again."
        }
    }

    fun setVoiceMode(mode: String) {
        if (mode == VoiceRuntime.MODE_OFF) {
            activity.stopService(
                Intent(
                    activity,
                    VoiceAssistantService::class.java
                )
            )

            voiceMode = VoiceRuntime.MODE_OFF
            settings.saveVoiceMode(VoiceRuntime.MODE_OFF)
            return
        }

        ensureMicPermissionThen {
            actuallyStartVoiceMode(mode)
        }
    }

    fun startManualTalk() {
        if (voiceMode != VoiceRuntime.MODE_OFF) {
            manualStatus =
                "Turn Hey GPT / Live Conversation off before using manual Talk."
            return
        }

        ensureMicPermissionThen {
            try {
                player.stop()
                manualRecorder.start()
                manualRecording = true
                manualStatus =
                    "Listening… tap Stop & Ask when finished."
            } catch (e: Exception) {
                manualStatus =
                    "Microphone error: ${e.message}"
            }
        }
    }

    fun stopManualTalkAndAsk() {
        val audioFile: File? = manualRecorder.stop()
        manualRecording = false

        if (audioFile == null) {
            manualStatus =
                "Recording was too short. Hold Talk, speak, then press Stop & Ask."
            return
        }

        // Transcription is an OpenAI service, whatever chat provider is selected.
        val apiKey = settings.getOpenAiApiKey()

        if (apiKey.isNullOrBlank()) {
            manualStatus =
                "Voice input needs an OpenAI key — save one under OpenAI in Settings, " +
                    "or type your question instead."
            audioFile.delete()
            return
        }

        busy = true
        manualStatus = "Transcribing…"

        scope.launch {
            val transcript = try {
                withContext(Dispatchers.IO) {
                    OpenAIVoiceApi.transcribe(
                        context = activity,
                        apiKey = apiKey,
                        audioFile = audioFile
                    )
                }
            } catch (e: Exception) {
                manualStatus =
                    "Transcription failed: ${e.message}"
                ""
            } finally {
                audioFile.delete()
            }

            busy = false

            if (transcript.isBlank()) {
                if (
                    !manualStatus.startsWith(
                        "Transcription failed"
                    )
                ) {
                    manualStatus =
                        "I couldn't understand that recording."
                }
            } else {
                manualStatus = "You said: $transcript"
                submitQuestion(transcript)
            }
        }
    }

    if (themeId == "nordic" || themeId == "cyberpunk" || themeId == "wasteland" || themeId == "virtualsamurai" || themeId == "arcane" || themeId == "scifi" || themeId == "minimaldark") {
        BespokeMainUi(
            themeId = themeId,
            activePage = activePage,
            onPage = { activePage = it },
            onSettings = onSettings,
            sharing = sharing,
            usage = usage,
            opacity = opacity,
            fullVision = fullVision,
            onFullVision = { enabled ->
                fullVision = enabled
                settings.saveFullVision(enabled)
                CaptureStore.fullVisionEnabled = enabled
                if (sharing) {
                    activity.startService(
                        Intent(activity, CaptureService::class.java)
                            .setAction(CaptureService.ACTION_SET_FULL_VISION)
                            .putExtra(CaptureService.EXTRA_FULL_VISION, enabled)
                    )
                }
            },
            voiceMode = voiceMode,
            onWakeMode = { enabled ->
                setVoiceMode(if (enabled) VoiceRuntime.MODE_WAKE else VoiceRuntime.MODE_OFF)
            },
            onLiveMode = { enabled ->
                setVoiceMode(if (enabled) VoiceRuntime.MODE_LIVE else VoiceRuntime.MODE_OFF)
            },
            voiceReplies = voiceReplies,
            onVoiceReplies = { enabled ->
                voiceReplies = enabled
                settings.saveVoiceReplies(enabled)
                if (!enabled) player.stop()
            },
            bargeIn = bargeIn,
            onBargeIn = { enabled ->
                bargeIn = enabled
                settings.saveBargeIn(enabled)
            },
            onStartVision = {
                val manager = activity.getSystemService(
                    Context.MEDIA_PROJECTION_SERVICE
                ) as MediaProjectionManager
                projectionLauncher.launch(manager.createScreenCaptureIntent())
            },
            onStopVision = {
                activity.stopService(Intent(activity, CaptureService::class.java))
                sharing = false
            },
            voiceRuntimeStatus = voiceRuntimeStatus,
            visionStatus = visionStatus,
            latestObservation = latestObservation,
            manualStatus = manualStatus,
            manualRecording = manualRecording,
            busy = busy,
            onManualTalk = {
                if (manualRecording) stopManualTalkAndAsk() else startManualTalk()
            },
            messages = messages,
            question = question,
            onQuestion = { question = it },
            onSend = { submitQuestion(question) },
            manualEnabled = voiceMode == VoiceRuntime.MODE_OFF
        )
    } else {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(SlantedPanelShape)
                .background(ThemePanelBaseColor(themeId, opacity))
        ) {
            ThemeBackdrop(
                themeId = themeId,
                modifier = Modifier.matchParentSize(),
                opacity = opacity
            )

            ThemeFrameOverlay(
                themeId = themeId,
                modifier = Modifier.matchParentSize(),
                opacity = opacity
            )

            ThemeBadge(
                themeId = themeId,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 48.dp, bottom = 34.dp)
            )

            Row(
                modifier = Modifier.fillMaxSize()
            ) {
                Sidebar(
                    activePage = activePage,
                    onPage = { activePage = it },
                    onSettings = onSettings,
                    sharing = sharing,
                    usage = usage,
                    opacity = opacity
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(
                            start = 18.dp,
                            end = 150.dp,
                            top = 18.dp,
                            bottom = 16.dp
                        ),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    TopControls(
                        fullVision = fullVision,
                        onFullVision = { enabled ->
                            fullVision = enabled
                            settings.saveFullVision(enabled)
                            CaptureStore.fullVisionEnabled =
                                enabled

                            if (sharing) {
                                activity.startService(
                                    Intent(
                                        activity,
                                        CaptureService::class.java
                                    )
                                        .setAction(
                                            CaptureService.ACTION_SET_FULL_VISION
                                        )
                                        .putExtra(
                                            CaptureService.EXTRA_FULL_VISION,
                                            enabled
                                        )
                                )
                            }
                        },
                        voiceMode = voiceMode,
                        onWakeMode = { enabled ->
                            setVoiceMode(
                                if (enabled) {
                                    VoiceRuntime.MODE_WAKE
                                } else {
                                    VoiceRuntime.MODE_OFF
                                }
                            )
                        },
                        onLiveMode = { enabled ->
                            setVoiceMode(
                                if (enabled) {
                                    VoiceRuntime.MODE_LIVE
                                } else {
                                    VoiceRuntime.MODE_OFF
                                }
                            )
                        },
                        voiceReplies = voiceReplies,
                        onVoiceReplies = { enabled ->
                            voiceReplies = enabled
                            settings.saveVoiceReplies(enabled)
                            if (!enabled) player.stop()
                        },
                        bargeIn = bargeIn,
                        onBargeIn = { enabled ->
                            bargeIn = enabled
                            settings.saveBargeIn(enabled)
                        },
                        opacity = opacity
                    )

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                val manager =
                                    activity.getSystemService(
                                        Context.MEDIA_PROJECTION_SERVICE
                                    ) as MediaProjectionManager

                                projectionLauncher.launch(
                                    manager.createScreenCaptureIntent()
                                )
                            },
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = Ink
                                )
                        ) {
                            Text(
                                if (sharing) {
                                    "Vision active"
                                } else {
                                    "Start Vision"
                                }
                            )
                        }

                        OutlinedButton(
                            enabled = sharing,
                            onClick = {
                                activity.stopService(
                                    Intent(
                                        activity,
                                        CaptureService::class.java
                                    )
                                )
                                sharing = false
                            },
                            colors =
                                ButtonDefaults.outlinedButtonColors(
                                    contentColor = Ink
                                )
                        ) {
                            Text("Stop Vision")
                        }

                        if (
                            voiceMode !=
                            VoiceRuntime.MODE_OFF
                        ) {
                            StatusChip(
                                text = voiceRuntimeStatus,
                                positive = true,
                                opacity = opacity
                            )
                        }

                        if (bargeIn) {
                            StatusChip(
                                text = "Barge-in ready",
                                positive = false,
                                opacity = opacity
                            )
                        }
                    }

                    when (activePage) {
                        "Vision" -> {
                            VisionPage(
                                modifier = Modifier.weight(1f),
                                sharing = sharing,
                                fullVision = fullVision,
                                visionStatus = visionStatus,
                                latestObservation =
                                    latestObservation,
                                opacity = opacity
                            )
                        }

                        "Voice" -> {
                            VoicePage(
                                modifier = Modifier.weight(1f),
                                voiceMode = voiceMode,
                                voiceStatus =
                                    voiceRuntimeStatus,
                                manualStatus = manualStatus,
                                manualRecording =
                                    manualRecording,
                                busy = busy,
                                onManualTalk = {
                                    if (manualRecording) {
                                        stopManualTalkAndAsk()
                                    } else {
                                        startManualTalk()
                                    }
                                },
                                bargeIn = bargeIn,
                                opacity = opacity
                            )
                        }

                        "Help" -> {
                            HelpPage(
                                modifier = Modifier.weight(1f),
                                opacity = opacity
                            )
                        }

                        else -> {
                            ChatPage(
                                modifier = Modifier.weight(1f),
                                messages = messages,
                                question = question,
                                onQuestion = {
                                    question = it
                                },
                                busy = busy,
                                onSend = {
                                    submitQuestion(question)
                                },
                                onTalk = {
                                    if (manualRecording) {
                                        stopManualTalkAndAsk()
                                    } else {
                                        startManualTalk()
                                    }
                                },
                                manualRecording =
                                    manualRecording,
                                manualEnabled =
                                    voiceMode ==
                                        VoiceRuntime.MODE_OFF,
                                opacity = opacity
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun Sidebar(
    activePage: String,
    onPage: (String) -> Unit,
    onSettings: () -> Unit,
    sharing: Boolean,
    usage: UsageSnapshot,
    opacity: Float
) {
    Column(
        modifier = Modifier
            .width(210.dp)
            .fillMaxHeight()
            .background(
                Cloud.copy(alpha = (opacity * 0.78f).coerceAtMost(0.92f))
            )
            .padding(
                start = 18.dp,
                end = 18.dp,
                top = 22.dp,
                bottom = 18.dp
            )
    ) {
        BrandHeader(
            title = "QuestSight",
            subtitle = "Your AI companion",
            compact = true
        )

        Spacer(Modifier.height(28.dp))

        SidebarItem(
            label = "Chat",
            glyph = "◫",
            selected = activePage == "Chat",
            onClick = { onPage("Chat") }
        )

        SidebarItem(
            label = "Vision",
            glyph = "◉",
            selected = activePage == "Vision",
            onClick = { onPage("Vision") }
        )

        SidebarItem(
            label = "Voice",
            glyph = "≋",
            selected = activePage == "Voice",
            onClick = { onPage("Voice") }
        )

        SidebarItem(
            label = "Help",
            glyph = "?",
            selected = activePage == "Help",
            onClick = { onPage("Help") }
        )

        SidebarItem(
            label = "Settings",
            glyph = "⚙",
            selected = false,
            onClick = onSettings
        )

        Spacer(Modifier.weight(1f))

        HorizontalDivider(color = Hairline)

        Spacer(Modifier.height(12.dp))

        Text(
            if (sharing) {
                "●  Meta Quest vision connected"
            } else {
                "○  Vision not started"
            },
            color =
                if (sharing) StatusGreen
                else SoftInk,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "USAGE TODAY",
            fontSize = 10.sp,
            color = SoftInk,
            letterSpacing = 1.4.sp
        )

        Text(
            "${formatCompact(usage.totalTokens)} tokens",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )

        Text(
            "${usage.responseRequests} responses • " +
                "${usage.fullVisionSamples} vision samples",
            color = SoftInk,
            fontSize = 10.sp
        )

        Spacer(Modifier.height(14.dp))

        Text(
            "QuestSight v0.22.0",
            color = SoftInk,
            fontSize = 9.sp
        )

        Text(
            "Made by The Virtual Samurai",
            color = Ink,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            "Bring your own AI provider",
            color = SoftInk,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun SidebarItem(
    label: String,
    glyph: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) {
                    Color(0xFFE7E7E7)
                } else {
                    Color.Transparent
                }
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = 12.dp,
                vertical = 13.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Text(
            glyph,
            fontSize = 19.sp,
            color = Ink
        )

        Text(
            label,
            fontWeight =
                if (selected) FontWeight.SemiBold
                else FontWeight.Normal,
            color = Ink
        )
    }
}

/**
 * Live credit-usage warning shown under the top controls (and under the
 * bespoke themes) whenever a mode that continuously spends API credits
 * is on. Renders nothing when every mode is in its cheap/off state.
 */
@Composable
fun ApiCostWarning(
    fullVision: Boolean,
    voiceMode: String,
    modifier: Modifier = Modifier
) {
    val live = voiceMode == VoiceRuntime.MODE_LIVE
    val wake = voiceMode == VoiceRuntime.MODE_WAKE

    val text = when {
        fullVision && live ->
            "⚠ Credits are running NOW: FULL Vision sends a headset view to your AI provider " +
                "about every 5 seconds, and Live Conversation pays for transcription + an AI " +
                "reply on every turn. Turn one or both off to stop the charges adding up."
        fullVision ->
            "⚠ FULL Vision is ON — a headset view is sent to your AI provider about every " +
                "5 seconds (roughly 12 image requests a minute), so API credits are being " +
                "used continuously. Switch Vision to ASK to pay only when you ask it to look."
        live ->
            "⚠ Live Conversation is ON — the mic is always listening and every turn costs " +
                "paid transcription plus a paid AI reply. Use Hey GPT or push-to-talk to " +
                "spend far less, and turn this off when you stop talking to QuestSight."
        wake ->
            "Note: Hey GPT is ON — speech is transcribed (paid) while it listens for the " +
                "wake phrase; answers are only charged after it hears “Hey GPT”. Turn it " +
                "off when you're done talking to QuestSight."
        else -> null
    } ?: return

    Surface(
        color = Color(0xFFFFF1C9).copy(alpha = 0.95f),
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Text(
            text,
            color = Color(0xFF6B4E00),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 15.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun TopControls(
    fullVision: Boolean,
    onFullVision: (Boolean) -> Unit,
    voiceMode: String,
    onWakeMode: (Boolean) -> Unit,
    onLiveMode: (Boolean) -> Unit,
    voiceReplies: Boolean,
    onVoiceReplies: (Boolean) -> Unit,
    bargeIn: Boolean,
    onBargeIn: (Boolean) -> Unit,
    opacity: Float
) {
    Column(modifier = Modifier.fillMaxWidth()) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color =
                PureWhite.copy(
                    alpha =
                        (opacity * 0.92f)
                            .coerceIn(0.5f, 1f)
                ),
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier.padding(
                    start = 12.dp,
                    end = 6.dp,
                    top = 6.dp,
                    bottom = 6.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column {
                    Text(
                        "Vision — what it sends",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Text(
                        if (fullVision) {
                            "FULL: a view every ~5s • burns credits"
                        } else {
                            "ASK: only when you ask it to look • cheapest"
                        },
                        color = SoftInk,
                        fontSize = 9.sp
                    )
                }

                MiniSegment(
                    left = "Ask only",
                    right = "Full ~5s",
                    rightSelected = fullVision,
                    onChange = onFullVision
                )
            }
        }

        TogglePill(
            title = "Hey GPT wake word",
            subtitle = "Say “Hey GPT”, then ask • speech transcribed (paid)",
            checked =
                voiceMode == VoiceRuntime.MODE_WAKE,
            onCheckedChange = onWakeMode,
            opacity = opacity
        )

        TogglePill(
            title = "Live conversation",
            subtitle = "Always listening • paid transcription + reply every turn",
            checked =
                voiceMode == VoiceRuntime.MODE_LIVE,
            onCheckedChange = onLiveMode,
            opacity = opacity
        )

        TogglePill(
            title = "Voice replies",
            subtitle = "Speaks answers aloud • built-in voice (free)",
            checked = voiceReplies,
            onCheckedChange = onVoiceReplies,
            opacity = opacity
        )

        TogglePill(
            title = "Barge-in",
            subtitle = "Interrupt while it speaks • free",
            checked = bargeIn,
            onCheckedChange = onBargeIn,
            opacity = opacity
        )
    }

    ApiCostWarning(
        fullVision = fullVision,
        voiceMode = voiceMode,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    )
    }
}

@Composable
private fun MiniSegment(
    left: String,
    right: String,
    rightSelected: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFEAEAEA))
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (!rightSelected) Ink
                    else Color.Transparent
                )
                .clickable { onChange(false) }
                .padding(
                    horizontal = 11.dp,
                    vertical = 7.dp
                )
        ) {
            Text(
                left,
                color =
                    if (!rightSelected) PureWhite
                    else SoftInk,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (rightSelected) Ink
                    else Color.Transparent
                )
                .clickable { onChange(true) }
                .padding(
                    horizontal = 11.dp,
                    vertical = 7.dp
                )
        ) {
            Text(
                right,
                color =
                    if (rightSelected) PureWhite
                    else SoftInk,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TogglePill(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    opacity: Float
) {
    Surface(
        color =
            PureWhite.copy(
                alpha =
                    (opacity * 0.92f)
                        .coerceIn(0.5f, 1f)
            ),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(
                start = 12.dp,
                end = 6.dp,
                top = 5.dp,
                bottom = 5.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
                Text(
                    subtitle,
                    color = SoftInk,
                    fontSize = 9.sp
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = Ink,
                    uncheckedThumbColor = PureWhite,
                    uncheckedTrackColor = Color(0xFFCFCFCF),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}


@Composable
private fun HelpPage(
    modifier: Modifier = Modifier,
    opacity: Float
) {
    GlassCard(
        opacity = opacity,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                "How to use QuestSight",
                fontSize = 25.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                "Quick setup",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            HelpStep(
                "1",
                "Choose a provider and add its API key",
                "Open Settings, pick OpenAI, OpenRouter, Anthropic, Google Gemini, Groq, or a custom OpenAI-compatible gateway, paste that provider's API key, choose or type a model, press Test connection, then Save. Each provider keeps its own key and model. Prefer free? Use the Free starter card at the top of Settings — OpenRouter free models, Gemini free tier, and Groq free tier can see your screen and answer for free, and if one hits its quota QuestSight automatically switches to your other saved free services. Subscriptions (such as ChatGPT) are separate from API billing. Spoken replies use your headset's built-in voice for free; microphone transcription still uses an OpenAI key saved under the OpenAI provider."
            )

            HelpStep(
                "2",
                "Start Vision",
                "Press Start Vision and approve the Meta screen-sharing prompt. QuestSight cannot see your current headset view until this is active."
            )

            HelpStep(
                "3",
                "Choose how Vision works — this controls cost",
                "ASK (Ask only) sends the current view only when a visual question needs it — cheapest. FULL sends a headset view to your AI provider about every five seconds (roughly 12 image requests a minute) and keeps short-term visual memory. FULL keeps using API credits even when you are not asking anything, so switch back to ASK when you don't need constant awareness."
            )

            HelpStep(
                "4",
                "Choose a voice mode — hands-free listening is paid",
                "Manual Talk (push-to-talk) is charged once per press — cheapest. Hey GPT transcribes the speech it hears (paid) while listening for the wake phrase, then charges an answer after “Hey GPT”. Live Conversation listens continuously and charges transcription + a reply for every turn — most convenient, most expensive. Hey GPT and Live Conversation are mutually exclusive. Turn hands-free modes off when you're done talking to QuestSight."
            )

            HelpStep(
                "5",
                "Return to your game",
                "After Vision and your preferred hands-free voice mode are active, you can minimize or close the QuestSight panel and return to the game. The foreground services keep the enabled features running."
            )

            HorizontalDivider(color = Hairline)

            Text(
                "What every control does",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            HelpControl(
                "Vision: Ask only / Full ~5s",
                "ASK = on-demand visual analysis: a view is sent only when your question needs it (pay per look). FULL = a view is sent to your provider about every five seconds for recent scene memory (pay continuously, roughly 12 image requests a minute). A warning strip appears under the top bar while FULL is on."
            )

            HelpControl(
                "Hey GPT wake word",
                "Wake-word mode. Say “Hey GPT” followed by your question, or say only “Hey GPT” and then speak the question as the next utterance. Speech is transcribed (paid) while it listens for the wake phrase; answers are charged after the wake phrase."
            )

            HelpControl(
                "Hey GPT acknowledgement sound",
                "On by default. Plays a louder two-note soft confirmation chime after a valid Hey GPT request is accepted so you immediately know QuestSight heard you before the answer is ready. Turn it on or off in Settings."
            )

            HelpControl(
                "Live conversation",
                "Continuous conversational turn-taking: speak naturally without saying GPT and QuestSight treats the end of your speech as the next turn. Because it is always listening, every turn costs paid transcription plus a paid AI reply — turn it off when you stop talking to QuestSight. A warning strip appears under the top bar while it is on."
            )

            HelpControl(
                "Voice replies",
                "When on, QuestSight speaks answers through the headset. It first uses your Quest's built-in on-device voice — free, no key, no credits. Only if that built-in voice is unavailable does it fall back to paid OpenAI speech. When off, responses remain text-only."
            )

            HelpControl(
                "Barge-in",
                "Free. Lets you interrupt QuestSight while it is speaking. Your speech stops the current spoken answer and becomes the next conversation turn (that follow-up turn is then charged as usual)."
            )

            HelpControl(
                "Start Vision",
                "Starts Meta screen capture so QuestSight can use the current headset view."
            )

            HelpControl(
                "Stop Vision",
                "Stops headset screen capture. Voice chat can continue, but QuestSight can no longer inspect the current view."
            )

            HelpControl(
                "MIC / Push to Talk",
                "Records one spoken question manually when Hey GPT and Live Conversation are off."
            )

            HelpControl(
                "Send",
                "Sends the typed message. If Vision is active, the current frame can be included for visual questions."
            )

            HelpControl(
                "Window transparency",
                "Located in Settings. Lower opacity shows more of the VR world behind the floating QuestSight panel."
            )

            HelpControl(
                "Usage today",
                "Shows API activity generated by this QuestSight installation, including tokens, visual requests, Full Vision samples, transcription duration, and speech requests. It is not your entire provider account usage."
            )

            HorizontalDivider(color = Hairline)

            Text(
                "Useful examples",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                "“Hey GPT, what am I looking at?”\n" +
                    "“Where is the switch for this door?”\n" +
                    "“Look at this menu and tell me what I need to select.”\n" +
                    "“Which direction should I go?”\n" +
                    "“What did I just walk past?”",
                color = SoftInk,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            HorizontalDivider(color = Hairline)

            Text(
                "If something is not working",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            HelpControl(
                "QuestSight says it cannot see",
                "Make sure Vision is active and that you approved Meta's screen-sharing prompt."
            )

            HelpControl(
                "Voice does not hear you",
                "Check that microphone permission was granted. Turn the hands-free mode off and back on after granting permission."
            )

            HelpControl(
                "QuestSight hears itself",
                "Enable Barge in only when you need interruption. QuestSight uses echo cancellation and an echo filter, but very loud headset audio can still leak into the microphone."
            )

            HelpControl(
                "Usage is climbing quickly",
                "Switch FULL Vision back to ASK. FULL Vision can create a visual API request about every five seconds."
            )

            Text(
                "Privacy reminder: voice features send microphone audio to OpenAI, and visual features can send headset images to your selected AI provider. Turn off Vision or voice modes when you do not want those features processing what is around you.",
                color = SoftInk,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun HelpStep(
    number: String,
    title: String,
    body: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Ink),
            contentAlignment = Alignment.Center
        ) {
            Text(
                number,
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                title,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
            Text(
                body,
                color = SoftInk,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun HelpControl(
    control: String,
    description: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            control,
            fontWeight = FontWeight.SemiBold,
            color = Ink
        )
        Text(
            description,
            color = SoftInk,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun ChatPage(
    modifier: Modifier = Modifier,
    messages: List<ChatMessage>,
    question: String,
    onQuestion: (String) -> Unit,
    busy: Boolean,
    onSend: () -> Unit,
    onTalk: () -> Unit,
    manualRecording: Boolean,
    manualEnabled: Boolean,
    opacity: Float
) {
    Surface(
        color =
            PureWhite.copy(
                alpha =
                    (opacity * 0.76f)
                        .coerceIn(0.42f, 0.94f)
            ),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {
                messages.forEach {
                    ChatBubble(
                        message = it,
                        opacity = opacity
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = onQuestion,
                    placeholder = {
                        Text(
                            "Ask about what you're seeing…"
                        )
                    },
                    modifier = Modifier.weight(1f),
                    minLines = 1,
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp)
                )

                OutlinedButton(
                    enabled = manualEnabled && !busy,
                    onClick = onTalk,
                    modifier = Modifier.height(56.dp),
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            contentColor = Ink
                        )
                ) {
                    Text(
                        if (manualRecording) {
                            "STOP"
                        } else {
                            "MIC"
                        }
                    )
                }

                Button(
                    enabled =
                        !busy &&
                            question.isNotBlank(),
                    onClick = onSend,
                    modifier = Modifier
                        .height(56.dp)
                        .width(62.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = Ink
                        )
                ) {
                    Text("↑", fontSize = 24.sp)
                }
            }
        }
    }
}

@Composable
private fun VisionPage(
    modifier: Modifier = Modifier,
    sharing: Boolean,
    fullVision: Boolean,
    visionStatus: String,
    latestObservation: String,
    opacity: Float
) {
    GlassCard(
        opacity = opacity,
        modifier = modifier
            .fillMaxWidth()
    ) {
        Text(
            "Vision",
            fontSize = 25.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            if (sharing) {
                "Headset capture is active."
            } else {
                "Vision is not running. Press Start Vision above."
            },
            color = SoftInk
        )

        Spacer(Modifier.height(18.dp))

        Text(
            if (fullVision) {
                "FULL VISION"
            } else {
                "ON-DEMAND VISION"
            },
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.2.sp
        )

        Text(
            if (fullVision) {
                "QuestSight samples your current view about every five seconds and keeps compact short-term visual memory. " +
                    "This is the expensive mode: roughly 12 image requests per minute are sent to your AI provider (and charged) " +
                    "for as long as it stays on — even when you are not asking questions. Switch to ASK when you don't need it."
            } else {
                "The current frame stays on the Quest and is sent only when a visual question needs it — the cheaper way to use Vision, " +
                    "because you pay per look instead of continuously."
            },
            color = SoftInk
        )

        Spacer(Modifier.height(18.dp))

        Text(
            "Status",
            fontWeight = FontWeight.SemiBold
        )
        Text(
            visionStatus,
            color = StatusGreen
        )

        if (latestObservation.isNotBlank()) {
            Spacer(Modifier.height(18.dp))
            Text(
                "Latest visual memory",
                fontWeight = FontWeight.SemiBold
            )
            Text(
                latestObservation,
                color = SoftInk
            )
        }
    }
}

@Composable
private fun VoicePage(
    modifier: Modifier = Modifier,
    voiceMode: String,
    voiceStatus: String,
    manualStatus: String,
    manualRecording: Boolean,
    busy: Boolean,
    onManualTalk: () -> Unit,
    bargeIn: Boolean,
    opacity: Float
) {
    GlassCard(
        opacity = opacity,
        modifier = modifier
            .fillMaxWidth()
    ) {
        Text(
            "Voice",
            fontSize = 25.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            when (voiceMode) {
                VoiceRuntime.MODE_WAKE ->
                    "Hey GPT mode is active — speech is transcribed (paid) while it listens for the wake phrase. " +
                        "Answers are charged only after it hears “Hey GPT”, but listening itself is not free."

                VoiceRuntime.MODE_LIVE ->
                    "Live Conversation is active — and listening hands-free the whole time. Every turn you speak costs " +
                        "paid transcription plus a paid AI reply, so turn it off when you stop talking to QuestSight."

                else ->
                    "Hands-free voice is off. Push-to-talk below charges one transcription + one reply per press — " +
                        "the cheapest voice option."
            },
            color = SoftInk
        )

        Spacer(Modifier.height(12.dp))

        Text(
            if (
                voiceMode !=
                VoiceRuntime.MODE_OFF
            ) {
                voiceStatus
            } else {
                manualStatus.ifBlank {
                    "Use Talk for push-to-talk, or enable a hands-free mode above."
                }
            },
            color =
                if (
                    voiceMode !=
                    VoiceRuntime.MODE_OFF
                ) {
                    StatusGreen
                } else {
                    SoftInk
                }
        )

        Spacer(Modifier.height(22.dp))

        Button(
            enabled =
                voiceMode ==
                    VoiceRuntime.MODE_OFF &&
                    (!busy || manualRecording),
            onClick = onManualTalk,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = Ink
                )
        ) {
            Text(
                if (manualRecording) {
                    "Stop & Ask"
                } else {
                    "Push to Talk"
                }
            )
        }

        Spacer(Modifier.height(22.dp))

        Text(
            "Barge-in interruption",
            fontWeight = FontWeight.SemiBold
        )

        Text(
            if (bargeIn) {
                "ON — while QuestSight is speaking, the mic keeps listening. " +
                    "If you start talking, playback is cancelled and your interruption becomes the next turn."
            } else {
                "OFF — the microphone ignores speech while QuestSight is replying."
            },
            color = SoftInk
        )
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    opacity: Float
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            if (message.fromUser) {
                Arrangement.End
            } else {
                Arrangement.Start
            }
    ) {
        Surface(
            color =
                if (message.fromUser) {
                    Ink.copy(alpha = 0.94f)
                } else {
                    Cloud.copy(
                        alpha =
                            (opacity * 0.92f)
                                .coerceIn(0.55f, 1f)
                    )
                },
            shape = RoundedCornerShape(18.dp),
            shadowElevation =
                if (message.fromUser) 1.dp
                else 2.dp,
            modifier =
                if (message.fromUser) {
                    Modifier.fillMaxWidth(0.58f)
                } else {
                    Modifier.fillMaxWidth(0.76f)
                }
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 11.dp
                )
            ) {
                Text(
                    if (message.fromUser) {
                        "You"
                    } else {
                        "QuestSight"
                    },
                    color =
                        if (message.fromUser) {
                            Color(0xFFCACACA)
                        } else {
                            Ink
                        },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    message.text,
                    color =
                        if (message.fromUser) {
                            PureWhite
                        } else {
                            Ink
                        }
                )
            }
        }
    }
}

@Composable
private fun StatusChip(
    text: String,
    positive: Boolean,
    opacity: Float
) {
    Surface(
        color =
            if (positive) {
                Color(0xFFE8F5F0)
                    .copy(alpha = opacity)
            } else {
                Cloud.copy(alpha = opacity)
            },
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text,
            color =
                if (positive) StatusGreen
                else Ink,
            fontSize = 11.sp,
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 7.dp
            )
        )
    }
}

@Composable
private fun GlassCard(
    opacity: Float,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        color =
            PureWhite.copy(
                alpha =
                    (opacity * 0.86f)
                        .coerceIn(0.48f, 1f)
            ),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}


@Composable
private fun AboutLine(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            color = SoftInk,
            fontSize = 12.sp
        )
        Text(
            value,
            color = Ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun UsageGrid(
    usage: UsageSnapshot
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        UsageLine(
            "Text / vision tokens",
            "${formatCompact(usage.totalTokens)} total"
        )

        UsageLine(
            "Input / output",
            "${formatCompact(usage.inputTokens)} / " +
                formatCompact(usage.outputTokens)
        )

        UsageLine(
            "Model responses",
            usage.responseRequests.toString()
        )

        UsageLine(
            "Vision requests",
            usage.visionRequests.toString()
        )

        UsageLine(
            "Full Vision samples",
            usage.fullVisionSamples.toString()
        )

        UsageLine(
            "Transcription",
            "${usage.transcriptionRequests} requests • " +
                formatDuration(usage.transcriptionSeconds)
        )

        UsageLine(
            "Spoken replies",
            "${usage.ttsRequests} requests • " +
                "${formatCompact(usage.ttsCharacters)} chars"
        )
    }
}

@Composable
private fun UsageLine(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {
        Text(label, color = SoftInk)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun BrandHeader(
    title: String,
    subtitle: String,
    compact: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 30.dp else 36.dp)
                .clip(RoundedCornerShape(if (compact) 9.dp else 11.dp))
                .background(Ink),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "QS",
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 10.sp else 12.sp
            )
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                title,
                color = Ink,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 17.sp else 21.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )

            Text(
                subtitle,
                color = SoftInk,
                fontSize = if (compact) 8.sp else 10.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DecorativeBrand(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End
    ) {
        Box(
            modifier = Modifier
                .size(146.dp)
                .clip(RoundedCornerShape(42.dp))
                .background(
                    Color.White.copy(alpha = 0.34f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "QS",
                color = Ink.copy(alpha = 0.10f),
                fontSize = 78.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "POWERED BY OPENAI",
            color = Ink.copy(alpha = 0.34f),
            fontSize = 8.sp,
            letterSpacing = 1.2.sp
        )
    }
}

@Composable
private fun WaveField(
    modifier: Modifier,
    opacity: Float
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseAlpha =
            (0.16f * opacity)
                .coerceIn(0.05f, 0.18f)

        for (i in 0..22) {
            val y =
                h * 0.04f +
                    i * h * 0.032f

            val p = Path().apply {
                moveTo(w * 0.62f, y)
                cubicTo(
                    w * 0.72f,
                    y - h * 0.09f,
                    w * 0.80f,
                    y + h * 0.12f,
                    w * 0.88f,
                    y + h * 0.03f
                )
                cubicTo(
                    w * 0.94f,
                    y - h * 0.05f,
                    w * 0.98f,
                    y + h * 0.06f,
                    w,
                    y
                )
            }

            drawPath(
                path = p,
                color = Ink.copy(alpha = baseAlpha),
                style = Stroke(width = 1.35f)
            )
        }

        for (i in 0..16) {
            val y =
                h * 0.70f +
                    i * h * 0.025f

            val p = Path().apply {
                moveTo(w * 0.43f, h)
                cubicTo(
                    w * 0.55f,
                    y - h * 0.08f,
                    w * 0.70f,
                    y + h * 0.08f,
                    w * 0.82f,
                    y
                )
                cubicTo(
                    w * 0.90f,
                    y - h * 0.04f,
                    w * 0.96f,
                    y + h * 0.03f,
                    w,
                    y - h * 0.015f
                )
            }

            drawPath(
                path = p,
                color =
                    Ink.copy(
                        alpha = baseAlpha * 0.80f
                    ),
                style = Stroke(width = 1.15f)
            )
        }
    }
}

private fun formatCompact(value: Long): String =
    when {
        value >= 1_000_000 ->
            String.format(
                "%.1fM",
                value / 1_000_000.0
            )

        value >= 1_000 ->
            String.format(
                "%.1fK",
                value / 1_000.0
            )

        else ->
            value.toString()
    }

private fun formatDuration(seconds: Double): String {
    val total = seconds.roundToInt()
    val minutes = total / 60
    val secs = total % 60

    return if (minutes > 0) {
        "${minutes}m ${secs}s"
    } else {
        "${secs}s"
    }
}
