package com.grnphnx.ridevip.models

data class WeatherData(
    val temperature: Double,
    val feelsLike: Double,
    val description: String,
    val iconUrl: String,
    val humidity: Int,
    val windSpeed: Double,
    val cityName: String,
    val forecast: List<ForecastItem>
)

data class ForecastItem(
    val time: Long,
    val temperature: Double,
    val description: String,
    val iconUrl: String
)

data class LocalPlace(
    val name: String,
    val address: String,
    val rating: Float,
    val category: String,
    val distance: Double,
    val photoUrl: String?,
    val isOpen: Boolean?
)
