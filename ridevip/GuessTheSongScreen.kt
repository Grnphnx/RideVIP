package com.grnphnx.ridevip

import android.graphics.Bitmap
import android.webkit.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuessTheSongScreen(onBack: () -> Unit) {
    val spotiguessUrl = "https://spotiguess.com/guess-the-song/"
    val context = LocalContext.current

    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember { mutableStateOf(spotiguessUrl) }

    // Clean up resources when leaving the screen
    DisposableEffect(Unit) {
        onDispose {
            // Stop any audio playback and clean up WebView resources
            webView?.let { web ->
                // Execute JavaScript to pause any audio elements
                web.evaluateJavascript(
                    """
                    (function() {
                        var audios = document.getElementsByTagName('audio');
                        for(var i = 0, len = audios.length; i < len; i++) {
                            audios[i].pause();
                        }
                        
                        var videos = document.getElementsByTagName('video');
                        for(var i = 0, len = videos.length; i < len; i++) {
                            videos[i].pause();
                        }
                        
                        // For Spotify embedded players
                        var spotifyPlayers = document.querySelectorAll('iframe[src*="spotify"]');
                        for(var i = 0, len = spotifyPlayers.length; i < len; i++) {
                            spotifyPlayers[i].src = spotifyPlayers[i].src;
                        }
                        
                        return true;
                    })();
                    """,
                    null
                )

                // Clear WebView
                web.loadUrl("about:blank")
                web.clearCache(true)
                web.clearHistory()
            }
        }
    }

    // Custom back handler
    val handleBackPress: () -> Unit = {
        // Stop audio and go back
        webView?.let { web ->
            web.evaluateJavascript(
                """
                (function() {
                    var audios = document.getElementsByTagName('audio');
                    for(var i = 0, len = audios.length; i < len; i++) {
                        audios[i].pause();
                    }
                    
                    var videos = document.getElementsByTagName('video');
                    for(var i = 0, len = videos.length; i < len; i++) {
                        videos[i].pause();
                    }
                    
                    return true;
                })();
                """,
                null
            )
        }
        onBack()
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top Bar
        TopAppBar(
            title = { Text("Guess the Song") },
            navigationIcon = {
                IconButton(onClick = handleBackPress) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                // Refresh button
                IconButton(
                    onClick = {
                        webView?.loadUrl(spotiguessUrl)
                    }
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset Quiz")
                }
            }
        )

        // Content
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // WebView
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.setSupportZoom(true)
                        settings.mediaPlaybackRequiresUserGesture = false // Allow audio to play

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                isLoading = true
                                url?.let { currentUrl = it }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isLoading = false
                            }

                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                // Only allow URLs that contain "guess-the-song" or are necessary for the quiz
                                val url = request?.url?.toString() ?: return false

                                return if (url.contains("guess-the-song") ||
                                    url.contains("spotify.com") ||
                                    url.contains("spotiguess.com/mini-quiz")) {
                                    // Allow these URLs
                                    false
                                } else {
                                    // Block navigation to other pages
                                    true
                                }
                            }

                            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                super.onReceivedError(view, request, error)
                                hasError = true
                                isLoading = false
                            }
                        }

                        loadUrl(spotiguessUrl)
                        webView = this
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { view ->
                    webView = view
                }
            )

            // Loading indicator
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // Error message
            if (hasError) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Failed to load Guess the Song quiz",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                hasError = false
                                webView?.loadUrl(spotiguessUrl)
                            }
                        ) {
                            Text("Try Again")
                        }
                    }
                }
            }

            // If navigated away from quiz, show return button
            if (!isLoading && !hasError && !currentUrl.contains("guess-the-song") && !currentUrl.contains("mini-quiz")) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Button(
                        onClick = {
                            webView?.loadUrl(spotiguessUrl)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Return to Quiz")
                    }
                }
            }
        }
    }
}
