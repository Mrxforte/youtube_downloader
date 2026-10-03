package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlatformInfo
import com.example.ui.theme.*

@Composable
fun PlatformGrid(
    onSelectPlatform: (PlatformInfo) -> Unit,
    onQuickDownloadSample: (PlatformInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Social Video Platforms",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap to open internal browser with 1-click Downloader",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Two-column grid matching the user's reference image
        val platforms = PlatformInfo.ALL_PLATFORMS
        val chunked = platforms.chunked(2)

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            chunked.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { platform ->
                        PlatformCard(
                            platform = platform,
                            onClick = { onSelectPlatform(platform) },
                            onQuickDownload = { onQuickDownloadSample(platform) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun PlatformCard(
    platform: PlatformInfo,
    onClick: () -> Unit,
    onQuickDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("platform_${platform.id.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Real Social Platform Branded Logo Circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(platform.brandColor, platform.accentColor)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getPlatformIcon(platform.id),
                    contentDescription = platform.name,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = platform.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = platform.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // VIP / Badge Chip
            if (platform.badge != null) {
                Surface(
                    color = if (platform.badge.contains("VIP")) Color(0xFFFFD700).copy(alpha = 0.25f) else platform.accentColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = platform.badge,
                        color = if (platform.badge.contains("VIP")) Color(0xFFFFB300) else platform.accentColor,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            } else {
                // Quick download sample arrow button
                IconButton(
                    onClick = onQuickDownload,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.Download,
                        contentDescription = "Quick Sample",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun getPlatformIcon(platformId: String): ImageVector {
    return when (platformId) {
        "TIKTOK" -> Icons.Default.MusicNote
        "INSTAGRAM" -> Icons.Default.CameraAlt
        "VK" -> Icons.Default.Public
        "OK_RU" -> Icons.Default.People
        "RUTUBE" -> Icons.Default.PlayCircle
        "YOUTUBE" -> Icons.Default.SmartDisplay
        "SAVER" -> Icons.Default.Language
        "STATUS" -> Icons.Default.DonutLarge
        "STORY" -> Icons.Default.AutoStories
        "PINTEREST" -> Icons.Default.PushPin
        "X_TWITTER" -> Icons.Default.Tag
        "VIMEO" -> Icons.Default.Videocam
        "DAILYMOTION" -> Icons.Default.LiveTv
        else -> Icons.Default.Download
    }
}
