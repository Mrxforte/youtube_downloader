package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val originalUrl: String,
    val downloadUrl: String,
    val platform: String, // TIKTOK, INSTAGRAM, VK, OK_RU, RUTUBE, YOUTUBE, DIRECT, etc.
    val mediaType: String, // "VIDEO" or "AUDIO_MP3"
    val resolution: String, // "8K UHD", "4K UHD", "1080p FHD", "720p HD", "480p", "MP3 320kbps", etc.
    val totalBytes: Long = 0L,
    val downloadedBytes: Long = 0L,
    val status: String = STATUS_QUEUED, // QUEUED, DOWNLOADING, PAUSED, COMPLETED, FAILED
    val filePath: String = "",
    val posterPath: String? = null,
    val customTitleBadge: String? = null,
    val thumbnailUrl: String = "",
    val durationSeconds: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val progressPercent: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val errorMessage: String? = null
) {
    companion object {
        const val STATUS_QUEUED = "QUEUED"
        const val STATUS_DOWNLOADING = "DOWNLOADING"
        const val STATUS_PAUSED = "PAUSED"
        const val STATUS_COMPLETED = "COMPLETED"
        const val STATUS_FAILED = "FAILED"

        const val TYPE_VIDEO = "VIDEO"
        const val TYPE_AUDIO_MP3 = "AUDIO_MP3"
    }

    val isCompleted: Boolean
        get() = status == STATUS_COMPLETED

    val isDownloading: Boolean
        get() = status == STATUS_DOWNLOADING

    val isAudio: Boolean
        get() = mediaType == TYPE_AUDIO_MP3
}
