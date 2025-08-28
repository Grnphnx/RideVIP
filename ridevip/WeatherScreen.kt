package com.grnphnx.ridevip

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.grnphnx.ridevip.models.ForecastItem
import com.grnphnx.ridevip.models.WeatherData
import com.grnphnx.ridevip.repository.WeatherAndLocalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import java.util.*

// Weather ViewModel
class WeatherViewModel(private val repository: WeatherAndLocalRepository) : ViewModel() {
    private val _weatherState = MutableStateFlow<WeatherState>(WeatherState.Loading)
    val weatherState: StateFlow<WeatherState> = _weatherState

    private val _forecastState = MutableStateFlow<ForecastState>(ForecastState.Loading)
    val forecastState: StateFlow<ForecastState> = _forecastState

    init {
        loadWeatherData()
    }

    fun loadWeatherData() {
        viewModelScope.launch {
            _weatherState.value = WeatherState.Loading
            _forecastState.value = ForecastState.Loading

            try {
                val result = repository.getWeatherData()
                result.onSuccess { weatherData ->
                    _weatherState.value = WeatherState.Success(
                        Weather(
                            temperature = weatherData.temperature.toInt(),
                            feelsLike = weatherData.feelsLike.toInt(),
                            condition = weatherData.description,
                            location = weatherData.cityName,
                            highTemp = (weatherData.temperature + 5).toInt(), // Placeholder
                            lowTemp = (weatherData.temperature - 5).toInt(), // Placeholder
                            humidity = weatherData.humidity,
                            windSpeed = weatherData.windSpeed,
                            pressure = 1013, // Placeholder
                            visibility = 10, // Placeholder
                            uvIndex = 5, // Placeholder
                            cloudCover = 30 // Placeholder
                        )
                    )

                    // Process forecast data
                    if (weatherData.forecast.isNotEmpty()) {
                        val hourlyForecasts = weatherData.forecast.map { forecastItem ->
                            val time = SimpleDateFormat("h a", Locale.getDefault()).format(Date(forecastItem.time))
                            HourlyForecast(
                                time = time,
                                temperature = forecastItem.temperature.toInt(),
                                condition = forecastItem.description
                            )
                        }

                        // Create daily forecasts (simplified)
                        val dailyForecasts = listOf(
                            DailyForecast("Today", "Partly Cloudy", 20, 75, 65),
                            DailyForecast("Tomorrow", "Sunny", 10, 80, 68),
                            DailyForecast("Wed", "Cloudy", 30, 72, 60),
                            DailyForecast("Thu", "Rain", 60, 68, 55),
                            DailyForecast("Fri", "Partly Cloudy", 20, 70, 58)
                        )

                        _forecastState.value = ForecastState.Success(
                            Forecast(
                                hourly = hourlyForecasts,
                                daily = dailyForecasts
                            )
                        )
                    } else {
                        _forecastState.value = ForecastState.Error("No forecast data available")
                    }
                }.onFailure { error ->
                    _weatherState.value = WeatherState.Error(error.message ?: "Unknown error")
                    _forecastState.value = ForecastState.Error(error.message ?: "Unknown error")
                }
            } catch (e: Exception) {
                _weatherState.value = WeatherState.Error(e.message ?: "Unknown error")
                _forecastState.value = ForecastState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

// Factory for creating WeatherViewModel with repository
class WeatherViewModelFactory(private val repository: WeatherAndLocalRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            return WeatherViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// Weather state classes
sealed class WeatherState {
    object Loading : WeatherState()
    data class Success(val weather: Weather) : WeatherState()
    data class Error(val message: String) : WeatherState()
}

sealed class ForecastState {
    object Loading : ForecastState()
    data class Success(val forecast: Forecast) : ForecastState()
    data class Error(val message: String) : ForecastState()
}

// Weather data classes
data class Weather(
    val temperature: Int,
    val feelsLike: Int,
    val condition: String,
    val location: String,
    val highTemp: Int,
    val lowTemp: Int,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Int,
    val visibility: Int,
    val uvIndex: Int,
    val cloudCover: Int
)

data class Forecast(
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>
)

data class HourlyForecast(
    val time: String,
    val temperature: Int,
    val condition: String
)

data class DailyForecast(
    val day: String,
    val condition: String,
    val precipChance: Int,
    val highTemp: Int,
    val lowTemp: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    // Create repository and viewmodel
    val context = LocalContext.current

    // Get API keys from BuildConfig (which reads from local.properties)
    val weatherApiKey = BuildConfig.WEATHER_API_KEY
    val placesApiKey = BuildConfig.PLACES_API_KEY

    // Check if we have location permissions
    val hasLocationPermission = remember {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    // State to track if we should request permissions
    var shouldRequestPermission by remember { mutableStateOf(!hasLocationPermission) }

    // Create repository
    val repository = remember {
        WeatherAndLocalRepository(
            context = context,
            weatherApiKey = weatherApiKey,
            placesApiKey = placesApiKey
        )
    }

    // Create viewModel
    val viewModel: WeatherViewModel = viewModel(
        factory = WeatherViewModelFactory(repository)
    )

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (locationGranted) {
            // Refresh weather data with location permission
            viewModel.loadWeatherData()
        } else {
            // Show a toast or some UI indicating that location permission is needed
            Toast.makeText(
                context,
                "Location permission is needed for accurate weather data",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Request permissions if needed
    LaunchedEffect(shouldRequestPermission) {
        if (shouldRequestPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
            shouldRequestPermission = false
        }
    }

    val weatherState by viewModel.weatherState.collectAsState()
    val forecastState by viewModel.forecastState.collectAsState()

    // State for bottom navigation - set to 2 since this is the Weather tab
    var selectedTabIndex by remember { mutableStateOf(2) }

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
                .background(PremiumColors.accent3.copy(alpha = animatedAlpha.value))
        )

        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomEnd)
                .offset(50.dp, 50.dp)
                .clip(CircleShape)
                .background(PremiumColors.accent1.copy(alpha = animatedAlpha.value))
        )

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Top app bar
            TopAppBar(
                title = { Text("Weather") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Add refresh button
                    IconButton(onClick = { viewModel.loadWeatherData() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = PremiumColors.textPrimary
                        )
                    }

                    // Add location permission button if needed
                    if (!hasLocationPermission) {
                        IconButton(onClick = { shouldRequestPermission = true }) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Enable Location",
                                tint = PremiumColors.accent2
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = PremiumColors.textPrimary,
                    navigationIconContentColor = PremiumColors.textPrimary
                )
            )

            // Weather content - wrap in a Box with weight to push bottom nav to bottom
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Existing weather content
                when (weatherState) {
                    is WeatherState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PremiumColors.accent1)
                        }
                    }
                    is WeatherState.Success -> {
                        val weather = (weatherState as WeatherState.Success).weather
                        WeatherContent(weather, forecastState)
                    }
                    is WeatherState.Error -> {
                        val error = (weatherState as WeatherState.Error).message
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = PremiumColors.textPrimary,
                                    modifier = Modifier.size(48.dp)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Error: $error",
                                    color = PremiumColors.textPrimary,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = { viewModel.loadWeatherData() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PremiumColors.accent1
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Try Again")
                                }

                                if (!hasLocationPermission) {
                                    Spacer(modifier = Modifier.height(16.dp))

                                    Button(
                                        onClick = { shouldRequestPermission = true },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = PremiumColors.accent2
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Enable Location")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom navigation bar
            BottomNavBarWeather(
                selectedIndex = selectedTabIndex,
                onItemSelected = { index ->
                    when (index) {
                        0 -> onNavigate("dashboard") // Navigate to dashboard
                        1 -> onNavigate("map") // Navigate to map
                        2 -> {} // Already on weather
                        3 -> onNavigate("driver") // Navigate to driver info
                    }
                },
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
fun WeatherContent(weather: Weather, forecastState: ForecastState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Current weather section
        item {
            CurrentWeatherCard(weather)
        }

        // Hourly forecast section
        item {
            Text(
                text = "Hourly Forecast",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PremiumColors.textPrimary,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            when (forecastState) {
                is ForecastState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PremiumColors.accent1)
                    }
                }
                is ForecastState.Success -> {
                    HourlyForecastSection(forecastState.forecast.hourly.take(24))
                }
                is ForecastState.Error -> {
                    Text(
                        text = "Error loading forecast: ${forecastState.message}",
                        color = PremiumColors.textPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        // Daily forecast section
        item {
            Text(
                text = "7-Day Forecast",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PremiumColors.textPrimary,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            when (forecastState) {
                is ForecastState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PremiumColors.accent1)
                    }
                }
                is ForecastState.Success -> {
                    DailyForecastSection(forecastState.forecast.daily)
                }
                is ForecastState.Error -> {
                    Text(
                        text = "Error loading forecast: ${forecastState.message}",
                        color = PremiumColors.textPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        // Weather details section
        item {
            Text(
                text = "Weather Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PremiumColors.textPrimary,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            WeatherDetailsCard(weather)
        }
    }
}

@Composable
fun CurrentWeatherCard(weather: Weather) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PremiumColors.cardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = weather.location,
                style = MaterialTheme.typography.titleMedium,
                color = PremiumColors.textPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Weather icon
                Icon(
                    imageVector = getWeatherIcon(weather.condition),
                    contentDescription = weather.condition,
                    tint = PremiumColors.accent1,
                    modifier = Modifier.size(80.dp)
                )

                // Temperature and condition
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${weather.temperature}°F",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = PremiumColors.textPrimary
                    )

                    Text(
                        text = weather.condition,
                        style = MaterialTheme.typography.bodyLarge,
                        color = PremiumColors.textSecondary
                    )

                    Text(
                        text = "Feels like ${weather.feelsLike}°F",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PremiumColors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // High and low temperatures
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WeatherDataItem(
                    icon = Icons.Default.KeyboardArrowUp,
                    label = "High",
                    value = "${weather.highTemp}°F"
                )

                WeatherDataItem(
                    icon = Icons.Default.KeyboardArrowDown,
                    label = "Low",
                    value = "${weather.lowTemp}°F"
                )
            }
        }
    }
}

@Composable
fun WeatherDataItem(
    icon: ImageVector,
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PremiumColors.textSecondary,
            modifier = Modifier.size(24.dp)
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = PremiumColors.textSecondary
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = PremiumColors.textPrimary
        )
    }
}

@Composable
fun HourlyForecastSection(hourlyForecast: List<HourlyForecast>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        items(hourlyForecast) { hourForecast ->
            HourlyForecastItem(hourForecast)
        }
    }
}

@Composable
fun HourlyForecastItem(hourForecast: HourlyForecast) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = PremiumColors.cardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .width(80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = hourForecast.time,
                style = MaterialTheme.typography.bodyMedium,
                color = PremiumColors.textSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Icon(
                imageVector = getWeatherIcon(hourForecast.condition),
                contentDescription = null,
                tint = PremiumColors.accent1,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${hourForecast.temperature}°F",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = PremiumColors.textPrimary
            )
        }
    }
}

@Composable
fun DailyForecastSection(dailyForecast: List<DailyForecast>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PremiumColors.cardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            dailyForecast.forEach { dayForecast ->
                DailyForecastItem(dayForecast)

                if (dayForecast != dailyForecast.last()) {
                    Divider(
                        color = PremiumColors.surfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyForecastItem(dayForecast: DailyForecast) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Day
        Text(
            text = dayForecast.day,
            style = MaterialTheme.typography.bodyLarge,
            color = PremiumColors.textPrimary,
            modifier = Modifier.width(100.dp)
        )

        // Weather icon
        Icon(
            imageVector = getWeatherIcon(dayForecast.condition),
            contentDescription = null,
            tint = PremiumColors.accent1,
            modifier = Modifier.size(24.dp)
        )

        // Precipitation chance
        Text(
            text = "${dayForecast.precipChance}%",
            style = MaterialTheme.typography.bodyMedium,
            color = PremiumColors.accent3,
            modifier = Modifier.width(50.dp),
            textAlign = TextAlign.Center
        )

        // Temperature range
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${dayForecast.lowTemp}°",
                style = MaterialTheme.typography.bodyMedium,
                color = PremiumColors.textSecondary
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Temperature bar
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF64B5F6), // Light blue
                                Color(0xFFF44336)  // Red
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "${dayForecast.highTemp}°",
                style = MaterialTheme.typography.bodyMedium,
                color = PremiumColors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun WeatherDetailsCard(weather: Weather) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PremiumColors.cardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Grid of weather details
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                WeatherDetailItem(
                    icon = Icons.Default.Air,
                    label = "Wind",
                    value = "${weather.windSpeed} mph",
                    modifier = Modifier.weight(1f)
                )

                WeatherDetailItem(
                    icon = Icons.Default.WaterDrop,
                    label = "Humidity",
                    value = "${weather.humidity}%",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                WeatherDetailItem(
                    icon = Icons.Default.Visibility,
                    label = "Visibility",
                    value = "${weather.visibility} mi",
                    modifier = Modifier.weight(1f)
                )

                WeatherDetailItem(
                    icon = Icons.Default.Compress,
                    label = "Pressure",
                    value = "${weather.pressure} hPa",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                WeatherDetailItem(
                    icon = Icons.Default.WbSunny,
                    label = "UV Index",
                    value = "${weather.uvIndex}",
                    modifier = Modifier.weight(1f)
                )

                WeatherDetailItem(
                    icon = Icons.Default.Cloud,
                    label = "Cloud Cover",
                    value = "${weather.cloudCover}%",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun WeatherDetailItem(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PremiumColors.accent1,
            modifier = Modifier.size(28.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = PremiumColors.textSecondary
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = PremiumColors.textPrimary
        )
    }
}

@Composable
fun getWeatherIcon(condition: String): ImageVector {
    return when (condition.lowercase()) {
        "clear", "sunny" -> Icons.Default.WbSunny
        "partly cloudy" -> Icons.Default.FilterDrama
        "cloudy" -> Icons.Default.Cloud
        "overcast" -> Icons.Default.Cloud
        "mist", "fog" -> Icons.Default.Cloud
        "rain", "light rain", "drizzle" -> Icons.Default.Grain
        "heavy rain" -> Icons.Default.Opacity
        "snow", "light snow" -> Icons.Default.AcUnit
        "heavy snow" -> Icons.Default.AcUnit
        "sleet" -> Icons.Default.AcUnit
        "thunderstorm" -> Icons.Default.FlashOn
        else -> Icons.Default.WbSunny
    }
}

// Renamed to avoid conflicts with other BottomNavBar functions
@Composable
fun BottomNavBarWeather(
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
