package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var firebaseRepo: com.example.data.FirebaseRepository
    private var androidIdStr: String = ""
    private var viewModelInstance: MainViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        firebaseRepo = com.example.data.FirebaseRepository(applicationContext)
        androidIdStr = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID) ?: "unknown_device"
        
        // Register online immediately
        firebaseRepo.registerOnlineUser(androidIdStr)

        LocalDownloadManager.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            viewModelInstance = viewModel

            LaunchedEffect(Unit) {
                viewModel.handleDeepLinkUri(intent?.dataString)
            }
            val isLoggedIn by viewModel.isLoggedIn.collectAsState()
            val themeAccent by viewModel.themeAccent.collectAsState()
            val selectedStreamUrl by viewModel.selectedStreamUrl.collectAsState()
            val selectedStreamName by viewModel.selectedStreamName.collectAsState()
            val selectedStreamLogoUrl by viewModel.selectedStreamLogoUrl.collectAsState()
            val selectedStreamQualities by viewModel.selectedStreamQualities.collectAsState()
            val playerMode by viewModel.playerMode.collectAsState()
            val isLandscapeMode by viewModel.isLandscapeMode.collectAsState()
            val appLanguage by viewModel.appLanguage.collectAsState()

            val selectedSupabasePlaybackMode by viewModel.selectedSupabasePlaybackMode.collectAsState()
            val selectedSupabaseUserAgent by viewModel.selectedSupabaseUserAgent.collectAsState()

            var showSplash by remember { mutableStateOf(true) }

            LaunchedEffect(isLandscapeMode) {
                requestedOrientation = if (isLandscapeMode) {
                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                } else {
                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }

            val layoutDirection = if (appLanguage == "ar") {
                androidx.compose.ui.unit.LayoutDirection.Rtl
            } else {
                androidx.compose.ui.unit.LayoutDirection.Ltr
            }

            CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides layoutDirection) {
                MyApplicationTheme(themeName = themeAccent) {
                    if (showSplash) {
                        ElegantSplashScreen(
                            appLanguage = appLanguage,
                            onTimeout = { showSplash = false }
                        )
                    } else {
                        Scaffold(
                            modifier = Modifier.fillMaxSize()
                        ) { innerPadding ->
                            if (!isLoggedIn) {
                                LoginScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.padding(innerPadding)
                                )
                            } else {
                                HomeScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.padding(innerPadding)
                                )

                                // Full Screen video player overlay
                                selectedStreamUrl?.let { url ->
                                    val isVod = url.contains("/movie/") || url.contains("/series/") || url.startsWith("file:/") || url.startsWith("/") || url.endsWith(".mp4") || url.endsWith(".mkv")
                                    if (isVod) {
                                        VodPlayerScreen(
                                            streamUrl = url,
                                            streamName = selectedStreamName ?: if (appLanguage == "ar") "مشاهدة" else "Play",
                                            streamLogoUrl = selectedStreamLogoUrl,
                                            appLanguage = appLanguage,
                                            viewModel = viewModel,
                                            onClose = { viewModel.clearPlayback() }
                                        )
                                    } else {
                                        val finalPlayerMode = when (selectedSupabasePlaybackMode) {
                                            "m3u8" -> "m3u8"
                                            "ts" -> "ts"
                                            "normal" -> "Standard"
                                            "auto" -> "Smart"
                                            else -> playerMode
                                        }
                                        PlayerScreen(
                                            streamUrl = url,
                                            streamName = selectedStreamName ?: if (appLanguage == "ar") "بث مباشر" else "Live Stream",
                                            streamLogoUrl = selectedStreamLogoUrl,
                                            playerMode = finalPlayerMode,
                                            appLanguage = appLanguage,
                                            qualities = selectedStreamQualities,
                                            userAgent = selectedSupabaseUserAgent,
                                            onClose = { viewModel.clearPlayback() },
                                            onPlayerModeChanged = { newMode -> viewModel.setPlayerTypeMode(newMode) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModelInstance?.handleDeepLinkUri(intent.dataString)
    }

    override fun onDestroy() {
        if (::firebaseRepo.isInitialized && androidIdStr.isNotEmpty()) {
            firebaseRepo.unregisterOnlineUser(androidIdStr)
        }
        super.onDestroy()
    }
}
