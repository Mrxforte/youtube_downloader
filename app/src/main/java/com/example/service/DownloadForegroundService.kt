package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.db.AppDatabase
import com.example.data.model.DownloadItem
import com.example.data.repository.DownloadRepository
import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class DownloadForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var downloadRepository: DownloadRepository
    private lateinit var notificationManager: NotificationManager
    private val activeJobs = ConcurrentHashMap<Long, Job>()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    companion object {
        const val CHANNEL_ID = "video_downloader_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START_DOWNLOAD = "com.example.action.START_DOWNLOAD"
        const val ACTION_PAUSE_DOWNLOAD = "com.example.action.PAUSE_DOWNLOAD"
        const val ACTION_CANCEL_DOWNLOAD = "com.example.action.CANCEL_DOWNLOAD"

        const val EXTRA_DOWNLOAD_ID = "extra_download_id"

        fun startDownload(context: Context, downloadId: Long) {
            val intent = Intent(context, DownloadForegroundService::class.java).apply {
                action = ACTION_START_DOWNLOAD
                putExtra(EXTRA_DOWNLOAD_ID, downloadId)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun pauseDownload(context: Context, downloadId: Long) {
            val intent = Intent(context, DownloadForegroundService::class.java).apply {
                action = ACTION_PAUSE_DOWNLOAD
                putExtra(EXTRA_DOWNLOAD_ID, downloadId)
            }
            context.startService(intent)
        }

        fun cancelDownload(context: Context, downloadId: Long) {
            val intent = Intent(context, DownloadForegroundService::class.java).apply {
                action = ACTION_CANCEL_DOWNLOAD
                putExtra(EXTRA_DOWNLOAD_ID, downloadId)
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val db = AppDatabase.getInstance(applicationContext)
        downloadRepository = DownloadRepository(db.downloadDao())
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val downloadId = intent?.getLongExtra(EXTRA_DOWNLOAD_ID, -1L) ?: -1L
        when (intent?.action) {
            ACTION_START_DOWNLOAD -> {
                if (downloadId > 0) {
                    startForegroundNotification(downloadId)
                    launchDownload(downloadId)
                }
            }
            ACTION_PAUSE_DOWNLOAD -> {
                if (downloadId > 0) {
                    pauseDownloadTask(downloadId)
                }
            }
            ACTION_CANCEL_DOWNLOAD -> {
                if (downloadId > 0) {
                    cancelDownloadTask(downloadId)
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Video Downloads",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows active video & MP3 download progress"
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun startForegroundNotification(downloadId: Long) {
        val notification = buildProgressNotification(
            title = "Preparing download...",
            message = "Connecting to media server...",
            progress = 0,
            indeterminate = true,
            downloadId = downloadId
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildProgressNotification(
        title: String,
        message: String,
        progress: Int,
        indeterminate: Boolean,
        downloadId: Long
    ): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Pause action pending intent
        val pauseIntent = Intent(this, DownloadForegroundService::class.java).apply {
            action = ACTION_PAUSE_DOWNLOAD
            putExtra(EXTRA_DOWNLOAD_ID, downloadId)
        }
        val pausePendingIntent = PendingIntent.getService(
            this,
            downloadId.toInt() * 10 + 1,
            pauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Cancel action pending intent
        val cancelIntent = Intent(this, DownloadForegroundService::class.java).apply {
            action = ACTION_CANCEL_DOWNLOAD
            putExtra(EXTRA_DOWNLOAD_ID, downloadId)
        }
        val cancelPendingIntent = PendingIntent.getService(
            this,
            downloadId.toInt() * 10 + 2,
            cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(100, progress, indeterminate)
            .setContentIntent(contentPendingIntent)
            .addAction(android.R.drawable.ic_media_pause, "Pause", pausePendingIntent)
            .addAction(android.R.drawable.ic_delete, "Cancel", cancelPendingIntent)
            .build()
    }

    private fun launchDownload(downloadId: Long) {
        if (activeJobs[downloadId]?.isActive == true) return

        val job = serviceScope.launch {
            val item = downloadRepository.getDownloadById(downloadId) ?: return@launch
            downloadRepository.updateStatus(downloadId, DownloadItem.STATUS_DOWNLOADING)

            // Determine destination file
            val extension = if (item.isAudio) ".mp3" else ".mp4"
            val sanitizedTitle = item.title.replace(Regex("[^a-zA-Z0-9.-]"), "_").take(40)
            val fileName = "download_${downloadId}_${sanitizedTitle}$extension"

            val targetDir = File(applicationContext.filesDir, "downloads").apply { mkdirs() }
            val targetFile = File(targetDir, fileName)

            try {
                val request = Request.Builder()
                    .url(item.downloadUrl)
                    .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                    .build()

                val response = okHttpClient.newCall(request).execute()
                if (!response.isSuccessful) {
                    throw IllegalStateException("Server returned HTTP ${response.code}")
                }

                val body = response.body ?: throw IllegalStateException("Empty response body")
                val contentLength = if (body.contentLength() > 0) body.contentLength() else item.totalBytes
                val inputStream = body.byteStream()
                val outputStream = FileOutputStream(targetFile)

                val buffer = ByteArray(8192)
                var bytesRead: Int
                var totalDownloaded = 0L
                var lastProgressUpdate = System.currentTimeMillis()
                var bytesSinceLastUpdate = 0L
                var currentSpeed = 0L

                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    if (!isActive) {
                        outputStream.close()
                        inputStream.close()
                        return@launch
                    }
                    outputStream.write(buffer, 0, bytesRead)
                    totalDownloaded += bytesRead
                    bytesSinceLastUpdate += bytesRead

                    val now = System.currentTimeMillis()
                    val diff = now - lastProgressUpdate
                    if (diff >= 500) {
                        currentSpeed = (bytesSinceLastUpdate * 1000) / diff
                        val progress = if (contentLength > 0) {
                            ((totalDownloaded * 100) / contentLength).toInt().coerceIn(0, 100)
                        } else {
                            0
                        }

                        downloadRepository.updateProgress(
                            id = downloadId,
                            downloadedBytes = totalDownloaded,
                            totalBytes = if (contentLength > 0) contentLength else totalDownloaded,
                            progress = progress,
                            speed = currentSpeed
                        )

                        // Update Notification
                        val speedStr = formatSpeed(currentSpeed)
                        val progressText = "$progress% • $speedStr"
                        val notif = buildProgressNotification(
                            title = item.title,
                            message = progressText,
                            progress = progress,
                            indeterminate = contentLength <= 0,
                            downloadId = downloadId
                        )
                        notificationManager.notify(NOTIFICATION_ID, notif)

                        lastProgressUpdate = now
                        bytesSinceLastUpdate = 0L
                    }
                }

                outputStream.flush()
                outputStream.close()
                inputStream.close()

                // Mark completed
                downloadRepository.updateProgress(
                    id = downloadId,
                    downloadedBytes = totalDownloaded,
                    totalBytes = totalDownloaded,
                    progress = 100,
                    speed = 0L
                )
                downloadRepository.updateStatus(
                    id = downloadId,
                    status = DownloadItem.STATUS_COMPLETED,
                    filePath = targetFile.absolutePath,
                    completedAt = System.currentTimeMillis()
                )

                // Show completed notification
                showCompletedNotification(item.title, downloadId)

            } catch (e: CancellationException) {
                // Task was canceled or paused
            } catch (e: Exception) {
                downloadRepository.updateStatus(
                    id = downloadId,
                    status = DownloadItem.STATUS_FAILED
                )
            } finally {
                activeJobs.remove(downloadId)
                if (activeJobs.isEmpty()) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }

        activeJobs[downloadId] = job
    }

    private fun pauseDownloadTask(downloadId: Long) {
        val job = activeJobs.remove(downloadId)
        job?.cancel()
        serviceScope.launch {
            downloadRepository.updateStatus(downloadId, DownloadItem.STATUS_PAUSED)
            if (activeJobs.isEmpty()) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    private fun cancelDownloadTask(downloadId: Long) {
        val job = activeJobs.remove(downloadId)
        job?.cancel()
        serviceScope.launch {
            downloadRepository.deleteDownload(downloadId)
            if (activeJobs.isEmpty()) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    private fun showCompletedNotification(title: String, downloadId: Long) {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            downloadId.toInt() * 10 + 3,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Download Complete")
            .setContentText(title)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        notificationManager.notify((NOTIFICATION_ID + downloadId).toInt(), notif)
    }

    private fun formatSpeed(bytesPerSec: Long): String {
        return when {
            bytesPerSec >= 1024 * 1024 -> String.format("%.1f MB/s", bytesPerSec / (1024.0 * 1024.0))
            bytesPerSec >= 1024 -> String.format("%d KB/s", bytesPerSec / 1024)
            else -> "$bytesPerSec B/s"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
