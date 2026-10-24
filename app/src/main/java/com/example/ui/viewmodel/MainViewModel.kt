package com.example.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.VideoDownloaderApp
import com.example.data.model.*
import com.example.service.DownloadForegroundService
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class AppScreen {
    HOME,
    DOWNLOADS,
    EDITOR,
    SETTINGS,
    PLAYER,
    BROWSER
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as VideoDownloaderApp
    private val repository = app.downloadRepository
    private val extractor = app.extractorRepository
    private val prefs = app.getSharedPreferences("video_downloader_prefs", Context.MODE_PRIVATE)

    // Current navigation screen
    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen = _currentScreen.asStateFlow()

    // URL input state
    val inputUrl = MutableStateFlow("")

    // In-App Browser active platform
    private val _activeBrowserPlatform = MutableStateFlow<PlatformInfo?>(null)
    val activeBrowserPlatform = _activeBrowserPlatform.asStateFlow()

    // VIP state (persisted)
    val isVipUser = MutableStateFlow(prefs.getBoolean("is_vip_active", false))

    // VIP Dialog & Playlist Dialog states
    private val _showVipDialog = MutableStateFlow(false)
    val showVipDialog = _showVipDialog.asStateFlow()

    private val _showPlaylistDialog = MutableStateFlow(false)
    val showPlaylistDialog = _showPlaylistDialog.asStateFlow()

    private val _activePlaylistInfo = MutableStateFlow<PlaylistInfo?>(null)
    val activePlaylistInfo = _activePlaylistInfo.asStateFlow()

    // Analysis state
    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing = _isAnalyzing.asStateFlow()

    private val _analysisResult = MutableStateFlow<VideoAnalysisResult?>(null)
    val analysisResult = _analysisResult.asStateFlow()

    private val _showFormatDialog = MutableStateFlow(false)
    val showFormatDialog = _showFormatDialog.asStateFlow()

    // Active item for player & editor
    private val _activePlayerItem = MutableStateFlow<DownloadItem?>(null)
    val activePlayerItem = _activePlayerItem.asStateFlow()

    private val _activeEditorItem = MutableStateFlow<DownloadItem?>(null)
    val activeEditorItem = _activeEditorItem.asStateFlow()

    // Repost dialog item
    private val _repostItem = MutableStateFlow<DownloadItem?>(null)
    val repostItem = _repostItem.asStateFlow()

    // Error handling state
    val prettyError = MutableStateFlow<PrettyErrorInfo?>(null)

    // Language setting ("SYSTEM", "en", "uz", "ru")
    val appLanguage = MutableStateFlow(prefs.getString("app_language", "SYSTEM") ?: "SYSTEM")

    // Filter downloads
    val downloadsFilter = MutableStateFlow("ALL") // "ALL", "VIDEO", "AUDIO"

    // Content type filter on Home: "ALL", "SHORTS", "LONG"
    val homeContentFilter = MutableStateFlow("ALL")

    // Theme mode
    val themeMode = MutableStateFlow(ThemeMode.DARK) // Default sleek Dark Mode

    // DB flows
    val allDownloads = repository.allDownloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeDownloads = repository.activeDownloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedDownloads = repository.completedDownloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Editor parameters
    val editorTrimStart = MutableStateFlow(0f)
    val editorTrimEnd = MutableStateFlow(100f)
    val editorSpeed = MutableStateFlow(1.0f)
    val editorMute = MutableStateFlow(false)
    val editorFilter = MutableStateFlow("Original")
    val editorPosterBadge = MutableStateFlow("NEW REEL")

    fun setLanguage(lang: String) {
        appLanguage.value = lang
        prefs.edit().putString("app_language", lang).apply()
        Toast.makeText(app, "Language set to $lang", Toast.LENGTH_SHORT).show()
    }

    fun showError(title: String, message: String, canRetry: Boolean = true, retryAction: (() -> Unit)? = null) {
        prettyError.value = PrettyErrorInfo(title, message, canRetry, retryAction)
    }

    fun dismissError() {
        prettyError.value = null
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun openInAppBrowser(platform: PlatformInfo) {
        _activeBrowserPlatform.value = platform
        _currentScreen.value = AppScreen.BROWSER
    }

    fun closeInAppBrowser() {
        _activeBrowserPlatform.value = null
        _currentScreen.value = AppScreen.HOME
    }

    fun setInputUrl(url: String) {
        inputUrl.value = url
    }

    fun activateVip() {
        isVipUser.value = true
        prefs.edit().putBoolean("is_vip_active", true).apply()
        _showVipDialog.value = false
        Toast.makeText(app, "👑 VIP Membership Activated! Enjoy Unlimited Playlist Downloads!", Toast.LENGTH_LONG).show()
    }

    fun showVipDialog() {
        _showVipDialog.value = true
    }

    fun dismissVipDialog() {
        _showVipDialog.value = false
    }

    fun openPlaylistDialog(url: String) {
        viewModelScope.launch {
            try {
                val playlist = extractor.extractPlaylist(url)
                _activePlaylistInfo.value = playlist
                _showPlaylistDialog.value = true
            } catch (e: Exception) {
                Toast.makeText(app, "Could not load playlist: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun dismissPlaylistDialog() {
        _showPlaylistDialog.value = false
        _activePlaylistInfo.value = null
    }

    fun downloadPlaylistBatch(items: List<PlaylistItem>, asMp3Only: Boolean) {
        if (!isVipUser.value) {
            _showVipDialog.value = true
            return
        }

        _showPlaylistDialog.value = false
        viewModelScope.launch {
            items.forEach { item ->
                val mediaType = if (asMp3Only) DownloadItem.TYPE_AUDIO_MP3 else DownloadItem.TYPE_VIDEO
                val res = if (asMp3Only) "MP3 320kbps • VIP" else item.resolution
                val estSize = if (asMp3Only) 8808038L else 65011712L

                val downloadId = repository.enqueueDownload(
                    title = item.title,
                    originalUrl = item.streamUrl,
                    downloadUrl = item.streamUrl,
                    platform = "PLAYLIST_VIP",
                    mediaType = mediaType,
                    resolution = res,
                    totalBytes = estSize,
                    thumbnailUrl = item.thumbnailUrl,
                    durationSeconds = item.durationSeconds
                )
                DownloadForegroundService.startDownload(app, downloadId)
            }
            Toast.makeText(app, "Enqueued ${items.size} VIP Playlist tasks!", Toast.LENGTH_LONG).show()
            _currentScreen.value = AppScreen.DOWNLOADS
        }
    }

    fun pasteFromClipboard() {
        val clipboard = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).text?.toString()?.trim() ?: ""
            if (text.isNotBlank()) {
                inputUrl.value = text
                Toast.makeText(app, "Pasted from clipboard", Toast.LENGTH_SHORT).show()
                if (text.startsWith("http://") || text.startsWith("https://")) {
                    analyzeCurrentUrl()
                }
            } else {
                Toast.makeText(app, "Clipboard is empty", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(app, "Clipboard is empty", Toast.LENGTH_SHORT).show()
        }
    }

    fun analyzeCurrentUrl(fallbackUrl: String? = null) {
        var url = inputUrl.value.trim()
        if (url.isBlank() && !fallbackUrl.isNullOrBlank()) {
            url = fallbackUrl.trim()
            inputUrl.value = url
        }

        if (url.isBlank()) {
            Toast.makeText(app, "Please enter or paste a video URL", Toast.LENGTH_SHORT).show()
            return
        }

        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                // If it's a playlist URL and playlist is requested, offer playlist dialog
                if (extractor.isPlaylistUrl(url)) {
                    val playlist = extractor.extractPlaylist(url)
                    _activePlaylistInfo.value = playlist
                    _showPlaylistDialog.value = true
                } else {
                    val result = extractor.analyzeUrl(url)
                    _analysisResult.value = result
                    _showFormatDialog.value = true
                }
            } catch (e: Exception) {
                showError(
                    title = "Media Analysis Interrupted",
                    message = "Could not parse video/audio stream from the provided link (${e.localizedMessage ?: "Network or Format error"}). Please check the URL or try opening it in the internal browser.",
                    canRetry = true,
                    retryAction = { analyzeCurrentUrl() }
                )
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun onPlatformSelected(platform: PlatformInfo) {
        // Open internal browser directly to the site as requested by user!
        openInAppBrowser(platform)
    }

    fun dismissFormatDialog() {
        _showFormatDialog.value = false
    }

    fun startDownload(format: MediaFormatOption) {
        val analysis = _analysisResult.value ?: return
        _showFormatDialog.value = false

        viewModelScope.launch {
            val mediaType = if (format.isAudioOnly) DownloadItem.TYPE_AUDIO_MP3 else DownloadItem.TYPE_VIDEO
            val downloadId = repository.enqueueDownload(
                title = analysis.title,
                originalUrl = analysis.originalUrl,
                downloadUrl = format.streamUrl,
                platform = analysis.platform,
                mediaType = mediaType,
                resolution = format.resolution,
                totalBytes = format.estimatedSizeBytes,
                thumbnailUrl = analysis.thumbnailUrl,
                durationSeconds = analysis.durationSeconds
            )

            // Start foreground service
            DownloadForegroundService.startDownload(app, downloadId)

            Toast.makeText(app, "Download started with notification progress", Toast.LENGTH_SHORT).show()
            _currentScreen.value = AppScreen.DOWNLOADS
        }
    }

    fun pauseDownload(item: DownloadItem) {
        DownloadForegroundService.pauseDownload(app, item.id)
    }

    fun resumeDownload(item: DownloadItem) {
        DownloadForegroundService.startDownload(app, item.id)
    }

    fun deleteDownload(item: DownloadItem) {
        viewModelScope.launch {
            DownloadForegroundService.cancelDownload(app, item.id)
            repository.deleteDownload(item.id)
        }
    }

    fun pauseAllActive() {
        activeDownloads.value.forEach { item ->
            pauseDownload(item)
        }
    }

    fun resumeAllActive() {
        activeDownloads.value.forEach { item ->
            resumeDownload(item)
        }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            repository.clearCompleted()
        }
    }

    fun playItem(item: DownloadItem) {
        _activePlayerItem.value = item
        _currentScreen.value = AppScreen.PLAYER
    }

    fun openInEditor(item: DownloadItem) {
        _activeEditorItem.value = item
        editorTrimStart.value = 0f
        editorTrimEnd.value = item.durationSeconds.toFloat().coerceAtLeast(10f)
        editorSpeed.value = 1.0f
        editorMute.value = false
        editorFilter.value = "Original"
        editorPosterBadge.value = item.customTitleBadge ?: "TRENDING"
        _currentScreen.value = AppScreen.EDITOR
    }

    fun saveEditorPostProcessing(item: DownloadItem) {
        viewModelScope.launch {
            repository.updatePoster(item.id, item.posterPath ?: item.thumbnailUrl, editorPosterBadge.value)
            repository.updateTitle(item.id, "${item.title} (Edited ${editorSpeed.value}x)")
            Toast.makeText(app, "Video post-processing & poster saved!", Toast.LENGTH_SHORT).show()
            _currentScreen.value = AppScreen.DOWNLOADS
        }
    }

    fun showRepostSheet(item: DownloadItem) {
        _repostItem.value = item
    }

    fun dismissRepostSheet() {
        _repostItem.value = null
    }

    fun executeRepost(item: DownloadItem, targetApp: String?) {
        _repostItem.value = null
        val file = File(item.filePath)
        if (!file.exists()) {
            Toast.makeText(app, "Local file not found on disk", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val uri: Uri = FileProvider.getUriForFile(
                app,
                "${app.packageName}.fileprovider",
                file
            )

            val mimeType = if (item.isAudio) "audio/*" else "video/*"
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Downloaded via All Video Downloader\n${item.title}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            if (!targetApp.isNullOrBlank()) {
                shareIntent.setPackage(targetApp)
            }

            val chooser = Intent.createChooser(shareIntent, "Repost to:").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(chooser)
        } catch (e: Exception) {
            try {
                val uri: Uri = FileProvider.getUriForFile(
                    app,
                    "${app.packageName}.fileprovider",
                    file
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = if (item.isAudio) "audio/*" else "video/*"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                app.startActivity(Intent.createChooser(shareIntent, "Repost to:").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            } catch (err: Exception) {
                Toast.makeText(app, "Could not launch repost: ${err.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
