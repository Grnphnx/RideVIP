package com.grnphnx.ridevip.models

import com.google.gson.annotations.SerializedName

data class UberAuthResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String,
    @SerializedName("expires_in") val expiresIn: Int,
    @SerializedName("scope") val scope: String
)

data class UberTripStatus(
    @SerializedName("status") val status: String,
    @SerializedName("pickup") val pickup: UberLocation,
    @SerializedName("destination") val destination: UberLocation,
    @SerializedName("rider") val rider: UberRider,
    @SerializedName("driver") val driver: UberDriver,
    @SerializedName("vehicle") val vehicle: UberVehicle,
    @SerializedName("surge_multiplier") val surgeMultiplier: Float?,
    @SerializedName("duration") val duration: Int, // in seconds
    @SerializedName("distance") val distance: Double, // in miles
    @SerializedName("eta") val eta: Int // in seconds
)

data class UberLocation(
    @SerializedName("address") val address: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)

data class UberRider(
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String?,
    @SerializedName("rating") val rating: Float?
) {
    val name: String
        get() = if (lastName != null) "$firstName $lastName" else firstName
}

data class UberDriver(
    @SerializedName("first_name") val firstName: String,
    @SerializedName("rating") val rating: Float,
    @SerializedName("phone_number") val phoneNumber: String,
    @SerializedName("picture_url") val pictureUrl: String?
) {
    val name: String
        get() = firstName
}

data class UberVehicle(
    @SerializedName("make") val make: String,
    @SerializedName("model") val model: String,
    @SerializedName("license_plate") val licensePlate: String,
    @SerializedName("color") val color: String
)


// Add this to models/UberModels.kt or create a new file
object UberTripSimulator {
    fun generateSampleTrip(): UberTripStatus {
        return UberTripStatus(
            status = "in_progress",
            pickup = UberLocation(
                address = "123 Main St, New York, NY",
                latitude = 40.7128,
                longitude = -74.0060
            ),
            destination = UberLocation(
                address = "Times Square, New York, NY",
                latitude = 40.7580,
                longitude = -73.9855
            ),
            rider = UberRider(
                firstName = "Alex",
                lastName = "Smith",
                rating = 4.9f
            ),
            driver = UberDriver(
                firstName = "Michael",
                phoneNumber = "+1 555-123-4567",
                rating = 4.8f,
                pictureUrl = null
            ),
            vehicle = UberVehicle(
                make = "Toyota",
                model = "Camry",
                licensePlate = "ABC123",
                color = "Black"
            ),
            surgeMultiplier = 1.0f,
            duration = 1200, // 20 minutes
            distance = 4.5, // 4.5 miles
            eta = 720 // 12 minutes
        )
    }
}
