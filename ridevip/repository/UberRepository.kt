package com.grnphnx.ridevip.repository

import android.content.Context
import android.content.SharedPreferences
import com.grnphnx.ridevip.api.UberApiService
import com.grnphnx.ridevip.models.UberTripSimulator
import com.grnphnx.ridevip.models.UberTripStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UberRepository(private val context: Context) {
    private val apiService = UberApiService.create()
    private val prefs: SharedPreferences = context.getSharedPreferences("uber_prefs", Context.MODE_PRIVATE)

    // Your actual Uber API credentials
    private val clientId = "7sa7vK9R_AQ0dVdXRUgv6s9weLaWdQZI"
    private val clientSecret = "AWnTWFR5iZRl_UWzxVgoGlnXeEelrjgfqg2fWle9"

    private var accessToken: String? = null
    private var tokenExpiry: Long = 0

    suspend fun getCurrentTrip(): Result<UberTripStatus> = withContext(Dispatchers.IO) {
        try {
            // For development/testing, use simulated data
            val useSimulatedData = false // Change to false when ready to use real API

            if (useSimulatedData) {
                return@withContext Result.success(UberTripSimulator.generateSampleTrip())
            }

            // Ensure we have a valid token
            if (!isTokenValid()) {
                val tokenResult = refreshAccessToken()
                if (tokenResult.isFailure) {
                    return@withContext Result.failure(tokenResult.exceptionOrNull() ?: Exception("Failed to get access token"))
                }
            }

            // Get current trip
            val response = apiService.getCurrentTrip("Bearer $accessToken")
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to get trip: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun refreshAccessToken(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAccessToken(
                clientId = clientId,
                clientSecret = clientSecret
            )

            if (response.isSuccessful && response.body() != null) {
                val authResponse = response.body()!!
                accessToken = authResponse.accessToken
                tokenExpiry = System.currentTimeMillis() + (authResponse.expiresIn * 1000)

                // Save to preferences
                prefs.edit()
                    .putString("access_token", accessToken)
                    .putLong("token_expiry", tokenExpiry)
                    .apply()

                Result.success(accessToken!!)
            } else {
                Result.failure(Exception("Failed to get access token: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Add this method to UberRepository.kt
    fun isDriverAuthenticated(): Boolean {
        if (accessToken == null) {
            accessToken = prefs.getString("access_token", null)
            tokenExpiry = prefs.getLong("token_expiry", 0)
        }

        return accessToken != null && System.currentTimeMillis() < tokenExpiry
    }




    suspend fun authenticateDriver(authCode: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getDriverToken(
                clientId = clientId,
                clientSecret = clientSecret,
                grantType = "authorization_code",
                code = authCode,
                redirectUri = "com.grnphnx.ridevip://auth"
            )

            if (response.isSuccessful && response.body() != null) {
                val authResponse = response.body()!!
                val token = authResponse.accessToken
                val expiry = System.currentTimeMillis() + (authResponse.expiresIn * 1000)

                // Save to preferences
                prefs.edit()
                    .putString("access_token", token)
                    .putLong("token_expiry", expiry)
                    .apply()

                // Update the class properties
                accessToken = token
                tokenExpiry = expiry

                // Test the token by getting the driver profile
                val profileResponse = apiService.getDriverProfile("Bearer $token")
                if (profileResponse.isSuccessful) {

                }

                Result.success(token)
            } else {
                Result.failure(Exception("Failed to authenticate driver: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    private fun isTokenValid(): Boolean {
        if (accessToken == null) {
            accessToken = prefs.getString("access_token", null)
            tokenExpiry = prefs.getLong("token_expiry", 0)
        }

        return accessToken != null && System.currentTimeMillis() < tokenExpiry
    }

    // Helper function to format seconds into a readable duration
    fun formatDuration(seconds: Int): String {
        val minutes = seconds / 60
        return if (minutes < 60) {
            "$minutes min"
        } else {
            val hours = minutes / 60
            val remainingMinutes = minutes % 60
            "$hours h $remainingMinutes min"
        }
    }

    // Helper function to format distance
    fun formatDistance(miles: Double): String {
        return String.format("%.1f mi", miles)
    }
}
