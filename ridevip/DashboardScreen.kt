package com.grnphnx.ridevip

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay

// Premium UI Colors
object PremiumColors {
    val darkBackground = Color(0xFF121212)
    val cardBackground = Color(0xFF1E1E1E)
    val surfaceVariant = Color(0xFF2D2D2D)

    val entertainment = Color(0xFFFF4081) // Pink
    val games = Color(0xFF7C4DFF) // Purple
    val information = Color(0xFF00BCD4) // Cyan
    val music = Color(0xFF448AFF) // Blue

    val accent1 = Color(0xFF64FFDA) // Teal
    val accent2 = Color(0xFFFFD54F) // Amber
    val accent3 = Color(0xFF448AFF) // Blue

    val textPrimary = Color.White
    val textSecondary = Color.White.copy(alpha = 0.7f)
    val textTertiary = Color.White.copy(alpha = 0.5f)

    val endRide = Color(0xFF7C4DFF) // Changed to Purple
}

@Composable
fun DashboardScreen(riderName: String, onNavigate: (String) -> Unit) {
    // State for brightness and volume
    var brightnessLevel by remember { mutableStateOf(2) } // 0=dark, 1=medium, 2=bright
    var volumeLevel by remember { mutableStateOf(2) } // 0=mute, 1=low, 2=high

    // State for bottom navigation
    var selectedTabIndex by remember { mutableStateOf(0) }

    // State to track scroll position
    val gridState = rememberLazyGridState()
    val showScrollIndicator = !gridState.canScrollForward || gridState.firstVisibleItemIndex == 0

    // For time updates - trigger recomposition every minute
    var timeUpdateTrigger by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while(true) {
            delay(60000) // Every minute
            timeUpdateTrigger += 1
        }
    }

    // Animation for background elements
    val infiniteTransition = rememberInfiniteTransition()
    val animatedAlpha = infiniteTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Animation for scroll indicator
    val scrollIndicatorAlpha = infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Categories and their features
    val categories = listOf(
        CategoryData(
            name = "Play",
            color = PremiumColors.games,
            icon = R.drawable.trivia_icon,
            features = listOf(
                FeatureItem("Trivia Challenge", R.drawable.trivia_icon, "trivia", PremiumColors.games),
                FeatureItem("Guess The Song", R.drawable.music_icon, "guessTheSong", PremiumColors.games)
            ),
            directRoute = "games" // Navigate to games selection screen
        ),
        CategoryData(
            name = "Watch",
            color = PremiumColors.entertainment,
            icon = R.drawable.youtube_logo,
            features = listOf(
                FeatureItem("YouTube", R.drawable.youtube_logo, "youtube", PremiumColors.entertainment),
                FeatureItem("Netflix", R.drawable.netflix_logo, "netflix", PremiumColors.entertainment)
            ),
            directRoute = "watch" // Navigate to watch selection screen
        ),
        CategoryData(
            name = "Music",
            color = PremiumColors.music,
            icon = R.drawable.spotify_logo,
            features = listOf(
                FeatureItem("Spotify", R.drawable.spotify_logo, "spotify", PremiumColors.music)
            ),
            directRoute = "spotify", // Direct route to Spotify
            hideFeatureCount = true // Hide feature count
        ),
        CategoryData(
            name = "Trip Info",
            color = PremiumColors.information,
            icon = R.drawable.uber_logo,
            features = listOf(
                FeatureItem("Trip Status", R.drawable.location_icon, "tripStatus", PremiumColors.information, isComingSoon = true)
            ),
            directRoute = "tripStatus",
            hideFeatureCount = true, // Hide feature count
            isComingSoon = true // Mark as coming soon
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumColors.darkBackground)
    ) {
        // Background decorative elements using Box instead of Canvas
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset((-50).dp, (-50).dp)
                .clip(CircleShape)
                .background(PremiumColors.accent1.copy(alpha = animatedAlpha.value))
        )

        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomEnd)
                .offset(50.dp, 50.dp)
                .clip(CircleShape)
                .background(PremiumColors.accent2.copy(alpha = animatedAlpha.value))
        )

        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.TopEnd)
                .offset(50.dp, (-50).dp)
                .clip(CircleShape)
                .background(PremiumColors.accent3.copy(alpha = animatedAlpha.value))
        )

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Top bar with time, date, and controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Date and time - Using current system time directly
                Column {
                    // This will be re-evaluated on each recomposition
                    val currentTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
                    val currentDate = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())

                    // timeUpdateTrigger is used to force recomposition even when UI is static
                    Text(
                        text = currentTime,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PremiumColors.textPrimary
                    )
                    Text(
                        text = currentDate,
                        style = MaterialTheme.typography.bodyLarge,
                        color = PremiumColors.textSecondary
                    )
                }

                // Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Brightness control
                    IconButton(
                        onClick = { brightnessLevel = (brightnessLevel + 1) % 3 },
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = PremiumColors.surfaceVariant,
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = when (brightnessLevel) {
                                0 -> Icons.Default.BrightnessLow
                                1 -> Icons.Default.BrightnessMedium
                                else -> Icons.Default.BrightnessHigh
                            },
                            contentDescription = "Brightness",
                            tint = PremiumColors.textPrimary
                        )
                    }

                    // Volume control
                    IconButton(
                        onClick = { volumeLevel = (volumeLevel + 1) % 3 },
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = PremiumColors.surfaceVariant,
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = when (volumeLevel) {
                                0 -> Icons.Default.VolumeOff
                                1 -> Icons.Default.VolumeMute
                                else -> Icons.Default.VolumeUp
                            },
                            contentDescription = "Volume",
                            tint = PremiumColors.textPrimary
                        )
                    }

                    // User avatar
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PremiumColors.accent1),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = riderName.first().toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }

            // Welcome message
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PremiumColors.cardBackground
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Welcome, $riderName",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = PremiumColors.textPrimary
                        )
                        Text(
                            text = "Choose your experience",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PremiumColors.textSecondary
                        )
                    }

                    // Billboard-style animated graphic
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        PremiumColors.accent1,
                                        PremiumColors.accent3
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            // Main content - Experience tiles
            Text(
                text = "Choose your experience",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PremiumColors.textPrimary,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    state = gridState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Category cards
                    items(categories.size) { index ->
                        val category = categories[index]
                        CategoryCard(
                            category = category,
                            onClick = {
                                // Navigate to direct route if not coming soon
                                if (!category.isComingSoon) {
                                    onNavigate(category.directRoute)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Featured apps section
                    item(span = { GridItemSpan(2) }) {
                        Text(
                            text = "Featured Apps",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PremiumColors.textPrimary,
                            modifier = Modifier.padding(top = 24.dp, bottom = 16.dp)
                        )
                    }

                    // Featured apps
                    val featuredApps = listOf(
                        FeatureItem("Spotify", R.drawable.spotify_logo, "spotify", PremiumColors.music),
                        FeatureItem("YouTube", R.drawable.youtube_logo, "youtube", PremiumColors.entertainment),
                        FeatureItem("Netflix", R.drawable.netflix_logo, "netflix", PremiumColors.entertainment),
                        FeatureItem("Trivia", R.drawable.trivia_icon, "trivia", PremiumColors.games)
                    )

                    items(featuredApps.size) { index ->
                        val app = featuredApps[index]
                        AppCard(
                            app = app,
                            onClick = { onNavigate(app.route) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Scroll indicator
                if (!gridState.canScrollForward && gridState.firstVisibleItemIndex == 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Scroll down for more",
                            tint = PremiumColors.textPrimary.copy(alpha = scrollIndicatorAlpha.value),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            // End Ride Button - Changed to Purple
            Button(
                onClick = { onNavigate("endRide") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(top = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PremiumColors.endRide // Now using purple color
                ),
                shape = RoundedCornerShape(30.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 8.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "END RIDE",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            // Bottom navigation bar
            BottomNavBar(
                selectedIndex = selectedTabIndex,
                onItemSelected = { index ->
                    selectedTabIndex = index
                    when (index) {
                        0 -> {} // Already on home/dashboard
                        1 -> onNavigate("map") // Navigate to map
                        2 -> onNavigate("weather") // Navigate to weather
                        3 -> onNavigate("driver") // Navigate to driver info
                    }
                },
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
fun CategoryCard(
    category: CategoryData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(160.dp)
            .clickable(onClick = onClick, enabled = !category.isComingSoon),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = category.color.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Background pattern using Boxes instead of Canvas
            when (category.name) {
                "Play" -> {
                    // Game pattern - circles
                    repeat(5) { i ->
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .offset(
                                    x = (i * 40).dp,
                                    y = (i * 30).dp
                                )
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                        )
                    }
                }
                "Watch" -> {
                    // Video pattern - rectangles
                    repeat(3) { i ->
                        Box(
                            modifier = Modifier
                                .size(width = 40.dp, height = 20.dp)
                                .offset(
                                    x = (i * 60).dp,
                                    y = (i * 40).dp
                                )
                                .background(Color.White.copy(alpha = 0.1f))
                        )
                    }
                }
                "Music" -> {
                    // Music pattern - larger circles
                    repeat(4) { i ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .offset(
                                    x = (i * 50).dp,
                                    y = (i * 50).dp
                                )
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                        )
                    }
                }
                "Trip Info" -> {
                    // Info pattern - small dots
                    repeat(10) { i ->
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .offset(
                                    x = (i * 30).dp,
                                    y = (i * 30).dp
                                )
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                        )
                    }
                }
            }

            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Icon with colored container based on category
                val containerColor = when (category.name) {
                    "Play" -> Color(0xFF2196F3) // Blue
                    "Watch" -> Color(0xFFF44336) // Red
                    "Music" -> Color(0xFF4CAF50) // Green
                    else -> Color.White.copy(alpha = 0.9f) // Default white for Trip Info
                }

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(containerColor)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = category.icon),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Name
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = if (category.isComingSoon) 0.5f else 1f),
                    textAlign = TextAlign.Center
                )

                // Feature count (only if not hidden)
                if (!category.hideFeatureCount) {
                    Text(
                        text = "${category.features.size} options",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Coming soon badge
            if (category.isComingSoon) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    color = Color(0xFFFF9800), // Orange
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "COMING SOON",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AppCard(
    app: FeatureItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .clickable(enabled = !app.isComingSoon, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PremiumColors.cardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App icon with colored container based on app name
            val containerColor = when (app.name) {
                "Trivia" -> Color(0xFF2196F3) // Blue
                "YouTube", "Netflix" -> Color(0xFFF44336) // Red
                "Spotify" -> Color(0xFF4CAF50) // Green
                else -> Color.White.copy(alpha = 0.9f) // Default white for others
            }

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = app.iconRes),
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .padding(4.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // App info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PremiumColors.textPrimary
                )

                Text(
                    text = getAppDescription(app.name),
                    style = MaterialTheme.typography.bodySmall,
                    color = PremiumColors.textSecondary
                )
            }

            // Coming soon badge or arrow
            if (app.isComingSoon) {
                Surface(
                    color = Color(0xFFFF9800), // Orange
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "SOON",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = app.color,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun BottomNavBar(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        "Home" to Icons.Default.Home,
        "Map" to Icons.Default.Map,
        "Weather" to Icons.Default.Cloud,
        "Driver" to Icons.Default.Person
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = PremiumColors.cardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, (label, icon) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onItemSelected(index) }
                        .padding(4.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    val isSelected = index == selectedIndex
                    val iconColor = if (isSelected) PremiumColors.accent1 else PremiumColors.textSecondary
                    val textColor = if (isSelected) PremiumColors.accent1 else PremiumColors.textTertiary

                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )

                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

fun getAppDescription(appName: String): String {
    return when (appName) {
        "Spotify" -> "Stream music & podcasts"
        "YouTube" -> "Watch videos & more"
        "Netflix" -> "Movies & TV shows"
        "Trivia" -> "Test your knowledge"
        "Guess The Song" -> "Music challenge game"
        else -> "Tap to open"
    }
}

data class CategoryData(
    val name: String,
    val color: Color,
    val icon: Int,
    val features: List<FeatureItem>,
    val directRoute: String, // Direct route to navigate to when clicked
    val hideFeatureCount: Boolean = false, // Whether to hide feature count
    val isComingSoon: Boolean = false // Whether the category is coming soon
)

data class FeatureItem(
    val name: String,
    val iconRes: Int,
    val route: String,
    val color: Color,
    val isComingSoon: Boolean = false
)
