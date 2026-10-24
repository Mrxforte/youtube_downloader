package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

// Comprehensive collection of real social platform URL patterns
val RANDOM_SOCIAL_HINT_URLS = listOf(
    "https://www.tiktok.com/@creative/video/739182490182741",
    "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
    "https://youtube.com/shorts/5kP9s1rL8yA",
    "https://www.instagram.com/reel/C8xKy90sL1Z/",
    "https://vk.com/video-22019485_456241033",
    "https://rutube.ru/video/7a8b9c0d1e2f3g4h5i6j7k8l/",
    "https://ok.ru/video/451293849120",
    "https://x.com/trending/status/179234850123984",
    "https://www.pinterest.com/pin/8120553765412890/",
    "https://www.tiktok.com/@music/video/728910481920391",
    "https://www.youtube.com/watch?v=9bZkp7q19f0",
    "https://www.instagram.com/p/C9zA4B1v2kQ/"
)

object TypewriterState {
    var currentFullHint: String = RANDOM_SOCIAL_HINT_URLS[0]
}

@Composable
fun rememberTypewriterHint(
    urls: List<String> = RANDOM_SOCIAL_HINT_URLS
): String {
    var text by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val shuffledList = urls.shuffled().toMutableList()
        var index = 0

        while (true) {
            val targetUrl = shuffledList[index % shuffledList.size]
            TypewriterState.currentFullHint = targetUrl

            // Slowly type character-by-character
            for (i in 1..targetUrl.length) {
                text = targetUrl.substring(0, i)
                delay(65L) // Smooth, natural typing pace
            }

            // Comfortable pause with the full URL visible
            delay(2400L)

            // Erase character-by-character
            for (i in targetUrl.length downTo 0) {
                text = targetUrl.substring(0, i)
                delay(22L)
            }

            delay(400L)

            index++
            if (index >= shuffledList.size) {
                shuffledList.shuffle()
                index = 0
            }
        }
    }

    return text
}

@Composable
fun TypewriterPlaceholder(
    onHintClicked: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val hintText = rememberTypewriterHint()
    var cursorVisible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            cursorVisible = !cursorVisible
            delay(450L)
        }
    }

    val displayString = if (hintText.isEmpty()) {
        "Paste any video link..."
    } else {
        "$hintText${if (cursorVisible) "❙" else " "}"
    }

    Text(
        text = displayString,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.then(
            if (onHintClicked != null) {
                Modifier.clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    onHintClicked(TypewriterState.currentFullHint)
                }
            } else Modifier
        )
    )
}
