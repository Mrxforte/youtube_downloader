package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

/**
 * Ultra HD Vector Social Brand Icons
 * Faithfully matches the user's reference designs for Rutube, VK Video, OK.ru,
 * and the complete circular social icon grid.
 */
@Composable
fun SocialBrandIcon(
    platformId: String,
    modifier: Modifier = Modifier
) {
    when (platformId.uppercase()) {
        "YOUTUBE" -> YouTubeUltraHdIcon(modifier)
        "TIKTOK" -> TikTokUltraHdIcon(modifier)
        "INSTAGRAM", "STORY" -> InstagramUltraHdIcon(modifier)
        "VK" -> VKVideoUltraHdIcon(modifier)
        "OK_RU" -> OKRuUltraHdIcon(modifier)
        "RUTUBE" -> RutubeUltraHdIcon(modifier)
        "STATUS", "WHATSAPP" -> WhatsAppUltraHdIcon(modifier)
        "TELEGRAM" -> TelegramUltraHdIcon(modifier)
        "PINTEREST" -> PinterestUltraHdIcon(modifier)
        "X_TWITTER", "TWITTER" -> TwitterBirdUltraHdIcon(modifier)
        "FACEBOOK" -> FacebookUltraHdIcon(modifier)
        "SPOTIFY" -> SpotifyUltraHdIcon(modifier)
        "SOUNDCLOUD" -> SoundCloudUltraHdIcon(modifier)
        "SNAPCHAT" -> SnapchatUltraHdIcon(modifier)
        "REDDIT" -> RedditUltraHdIcon(modifier)
        "TWITCH" -> TwitchUltraHdIcon(modifier)
        "VIMEO" -> VimeoUltraHdIcon(modifier)
        "DAILYMOTION" -> DailymotionUltraHdIcon(modifier)
        else -> GenericSaverUltraHdIcon(modifier)
    }
}

// ---------------------------------------------------------
// 1. RUTUBE (Matching Reference Image 2: Dark Blue + Red Circle + White R)
// ---------------------------------------------------------
@Composable
fun RutubeUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0F1030)), // Deep navy from Image 2
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Red accent circle in top right (as in Image 2)
            drawCircle(
                color = Color(0xFFFE2550),
                radius = size.width * 0.44f,
                center = Offset(size.width * 0.95f, size.height * 0.05f)
            )

            // Bold modern white letter 'R'
            val strokeW = size.width * 0.16f
            val left = size.width * 0.26f
            val top = size.height * 0.22f
            val right = size.width * 0.74f
            val midY = size.height * 0.54f
            val bottom = size.height * 0.78f

            // Left vertical column
            drawRect(
                color = Color.White,
                topLeft = Offset(left, top),
                size = Size(strokeW, bottom - top)
            )

            // Upper loop of 'R'
            val loopPath = Path().apply {
                moveTo(left, top)
                lineTo(right - strokeW, top)
                arcTo(
                    rect = Rect(
                        left = right - strokeW * 2f,
                        top = top,
                        right = right,
                        bottom = midY
                    ),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                lineTo(left, midY)
                lineTo(left, midY - strokeW)
                lineTo(right - strokeW, midY - strokeW)
                arcTo(
                    rect = Rect(
                        left = right - strokeW * 2f,
                        top = top + strokeW,
                        right = right - strokeW,
                        bottom = midY - strokeW
                    ),
                    startAngleDegrees = 90f,
                    sweepAngleDegrees = -180f,
                    forceMoveTo = false
                )
                lineTo(left, top + strokeW)
                close()
            }
            drawPath(loopPath, Color.White)

            // Diagonal leg of 'R'
            val legPath = Path().apply {
                moveTo(left + strokeW * 0.9f, midY - strokeW * 0.4f)
                lineTo(right - strokeW * 0.2f, bottom)
                lineTo(right, bottom)
                lineTo(left + strokeW * 1.8f, midY - strokeW * 0.4f)
                close()
            }
            drawPath(legPath, Color.White)
        }
    }
}

// ---------------------------------------------------------
// 2. VK VIDEO / CLIPS (Matching Reference Image 3: Blue + Red overlapping squircle with white Play)
// ---------------------------------------------------------
@Composable
fun VKVideoUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = CornerRadius(size.width * 0.28f, size.height * 0.28f)

            // Back layer: Royal Blue squircle
            drawRoundRect(
                color = Color(0xFF0077FF),
                topLeft = Offset(size.width * 0.04f, size.height * 0.08f),
                size = Size(size.width * 0.74f, size.height * 0.84f),
                cornerRadius = r
            )

            // Front layer: Vibrant Red squircle overlapping
            drawRoundRect(
                color = Color(0xFFFF2B46),
                topLeft = Offset(size.width * 0.22f, size.height * 0.08f),
                size = Size(size.width * 0.74f, size.height * 0.84f),
                cornerRadius = r
            )

            // Centered white Play Triangle
            val playPath = Path().apply {
                val pLeft = size.width * 0.48f
                val pTop = size.height * 0.35f
                val pBottom = size.height * 0.65f
                val pRight = size.width * 0.73f

                moveTo(pLeft, pTop)
                lineTo(pRight, size.height * 0.50f)
                lineTo(pLeft, pBottom)
                close()
            }
            drawPath(playPath, Color.White)
        }
    }
}

// ---------------------------------------------------------
// 3. OK.RU (Matching Reference Image 4: Orange circle + White Head Ring + White Figure Legs)
// ---------------------------------------------------------
@Composable
fun OKRuUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFEE8208)), // Official Odnoklassniki Orange
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.68f)) {
            val strokeW = size.width * 0.16f

            // Upper Head Ring (Donut)
            drawCircle(
                color = Color.White,
                radius = size.width * 0.23f,
                center = Offset(center.x, size.height * 0.29f),
                style = Stroke(width = strokeW)
            )

            // Upper curved arms of the figure
            val armsPath = Path().apply {
                arcTo(
                    rect = Rect(
                        left = size.width * 0.12f,
                        top = size.height * 0.42f,
                        right = size.width * 0.88f,
                        bottom = size.height * 0.74f
                    ),
                    startAngleDegrees = 20f,
                    sweepAngleDegrees = 140f,
                    forceMoveTo = false
                )
            }
            drawPath(armsPath, Color.White, style = Stroke(width = strokeW, cap = StrokeCap.Round))

            // Diagonal legs of the figure
            drawLine(
                color = Color.White,
                start = Offset(center.x, size.height * 0.58f),
                end = Offset(size.width * 0.18f, size.height * 0.88f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x, size.height * 0.58f),
                end = Offset(size.width * 0.82f, size.height * 0.88f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}

// ---------------------------------------------------------
// 4. YOUTUBE (Matching Image 1: Vibrant Red Circle + White Play)
// ---------------------------------------------------------
@Composable
fun YouTubeUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFFF0000)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.48f)) {
            val path = Path().apply {
                moveTo(size.width * 0.32f, size.height * 0.18f)
                lineTo(size.width * 0.84f, size.height * 0.50f)
                lineTo(size.width * 0.32f, size.height * 0.82f)
                close()
            }
            drawPath(path, Color.White)
        }
    }
}

// ---------------------------------------------------------
// 5. TIKTOK (Matching Image 1: Black Circle + Cyan & Pink Chromatic Musical Note)
// ---------------------------------------------------------
@Composable
fun TikTokUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF010101)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.62f)) {
            val strokeW = size.width * 0.15f

            fun buildNotePath(dx: Float, dy: Float) = Path().apply {
                moveTo(size.width * 0.44f + dx, size.height * 0.16f + dy)
                lineTo(size.width * 0.44f + dx, size.height * 0.65f + dy)
                arcTo(
                    rect = Rect(
                        size.width * 0.18f + dx,
                        size.height * 0.45f + dy,
                        size.width * 0.58f + dx,
                        size.height * 0.85f + dy
                    ),
                    startAngleDegrees = 0f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
            }

            // Cyan offset
            drawPath(buildNotePath(-2.5f, 0f), Color(0xFF00F2FE), style = Stroke(width = strokeW, cap = StrokeCap.Round))
            // Pink offset
            drawPath(buildNotePath(2.5f, 0f), Color(0xFFFE2C55), style = Stroke(width = strokeW, cap = StrokeCap.Round))
            // White core
            drawPath(buildNotePath(0f, 0f), Color.White, style = Stroke(width = strokeW, cap = StrokeCap.Round))

            // Upper hook
            val hookWhite = Path().apply {
                moveTo(size.width * 0.44f, size.height * 0.28f)
                cubicTo(
                    size.width * 0.48f, size.height * 0.15f,
                    size.width * 0.66f, size.height * 0.15f,
                    size.width * 0.74f, size.height * 0.24f
                )
            }
            drawPath(hookWhite, Color.White, style = Stroke(width = strokeW, cap = StrokeCap.Round))
        }
    }
}

// ---------------------------------------------------------
// 6. INSTAGRAM (Matching Image 1: Radiant Gradient Circle + White Camera)
// ---------------------------------------------------------
@Composable
fun InstagramUltraHdIcon(modifier: Modifier = Modifier) {
    val instaBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF833AB4), // Purple
            Color(0xFFFD1D1D), // Crimson Red
            Color(0xFFFCAF45)  // Warm Orange
        )
    )

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(instaBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
            val strokeW = size.width * 0.12f
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(strokeW / 2, strokeW / 2),
                size = Size(size.width - strokeW, size.height - strokeW),
                cornerRadius = CornerRadius(size.width * 0.28f, size.height * 0.28f),
                style = Stroke(width = strokeW)
            )
            drawCircle(
                color = Color.White,
                radius = size.width * 0.22f,
                center = center,
                style = Stroke(width = strokeW)
            )
            drawCircle(
                color = Color.White,
                radius = size.width * 0.065f,
                center = Offset(size.width * 0.74f, size.height * 0.26f)
            )
        }
    }
}

// ---------------------------------------------------------
// 7. WHATSAPP (Matching Image 1: Green Circle + White Bubble & Phone)
// ---------------------------------------------------------
@Composable
fun WhatsAppUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF25D366)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
            val strokeW = size.width * 0.11f
            // Main speech bubble outline
            drawCircle(
                color = Color.White,
                radius = size.width * 0.38f,
                center = Offset(size.width * 0.48f, size.height * 0.48f),
                style = Stroke(width = strokeW)
            )
            // Speech tail
            val tail = Path().apply {
                moveTo(size.width * 0.24f, size.height * 0.68f)
                lineTo(size.width * 0.15f, size.height * 0.85f)
                lineTo(size.width * 0.35f, size.height * 0.78f)
            }
            drawPath(tail, Color.White, style = Stroke(width = strokeW, cap = StrokeCap.Round))

            // Phone receiver curve inside
            val phone = Path().apply {
                moveTo(size.width * 0.36f, size.height * 0.38f)
                cubicTo(
                    size.width * 0.38f, size.height * 0.52f,
                    size.width * 0.48f, size.height * 0.62f,
                    size.width * 0.62f, size.height * 0.64f
                )
            }
            drawPath(phone, Color.White, style = Stroke(width = size.width * 0.14f, cap = StrokeCap.Round))
        }
    }
}

// ---------------------------------------------------------
// 8. TELEGRAM (Matching Image 1: Cyan-Blue Circle + White Paper Airplane)
// ---------------------------------------------------------
@Composable
fun TelegramUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF2AABEE)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
            val plane = Path().apply {
                moveTo(size.width * 0.14f, size.height * 0.50f)
                lineTo(size.width * 0.86f, size.height * 0.18f)
                lineTo(size.width * 0.66f, size.height * 0.82f)
                lineTo(size.width * 0.45f, size.height * 0.60f)
                close()
            }
            drawPath(plane, Color.White)

            // Inner fold
            val fold = Path().apply {
                moveTo(size.width * 0.45f, size.height * 0.60f)
                lineTo(size.width * 0.62f, size.height * 0.44f)
                lineTo(size.width * 0.48f, size.height * 0.72f)
                close()
            }
            drawPath(fold, Color(0xFFD6EBF8))
        }
    }
}

// ---------------------------------------------------------
// 9. PINTEREST (Matching Image 1: Crimson Red Circle + Script P)
// ---------------------------------------------------------
@Composable
fun PinterestUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFE60023)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.56f)) {
            val strokeW = size.width * 0.16f
            // Vertical pin stroke
            drawLine(
                color = Color.White,
                start = Offset(size.width * 0.46f, size.height * 0.14f),
                end = Offset(size.width * 0.36f, size.height * 0.86f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            // Script loop
            val loop = Path().apply {
                moveTo(size.width * 0.45f, size.height * 0.15f)
                cubicTo(
                    size.width * 0.80f, size.height * 0.15f,
                    size.width * 0.80f, size.height * 0.56f,
                    size.width * 0.42f, size.height * 0.56f
                )
            }
            drawPath(loop, Color.White, style = Stroke(width = strokeW, cap = StrokeCap.Round))
        }
    }
}

// ---------------------------------------------------------
// 10. TWITTER / X (Matching Image 1: Sky Blue Circle + White Bird)
// ---------------------------------------------------------
@Composable
fun TwitterBirdUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF1DA1F2)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
            val bird = Path().apply {
                moveTo(size.width * 0.85f, size.height * 0.28f)
                cubicTo(size.width * 0.75f, size.height * 0.35f, size.width * 0.65f, size.height * 0.32f, size.width * 0.58f, size.height * 0.26f)
                cubicTo(size.width * 0.42f, size.height * 0.28f, size.width * 0.38f, size.height * 0.45f, size.width * 0.40f, size.height * 0.56f)
                cubicTo(size.width * 0.28f, size.height * 0.52f, size.width * 0.18f, size.height * 0.44f, size.width * 0.14f, size.height * 0.34f)
                cubicTo(size.width * 0.12f, size.height * 0.48f, size.width * 0.20f, size.height * 0.65f, size.width * 0.32f, size.height * 0.72f)
                cubicTo(size.width * 0.24f, size.height * 0.72f, size.width * 0.18f, size.height * 0.70f, size.width * 0.14f, size.height * 0.68f)
                cubicTo(size.width * 0.20f, size.height * 0.82f, size.width * 0.38f, size.height * 0.84f, size.width * 0.48f, size.height * 0.78f)
                cubicTo(size.width * 0.36f, size.height * 0.88f, size.width * 0.20f, size.height * 0.90f, size.width * 0.10f, size.height * 0.88f)
                cubicTo(size.width * 0.26f, size.height * 0.96f, size.width * 0.48f, size.height * 0.96f, size.width * 0.66f, size.height * 0.80f)
                cubicTo(size.width * 0.82f, size.height * 0.62f, size.width * 0.86f, size.height * 0.42f, size.width * 0.85f, size.height * 0.28f)
                close()
            }
            drawPath(bird, Color.White)
        }
    }
}

// ---------------------------------------------------------
// 11. FACEBOOK (Matching Image 1: Royal Blue Circle + Bold White f)
// ---------------------------------------------------------
@Composable
fun FacebookUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF1877F2)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.6f)) {
            val strokeW = size.width * 0.18f
            // Vertical bar
            drawRect(
                color = Color.White,
                topLeft = Offset(size.width * 0.45f, size.height * 0.24f),
                size = Size(strokeW, size.height * 0.76f)
            )
            // Top hook
            val hook = Path().apply {
                arcTo(
                    rect = Rect(
                        left = size.width * 0.45f,
                        top = size.height * 0.08f,
                        right = size.width * 0.85f,
                        bottom = size.height * 0.48f
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
            }
            drawPath(hook, Color.White, style = Stroke(width = strokeW))
            // Cross bar
            drawRect(
                color = Color.White,
                topLeft = Offset(size.width * 0.28f, size.height * 0.40f),
                size = Size(size.width * 0.44f, strokeW * 0.85f)
            )
        }
    }
}

// ---------------------------------------------------------
// 12. SPOTIFY (Matching Image 1: Bright Green Circle + 3 Black Sound Waves)
// ---------------------------------------------------------
@Composable
fun SpotifyUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF1DB954)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.6f)) {
            val strokeW = size.width * 0.11f

            fun drawWave(yOffset: Float, widthFactor: Float) {
                val wave = Path().apply {
                    moveTo(size.width * (0.5f - widthFactor / 2), size.height * yOffset + size.height * 0.08f)
                    cubicTo(
                        size.width * 0.35f, size.height * (yOffset - 0.04f),
                        size.width * 0.65f, size.height * (yOffset - 0.04f),
                        size.width * (0.5f + widthFactor / 2), size.height * yOffset
                    )
                }
                drawPath(wave, Color(0xFF191414), style = Stroke(width = strokeW, cap = StrokeCap.Round))
            }

            drawWave(0.32f, 0.72f)
            drawWave(0.50f, 0.62f)
            drawWave(0.68f, 0.52f)
        }
    }
}

// ---------------------------------------------------------
// 13. SOUNDCLOUD (Matching Image 1: Orange Circle + Sound Cloud)
// ---------------------------------------------------------
@Composable
fun SoundCloudUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFFF5500)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.58f)) {
            // Soundwave bars
            val barW = size.width * 0.06f
            val heights = listOf(0.3f, 0.5f, 0.7f, 0.9f)
            heights.forEachIndexed { i, h ->
                val x = size.width * (0.15f + i * 0.08f)
                val barH = size.height * 0.45f * h
                drawLine(
                    color = Color.White,
                    start = Offset(x, size.height * 0.72f - barH),
                    end = Offset(x, size.height * 0.72f),
                    strokeWidth = barW,
                    cap = StrokeCap.Round
                )
            }

            // Cloud bulb
            drawCircle(
                color = Color.White,
                radius = size.width * 0.22f,
                center = Offset(size.width * 0.65f, size.height * 0.52f)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(size.width * 0.45f, size.height * 0.52f),
                size = Size(size.width * 0.42f, size.height * 0.20f),
                cornerRadius = CornerRadius(size.width * 0.1f, size.width * 0.1f)
            )
        }
    }
}

// ---------------------------------------------------------
// 14. SNAPCHAT (Matching Image 1: Yellow Circle + Ghost)
// ---------------------------------------------------------
@Composable
fun SnapchatUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFFFFC00)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
            val strokeW = size.width * 0.07f
            // Ghost body
            val ghost = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.20f)
                cubicTo(
                    size.width * 0.32f, size.height * 0.20f,
                    size.width * 0.32f, size.height * 0.45f,
                    size.width * 0.25f, size.height * 0.55f
                )
                cubicTo(
                    size.width * 0.20f, size.height * 0.62f,
                    size.width * 0.25f, size.height * 0.70f,
                    size.width * 0.35f, size.height * 0.68f
                )
                // Bottom frills
                cubicTo(
                    size.width * 0.38f, size.height * 0.78f,
                    size.width * 0.48f, size.height * 0.82f,
                    size.width * 0.50f, size.height * 0.75f
                )
                cubicTo(
                    size.width * 0.52f, size.height * 0.82f,
                    size.width * 0.62f, size.height * 0.78f,
                    size.width * 0.65f, size.height * 0.68f
                )
                cubicTo(
                    size.width * 0.75f, size.height * 0.70f,
                    size.width * 0.80f, size.height * 0.62f,
                    size.width * 0.75f, size.height * 0.55f
                )
                cubicTo(
                    size.width * 0.68f, size.height * 0.45f,
                    size.width * 0.68f, size.height * 0.20f,
                    size.width * 0.50f, size.height * 0.20f
                )
                close()
            }
            drawPath(ghost, Color.White)
            drawPath(ghost, Color.Black, style = Stroke(width = strokeW))
        }
    }
}

// ---------------------------------------------------------
// 15. REDDIT (Matching Image 1: Orange Circle + Snoo Alien Head)
// ---------------------------------------------------------
@Composable
fun RedditUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFFF4500)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
            // White oval face
            drawOval(
                color = Color.White,
                topLeft = Offset(size.width * 0.18f, size.height * 0.35f),
                size = Size(size.width * 0.64f, size.height * 0.48f)
            )
            // Ears
            drawCircle(
                color = Color.White,
                radius = size.width * 0.08f,
                center = Offset(size.width * 0.18f, size.height * 0.48f)
            )
            drawCircle(
                color = Color.White,
                radius = size.width * 0.08f,
                center = Offset(size.width * 0.82f, size.height * 0.48f)
            )
            // Orange eyes
            drawCircle(
                color = Color(0xFFFF4500),
                radius = size.width * 0.06f,
                center = Offset(size.width * 0.38f, size.height * 0.54f)
            )
            drawCircle(
                color = Color(0xFFFF4500),
                radius = size.width * 0.06f,
                center = Offset(size.width * 0.62f, size.height * 0.54f)
            )
            // Smile
            val smile = Path().apply {
                arcTo(
                    rect = Rect(
                        left = size.width * 0.35f,
                        top = size.height * 0.58f,
                        right = size.width * 0.65f,
                        bottom = size.height * 0.72f
                    ),
                    startAngleDegrees = 0f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
            }
            drawPath(smile, Color(0xFFFF4500), style = Stroke(width = size.width * 0.05f, cap = StrokeCap.Round))
        }
    }
}

// ---------------------------------------------------------
// 16. TWITCH (Matching Image 1: Purple Circle + White Chat Shape)
// ---------------------------------------------------------
@Composable
fun TwitchUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF9146FF)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
            val body = Path().apply {
                moveTo(size.width * 0.20f, size.height * 0.18f)
                lineTo(size.width * 0.80f, size.height * 0.18f)
                lineTo(size.width * 0.80f, size.height * 0.62f)
                lineTo(size.width * 0.62f, size.height * 0.62f)
                lineTo(size.width * 0.48f, size.height * 0.78f)
                lineTo(size.width * 0.48f, size.height * 0.62f)
                lineTo(size.width * 0.20f, size.height * 0.62f)
                close()
            }
            drawPath(body, Color.White)

            // Two eye slots
            drawRect(
                color = Color(0xFF9146FF),
                topLeft = Offset(size.width * 0.42f, size.height * 0.34f),
                size = Size(size.width * 0.08f, size.height * 0.16f)
            )
            drawRect(
                color = Color(0xFF9146FF),
                topLeft = Offset(size.width * 0.58f, size.height * 0.34f),
                size = Size(size.width * 0.08f, size.height * 0.16f)
            )
        }
    }
}

// ---------------------------------------------------------
// 17. VIMEO (Matching Image 1: Cyan-Blue Circle + White v)
// ---------------------------------------------------------
@Composable
fun VimeoUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF1AB7EA)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
            val path = Path().apply {
                moveTo(size.width * 0.20f, size.height * 0.28f)
                lineTo(size.width * 0.45f, size.height * 0.78f)
                lineTo(size.width * 0.85f, size.height * 0.28f)
            }
            drawPath(path, Color.White, style = Stroke(width = size.width * 0.16f, cap = StrokeCap.Round))
        }
    }
}

// ---------------------------------------------------------
// 18. DAILYMOTION (Royal Blue Circle + White D)
// ---------------------------------------------------------
@Composable
fun DailymotionUltraHdIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF0066DC)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
            val strokeW = size.width * 0.16f
            drawLine(
                color = Color.White,
                start = Offset(size.width * 0.68f, size.height * 0.15f),
                end = Offset(size.width * 0.68f, size.height * 0.85f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color.White,
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.44f, size.height * 0.55f),
                style = Stroke(width = strokeW)
            )
        }
    }
}

// ---------------------------------------------------------
// 19. DIRECT BROWSER / SAVER (Direct Browser Saver Icon)
// ---------------------------------------------------------
@Composable
fun GenericSaverUltraHdIcon(modifier: Modifier = Modifier) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary
    val borderColor = primaryColor.copy(alpha = 0.4f)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(surfaceColor)
            .border(1.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.52f)) {
            val strokeW = size.width * 0.14f
            drawLine(
                color = primaryColor,
                start = Offset(size.width * 0.5f, size.height * 0.15f),
                end = Offset(size.width * 0.5f, size.height * 0.65f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            val arrow = Path().apply {
                moveTo(size.width * 0.25f, size.height * 0.48f)
                lineTo(size.width * 0.5f, size.height * 0.72f)
                lineTo(size.width * 0.75f, size.height * 0.48f)
            }
            drawPath(arrow, primaryColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
            drawLine(
                color = primaryColor,
                start = Offset(size.width * 0.2f, size.height * 0.85f),
                end = Offset(size.width * 0.8f, size.height * 0.85f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}
