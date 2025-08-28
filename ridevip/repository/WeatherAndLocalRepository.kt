package com.grnphnx.ridevip.repository

import android.content.Context
import android.location.Location
import android.location.LocationManager
import com.grnphnx.ridevip.api.PlacesService
import com.grnphnx.ridevip.api.WeatherService
import com.grnphnx.ridevip.models.LocalPlace
import com.grnphnx.ridevip.models.WeatherData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherAndLocalRepository(
    private val context: Context,
    private val weatherApiKey: String,
    private val placesApiKey: String
) {
    private val weatherService = WeatherService(weatherApiKey)
    private val placesService = PlacesService(placesApiKey)

    suspend fun getWeatherData(): Result<WeatherData> = withContext(Dispatchers.IO) {
        try {
            val location = getLastKnownLocation()
            if (location != null) {
                val weatherData = weatherService.getWeatherData(location.latitude, location.longitude)
                Result.success(weatherData)
            } else {
                // Use a default location (New York City) if we can't get the current location
                val weatherData = weatherService.getWeatherData(40.7128, -74.0060)
                Result.success(weatherData)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun hasPlacesApiKey(): Boolean {
        return placesApiKey.isNotEmpty()
    }

    suspend fun getNearbyPlaces(): Result<List<LocalPlace>> = withContext(Dispatchers.IO) {
        try {
            val location = getLastKnownLocation()
            if (location != null) {
                val places = placesService.getNearbyPlaces(location.latitude, location.longitude)
                Result.success(places)
            } else {
                // Use a default location (New York City) if we can't get the current location
                val places = placesService.getNearbyPlaces(40.7128, -74.0060)
                Result.success(places)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getLastKnownLocation(): Location? {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

        try {
            val providers = locationManager.getProviders(true)
            var bestLocation: Location? = null

            for (provider in providers) {
                val location = locationManager.getLastKnownLocation(provider) ?: continue

                if (bestLocation == null || location.accuracy < bestLocation.accuracy) {
                    bestLocation = location
                }
            }

            return bestLocation
        } catch (e: SecurityException) {
            // Handle permission issues
            return null
        }
    }
}
