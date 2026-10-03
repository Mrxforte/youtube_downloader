package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.example.ui.theme.BrandPrimary
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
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
    var selectedBadgeColor by remember { mutableStateOf(Color(0xFFFFD700)) }

    val maxDuration = item.durationSeconds.toFloat().coerceAtLeast(15f)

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
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Studio Video Editor",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Trimmer • Post-Processing • Poster Adder",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Video & Poster Preview with real-time effect layer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val previewImage = item.posterPath ?: item.thumbnailUrl
            if (previewImage.isNotBlank()) {
                AsyncImage(
                    model = previewImage,
                    contentDescription = "Preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Color Filter post-processing overlay
            val filterOverlay = when (selectedFilter) {
                "Vibrant HDR" -> Color(0x33FF0055)
                "Cinema Warm" -> Color(0x33FFAA00)
                "Moody Noir" -> Color(0x77000000)
                "Cyber Neon" -> Color(0x3300FFFF)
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

            // Video Trim indicator overlay
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = "✂ ${trimStart.toInt()}s - ${trimEnd.toInt()}s • ${speed}x • $selectedFilter",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Tool 1: Powerful Trimmer
        Text(
            text = "1. Video Trimmer Range",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Trim length: ${(trimEnd - trimStart).coerceAtLeast(1f).toInt()} seconds",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${trimStart.toInt()}s",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
            Slider(
                value = trimStart,
                onValueChange = { newStart ->
                    if (newStart < trimEnd) {
                        viewModel.editorTrimStart.value = newStart
                    }
                },
                valueRange = 0f..maxDuration,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                colors = SliderDefaults.colors(thumbColor = BrandPrimary, activeTrackColor = BrandPrimary)
            )
            Text(
                text = "${trimEnd.toInt()}s",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tool 2: Speed Multiplier & Audio
        Text(
            text = "2. Speed & Audio Processing",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        val speedOptions = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            speedOptions.forEach { sp ->
                FilterChip(
                    selected = speed == sp,
                    onClick = { viewModel.editorSpeed.value = sp },
                    label = { Text("${sp}x", fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Mute Audio toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mute Original Audio",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Switch(
                checked = isMuted,
                onCheckedChange = { viewModel.editorMute.value = it }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tool 3: Color Tint Filters
        Text(
            text = "3. Post-Processing Color Filter",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        val filters = listOf("Original", "Vibrant HDR", "Cinema Warm", "Moody Noir", "Cyber Neon")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            filters.forEach { fl ->
                FilterChip(
                    selected = selectedFilter == fl,
                    onClick = { viewModel.editorFilter.value = fl },
                    label = { Text(fl.take(8), fontSize = 11.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tool 4: Poster Adder (Personalized Covers)
        Text(
            text = "4. Poster Adder & Personalized Covers",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Personalize your video with custom cover badge",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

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

        // Quick Preset Badges
        val presets = listOf("TRENDING", "TOP REEL", "VIRAL 🔥", "4K MASTER", "MUST SEE")
        Row(
            modifier = Modifier.fillMaxWidth(),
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

        // Badge Color Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Badge Color: ", style = MaterialTheme.typography.bodySmall)
            val colors = listOf(Color(0xFFFFD700), Color(0xFFFF4842), Color(0xFF00E676), Color(0xFF00E5FF), Color(0xFFE040FB))
            colors.forEach { col ->
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(col)
                        .clickable { selectedBadgeColor = col }
                        .then(
                            if (selectedBadgeColor == col) Modifier.border(2.dp, Color.White, CircleShape) else Modifier
                        )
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
            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Save & Apply to Video",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
