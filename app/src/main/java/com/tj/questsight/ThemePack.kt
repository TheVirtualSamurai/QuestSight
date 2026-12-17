package com.tj.questsight

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class QuestSightThemeSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val backgroundTop: Color,
    val backgroundBottom: Color
)

object QuestSightThemes {
    val all = listOf(
        QuestSightThemeSpec(
            id = "default",
            name = "QuestSight",
            subtitle = "Clean glass UI",
            primary = Color(0xFF111111),
            secondary = Color(0xFF5E5E5E),
            tertiary = Color(0xFFD8D8D8),
            backgroundTop = Color(0xFFF8F8F8),
            backgroundBottom = Color(0xFFEDEDED)
        ),
        QuestSightThemeSpec(
            id = "nordic",
            name = "Nordic Fantasy",
            subtitle = "Parchment map / Skyrim style",
            primary = Color(0xFF5A4831),
            secondary = Color(0xFF8A704E),
            tertiary = Color(0xFFD9C49A),
            backgroundTop = Color(0xFFE7D6B6),
            backgroundBottom = Color(0xFFD7C19A)
        ),
        QuestSightThemeSpec(
            id = "wasteland",
            name = "Wasteland Terminal",
            subtitle = "Fallout-style retro terminal",
            primary = Color(0xFF9BFF73),
            secondary = Color(0xFF73C85E),
            tertiary = Color(0xFF25412A),
            backgroundTop = Color(0xFF192116),
            backgroundBottom = Color(0xFF090D08)
        ),
        QuestSightThemeSpec(
            id = "cyberpunk",
            name = "Cyberpunk",
            subtitle = "Neon city HUD",
            primary = Color(0xFF39F4FF),
            secondary = Color(0xFFFF31C8),
            tertiary = Color(0xFF3E1D4F),
            backgroundTop = Color(0xFF0E0A14),
            backgroundBottom = Color(0xFF05030A)
        ),
        QuestSightThemeSpec(
            id = "scifi",
            name = "Sci-Fi HUD",
            subtitle = "Clean blue tactical UI",
            primary = Color(0xFF6ED9FF),
            secondary = Color(0xFFB5EEFF),
            tertiary = Color(0xFF224557),
            backgroundTop = Color(0xFF0E1A22),
            backgroundBottom = Color(0xFF040A0F)
        ),
        QuestSightThemeSpec(
            id = "arcane",
            name = "Arcane Mage",
            subtitle = "Mystic violet sigils",
            primary = Color(0xFFCEA8FF),
            secondary = Color(0xFF7A5CE5),
            tertiary = Color(0xFF3B255D),
            backgroundTop = Color(0xFF181022),
            backgroundBottom = Color(0xFF09050F)
        ),
        QuestSightThemeSpec(
            id = "minimaldark",
            name = "Minimal Dark",
            subtitle = "Low-distraction dark glass",
            primary = Color(0xFFF4F4F4),
            secondary = Color(0xFF9E9E9E),
            tertiary = Color(0xFF555555),
            backgroundTop = Color(0xFF151515),
            backgroundBottom = Color(0xFF090909)
        ),
        QuestSightThemeSpec(
            id = "virtualsamurai",
            name = "Virtual Samurai",
            subtitle = "Synthwave creator theme",
            primary = Color(0xFF25E5EA),
            secondary = Color(0xFFFF19F3),
            tertiary = Color(0xFF6B58FF),
            backgroundTop = Color(0xFF35D6C8),
            backgroundBottom = Color(0xFFB400D8)
        )
    )

    fun byId(id: String): QuestSightThemeSpec =
        all.firstOrNull { it.id == id } ?: all.first()
}

fun ThemePanelBaseColor(
    themeId: String,
    opacity: Float
): Color {
    return when (themeId) {
        "nordic" -> Color(0xFFF1E3C5).copy(alpha = (opacity * 0.96f).coerceIn(0.55f, 1f))
        "wasteland" -> Color(0xFF0C130B).copy(alpha = (opacity * 0.94f).coerceIn(0.55f, 1f))
        "cyberpunk" -> Color(0xFF120B18).copy(alpha = (opacity * 0.92f).coerceIn(0.55f, 1f))
        "scifi" -> Color(0xFF0A141B).copy(alpha = (opacity * 0.92f).coerceIn(0.55f, 1f))
        "arcane" -> Color(0xFF130B1B).copy(alpha = (opacity * 0.92f).coerceIn(0.55f, 1f))
        "minimaldark" -> Color(0xFF121212).copy(alpha = (opacity * 0.90f).coerceIn(0.55f, 1f))
        "virtualsamurai" -> Color.White.copy(alpha = (opacity * 0.82f).coerceIn(0.48f, 1f))
        else -> PureWhite.copy(alpha = opacity)
    }
}

@Composable
fun ThemeBackdrop(
    themeId: String,
    modifier: Modifier = Modifier,
    opacity: Float = 1f
) {
    val theme = QuestSightThemes.byId(themeId)

    Box(
        modifier = modifier.background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    theme.backgroundTop.copy(alpha = (0.96f * opacity).coerceIn(0.45f, 1f)),
                    theme.backgroundBottom.copy(alpha = (0.96f * opacity).coerceIn(0.45f, 1f))
                )
            )
        )
    ) {
        when (theme.id) {
            "virtualsamurai" -> VirtualSamuraiBackdrop(opacity)
            "nordic" -> NordicBackdrop(theme, opacity)
            "wasteland" -> WastelandBackdrop(theme, opacity)
            "cyberpunk" -> CyberpunkBackdrop(theme, opacity)
            "scifi" -> SciFiBackdrop(theme, opacity)
            "arcane" -> ArcaneBackdrop(theme, opacity)
            "minimaldark" -> MinimalDarkBackdrop(theme, opacity)
            else -> DefaultBackdrop(theme, opacity)
        }
    }
}

@Composable
fun ThemeFrameOverlay(
    themeId: String,
    modifier: Modifier = Modifier,
    opacity: Float = 1f
) {
    val theme = QuestSightThemes.byId(themeId)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        fun drawCornerL(
            left: Float,
            top: Float,
            rightDir: Float,
            downDir: Float,
            color: Color,
            len: Float,
            thickness: Float
        ) {
            drawLine(
                color = color,
                start = androidx.compose.ui.geometry.Offset(left, top),
                end = androidx.compose.ui.geometry.Offset(left + len * rightDir, top),
                strokeWidth = thickness,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = androidx.compose.ui.geometry.Offset(left, top),
                end = androidx.compose.ui.geometry.Offset(left, top + len * downDir),
                strokeWidth = thickness,
                cap = StrokeCap.Round
            )
        }

        when (theme.id) {
            "nordic" -> {
                val borderColor = theme.secondary.copy(alpha = 0.30f * opacity)
                drawRoundRect(
                    color = borderColor,
                    size = androidx.compose.ui.geometry.Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f),
                    style = Stroke(width = 3f)
                )
                drawCornerL(24f, 24f, 1f, 1f, theme.primary.copy(alpha = 0.45f * opacity), 64f, 5f)
                drawCornerL(w - 24f, 24f, -1f, 1f, theme.primary.copy(alpha = 0.45f * opacity), 64f, 5f)
                drawCornerL(24f, h - 24f, 1f, -1f, theme.primary.copy(alpha = 0.45f * opacity), 64f, 5f)
                drawCornerL(w - 24f, h - 24f, -1f, -1f, theme.primary.copy(alpha = 0.45f * opacity), 64f, 5f)
            }
            "wasteland" -> {
                drawRoundRect(
                    color = theme.primary.copy(alpha = 0.26f * opacity),
                    size = androidx.compose.ui.geometry.Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(26f, 26f),
                    style = Stroke(width = 2.4f)
                )
                val rivetColor = theme.primary.copy(alpha = 0.22f * opacity)
                listOf(
                    androidx.compose.ui.geometry.Offset(18f, 18f),
                    androidx.compose.ui.geometry.Offset(w - 18f, 18f),
                    androidx.compose.ui.geometry.Offset(18f, h - 18f),
                    androidx.compose.ui.geometry.Offset(w - 18f, h - 18f)
                ).forEach {
                    drawCircle(rivetColor, radius = 4f, center = it)
                }
            }
            "cyberpunk" -> {
                val cyan = theme.primary.copy(alpha = 0.70f * opacity)
                val pink = theme.secondary.copy(alpha = 0.66f * opacity)
                drawCornerL(24f, 24f, 1f, 1f, cyan, 78f, 6f)
                drawCornerL(w - 24f, 24f, -1f, 1f, pink, 78f, 6f)
                drawCornerL(24f, h - 24f, 1f, -1f, pink, 78f, 6f)
                drawCornerL(w - 24f, h - 24f, -1f, -1f, cyan, 78f, 6f)
                drawLine(cyan, androidx.compose.ui.geometry.Offset(118f, 24f), androidx.compose.ui.geometry.Offset(w - 118f, 24f), 1.6f)
                drawLine(pink, androidx.compose.ui.geometry.Offset(118f, h - 24f), androidx.compose.ui.geometry.Offset(w - 118f, h - 24f), 1.6f)
            }
            "scifi" -> {
                val c = theme.primary.copy(alpha = 0.44f * opacity)
                drawRoundRect(
                    color = c,
                    size = androidx.compose.ui.geometry.Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f),
                    style = Stroke(width = 1.8f)
                )
                for (x in listOf(28f, w - 28f)) {
                    drawLine(c, androidx.compose.ui.geometry.Offset(x, 36f), androidx.compose.ui.geometry.Offset(x, h - 36f), 1.2f)
                }
                for (y in listOf(28f, h - 28f)) {
                    drawLine(c, androidx.compose.ui.geometry.Offset(36f, y), androidx.compose.ui.geometry.Offset(w - 36f, y), 1.2f)
                }
            }
            "arcane" -> {
                drawRoundRect(
                    color = theme.primary.copy(alpha = 0.22f * opacity),
                    size = androidx.compose.ui.geometry.Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(26f, 26f),
                    style = Stroke(width = 2f)
                )
                val cx = w - 86f
                val cy = 86f
                drawCircle(theme.secondary.copy(alpha = 0.18f * opacity), radius = 42f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(width = 2f))
                drawCircle(theme.primary.copy(alpha = 0.14f * opacity), radius = 26f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(width = 1.4f))
            }
            "minimaldark" -> {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.10f * opacity),
                    size = androidx.compose.ui.geometry.Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f),
                    style = Stroke(width = 1.5f)
                )
            }
            "virtualsamurai" -> {
                val c1 = Color.White.copy(alpha = 0.30f * opacity)
                val c2 = theme.secondary.copy(alpha = 0.36f * opacity)
                drawCornerL(22f, 22f, 1f, 1f, c1, 74f, 5f)
                drawCornerL(w - 22f, 22f, -1f, 1f, c2, 74f, 5f)
                drawCornerL(22f, h - 22f, 1f, -1f, c2, 74f, 5f)
                drawCornerL(w - 22f, h - 22f, -1f, -1f, c1, 74f, 5f)
            }
            else -> {
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.12f * opacity),
                    size = androidx.compose.ui.geometry.Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f),
                    style = Stroke(width = 1.3f)
                )
            }
        }
    }
}

@Composable
private fun DefaultBackdrop(
    theme: QuestSightThemeSpec,
    opacity: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        for (i in 0..26) {
            val y = size.height * (0.05f + i * 0.03f)
            val path = Path().apply {
                moveTo(size.width * 0.56f, y)
                cubicTo(
                    size.width * 0.70f, y - size.height * 0.08f,
                    size.width * 0.84f, y + size.height * 0.10f,
                    size.width, y + size.height * 0.015f
                )
            }
            drawPath(
                path = path,
                color = Color.Black.copy(alpha = 0.09f * opacity),
                style = Stroke(width = 1.25f)
            )
        }
    }
}

@Composable
private fun NordicBackdrop(
    theme: QuestSightThemeSpec,
    opacity: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // parchment grain
        for (i in 0..42) {
            val yy = h * (0.02f + i * 0.024f)
            drawLine(
                color = Color(0xFF9F8864).copy(alpha = 0.05f * opacity),
                start = androidx.compose.ui.geometry.Offset(0f, yy),
                end = androidx.compose.ui.geometry.Offset(w, yy + 8f),
                strokeWidth = 1.0f
            )
        }

        // mountain strokes like an old map
        fun ridge(points: List<Pair<Float, Float>>, alpha: Float) {
            val path = Path().apply {
                moveTo(w * points.first().first, h * points.first().second)
                for (p in points.drop(1)) {
                    lineTo(w * p.first, h * p.second)
                }
            }
            drawPath(path, color = Color(0xFF6A5637).copy(alpha = alpha * opacity), style = Stroke(width = 2.2f))
        }

        ridge(listOf(0.02f to 0.72f, 0.10f to 0.56f, 0.18f to 0.66f, 0.28f to 0.48f, 0.40f to 0.70f, 0.52f to 0.50f), 0.26f)
        ridge(listOf(0.36f to 0.74f, 0.48f to 0.60f, 0.60f to 0.78f, 0.72f to 0.58f, 0.86f to 0.70f, 0.98f to 0.54f), 0.22f)

        // compass rose
        val cx = w * 0.83f
        val cy = h * 0.22f
        drawCircle(Color(0xFF7A6545).copy(alpha = 0.18f * opacity), radius = h * 0.17f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(width = 3.5f))
        drawCircle(Color(0xFF7A6545).copy(alpha = 0.14f * opacity), radius = h * 0.11f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(width = 2f))
        for (i in 0..7) {
            val angle = Math.toRadians((45.0 * i) - 90.0)
            val x1 = cx + kotlin.math.cos(angle).toFloat() * h * 0.05f
            val y1 = cy + kotlin.math.sin(angle).toFloat() * h * 0.05f
            val x2 = cx + kotlin.math.cos(angle).toFloat() * h * 0.17f
            val y2 = cy + kotlin.math.sin(angle).toFloat() * h * 0.17f
            drawLine(Color(0xFF7A6545).copy(alpha = 0.20f * opacity), androidx.compose.ui.geometry.Offset(x1, y1), androidx.compose.ui.geometry.Offset(x2, y2), 2f, cap = StrokeCap.Round)
        }

        // route lines
        for (i in 0..6) {
            val y = h * (0.14f + i * 0.09f)
            val path = Path().apply {
                moveTo(w * 0.52f, y)
                cubicTo(
                    w * 0.60f, y - h * 0.05f,
                    w * 0.76f, y + h * 0.06f,
                    w, y + h * 0.01f
                )
            }
            drawPath(path, color = Color(0xFF7A6545).copy(alpha = 0.12f * opacity), style = Stroke(width = 1.4f))
        }

        // map text vibe
        drawContext.canvas.nativeCanvas.apply {
            save()
            rotate(-12f, w * 0.66f, h * 0.14f)
            drawText(
                "SKY MAP",
                w * 0.66f,
                h * 0.14f,
                android.graphics.Paint().apply {
                    color = android.graphics.Color.argb((65 * opacity).toInt(), 95, 74, 48)
                    textSize = 34f
                    typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.ITALIC)
                    isAntiAlias = true
                }
            )
            restore()
        }
    }
}

@Composable
private fun WastelandBackdrop(
    theme: QuestSightThemeSpec,
    opacity: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        var y = 0f
        while (y < h) {
            drawLine(
                color = theme.primary.copy(alpha = 0.06f * opacity),
                start = androidx.compose.ui.geometry.Offset(0f, y),
                end = androidx.compose.ui.geometry.Offset(w, y),
                strokeWidth = 1.1f
            )
            y += 22f
        }

        val city = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.82f)
            lineTo(w * 0.07f, h * 0.82f); lineTo(w * 0.07f, h * 0.68f)
            lineTo(w * 0.12f, h * 0.68f); lineTo(w * 0.12f, h * 0.77f)
            lineTo(w * 0.19f, h * 0.77f); lineTo(w * 0.19f, h * 0.58f)
            lineTo(w * 0.30f, h * 0.58f); lineTo(w * 0.30f, h * 0.75f)
            lineTo(w * 0.42f, h * 0.75f); lineTo(w * 0.42f, h * 0.64f)
            lineTo(w * 0.49f, h * 0.64f); lineTo(w * 0.49f, h * 0.79f)
            lineTo(w * 0.62f, h * 0.79f); lineTo(w * 0.62f, h * 0.55f)
            lineTo(w * 0.70f, h * 0.55f); lineTo(w * 0.70f, h * 0.76f)
            lineTo(w * 0.80f, h * 0.76f); lineTo(w * 0.80f, h * 0.66f)
            lineTo(w * 0.90f, h * 0.66f); lineTo(w * 0.90f, h * 0.81f)
            lineTo(w, h * 0.81f)
            lineTo(w, h)
            close()
        }
        drawPath(city, color = Color(0xFF0A0F09).copy(alpha = 0.92f * opacity))

        // monitor reticle
        drawCircle(theme.primary.copy(alpha = 0.10f * opacity), radius = h * 0.12f, center = androidx.compose.ui.geometry.Offset(w * 0.84f, h * 0.22f), style = Stroke(width = 3f))
        drawLine(theme.primary.copy(alpha = 0.10f * opacity), androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.22f), androidx.compose.ui.geometry.Offset(w * 0.96f, h * 0.22f), 2f)
        drawLine(theme.primary.copy(alpha = 0.10f * opacity), androidx.compose.ui.geometry.Offset(w * 0.84f, h * 0.10f), androidx.compose.ui.geometry.Offset(w * 0.84f, h * 0.34f), 2f)

        // terminal heading
        drawContext.canvas.nativeCanvas.drawText(
            "PIP-ASSIST",
            w * 0.66f,
            h * 0.10f,
            android.graphics.Paint().apply {
                color = android.graphics.Color.argb((95 * opacity).toInt(), 155, 255, 115)
                textSize = 30f
                typeface = android.graphics.Typeface.MONOSPACE
                isFakeBoldText = true
            }
        )
    }
}

@Composable
private fun CyberpunkBackdrop(
    theme: QuestSightThemeSpec,
    opacity: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // glow bars
        for (i in 0..10) {
            val y = h * (0.10f + i * 0.065f)
            drawLine(
                color = theme.primary.copy(alpha = 0.05f * opacity),
                start = androidx.compose.ui.geometry.Offset(w * 0.46f, y),
                end = androidx.compose.ui.geometry.Offset(w, y),
                strokeWidth = 2.2f
            )
        }

        // magenta / cyan route lines
        for (i in 0..14) {
            val y = h * (0.12f + i * 0.05f)
            val path = Path().apply {
                moveTo(w * 0.34f, y)
                cubicTo(
                    w * 0.46f, y - h * 0.06f,
                    w * 0.70f, y + h * 0.08f,
                    w, y
                )
            }
            drawPath(
                path = path,
                color = if (i % 2 == 0) theme.primary.copy(alpha = 0.10f * opacity)
                else theme.secondary.copy(alpha = 0.10f * opacity),
                style = Stroke(width = 1.8f)
            )
        }

        // skyline
        val skyline = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.84f)
            lineTo(w * 0.08f, h * 0.84f); lineTo(w * 0.08f, h * 0.68f)
            lineTo(w * 0.13f, h * 0.68f); lineTo(w * 0.13f, h * 0.79f)
            lineTo(w * 0.18f, h * 0.79f); lineTo(w * 0.18f, h * 0.58f)
            lineTo(w * 0.25f, h * 0.58f); lineTo(w * 0.25f, h * 0.80f)
            lineTo(w * 0.33f, h * 0.80f); lineTo(w * 0.33f, h * 0.53f)
            lineTo(w * 0.39f, h * 0.53f); lineTo(w * 0.39f, h * 0.72f)
            lineTo(w * 0.47f, h * 0.72f); lineTo(w * 0.47f, h * 0.62f)
            lineTo(w * 0.56f, h * 0.62f); lineTo(w * 0.56f, h * 0.79f)
            lineTo(w * 0.64f, h * 0.79f); lineTo(w * 0.64f, h * 0.55f)
            lineTo(w * 0.73f, h * 0.55f); lineTo(w * 0.73f, h * 0.82f)
            lineTo(w * 0.82f, h * 0.82f); lineTo(w * 0.82f, h * 0.61f)
            lineTo(w * 0.91f, h * 0.61f); lineTo(w * 0.91f, h * 0.79f)
            lineTo(w, h * 0.79f)
            lineTo(w, h)
            close()
        }
        drawPath(skyline, color = Color.Black.copy(alpha = 0.70f * opacity))

        // window glows
        for (x in listOf(0.095f, 0.27f, 0.345f, 0.50f, 0.67f, 0.85f)) {
            drawLine(theme.secondary.copy(alpha = 0.20f * opacity), androidx.compose.ui.geometry.Offset(w * x, h * 0.70f), androidx.compose.ui.geometry.Offset(w * x, h * 0.74f), 2.5f)
        }

        drawContext.canvas.nativeCanvas.drawText(
            "NEON GRID",
            w * 0.68f,
            h * 0.11f,
            android.graphics.Paint().apply {
                color = android.graphics.Color.argb((120 * opacity).toInt(), 57, 244, 255)
                textSize = 30f
                typeface = android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.BOLD)
                setShadowLayer(10f, 0f, 0f, android.graphics.Color.argb((130 * opacity).toInt(), 255, 49, 200))
                isAntiAlias = true
            }
        )
    }
}

@Composable
private fun SciFiBackdrop(
    theme: QuestSightThemeSpec,
    opacity: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        for (i in 0..12) {
            val x = w * (0.60f + i * 0.03f)
            drawLine(theme.primary.copy(alpha = 0.10f * opacity), androidx.compose.ui.geometry.Offset(x, h * 0.05f), androidx.compose.ui.geometry.Offset(x, h * 0.95f), 1.2f)
        }
        for (i in 0..10) {
            val y = h * (0.10f + i * 0.07f)
            drawLine(theme.primary.copy(alpha = 0.05f * opacity), androidx.compose.ui.geometry.Offset(w * 0.46f, y), androidx.compose.ui.geometry.Offset(w, y), 1f)
        }

        val cx = w * 0.82f
        val cy = h * 0.22f
        drawCircle(theme.primary.copy(alpha = 0.12f * opacity), radius = h * 0.17f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(width = 3.5f))
        drawCircle(theme.secondary.copy(alpha = 0.07f * opacity), radius = h * 0.11f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(width = 2f))
        drawLine(theme.primary.copy(alpha = 0.08f * opacity), androidx.compose.ui.geometry.Offset(cx, h * 0.05f), androidx.compose.ui.geometry.Offset(cx, h * 0.39f), 1.5f)
        drawLine(theme.primary.copy(alpha = 0.08f * opacity), androidx.compose.ui.geometry.Offset(w * 0.65f, cy), androidx.compose.ui.geometry.Offset(w * 0.99f, cy), 1.5f)
    }
}

@Composable
private fun ArcaneBackdrop(
    theme: QuestSightThemeSpec,
    opacity: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.82f
        val cy = h * 0.22f

        drawCircle(theme.primary.copy(alpha = 0.08f * opacity), radius = h * 0.18f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(width = 3f))
        drawCircle(theme.secondary.copy(alpha = 0.14f * opacity), radius = h * 0.11f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = Stroke(width = 2.5f))

        for (i in 0..11) {
            val angle = Math.toRadians((30.0 * i) - 90.0)
            val x1 = cx + kotlin.math.cos(angle).toFloat() * h * 0.06f
            val y1 = cy + kotlin.math.sin(angle).toFloat() * h * 0.06f
            val x2 = cx + kotlin.math.cos(angle).toFloat() * h * 0.18f
            val y2 = cy + kotlin.math.sin(angle).toFloat() * h * 0.18f
            drawLine(theme.primary.copy(alpha = 0.08f * opacity), androidx.compose.ui.geometry.Offset(x1, y1), androidx.compose.ui.geometry.Offset(x2, y2), 1.4f)
        }
        for (i in 0..8) {
            val y = h * (0.12f + i * 0.07f)
            val path = Path().apply {
                moveTo(w * 0.50f, y)
                cubicTo(
                    w * 0.60f, y - h * 0.05f,
                    w * 0.78f, y + h * 0.06f,
                    w, y
                )
            }
            drawPath(path, color = theme.secondary.copy(alpha = 0.06f * opacity), style = Stroke(width = 1.2f))
        }
    }
}

@Composable
private fun MinimalDarkBackdrop(
    theme: QuestSightThemeSpec,
    opacity: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        for (i in 0..22) {
            val y = size.height * (0.06f + i * 0.038f)
            val path = Path().apply {
                moveTo(size.width * 0.58f, y)
                cubicTo(
                    size.width * 0.72f, y - size.height * 0.06f,
                    size.width * 0.86f, y + size.height * 0.08f,
                    size.width, y
                )
            }
            drawPath(path, color = Color.White.copy(alpha = 0.05f * opacity), style = Stroke(width = 1.1f))
        }
        drawLine(theme.primary.copy(alpha = 0.06f * opacity), androidx.compose.ui.geometry.Offset(size.width * 0.62f, size.height * 0.08f), androidx.compose.ui.geometry.Offset(size.width * 0.96f, size.height * 0.08f), 2f)
    }
}

@Composable
private fun VirtualSamuraiBackdrop(opacity: Float) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.virtual_samurai_sun),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .fillMaxHeight(0.55f)
                .alpha(0.35f * opacity),
            contentScale = ContentScale.Fit
        )

        Image(
            painter = painterResource(id = R.drawable.virtual_samurai_backboard),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(0.92f)
                .alpha(0.95f * opacity),
            contentScale = ContentScale.FillHeight
        )

        Image(
            painter = painterResource(id = R.drawable.virtual_samurai_wavy),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .alpha(0.42f * opacity),
            contentScale = ContentScale.FillWidth
        )

        Image(
            painter = painterResource(id = R.drawable.virtual_samurai_palms),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxHeight(0.48f)
                .alpha(0.25f * opacity),
            contentScale = ContentScale.FillHeight
        )

        Image(
            painter = painterResource(id = R.drawable.virtual_samurai_shape),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 30.dp, start = 26.dp)
                .width(140.dp)
                .alpha(0.60f * opacity),
            contentScale = ContentScale.Fit
        )

        Image(
            painter = painterResource(id = R.drawable.virtual_samurai_text),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 26.dp, end = 36.dp)
                .width(160.dp)
                .alpha(0.50f * opacity),
            contentScale = ContentScale.Fit
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0..16) {
                val y = size.height * (0.10f + i * 0.045f)
                val path = Path().apply {
                    moveTo(size.width * 0.28f, y)
                    cubicTo(
                        size.width * 0.46f, y - size.height * 0.08f,
                        size.width * 0.70f, y + size.height * 0.10f,
                        size.width, y
                    )
                }
                drawPath(
                    path = path,
                    color = Color.Black.copy(alpha = 0.10f * opacity),
                    style = Stroke(width = 1.2f)
                )
            }
        }
    }
}

@Composable
fun ThemeBadge(
    themeId: String,
    modifier: Modifier = Modifier
) {
    val theme = QuestSightThemes.byId(themeId)

    when (theme.id) {
        "virtualsamurai" -> {
            Column(
                modifier = modifier,
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(166.dp)
                        .clip(RoundedCornerShape(34.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    theme.primary.copy(alpha = 0.18f),
                                    theme.secondary.copy(alpha = 0.18f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(34.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.virtual_samurai_text),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                            .alpha(0.88f),
                        contentScale = ContentScale.Fit
                    )
                }

                Text(
                    "MADE BY THE VIRTUAL SAMURAI",
                    color = Color.White.copy(alpha = 0.70f),
                    fontSize = 9.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        "nordic" -> {
            Column(
                modifier = modifier,
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFFF4E8CC).copy(alpha = 0.82f))
                        .border(2.dp, Color(0xFF9D7B4D).copy(alpha = 0.45f), RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Old Map",
                        color = Color(0xFF745C38),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Serif
                    )
                }
                Text(
                    "PARCHMENT EXPLORER THEME",
                    color = Color(0xFF745C38),
                    fontSize = 8.sp,
                    letterSpacing = 1.1.sp
                )
            }
        }
        else -> {
            Column(
                modifier = modifier,
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(146.dp)
                        .clip(RoundedCornerShape(42.dp))
                        .background(theme.primary.copy(alpha = 0.14f))
                        .border(
                            width = 1.dp,
                            color = theme.primary.copy(alpha = 0.20f),
                            shape = RoundedCornerShape(42.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        when (theme.id) {
                            "wasteland" -> "WT"
                            "cyberpunk" -> "CP"
                            "scifi" -> "SF"
                            "arcane" -> "AM"
                            "minimaldark" -> "MD"
                            else -> "QS"
                        },
                        color = theme.primary.copy(alpha = 0.35f),
                        fontSize = 60.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Text(
                    theme.name.uppercase(),
                    color = theme.primary.copy(alpha = 0.38f),
                    fontSize = 8.sp,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}

@Composable
fun ThemePickerCard(
    selectedThemeId: String,
    onSelectTheme: (String) -> Unit,
    opacity: Float
) {
    Surface(
        color = Color.White.copy(alpha = (opacity * 0.86f).coerceIn(0.48f, 1f)),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Appearance theme",
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = Ink
            )
            Text(
                "Choose the look of the floating QuestSight window. These themes now use stronger graphic identity, not just color changes.",
                color = SoftInk,
                fontSize = 12.sp
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuestSightThemes.all.forEach { theme ->
                    val selected = selectedThemeId == theme.id
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) theme.primary.copy(alpha = 0.16f)
                                else Color(0xFFF3F3F3)
                            )
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) theme.primary else Color(0xFFE1E1E1),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSelectTheme(theme.id) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 112.dp, height = 66.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(theme.backgroundTop, theme.backgroundBottom)
                                    )
                                )
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                when (theme.id) {
                                    "cyberpunk" -> {
                                        drawLine(theme.primary.copy(alpha = 0.6f), androidx.compose.ui.geometry.Offset(10f, 12f), androidx.compose.ui.geometry.Offset(42f, 12f), 3f)
                                        drawLine(theme.primary.copy(alpha = 0.6f), androidx.compose.ui.geometry.Offset(10f, 12f), androidx.compose.ui.geometry.Offset(10f, 34f), 3f)
                                        drawLine(theme.secondary.copy(alpha = 0.6f), androidx.compose.ui.geometry.Offset(size.width - 10f, size.height - 12f), androidx.compose.ui.geometry.Offset(size.width - 42f, size.height - 12f), 3f)
                                        drawLine(theme.secondary.copy(alpha = 0.6f), androidx.compose.ui.geometry.Offset(size.width - 10f, size.height - 12f), androidx.compose.ui.geometry.Offset(size.width - 10f, size.height - 34f), 3f)
                                    }
                                    "nordic" -> {
                                        drawCircle(Color(0xFF7A6545).copy(alpha = 0.35f), radius = 12f, center = androidx.compose.ui.geometry.Offset(size.width * 0.80f, size.height * 0.30f), style = Stroke(width = 1.5f))
                                        drawLine(Color(0xFF7A6545).copy(alpha = 0.35f), androidx.compose.ui.geometry.Offset(size.width * 0.80f, 8f), androidx.compose.ui.geometry.Offset(size.width * 0.80f, size.height * 0.52f), 1.2f)
                                    }
                                    else -> {
                                        for (i in 0..4) {
                                            val y = size.height * (0.16f + i * 0.14f)
                                            val path = Path().apply {
                                                moveTo(size.width * 0.08f, y)
                                                cubicTo(
                                                    size.width * 0.42f, y - size.height * 0.18f,
                                                    size.width * 0.70f, y + size.height * 0.22f,
                                                    size.width * 0.96f, y + size.height * 0.02f
                                                )
                                            }
                                            drawPath(
                                                path = path,
                                                color = theme.primary.copy(alpha = 0.30f),
                                                style = Stroke(width = 1.2f)
                                            )
                                        }
                                    }
                                }
                            }

                            if (theme.id == "virtualsamurai") {
                                Image(
                                    painter = painterResource(id = R.drawable.virtual_samurai_backboard),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .fillMaxHeight()
                                        .alpha(0.85f),
                                    contentScale = ContentScale.FillHeight
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.wrapContentWidth()
                        ) {
                            Text(
                                theme.name,
                                color = Ink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                theme.subtitle,
                                color = SoftInk,
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
