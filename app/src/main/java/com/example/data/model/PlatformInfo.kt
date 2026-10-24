package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

data class PlatformInfo(
    val id: String,
    val name: String,
    val subtitle: String,
    val brandColor: Color,
    val accentColor: Color,
    val badge: String? = null,
    val sampleUrl: String,
    val websiteUrl: String,
    val supportsPlaylist: Boolean = false,
    val description: String,
    val supportedFormats: List<String> = listOf("8K", "4K", "1080p", "720p", "MP3")
) {
    companion object {
        val ALL_PLATFORMS = listOf(
            PlatformInfo(
                id = "TIKTOK",
                name = "TikTok",
                subtitle = "Reels & No Watermark",
                brandColor = ColorTikTok,
                accentColor = ColorTikTokCyan,
                badge = "Trending",
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                websiteUrl = "https://www.tiktok.com",
                supportsPlaylist = true,
                description = "Download TikTok videos without watermark in HD & MP3 sound"
            ),
            PlatformInfo(
                id = "INSTAGRAM",
                name = "Instagram",
                subtitle = "Reels, Posts & Stories",
                brandColor = ColorInstagram,
                accentColor = Color(0xFFFD1D1D),
                badge = "Popular",
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                websiteUrl = "https://www.instagram.com",
                supportsPlaylist = false,
                description = "Download Reels, IGTV, Photos, Carousels and Audio clips"
            ),
            PlatformInfo(
                id = "VK",
                name = "VK (VKontakte)",
                subtitle = "Clips, Videos & Music",
                brandColor = ColorVK,
                accentColor = Color(0xFF0077FF),
                badge = "VIP Playlist",
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                websiteUrl = "https://m.vk.com/video",
                supportsPlaylist = true,
                description = "Download VK clips, movies, full playlists and music in up to 8K & high bitrate MP3"
            ),
            PlatformInfo(
                id = "OK_RU",
                name = "OK.ru",
                subtitle = "Odnoklassniki Videos",
                brandColor = ColorOKRu,
                accentColor = Color(0xFFEE8208),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                websiteUrl = "https://m.ok.ru/video",
                supportsPlaylist = false,
                description = "Download OK.ru streams, series, and social videos easily"
            ),
            PlatformInfo(
                id = "RUTUBE",
                name = "Rutube",
                subtitle = "Shows, Shorts & 4K",
                brandColor = ColorRutube,
                accentColor = Color(0xFFE52E2E),
                badge = "VIP Playlist",
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                websiteUrl = "https://rutube.ru",
                supportsPlaylist = true,
                description = "Download Rutube channels, original shows and video playlists"
            ),
            PlatformInfo(
                id = "YOUTUBE",
                name = "YouTube",
                subtitle = "Shorts, 8K & Audio",
                brandColor = ColorYouTube,
                accentColor = Color(0xFFFF0000),
                badge = "VIP Playlist",
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                websiteUrl = "https://m.youtube.com",
                supportsPlaylist = true,
                description = "Download YouTube Shorts, full videos up to 8K 60fps, full playlists and MP3 music"
            ),
            PlatformInfo(
                id = "SAVER",
                name = "Direct Web Browser",
                subtitle = "Search & Download",
                brandColor = OceanDeep0A4174,
                accentColor = OceanSky7BBDE8,
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
                websiteUrl = "https://www.google.com",
                supportsPlaylist = false,
                description = "Browse any site and tap Download to grab any video or audio"
            ),
            PlatformInfo(
                id = "STATUS",
                name = "Status Saver",
                subtitle = "WhatsApp & Web",
                brandColor = ColorWhatsApp,
                accentColor = Color(0xFF25D366),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyBlazes.mp4",
                websiteUrl = "https://web.whatsapp.com",
                supportsPlaylist = false,
                description = "Save status media and instant repost"
            ),
            PlatformInfo(
                id = "STORY",
                name = "Story Saver",
                subtitle = "Highlights & Snaps",
                brandColor = ColorInstagram,
                accentColor = Color(0xFFC13584),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
                websiteUrl = "https://www.instagram.com/stories",
                supportsPlaylist = false,
                description = "Save 24-hour stories before they disappear"
            ),
            PlatformInfo(
                id = "PINTEREST",
                name = "Pinterest",
                subtitle = "Pins & Idea Pins",
                brandColor = ColorPinterest,
                accentColor = Color(0xFFE60023),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackSeeTheWorld.mp4",
                websiteUrl = "https://www.pinterest.com",
                supportsPlaylist = false,
                description = "Download aesthetic pins, GIF loops and craft DIY videos"
            ),
            PlatformInfo(
                id = "X_TWITTER",
                name = "X (Twitter)",
                subtitle = "Gifs, Clips & Audio",
                brandColor = ColorX,
                accentColor = Color(0xFF1D9BF0),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WhatCarCanYouGetForAGrand.mp4",
                websiteUrl = "https://mobile.x.com",
                supportsPlaylist = false,
                description = "Download viral clips, threads media and MP3 speech spaces"
            ),
            PlatformInfo(
                id = "VIMEO",
                name = "Vimeo",
                subtitle = "Cinema & Showcase",
                brandColor = ColorVimeo,
                accentColor = Color(0xFF1AB7EA),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                websiteUrl = "https://vimeo.com/watch",
                supportsPlaylist = true,
                description = "High quality indie films, animations and showcase videos"
            ),
            PlatformInfo(
                id = "DAILYMOTION",
                name = "Dailymotion",
                subtitle = "News & Trending",
                brandColor = ColorDailymotion,
                accentColor = Color(0xFF0066DC),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                websiteUrl = "https://www.dailymotion.com",
                supportsPlaylist = true,
                description = "Download global daily news and creator shows"
            ),
            PlatformInfo(
                id = "FACEBOOK",
                name = "Facebook",
                subtitle = "Watch & Reels",
                brandColor = Color(0xFF1877F2),
                accentColor = Color(0xFF1877F2),
                badge = "Popular",
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                websiteUrl = "https://m.facebook.com/watch",
                supportsPlaylist = false,
                description = "Download public Facebook videos and Reels in Full HD"
            ),
            PlatformInfo(
                id = "SPOTIFY",
                name = "Spotify",
                subtitle = "Music & Podcasts",
                brandColor = Color(0xFF1DB954),
                accentColor = Color(0xFF1DB954),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                websiteUrl = "https://open.spotify.com",
                supportsPlaylist = true,
                description = "Extract music tracks, podcasts and playlist audio"
            ),
            PlatformInfo(
                id = "SOUNDCLOUD",
                name = "SoundCloud",
                subtitle = "Tracks & DJ Sets",
                brandColor = Color(0xFFFF5500),
                accentColor = Color(0xFFFF5500),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                websiteUrl = "https://m.soundcloud.com",
                supportsPlaylist = true,
                description = "Download underground tracks and DJ sets in high bitrate MP3"
            ),
            PlatformInfo(
                id = "REDDIT",
                name = "Reddit",
                subtitle = "Clips & Subreddits",
                brandColor = Color(0xFFFF4500),
                accentColor = Color(0xFFFF4500),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
                websiteUrl = "https://www.reddit.com",
                supportsPlaylist = false,
                description = "Download video posts and discussions from all subreddits"
            ),
            PlatformInfo(
                id = "TWITCH",
                name = "Twitch",
                subtitle = "Clips & VODs",
                brandColor = Color(0xFF9146FF),
                accentColor = Color(0xFF9146FF),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                websiteUrl = "https://m.twitch.tv",
                supportsPlaylist = false,
                description = "Download top streamer clips and highlight VODs"
            ),
            PlatformInfo(
                id = "SNAPCHAT",
                name = "Snapchat",
                subtitle = "Spotlight & Stories",
                brandColor = Color(0xFFFFFC00),
                accentColor = Color(0xFFFFFC00),
                sampleUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyBlazes.mp4",
                websiteUrl = "https://www.snapchat.com",
                supportsPlaylist = false,
                description = "Save Spotlight videos and public story clips"
            )
        )
    }
}
