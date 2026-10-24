package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.DownloadItem
import com.example.ui.viewmodel.MainViewModel

@Composable
fun EditorScreen(
    item: DownloadItem,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val trimStart by viewModel.editorTrimStart.collectAsState()
    val trimEnd by viewModel.editorTrimEnd.collectAsState()
    val speed by viewModel.editorSpeed.collectAsState()
    val isMuted by viewModel.editorMute.collectAsState()
    val selectedFilter by viewModel.editorFilter.collectAsState()
    val posterBadge by viewModel.editorPosterBadge.collectAsState()

    var badgeText by remember { mutableStateOf(posterBadge) }
    var selectedBadgeColor by remember { mutableStateOf(Color.White) }
    var selectedAspectRatio by remember { mutableStateOf("16:9") } // "16:9", "9:16", "1:1"
    var videoTitleText by remember { mutableStateOf(item.title) }
    var videoTagsText by remember { mutableStateOf("#shorts #reels #viral #4k #trending") }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Timeline/Trim, 1: Effects/Filters, 2: Poster Adder, 3: Tags/Metadata

    val maxDuration = item.durationSeconds.toFloat().coerceAtLeast(30f)

    // Visual filmstrip frames simulating video timeline frames ("kadrlarni ko'rsatadigan taymline")
    val filmstripImages = remember(item) {
        listOf(
            item.thumbnailUrl.ifBlank { "https://images.unsplash.com/photo-1518609878373-06d740f60d8b?w=400&q=80" },
            "https://images.unsplash.com/photo-1492691527719-9d1e07e534b4?w=400&q=80",
            "https://images.unsplash.com/photo-1536240478700-b869070f9279?w=400&q=80",
            "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=400&q=80",
            "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&q=80",
            "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&q=80",
            "https://images.unsplash.com/photo-1519389950473-47ba0277781c?w=400&q=80",
            "https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?w=400&q=80"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Studio Video Editor",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Kadrlarni ko‘rsatadigan taymline • Trimmer • Poster Adder",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Video Canvas Preview Box with selected Aspect Ratio & Live Effects
        val canvasHeight = when (selectedAspectRatio) {
            "9:16" -> 260.dp
            "1:1" -> 220.dp
            else -> 190.dp
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(canvasHeight)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val previewImage = item.posterPath ?: item.thumbnailUrl
            if (previewImage.isNotBlank()) {
                AsyncImage(
                    model = previewImage,
                    contentDescription = "Preview",
                    contentScale = if (selectedAspectRatio == "9:16") ContentScale.FillHeight else ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Post-Processing Color Tint overlay
            val filterOverlay = when (selectedFilter) {
                "Vibrant HDR" -> Color(0x33FF0055)
                "Cinema Warm" -> Color(0x33FFAA00)
                "Moody Noir" -> Color(0x77000000)
                "Cyber Neon" -> Color(0x3300FFFF)
                "Vintage" -> Color(0x33B8860B)
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(filterOverlay)
            )

            // Personalized Poster Badge Overlay (Poster Adder Feature)
            if (badgeText.isNotBlank()) {
                Surface(
                    color = selectedBadgeColor,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = badgeText.uppercase(),
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Aspect Ratio badge & speed indicator
            Surface(
                color = Color.Black.copy(alpha = 0.7f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "$selectedAspectRatio • ${speed}x • $selectedFilter • ${if (isMuted) "🔇 Muted" else "🔊 Audio"}",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tool Mode Tabs
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.clip(RoundedCornerShape(12.dp)),
            indicator = {},
            divider = {}
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Timeline", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Effects", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("Poster", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTab == 3,
                onClick = { activeTab = 3 },
                text = { Text("Tags/Meta", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (activeTab) {
            0 -> {
                // Modern Filmstrip Frame Timeline ("Kadrlarni ko'rsatadigan taymline")
                Text(
                    text = "Filmstrip Frame Timeline (Kadrlarni ko‘rsatadigan taymline)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Trim Range: ${formatSeconds(trimStart)} - ${formatSeconds(trimEnd)} (Length: ${formatSeconds((trimEnd - trimStart).coerceAtLeast(1f))})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Filmstrip Frame Thumbnails container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                        .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        filmstripImages.forEachIndexed { idx, frameUrl ->
                            Box(
                                modifier = Modifier
                                    .width(68.dp)
                                    .fillMaxHeight()
                            ) {
                                AsyncImage(
                                    model = frameUrl,
                                    contentDescription = "Frame $idx",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Time code stamp on frame
                                Surface(
                                    color = Color.Black.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(topEnd = 4.dp),
                                    modifier = Modifier.align(Alignment.BottomStart)
                                ) {
                                    Text(
                                        text = "${idx * 15}s",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Scrubber highlight frame indicator
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(4.dp)
                            .align(Alignment.Center)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Dual sliders for start & end
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Start: ${formatSeconds(trimStart)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Slider(
                        value = trimStart,
                        onValueChange = { if (it < trimEnd) viewModel.editorTrimStart.value = it },
                        valueRange = 0f..maxDuration,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = "End: ${formatSeconds(trimEnd)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Aspect Ratio Selector (9:16 Shorts vs 16:9 Cinema vs 1:1)
                Text(
                    text = "Aspect Ratio Format:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("16:9" to "Cinema/YouTube", "9:16" to "Shorts/TikTok", "1:1" to "Square/Feed").forEach { (ratio, label) ->
                        FilterChip(
                            selected = selectedAspectRatio == ratio,
                            onClick = { selectedAspectRatio = ratio },
                            label = { Text("$ratio ($label)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            1 -> {
                // Effects & Processing Tools
                Text(
                    text = "Playback Speed Multiplier:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(6.dp))
                val speedOptions = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    speedOptions.forEach { sp ->
                        FilterChip(
                            selected = speed == sp,
                            onClick = { viewModel.editorSpeed.value = sp },
                            label = { Text("${sp}x", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Audio Mute / Boost Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Mute Original Audio",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "Silences audio track for video editing",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = isMuted, onCheckedChange = { viewModel.editorMute.value = it })
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Color Filter Presets
                Text(
                    text = "Cinematic Filters:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(6.dp))
                val filters = listOf("Original", "Vibrant HDR", "Cinema Warm", "Moody Noir", "Cyber Neon", "Vintage")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filters.forEach { fl ->
                        FilterChip(
                            selected = selectedFilter == fl,
                            onClick = { viewModel.editorFilter.value = fl },
                            label = { Text(fl, fontSize = 11.sp) }
                        )
                    }
                }
            }

            2 -> {
                // Poster Adder for Personalized Covers
                Text(
                    text = "Poster Adder: Personalized Covers",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = badgeText,
                    onValueChange = {
                        badgeText = it
                        viewModel.editorPosterBadge.value = it
                    },
                    label = { Text("Cover Badge Text") },
                    placeholder = { Text("e.g. VIRAL, MUST WATCH, REEL #1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Quick preset pills
                val presets = listOf("TRENDING", "TOP REEL", "VIRAL 🔥", "4K MASTER", "MUST SEE", "EPIC SHORTS")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { preset ->
                        SuggestionChip(
                            onClick = {
                                badgeText = preset
                                viewModel.editorPosterBadge.value = preset
                            },
                            label = { Text(preset, fontSize = 10.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Color selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Badge Style: ", style = MaterialTheme.typography.bodySmall)
                    val monoColors = listOf(Color.White, Color(0xFFE4E4E7), Color(0xFFA1A1AA), Color(0xFF71717A), Color(0xFF27272A), Color(0xFF09090B))
                    monoColors.forEach { col ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(col)
                                .clickable { selectedBadgeColor = col }
                                .then(
                                    if (selectedBadgeColor == col) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier
                                )
                        )
                    }
                }
            }

            3 -> {
                // Rich Tags & Metadata Editor
                Text(
                    text = "Video Metadata & Social Tags Editor",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = videoTitleText,
                    onValueChange = { videoTitleText = it },
                    label = { Text("Post-Processed Title") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = videoTagsText,
                    onValueChange = { videoTagsText = it },
                    label = { Text("Social Media Hashtags & Description") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Save & Export Button
        Button(
            onClick = {
                viewModel.editorPosterBadge.value = badgeText
                viewModel.saveEditorPostProcessing(item)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_editor_btn"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Save & Export Processed Video",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun formatSeconds(sec: Float): String {
    val totalSec = sec.toInt()
    val m = totalSec / 60
    val s = totalSec % 60
    return String.format("%02d:%02d", m, s)
}
