package com.example.data.model

data class MediaFormatOption(
    val id: String,
    val label: String,
    val resolution: String,
    val format: String, // MP4, MP3, WEBM
    val estimatedSize: String,
    val estimatedSizeBytes: Long,
    val isAudioOnly: Boolean,
    val badge: String? = null,
    val streamUrl: String
)

data class VideoAnalysisResult(
    val title: String,
    val originalUrl: String,
    val platform: String,
    val durationSeconds: Long,
    val thumbnailUrl: String,
    val author: String,
    val views: String,
    val formatOptions: List<MediaFormatOption>
)
