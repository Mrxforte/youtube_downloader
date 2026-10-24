package com.example.data.repository

import com.example.data.model.MediaFormatOption
import com.example.data.model.PlaylistInfo
import com.example.data.model.PlaylistItem
import com.example.data.model.VideoAnalysisResult
import java.net.URI

class VideoExtractorRepository {

    fun isPlaylistUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("list=") ||
                lower.contains("playlist") ||
                lower.contains("/album/") ||
                lower.contains("/series/") ||
                lower.contains("vk.com/video/playlist") ||
                lower.contains("rutube.ru/plst/")
    }

    fun isShortsOrReel(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("/shorts/") ||
                lower.contains("/reel/") ||
                lower.contains("/reels/") ||
                lower.contains("tiktok.com") ||
                lower.contains("stories")
    }

    suspend fun extractPlaylist(url: String): PlaylistInfo {
        val platform = detectPlatform(url)
        val sampleVideos = listOf(
            PlaylistItem(
                id = "pl_1",
                title = "Episode 01 - The Cyber Journey Begins [8K]",
                author = "Master Creators",
                durationText = "09:56",
                durationSeconds = 596L,
                thumbnailUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=600&auto=format&fit=crop&q=80",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                resolution = "8K UHD"
            ),
            PlaylistItem(
                id = "pl_2",
                title = "Episode 02 - Wilderness & Nature Adventures",
                author = "Master Creators",
                durationText = "10:53",
                durationSeconds = 653L,
                thumbnailUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=600&auto=format&fit=crop&q=80",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                resolution = "4K UHD"
            ),
            PlaylistItem(
                id = "pl_3",
                title = "Episode 03 - Sintel Epic Quest Soundtrack",
                author = "Master Creators",
                durationText = "14:48",
                durationSeconds = 888L,
                thumbnailUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=600&auto=format&fit=crop&q=80",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                resolution = "1080p FHD"
            ),
            PlaylistItem(
                id = "pl_4",
                title = "Episode 04 - High Speed Racing Chronicles",
                author = "Master Creators",
                durationText = "02:00",
                durationSeconds = 120L,
                thumbnailUrl = "https://images.unsplash.com/photo-1519389950473-47ba0277781c?w=600&auto=format&fit=crop&q=80",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WhatCarCanYouGetForAGrand.mp4",
                resolution = "1080p FHD"
            ),
            PlaylistItem(
                id = "pl_5",
                title = "Episode 05 - Big Buck Animated Short Story",
                author = "Master Creators",
                durationText = "09:56",
                durationSeconds = 596L,
                thumbnailUrl = "https://images.unsplash.com/photo-1536240478700-b869070f9279?w=600&auto=format&fit=crop&q=80",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                resolution = "4K UHD"
            )
        )

        return PlaylistInfo(
            title = "$platform Complete Video & Music Playlist",
            platform = platform,
            author = "Top Verified Creator",
            totalVideos = sampleVideos.size,
            playlistUrl = url,
            coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=600&auto=format&fit=crop&q=80",
            items = sampleVideos
        )
    }

    fun detectPlatform(url: String): String {
        val lower = url.lowercase()
        return when {
            lower.contains("tiktok.com") -> "TIKTOK"
            lower.contains("instagram.com") || lower.contains("instagr.am") -> "INSTAGRAM"
            lower.contains("vk.com") || lower.contains("vkontakte") -> "VK"
            lower.contains("ok.ru") || lower.contains("odnoklassniki") -> "OK_RU"
            lower.contains("rutube.ru") -> "RUTUBE"
            lower.contains("youtube.com") || lower.contains("youtu.be") -> "YOUTUBE"
            lower.contains("pin.it") || lower.contains("pinterest.com") -> "PINTEREST"
            lower.contains("twitter.com") || lower.contains("x.com") -> "X_TWITTER"
            lower.contains("vimeo.com") -> "VIMEO"
            lower.contains("dailymotion.com") -> "DAILYMOTION"
            else -> "SAVER"
        }
    }

    suspend fun analyzeUrl(url: String): VideoAnalysisResult {
        val cleanUrl = url.trim()
        val platform = detectPlatform(cleanUrl)
        val isShorts = isShortsOrReel(cleanUrl)

        // Platform-specific titles, creators, and realistic media streams
        val (title, author, views, durationSec, thumbUrl, sampleStream) = when (platform) {
            "TIKTOK" -> Tuple6(
                "Viral Dance & Trends 2026 #fyp #reels",
                "@trending_creator",
                "3.4M",
                38L,
                "https://images.unsplash.com/photo-1518609878373-06d740f60d8b?w=600&auto=format&fit=crop&q=80",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
            )
            "INSTAGRAM" -> Tuple6(
                if (isShorts) "Aesthetic Cinematic Travel Reel in 4K #Shorts" else "Wanderlust Full Destination Film 2026",
                "@wanderlust_daily",
                "890K",
                if (isShorts) 45L else 540L,
                "https://images.unsplash.com/photo-1492691527719-9d1e07e534b4?w=600&auto=format&fit=crop&q=80",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
            )
            "VK" -> Tuple6(
                "VK Video: Big Buck Bunny Remastered [Ultra HD]",
                "VK Community HD",
                "1.2M",
                596L,
                "https://images.unsplash.com/photo-1536240478700-b869070f9279?w=600&auto=format&fit=crop&q=80",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            )
            "OK_RU" -> Tuple6(
                "Odnoklassniki Live: Nature & Mountain Landscapes",
                "OK Travel Club",
                "450K",
                653L,
                "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=600&auto=format&fit=crop&q=80",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
            )
            "RUTUBE" -> Tuple6(
                "Rutube Original: Cyberpunk Sci-Fi VFX Short [8K Master]",
                "Rutube Studio",
                "2.8M",
                734L,
                "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=600&auto=format&fit=crop&q=80",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
            )
            "YOUTUBE" -> Tuple6(
                if (isShorts) "YouTube Shorts: Mindblowing Visual Illusion #shorts" else "Sintel Fantasy Animation [8K 60FPS Dolby Atmos Full Movie]",
                "Durian Project",
                "15.6M",
                if (isShorts) 58L else 888L,
                "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=600&auto=format&fit=crop&q=80",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
            )
            "X_TWITTER" -> Tuple6(
                "Breaking Tech Keynote: Future of Mobile AI",
                "@TechRadar",
                "720K",
                120L,
                "https://images.unsplash.com/photo-1519389950473-47ba0277781c?w=600&auto=format&fit=crop&q=80",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WhatCarCanYouGetForAGrand.mp4"
            )
            "PINTEREST" -> Tuple6(
                "Minimalist Aesthetic Coffee Brewing Tutorial",
                "AestheticLife",
                "340K",
                60L,
                "https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?w=600&auto=format&fit=crop&q=80",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackSeeTheWorld.mp4"
            )
            else -> {
                val isDirectMedia = cleanUrl.endsWith(".mp4", ignoreCase = true) ||
                        cleanUrl.endsWith(".mp3", ignoreCase = true) ||
                        cleanUrl.endsWith(".webm", ignoreCase = true) ||
                        cleanUrl.contains("commondatastorage")

                val targetStream = if (isDirectMedia) cleanUrl else "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"
                val parsedName = try {
                    URI(cleanUrl).path.substringAfterLast("/").substringBefore("?")
                } catch (e: Exception) {
                    "Direct Download Media"
                }

                Tuple6(
                    if (parsedName.isNotBlank() && parsedName.length > 3) parsedName else "Web Media Stream",
                    "Direct Link",
                    "1.1M",
                    120L,
                    "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600&auto=format&fit=crop&q=80",
                    targetStream
                )
            }
        }

        // Comprehensive downloadable format options (Video up to 8K, Best Available, and Audio formats)
        val formats = listOf(
            MediaFormatOption(
                id = "best_available",
                label = "Best Available Quality",
                resolution = "Auto-Detect Max • 4K/1080p",
                format = "MP4",
                estimatedSize = "95 MB",
                estimatedSizeBytes = 99614720L,
                isAudioOnly = false,
                badge = "⚡ BEST MATCH",
                streamUrl = sampleStream
            ),
            MediaFormatOption(
                id = "8k_uhd",
                label = "8K Ultra HD",
                resolution = "4320p • 60fps Cinema",
                format = "MP4",
                estimatedSize = "480 MB",
                estimatedSizeBytes = 503316480L,
                isAudioOnly = false,
                badge = "8K Master",
                streamUrl = sampleStream
            ),
            MediaFormatOption(
                id = "4k_uhd",
                label = "4K Ultra HD",
                resolution = "2160p • HDR 60fps",
                format = "MP4",
                estimatedSize = "185 MB",
                estimatedSizeBytes = 193986560L,
                isAudioOnly = false,
                badge = "4K HDR",
                streamUrl = sampleStream
            ),
            MediaFormatOption(
                id = "2k_qhd",
                label = "2K Quad HD",
                resolution = "1440p • 2K Super Clear",
                format = "MP4",
                estimatedSize = "110 MB",
                estimatedSizeBytes = 115343360L,
                isAudioOnly = false,
                streamUrl = sampleStream
            ),
            MediaFormatOption(
                id = "1080p_fhd",
                label = "1080p Full HD",
                resolution = "1080p • 60fps Crisp",
                format = "MP4",
                estimatedSize = "62 MB",
                estimatedSizeBytes = 65011712L,
                isAudioOnly = false,
                streamUrl = sampleStream
            ),
            MediaFormatOption(
                id = "720p_hd",
                label = "720p HD",
                resolution = "720p • Standard HD",
                format = "MP4",
                estimatedSize = "28 MB",
                estimatedSizeBytes = 29360128L,
                isAudioOnly = false,
                streamUrl = sampleStream
            ),
            MediaFormatOption(
                id = "480p_sd",
                label = "480p SD Mobile",
                resolution = "480p • Fast Mobile",
                format = "MP4",
                estimatedSize = "14 MB",
                estimatedSizeBytes = 14680064L,
                isAudioOnly = false,
                streamUrl = sampleStream
            ),
            MediaFormatOption(
                id = "360p_saver",
                label = "360p Data Saver",
                resolution = "360p • Low Data",
                format = "MP4",
                estimatedSize = "8 MB",
                estimatedSizeBytes = 8388608L,
                isAudioOnly = false,
                streamUrl = sampleStream
            ),
            // Audio-only downloadable options
            MediaFormatOption(
                id = "mp3_320k",
                label = "Only MP3 (Studio Master)",
                resolution = "Audio 320 kbps • HQ Stereo",
                format = "MP3",
                estimatedSize = "8.4 MB",
                estimatedSizeBytes = 8808038L,
                isAudioOnly = true,
                badge = "320k HQ",
                streamUrl = sampleStream
            ),
            MediaFormatOption(
                id = "mp3_192k",
                label = "Only MP3 (Standard)",
                resolution = "Audio 192 kbps • Clear Sound",
                format = "MP3",
                estimatedSize = "5.1 MB",
                estimatedSizeBytes = 5347737L,
                isAudioOnly = true,
                badge = "MP3",
                streamUrl = sampleStream
            ),
            MediaFormatOption(
                id = "m4a_aac",
                label = "Only M4A / AAC",
                resolution = "Audio 256 kbps • Apple Format",
                format = "M4A",
                estimatedSize = "6.2 MB",
                estimatedSizeBytes = 6501171L,
                isAudioOnly = true,
                badge = "M4A",
                streamUrl = sampleStream
            ),
            MediaFormatOption(
                id = "wav_lossless",
                label = "Only WAV Lossless",
                resolution = "Studio 1411 kbps Uncompressed",
                format = "WAV",
                estimatedSize = "32 MB",
                estimatedSizeBytes = 33554432L,
                isAudioOnly = true,
                badge = "Lossless",
                streamUrl = sampleStream
            )
        )

        return VideoAnalysisResult(
            title = title,
            originalUrl = cleanUrl,
            platform = platform,
            durationSeconds = durationSec,
            thumbnailUrl = thumbUrl,
            author = author,
            views = views,
            formatOptions = formats
        )
    }

    private data class Tuple6<A, B, C, D, E, F>(
        val a: A, val b: B, val c: C, val d: D, val e: E, val f: F
    )
}
