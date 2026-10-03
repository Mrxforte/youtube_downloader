package com.example.data.model

data class PlaylistItem(
    val id: String,
    val title: String,
    val author: String,
    val durationText: String,
    val durationSeconds: Long,
    val thumbnailUrl: String,
    val streamUrl: String,
    val resolution: String = "1080p FHD"
)

data class PlaylistInfo(
    val title: String,
    val platform: String,
    val author: String,
    val totalVideos: Int,
    val playlistUrl: String,
    val coverUrl: String,
    val items: List<PlaylistItem>
)
