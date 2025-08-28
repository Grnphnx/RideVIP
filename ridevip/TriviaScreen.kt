package com.grnphnx.ridevip

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TriviaScreen(
    viewModel: TriviaViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    // State for bottom navigation - no specific tab selected since this is a sub-screen
    var selectedTabIndex by remember { mutableStateOf(-1) }

    // Game state from ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // Background gradient
    val gradientColors = listOf(
        PremiumColors.darkBackground,
        Color(0xFF2D1B4A) // Slightly lighter purple for depth
    )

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
            .background(Brush.verticalGradient(gradientColors))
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

        // Main content with bottom navigation
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Main content area with weight to push nav to bottom
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Main content based on UI state
                when (uiState) {
                    is TriviaUiState.Loading -> {
                        LoadingScreen()
                    }

                    is TriviaUiState.CategorySelection -> {
                        CategorySelectionScreen(
                            categories = (uiState as TriviaUiState.CategorySelection).categories,
                            onCategorySelected = { category ->
                                viewModel.selectCategory(category)
                            },
                            onBack = onBack
                        )
                    }

                    is TriviaUiState.Error -> {
                        ErrorScreen(
                            message = (uiState as TriviaUiState.Error).message,
                            onRetry = { viewModel.loadQuestions() },
                            onBack = onBack
                        )
                    }

                    is TriviaUiState.Playing -> {
                        PlayingScreen(
                            playingState = uiState as TriviaUiState.Playing,
                            onAnswerSelected = { index -> viewModel.selectAnswer(index) },
                            onBack = onBack
                        )
                    }

                    is TriviaUiState.GameOver -> {
                        GameOverScreen(
                            gameOverState = uiState as TriviaUiState.GameOver,
                            onPlayAgain = { viewModel.startNewGame() },
                            onBack = onBack
                        )
                    }
                }
            }

            // Bottom navigation bar
            BottomNavBarTrivia(
                selectedIndex = selectedTabIndex,
                onItemSelected = { index ->
                    when (index) {
                        0 -> onNavigate("dashboard") // Navigate to dashboard
                        1 -> onNavigate("map") // Navigate to map
                        2 -> onNavigate("weather") // Navigate to weather
                        3 -> onNavigate("driver") // Navigate to driver info
                    }
                },
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = PremiumColors.accent1,
                modifier = Modifier.size(64.dp),
                strokeWidth = 6.dp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Loading Questions...",
                style = MaterialTheme.typography.titleLarge,
                color = PremiumColors.textPrimary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySelectionScreen(
    categories: List<String>,
    onCategorySelected: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top app bar
        TopAppBar(
            title = { Text("Trivia Challenge") },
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

        Spacer(modifier = Modifier.height(16.dp))

        // Header
        Text(
            text = "Select a Category",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PremiumColors.textPrimary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Choose a topic for your trivia questions",
            style = MaterialTheme.typography.bodyLarge,
            color = PremiumColors.textSecondary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Categories grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories.size) { index ->
                val category = categories[index]
                CategoryCard(
                    category = category,
                    onClick = { onCategorySelected(category) },
                    color = when (index % 4) {
                        0 -> PremiumColors.games
                        1 -> PremiumColors.entertainment
                        2 -> PremiumColors.information
                        else -> PremiumColors.music
                    }
                )
            }

            // Add "Random" category
            item {
                CategoryCard(
                    category = "Random",
                    onClick = { onCategorySelected("Random") },
                    color = PremiumColors.accent2
                )
            }
        }
    }
}

@Composable
fun CategoryCard(
    category: String,
    onClick: () -> Unit,
    color: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable { onClick() }, // Fixed: Explicitly call onClick without using named parameter
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Background pattern - circles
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

            // Category name
            Text(
                text = category,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
fun ErrorScreen(
    message: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Error,
            contentDescription = null,
            tint = PremiumColors.textPrimary,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Oops! Something went wrong.",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PremiumColors.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = PremiumColors.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = PremiumColors.accent1
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .height(56.dp)
                .width(200.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Try Again",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = PremiumColors.cardBackground
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .height(56.dp)
                .width(200.dp)
        ) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = null,
                tint = PremiumColors.textPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Back to Menu",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PremiumColors.textPrimary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayingScreen(
    playingState: TriviaUiState.Playing,
    onAnswerSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    val currentQuestion = playingState.currentQuestion

    // Animation for timer
    val animatedProgress by animateFloatAsState(
        targetValue = playingState.timeLeft / playingState.maxTime.toFloat(),
        animationSpec = tween(300)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top app bar
        TopAppBar(
            title = { Text("Trivia Challenge") },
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

        Spacer(modifier = Modifier.height(8.dp))

        // Progress and score
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Question counter
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PremiumColors.cardBackground.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = "Question ${playingState.currentQuestionIndex + 1}/${playingState.totalQuestions}",
                    color = PremiumColors.textPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Score
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PremiumColors.accent1.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = "Score: ${playingState.score}",
                    color = Color.Black,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Timer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // Timer background
            LinearProgressIndicator(
                progress = 1f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = PremiumColors.cardBackground,
                trackColor = PremiumColors.cardBackground
            )

            // Timer progress
            LinearProgressIndicator(
                progress = animatedProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = when {
                    playingState.timeLeft > 10 -> PremiumColors.accent1 // Teal
                    playingState.timeLeft > 5 -> PremiumColors.accent2 // Amber
                    else -> PremiumColors.endRide // Red
                },
                trackColor = Color.Transparent
            )

            // Time left text
            Text(
                text = "${playingState.timeLeft}s",
                color = PremiumColors.textPrimary,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-1).dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Question card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = PremiumColors.cardBackground
            ),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 6.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Category badge
                Surface(
                    color = PremiumColors.games.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = currentQuestion.category,
                        style = MaterialTheme.typography.labelLarge,
                        color = PremiumColors.games,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Question text
                Text(
                    text = currentQuestion.question,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PremiumColors.textPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Answer options
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            currentQuestion.options.forEachIndexed { index, option ->
                val isSelected = playingState.selectedAnswer == index
                val isCorrect = index == currentQuestion.correctAnswerIndex
                val showCorrect = playingState.isAnswerRevealed && isCorrect
                val showIncorrect = playingState.isAnswerRevealed && isSelected && !isCorrect

                val backgroundColor = when {
                    showCorrect -> PremiumColors.accent1 // Correct answer
                    showIncorrect -> PremiumColors.endRide // Incorrect answer
                    isSelected -> PremiumColors.games // Selected but not revealed
                    else -> PremiumColors.surfaceVariant // Default
                }

                val textColor = if (showIncorrect) Color.White else PremiumColors.textPrimary

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            enabled = !playingState.isAnswerRevealed,
                            onClick = { onAnswerSelected(index) }
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = backgroundColor
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isSelected || showCorrect || showIncorrect) 8.dp else 2.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Option letter (A, B, C, D)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    color = if (showCorrect || showIncorrect) Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ('A' + index).toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (showCorrect || showIncorrect) Color.White else PremiumColors.textPrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Option text
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )

                        // Correct/incorrect icon
                        if (showCorrect) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Correct",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        } else if (showIncorrect) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Incorrect",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameOverScreen(
    gameOverState: TriviaUiState.GameOver,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit
) {
    // Animation for score
    var displayedScore by remember { mutableStateOf(0) }
    val targetScore = gameOverState.finalScore

    LaunchedEffect(targetScore) {
        val animationDuration = 1500 // ms
        val stepDuration = 50 // ms
        val totalSteps = animationDuration / stepDuration
        val scoreStep = targetScore.toFloat() / totalSteps

        for (i in 0..totalSteps) {
            val currentScore = (scoreStep * i).toInt()
            displayedScore = currentScore.coerceAtMost(targetScore)
            delay(stepDuration.toLong())
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Confetti animation for high scores
        if (gameOverState.finalScore > 50) {
            // Confetti would go here if we had a confetti animation library
        }

        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Trophy icon for visual appeal
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = PremiumColors.accent2, // Gold color
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Game Over!",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = PremiumColors.textPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Animated score display
            Text(
                text = "Your Score",
                style = MaterialTheme.typography.titleLarge,
                color = PremiumColors.textSecondary
            )

            Text(
                text = "$displayedScore",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = PremiumColors.accent1
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Performance message based on score
            val performanceMessage = when {
                gameOverState.finalScore >= 80 -> "Excellent! You're a trivia master!"
                gameOverState.finalScore >= 50 -> "Great job! You know your stuff!"
                gameOverState.finalScore >= 30 -> "Good effort! Keep practicing!"
                else -> "Nice try! You'll do better next time!"
            }

            Text(
                text = performanceMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = PremiumColors.textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Play again button
            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PremiumColors.games
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .height(56.dp)
                    .fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Play Again",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Back to menu button
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PremiumColors.cardBackground
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .height(56.dp)
                    .fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = PremiumColors.textPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Back to Menu",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PremiumColors.textPrimary
                )
            }
        }
    }
}

// Renamed to avoid conflicts with other BottomNavBar functions
@Composable
fun BottomNavBarTrivia(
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
