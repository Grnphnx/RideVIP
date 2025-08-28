package com.grnphnx.ridevip

import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.PlayerView
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(
    riderName: String,
    onBegin: () -> Unit
) {
    val context = LocalContext.current

    // Video player setup
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val videoUri = Uri.parse("asset:///welcome_video.mp4") // Place your video in the assets folder
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
            playWhenReady = true
            repeatMode = Player.REPEAT_MODE_OFF
        }
    }

    // Animation states
    var showWelcomeText by remember { mutableStateOf(false) }
    var showRiderText by remember { mutableStateOf(false) }
    var showEnjoyText by remember { mutableStateOf(false) }
    var showBeginButton by remember { mutableStateOf(false) }

    // Trigger animations sequentially
    LaunchedEffect(key1 = true) {
        delay(500)
        showWelcomeText = true
        delay(1000)
        showRiderText = true
        delay(1000)
        showEnjoyText = true
        delay(3500)
        showBeginButton = true
    }

    // Clean up ExoPlayer when leaving the screen
    DisposableEffect(key1 = Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Video background
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Semi-transparent overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visible = showWelcomeText,
                enter = fadeIn() + slideInVertically()
            ) {
                Text(
                    text = "Welcome to",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(
                visible = showRiderText,
                enter = fadeIn() + slideInVertically()
            ) {
                Text(
                    text = "Tyler's Uber Ride",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF276EF1), // Uber Blue
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedVisibility(
                visible = showEnjoyText,
                enter = fadeIn() + expandVertically()
            ) {
                Text(
                    text = "Please enjoy this experience carefully created by Tyler",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(64.dp))

            AnimatedVisibility(
                visible = showBeginButton,
                enter = fadeIn() + scaleIn()
            ) {
                Button(
                    onClick = onBegin,
                    modifier = Modifier
                        .height(56.dp)
                        .width(180.dp)
                        .clip(RoundedCornerShape(28.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF276EF1) // Uber Blue
                    )
                ) {
                    Text(
                        text = "BEGIN",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
