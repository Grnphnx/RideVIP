package com.grnphnx.ridevip.api

import com.grnphnx.ridevip.models.ForecastItem
import com.grnphnx.ridevip.models.WeatherData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.util.*

class WeatherService(private val apiKey: String) {

    suspend fun getWeatherData(latitude: Double, longitude: Double): WeatherData = withContext(Dispatchers.IO) {
        val url = "https://api.openweathermap.org/data/2.5/weather?lat=$latitude&lon=$longitude&units=imperial&appid=$apiKey"
        val forecastUrl = "https://api.openweathermap.org/data/2.5/forecast?lat=$latitude&lon=$longitude&units=imperial&appid=$apiKey"

        val weatherJson = JSONObject(URL(url).readText())
        val forecastJson = JSONObject(URL(forecastUrl).readText())

        val main = weatherJson.getJSONObject("main")
        val weather = weatherJson.getJSONArray("weather").getJSONObject(0)
        val wind = weatherJson.getJSONObject("wind")
        val cityName = weatherJson.getString("name")

        val temperature = main.getDouble("temp")
        val feelsLike = main.getDouble("feels_like")
        val description = weather.getString("description").capitalize(Locale.ROOT)
        val iconCode = weather.getString("icon")
        val iconUrl = "https://openweathermap.org/img/wn/$iconCode@2x.png"
        val humidity = main.getInt("humidity")
        val windSpeed = wind.getDouble("speed")

        // Parse forecast data
        val forecastList = forecastJson.getJSONArray("list")
        val forecast = mutableListOf<ForecastItem>()

        // Get forecast for next 24 hours (8 items, 3 hours apart)
        for (i in 0 until minOf(8, forecastList.length())) {
            val item = forecastList.getJSONObject(i)
            val itemMain = item.getJSONObject("main")
            val itemWeather = item.getJSONArray("weather").getJSONObject(0)

            val itemTime = item.getLong("dt") * 1000 // Convert to milliseconds
            val itemTemp = itemMain.getDouble("temp")
            val itemDesc = itemWeather.getString("description").capitalize(Locale.ROOT)
            val itemIconCode = itemWeather.getString("icon")
            val itemIconUrl = "https://openweathermap.org/img/wn/$itemIconCode@2x.png"

            forecast.add(ForecastItem(itemTime, itemTemp, itemDesc, itemIconUrl))
        }

        WeatherData(temperature, feelsLike, description, iconUrl, humidity, windSpeed, cityName, forecast)
    }
}
