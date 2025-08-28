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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun WatchScreen(onNavigate: (String) -> Unit, onBack: () -> Unit) {
    // State for bottom navigation - no specific tab selected since this is a sub-screen
    var selectedTabIndex by remember { mutableStateOf(-1) }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumColors.darkBackground)
    ) {
        // Background decorative elements
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset((-50).dp, (-50).dp)
                .clip(CircleShape)
                .background(PremiumColors.entertainment.copy(alpha = animatedAlpha.value))
        )

        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomEnd)
                .offset(50.dp, 50.dp)
                .clip(CircleShape)
                .background(PremiumColors.accent2.copy(alpha = animatedAlpha.value))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Main content - wrap in a Box with weight to push bottom nav to bottom
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column {
                    // Top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Back button
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    color = PremiumColors.surfaceVariant,
                                    shape = RoundedCornerShape(percent = 50)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = PremiumColors.textPrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Title
                        Text(
                            text = "Watch",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = PremiumColors.textPrimary
                        )
                    }

                    // Watch options list
                    Text(
                        text = "Select a streaming service",
                        style = MaterialTheme.typography.titleMedium,
                        color = PremiumColors.textSecondary,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(1),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        // Watch options
                        val watchOptions = listOf(
                            FeatureItem("YouTube", R.drawable.youtube_logo, "youtube", PremiumColors.entertainment),
                            FeatureItem("Netflix", R.drawable.netflix_logo, "netflix", PremiumColors.entertainment)
                        )

                        items(watchOptions.size) { index ->
                            val option = watchOptions[index]
                            WatchOptionCard(
                                option = option,
                                onClick = { onNavigate(option.route) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Bottom navigation bar
            BottomNavBarWatch(
                selectedIndex = selectedTabIndex,
                onItemSelected = { index ->
                    when (index) {
                        0 -> onNavigate("dashboard") // Navigate to dashboard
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
fun WatchOptionCard(
    option: FeatureItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(180.dp)
            .clickable { onClick() }, // Fixed: Explicitly call onClick without using named parameter
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = option.color.copy(alpha = 0.8f)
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
            // App logo
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = option.iconRes),
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // App info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = option.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = getWatchDescription(option.name),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "OPEN",
                        color = option.color,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

fun getWatchDescription(appName: String): String {
    return when (appName) {
        "YouTube" -> "Watch videos, music, tutorials and more."
        "Netflix" -> "Stream movies, TV shows and documentaries."
        else -> "Enjoy streaming content during your ride!"
    }
}

// Renamed to avoid conflicts with other BottomNavBar functions
@Composable
fun BottomNavBarWatch(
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
