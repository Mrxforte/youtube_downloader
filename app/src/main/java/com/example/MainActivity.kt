package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.components.FormatSelectionDialog
import com.example.ui.components.PlaylistDownloadDialog
import com.example.ui.components.PrettyErrorDialog
import com.example.ui.components.RepostDialog
import com.example.ui.components.VipUpgradeDialog
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Check if opened via SEND intent (shared link from TikTok, Instagram, VK, YouTube, etc.)
        handleIncomingIntent(intent)

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()

            MyApplicationTheme(themeMode = themeMode) {
                // Request Notification permission on Android 13+
                RequestNotificationPermission()

                val currentScreen by viewModel.currentScreen.collectAsState()
                val activeDownloads by viewModel.activeDownloads.collectAsState()
                val showFormatDialog by viewModel.showFormatDialog.collectAsState()
                val analysisResult by viewModel.analysisResult.collectAsState()
                val repostItem by viewModel.repostItem.collectAsState()
                val activePlayerItem by viewModel.activePlayerItem.collectAsState()
                val activeEditorItem by viewModel.activeEditorItem.collectAsState()
                val activeBrowserPlatform by viewModel.activeBrowserPlatform.collectAsState()
                val showVipDialog by viewModel.showVipDialog.collectAsState()
                val showPlaylistDialog by viewModel.showPlaylistDialog.collectAsState()
                val activePlaylistInfo by viewModel.activePlaylistInfo.collectAsState()
                val isVipUser by viewModel.isVipUser.collectAsState()
                val prettyError by viewModel.prettyError.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        // Hide bottom bar on Player and Browser screens for full immersion
                        if (currentScreen != AppScreen.PLAYER && currentScreen != AppScreen.BROWSER) {
                            NavigationBar(
                                modifier = Modifier.testTag("bottom_nav_bar"),
                                tonalElevation = 8.dp
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.HOME,
                                    onClick = { viewModel.navigateTo(AppScreen.HOME) },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("Home") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.DOWNLOADS,
                                    onClick = { viewModel.navigateTo(AppScreen.DOWNLOADS) },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (activeDownloads.isNotEmpty()) {
                                                    Badge { Text("${activeDownloads.size}") }
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = "Downloads")
                                        }
                                    },
                                    label = { Text("Downloads") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.EDITOR,
                                    onClick = { viewModel.navigateTo(AppScreen.EDITOR) },
                                    icon = { Icon(Icons.Default.MovieFilter, contentDescription = "Editor") },
                                    label = { Text("Editor") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.SETTINGS,
                                    onClick = { viewModel.navigateTo(AppScreen.SETTINGS) },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                    label = { Text("Settings") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            AppScreen.HOME -> {
                                HomeScreen(viewModel = viewModel)
                            }
                            AppScreen.BROWSER -> {
                                if (activeBrowserPlatform != null) {
                                    InAppBrowserScreen(
                                        platform = activeBrowserPlatform!!,
                                        viewModel = viewModel,
                                        onClose = { viewModel.closeInAppBrowser() }
                                    )
                                } else {
                                    HomeScreen(viewModel = viewModel)
                                }
                            }
                            AppScreen.DOWNLOADS -> {
                                DownloadsScreen(viewModel = viewModel)
                            }
                            AppScreen.PLAYER -> {
                                if (activePlayerItem != null) {
                                    PlayerScreen(
                                        item = activePlayerItem!!,
                                        viewModel = viewModel,
                                        onBack = { viewModel.navigateTo(AppScreen.DOWNLOADS) }
                                    )
                                } else {
                                    DownloadsScreen(viewModel = viewModel)
                                }
                            }
                            AppScreen.EDITOR -> {
                                val itemToEdit = activeEditorItem ?: viewModel.completedDownloads.collectAsState().value.firstOrNull()
                                if (itemToEdit != null) {
                                    EditorScreen(
                                        item = itemToEdit,
                                        viewModel = viewModel,
                                        onBack = { viewModel.navigateTo(AppScreen.DOWNLOADS) }
                                    )
                                } else {
                                    DownloadsScreen(viewModel = viewModel)
                                }
                            }
                            AppScreen.SETTINGS -> {
                                SettingsScreen(viewModel = viewModel)
                            }
                        }

                        // Format & Resolution Selection Dialog (8K, 4K, Only MP3)
                        if (showFormatDialog && analysisResult != null) {
                            FormatSelectionDialog(
                                analysisResult = analysisResult!!,
                                onDismiss = { viewModel.dismissFormatDialog() },
                                onDownloadSelected = { format ->
                                    viewModel.startDownload(format)
                                }
                            )
                        }

                        // VIP Playlist Download Dialog
                        if (showPlaylistDialog && activePlaylistInfo != null) {
                            PlaylistDownloadDialog(
                                playlistInfo = activePlaylistInfo!!,
                                isVipUser = isVipUser,
                                onDismiss = { viewModel.dismissPlaylistDialog() },
                                onRequestVip = { viewModel.showVipDialog() },
                                onBatchDownload = { items, asMp3 ->
                                    viewModel.downloadPlaylistBatch(items, asMp3)
                                }
                            )
                        }

                        // VIP Membership Dialog
                        if (showVipDialog) {
                            VipUpgradeDialog(
                                onDismiss = { viewModel.dismissVipDialog() },
                                onActivateVip = { viewModel.activateVip() }
                            )
                        }

                        // 1-Click Repost Dialog
                        if (repostItem != null) {
                            RepostDialog(
                                item = repostItem!!,
                                onDismiss = { viewModel.dismissRepostSheet() },
                                onShareToApp = { targetApp ->
                                    viewModel.executeRepost(repostItem!!, targetApp)
                                }
                            )
                        }

                        // Pretty Error Dialog
                        if (prettyError != null) {
                            PrettyErrorDialog(
                                errorInfo = prettyError!!,
                                onDismiss = { viewModel.dismissError() }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                val urlCandidate = extractUrl(sharedText)
                if (urlCandidate != null) {
                    viewModel.setInputUrl(urlCandidate)
                    viewModel.analyzeCurrentUrl()
                }
            }
        }
    }

    private fun extractUrl(text: String): String? {
        val parts = text.split("\\s+".toRegex())
        return parts.firstOrNull { it.startsWith("http://") || it.startsWith("https://") }
    }
}

@Composable
fun RequestNotificationPermission() {
    val context = androidx.compose.ui.platform.LocalContext.current
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { /* granted or denied */ }
        )

        LaunchedEffect(Unit) {
            val permissionCheck = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
