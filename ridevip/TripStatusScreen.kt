package com.grnphnx.ridevip

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.grnphnx.ridevip.models.UberTripStatus
import com.grnphnx.ridevip.repository.UberRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min
import android.content.Intent
import android.net.Uri


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripStatusScreen(
    onBack: () -> Unit,
    onNavigateToDriverLogin: () -> Unit // Add this parameter
) {
    val context = LocalContext.current
    val repository = remember { UberRepository(context) }
    val coroutineScope = rememberCoroutineScope()

    var tripStatus by remember { mutableStateOf<UberTripStatus?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf(0f) }
    var remainingTime by remember { mutableStateOf("") }
    var isAuthenticated by remember { mutableStateOf(false) }

    // Check if driver is authenticated
    LaunchedEffect(key1 = true) {
        isAuthenticated = repository.isDriverAuthenticated()

        if (isAuthenticated) {
            loadTripData(coroutineScope, repository) { trip, error ->
                tripStatus = trip
                errorMessage = error
                isLoading = false

                if (trip != null) {
                    // Calculate initial progress
                    val totalTime = trip.duration.toFloat()
                    val elapsed = totalTime - trip.eta.toFloat()
                    progress = (elapsed / totalTime).coerceIn(0f, 1f)
                    remainingTime = repository.formatDuration(trip.eta)

                    // Start progress animation
                    startProgressAnimation(coroutineScope) { newProgress, newRemainingTime ->
                        progress = newProgress
                        remainingTime = newRemainingTime
                    }
                }
            }
        } else {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }

            Text(
                text = "Trip Status",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 8.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Refresh button
            IconButton(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    loadTripData(coroutineScope, repository) { trip, error ->
                        tripStatus = trip
                        errorMessage = error
                        isLoading = false
                    }
                }
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Content
        if (!isAuthenticated) {
            // Show authentication required message
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Driver Authentication Required",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Please connect your Uber Driver account to show trip status information to passengers.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = onNavigateToDriverLogin, // Use the navigation callback
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Connect Uber Driver Account")
                    }
                }
            }
        } else if (isLoading) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (errorMessage != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            loadTripData(coroutineScope, repository) { trip, error ->
                                tripStatus = trip
                                errorMessage = error
                                isLoading = false
                            }
                        }
                    ) {
                        Text("Retry")
                    }
                }
            }
        } else if (tripStatus != null) {
            val trip = tripStatus!!

            // Trip progress card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Rider name and greeting
                    Text(
                        text = "Hello, ${trip.rider.name}!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Your trip is in progress",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Progress indicator
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // ETA
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "On the way",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = "Arriving in $remainingTime",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Trip details
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TripDetailItem(
                            icon = Icons.Default.AccessTime,
                            value = repository.formatDuration(trip.duration),
                            label = "Duration"
                        )

                        TripDetailItem(
                            icon = Icons.Default.Straighten,
                            value = repository.formatDistance(trip.distance),
                            label = "Distance"
                        )


                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Route visualization
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Your Route",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simple route visualization
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Start point - just a green circle
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color.Green)
                        )

                        // Route line with extracted colors
                        val outlineColor = MaterialTheme.colorScheme.outline
                        val primaryColor = MaterialTheme.colorScheme.primary

                        Canvas(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                        ) {
                            drawLine(
                                color = outlineColor,
                                start = Offset(0f, size.height / 2),
                                end = Offset(size.width, size.height / 2),
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            // Draw progress on the line
                            drawLine(
                                color = primaryColor,
                                start = Offset(0f, size.height / 2),
                                end = Offset(size.width * progress, size.height / 2),
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        // End point - just a red circle
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color.Red)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Addresses
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Pickup address
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Pickup",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = trip.pickup.address,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Destination address
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Destination",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = trip.destination.address,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Driver and vehicle info
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Driver & Vehicle",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Driver avatar
                        DriverAvatar()

                        Spacer(modifier = Modifier.width(16.dp))

                        // Driver info
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = trip.driver.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = Color(0xFFFFC107) // Amber
                                )

                                Text(
                                    text = trip.driver.rating.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Divider()

                    Spacer(modifier = Modifier.height(16.dp))

                    // Vehicle info
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Vehicle icon
                        VehicleIcon()

                        Spacer(modifier = Modifier.width(16.dp))

                        // Vehicle info
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${trip.vehicle.color} ${trip.vehicle.make} ${trip.vehicle.model}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "License: ${trip.vehicle.licensePlate}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DriverAvatar() {
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(surfaceVariantColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(32.dp),
            tint = onSurfaceVariantColor
        )
    }
}

@Composable
fun VehicleIcon() {
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(surfaceVariantColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.DirectionsCar,
            contentDescription = null,
            modifier = Modifier.size(32.dp),
            tint = onSurfaceVariantColor
        )
    }
}

@Composable
fun TripDetailItem(icon: ImageVector, value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private fun loadTripData(
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    repository: UberRepository,
    onResult: (UberTripStatus?, String?) -> Unit
) {
    coroutineScope.launch {
        try {
            val result = repository.getCurrentTrip()
            if (result.isSuccess) {
                onResult(result.getOrNull(), null)
            } else {
                onResult(null, "Failed to load trip data: ${result.exceptionOrNull()?.message}")
            }
        } catch (e: Exception) {
            onResult(null, "Error: ${e.message}")
        }
    }
}

private fun startProgressAnimation(
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    onUpdate: (Float, String) -> Unit
) {
    coroutineScope.launch {
        // Simulate progress updates
        val startProgress = 0.1f
        val endProgress = 1.0f
        val duration = 300000L // 5 minutes in milliseconds
        val startTime = System.currentTimeMillis()

        while (true) {
            val elapsedTime = System.currentTimeMillis() - startTime
            val newProgress = startProgress + (endProgress - startProgress) * (elapsedTime.toFloat() / duration)
            val clampedProgress = min(newProgress, 1.0f)

            // Calculate remaining time in seconds
            val remainingTimeSeconds = ((1.0f - clampedProgress) * duration / 1000).toInt()
            val remainingTimeFormatted = if (remainingTimeSeconds > 60) {
                val minutes = remainingTimeSeconds / 60
                "$minutes min"
            } else {
                "$remainingTimeSeconds sec"
            }

            onUpdate(clampedProgress, remainingTimeFormatted)

            if (clampedProgress >= 1.0f) break
            delay(1000) // Update every second
        }
    }
}
