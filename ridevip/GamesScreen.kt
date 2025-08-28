package com.grnphnx.ridevip

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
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
                .background(PremiumColors.games.copy(alpha = animatedAlpha.value))
        )

        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomEnd)
                .offset(50.dp, 50.dp)
                .clip(CircleShape)
                .background(PremiumColors.accent2.copy(alpha = animatedAlpha.value))
        )

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Top app bar
            TopAppBar(
                title = { Text("Games") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = PremiumColors.textPrimary,
                    navigationIconContentColor = PremiumColors.textPrimary
                )
            )

            // Main content - wrap in a Box with weight to push bottom nav to bottom
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Header
                    Text(
                        text = "Choose a Game",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PremiumColors.textPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Select a game to play during your ride",
                        style = MaterialTheme.typography.bodyLarge,
                        color = PremiumColors.textSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Game options
                    GameCard(
                        title = "Trivia Challenge",
                        description = "Test your knowledge with fun trivia questions across various categories.",
                        iconRes = R.drawable.trivia_icon,
                        color = PremiumColors.games,
                        onClick = { onNavigate("trivia") }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    GameCard(
                        title = "Guess The Song",
                        description = "Listen to song clips and guess the title and artist.",
                        iconRes = R.drawable.music_icon,
                        color = PremiumColors.music,
                        onClick = { onNavigate("guessTheSong") }
                    )

                    // Spacer to push content up
                    Spacer(modifier = Modifier.weight(1f))

                    // Coming soon section
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = PremiumColors.cardBackground.copy(alpha = 0.7f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = Color(0xFFFF9800), // Orange
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "COMING SOON",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "More games are on the way!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PremiumColors.textPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "We're working on adding more exciting games to keep you entertained during your ride.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PremiumColors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Bottom navigation bar
            BottomNavBarGames(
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
fun GameCard(
    title: String,
    description: String,
    iconRes: Int,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clickable { onClick() }, // Fixed: Explicitly call onClick without using named parameter
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = PremiumColors.cardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Game icon - REMOVED the ColorFilter
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(80.dp)
                    // ColorFilter removed
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Game info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PremiumColors.textPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PremiumColors.textSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = color
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "PLAY NOW",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Renamed to avoid conflicts with other BottomNavBar functions
@Composable
fun BottomNavBarGames(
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
