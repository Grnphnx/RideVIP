package com.grnphnx.ridevip.api

import com.grnphnx.ridevip.models.LocalPlace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL

class PlacesService(private val apiKey: String) {

    // Define the categories we want to show
    private val desiredCategories = listOf(
        "restaurant", "cafe", "bar", "food",
        "park", "tourist_attraction", "museum",
        "amusement_park", "aquarium", "art_gallery",
        "movie_theater", "shopping_mall", "zoo"
    )

    suspend fun getNearbyPlaces(latitude: Double, longitude: Double, radius: Int = 1500): List<LocalPlace> = withContext(Dispatchers.IO) {
        val places = mutableListOf<LocalPlace>()

        // Make separate requests for each type of place we want
        for (category in listOf("restaurant", "tourist_attraction", "park")) {
            try {
                val url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=$latitude,$longitude&radius=$radius&type=$category&key=$apiKey"

                val json = JSONObject(URL(url).readText())
                val results = json.getJSONArray("results")

                for (i in 0 until minOf(5, results.length())) {
                    val place = results.getJSONObject(i)

                    val name = place.getString("name")
                    val vicinity = place.getString("vicinity")
                    val rating = if (place.has("rating")) place.getDouble("rating").toFloat() else 0f

                    val types = place.getJSONArray("types")
                    val placeCategory = getCategoryFromTypes(types)

                    val location = place.getJSONObject("geometry").getJSONObject("location")
                    val placeLat = location.getDouble("lat")
                    val placeLng = location.getDouble("lng")
                    val distance = calculateDistance(latitude, longitude, placeLat, placeLng)

                    val photoUrl = if (place.has("photos")) {
                        val photoReference = place.getJSONArray("photos").getJSONObject(0).getString("photo_reference")
                        "https://maps.googleapis.com/maps/api/place/photo?maxwidth=400&photoreference=$photoReference&key=$apiKey"
                    } else null

                    val isOpen = if (place.has("opening_hours")) {
                        place.getJSONObject("opening_hours").optBoolean("open_now")
                    } else null

                    places.add(LocalPlace(name, vicinity, rating, placeCategory, distance, photoUrl, isOpen))
                }
            } catch (e: Exception) {
                // Log error but continue with other categories
                e.printStackTrace()
            }
        }

        // Sort by distance and remove duplicates
        places.sortBy { it.distance }
        return@withContext places.distinctBy { it.name }
    }

    private fun getCategoryFromTypes(types: JSONArray): String {
        for (i in 0 until types.length()) {
            val type = types.getString(i)
            when (type) {
                "restaurant" -> return "Restaurant"
                "cafe" -> return "Cafe"
                "bar" -> return "Bar"
                "food" -> return "Food"
                "park" -> return "Park"
                "tourist_attraction" -> return "Tourist Attraction"
                "museum" -> return "Museum"
                "amusement_park" -> return "Amusement Park"
                "aquarium" -> return "Aquarium"
                "art_gallery" -> return "Art Gallery"
                "movie_theater" -> return "Movie Theater"
                "shopping_mall" -> return "Shopping Mall"
                "zoo" -> return "Zoo"
            }
        }
        return "Place of Interest"
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371 // Radius of the earth in km
        val dLat = deg2rad(lat2 - lat1)
        val dLon = deg2rad(lon2 - lon1)
        val a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(deg2rad(lat1)) * Math.cos(deg2rad(lat2)) *
                Math.sin(dLon/2) * Math.sin(dLon/2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a))
        return r * c // Distance in km
    }

    private fun deg2rad(deg: Double): Double {
        return deg * (Math.PI/180)
    }
}
