package com.example.data.repository

import com.example.data.db.DownloadDao
import com.example.data.model.DownloadItem
import kotlinx.coroutines.flow.Flow
import java.io.File

class DownloadRepository(private val downloadDao: DownloadDao) {

    val allDownloads: Flow<List<DownloadItem>> = downloadDao.getAllDownloads()
    val completedDownloads: Flow<List<DownloadItem>> = downloadDao.getCompletedDownloads()
    val activeDownloads: Flow<List<DownloadItem>> = downloadDao.getActiveDownloads()

    suspend fun getDownloadById(id: Long): DownloadItem? = downloadDao.getDownloadById(id)

    fun getDownloadFlowById(id: Long): Flow<DownloadItem?> = downloadDao.getDownloadFlowById(id)

    suspend fun enqueueDownload(
        title: String,
        originalUrl: String,
        downloadUrl: String,
        platform: String,
        mediaType: String,
        resolution: String,
        totalBytes: Long,
        thumbnailUrl: String,
        durationSeconds: Long = 0L
    ): Long {
        val item = DownloadItem(
            title = title,
            originalUrl = originalUrl,
            downloadUrl = downloadUrl,
            platform = platform,
            mediaType = mediaType,
            resolution = resolution,
            totalBytes = totalBytes,
            downloadedBytes = 0L,
            status = DownloadItem.STATUS_QUEUED,
            thumbnailUrl = thumbnailUrl,
            durationSeconds = durationSeconds,
            createdAt = System.currentTimeMillis()
        )
        return downloadDao.insertDownload(item)
    }

    suspend fun updateProgress(id: Long, downloadedBytes: Long, totalBytes: Long, progress: Int, speed: Long) {
        downloadDao.updateProgress(id, downloadedBytes, totalBytes, progress, speed)
    }

    suspend fun updateStatus(id: Long, status: String, filePath: String = "", completedAt: Long? = null) {
        downloadDao.updateStatus(id, status, filePath, completedAt)
    }

    suspend fun updatePoster(id: Long, posterPath: String, badge: String?) {
        downloadDao.updatePoster(id, posterPath, badge)
    }

    suspend fun updateTitle(id: Long, title: String) {
        downloadDao.updateTitle(id, title)
    }

    suspend fun deleteDownload(id: Long) {
        val item = downloadDao.getDownloadById(id)
        if (item != null) {
            if (item.filePath.isNotBlank()) {
                val file = File(item.filePath)
                if (file.exists()) {
                    file.delete()
                }
            }
            if (!item.posterPath.isNullOrBlank()) {
                val poster = File(item.posterPath)
                if (poster.exists()) {
                    poster.delete()
                }
            }
            downloadDao.deleteById(id)
        }
    }

    suspend fun clearCompleted() {
        downloadDao.clearCompleted()
    }
}
