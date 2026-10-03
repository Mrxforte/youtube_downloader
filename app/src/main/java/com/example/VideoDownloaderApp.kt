package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.data.db.AppDatabase
import com.example.data.repository.DownloadRepository
import com.example.data.repository.VideoExtractorRepository
import com.example.service.DownloadForegroundService

class VideoDownloaderApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val downloadRepository by lazy { DownloadRepository(database.downloadDao()) }
    val extractorRepository by lazy { VideoExtractorRepository() }

    override fun onCreate() {
        super.onCreate()
        initNotificationChannels()
    }

    private fun initNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                DownloadForegroundService.CHANNEL_ID,
                "Video Downloads",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows progress and status of active media downloads"
                setShowBadge(true)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
