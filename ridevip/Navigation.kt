package com.grnphnx.ridevip.navigation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.app.Application
import android.content.Context
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import com.grnphnx.ridevip.*

@Composable
fun RideVIPApp(
    onLaunchExternalApp: (String, Context) -> Unit = { packageName, context ->
        // Use our new ExternalAppLauncher
        ExternalAppLauncher.launchApp(
            context = context,
            packageName = packageName,
            onSuccess = {
                Log.d("RideVIPApp", "Successfully launched $packageName")
            },
            onFailure = {
                Log.e("RideVIPApp", "Failed to launch $packageName")
                Toast.makeText(context, "Failed to launch app. Please try again.", Toast.LENGTH_SHORT).show()
            }
        )
    }
) {
    // This will track the current screen
    var currentScreen by remember { mutableStateOf("getStarted") } // Start with the new Get Started screen

    // Simulated rider name (later we'll get this from Uber API)
    val riderName = "Uber Rider!"

    // Flag to track if we're coming from EndRideScreen
    var isComingFromEndRide by remember { mutableStateOf(false) }

    // Get the current context and activity
    val context = LocalContext.current
    val activity = context as ComponentActivity

    // Coroutine scope
    val coroutineScope = rememberCoroutineScope()

    // Check for overlay permission
    LaunchedEffect(key1 = Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M &&
            !Settings.canDrawOverlays(context)) {
            Log.w("RideVIPApp", "No overlay permission detected")
        }
    }

    when (currentScreen) {
        "getStarted" -> GetStartedScreen(
            onGetStarted = { currentScreen = "welcome" }
        )

        "welcome" -> WelcomeScreen(
            riderName = riderName,
            onBegin = { currentScreen = "dashboard" }
        )

        "dashboard" -> DashboardScreen(
            riderName = riderName,
            onNavigate = { newScreen -> currentScreen = newScreen }
        )

        "spotify" -> SpotifyScreen(
            activity = activity,
            onLaunchExternalApp = {
                onLaunchExternalApp("com.spotify.music", context)
            },
            onBack = { currentScreen = "dashboard" }
        )

        "netflix" -> NetflixScreen(
            onLaunchExternalApp = {
                onLaunchExternalApp("com.netflix.mediaclient", context)
            },
            onBack = { currentScreen = "dashboard" }
        )

        "youtube" -> YouTubeScreen(
            onLaunchExternalApp = {
                onLaunchExternalApp("com.google.android.youtube", context)
            },
            onBack = { currentScreen = "dashboard" }
        )

        "trivia" -> {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<TriviaViewModel>(
                factory = TriviaViewModel.Factory(context.applicationContext as Application)
            )
            TriviaScreen(
                viewModel = viewModel,
                onNavigate = { route -> currentScreen = route },
                onBack = { currentScreen = "dashboard" }
            )
        }

        "guessTheSong" -> GuessTheSongScreen(
            onBack = { currentScreen = "dashboard" }
        )

        "tripStatus" -> TripStatusScreen(
            onBack = { currentScreen = "dashboard" },
            onNavigateToDriverLogin = { currentScreen = "driverLogin" }
        )

        "weather" -> WeatherScreen(
            onNavigate = { route -> currentScreen = route },
            onBack = { currentScreen = "dashboard" }
        )

        "endRide" -> EndRideScreen(
            riderName = riderName,
            onFinish = { currentScreen = "getStarted" } // Go back to the start
        )

        "driverLogin" -> DriverLoginScreen(
            onBack = { currentScreen = "dashboard" },
            onLoginSuccess = { currentScreen = "tripStatus" }
        )

        "games" -> GamesScreen(
            onNavigate = { route -> currentScreen = route },
            onBack = { currentScreen = "dashboard" }
        )

        "watch" -> WatchScreen(
            onNavigate = { route -> currentScreen = route },
            onBack = { currentScreen = "dashboard" }
        )

        "map" -> MapPlaceholderScreen(
            onBack = { currentScreen = "dashboard" }
        )

        "driver" -> DriverInfoPlaceholderScreen(
            onBack = { currentScreen = "dashboard" }
        )
    }
}

@Composable
fun MapPlaceholderScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumColors.darkBackground)
    ) {
        // Back button
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(16.dp)
                .size(48.dp)
                .background(
                    color = PremiumColors.surfaceVariant,
                    shape = androidx.compose.foundation.shape.CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = PremiumColors.textPrimary
            )
        }

        // Content
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = null,
                tint = PremiumColors.accent2,
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Map Coming Soon",
                style = MaterialTheme.typography.headlineMedium,
                color = PremiumColors.textPrimary,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "This feature is under development and will be available in a future update.",
                style = MaterialTheme.typography.bodyLarge,
                color = PremiumColors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}


@Composable
fun DriverInfoPlaceholderScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumColors.darkBackground)
    ) {
        // Back button
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(16.dp)
                .size(48.dp)
                .background(
                    color = PremiumColors.surfaceVariant,
                    shape = androidx.compose.foundation.shape.CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = PremiumColors.textPrimary
            )
        }

        // Content
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = PremiumColors.accent1,
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Driver Info Coming Soon",
                style = MaterialTheme.typography.headlineMedium,
                color = PremiumColors.textPrimary,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "This feature is under development and will be available in a future update.",
                style = MaterialTheme.typography.bodyLarge,
                color = PremiumColors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}
