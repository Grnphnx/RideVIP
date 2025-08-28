package com.grnphnx.ridevip.api

import com.grnphnx.ridevip.models.UberAuthResponse
import com.grnphnx.ridevip.models.UberTripStatus
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface UberApiService {
    @FormUrlEncoded
    @POST("oauth/v2/token")
    suspend fun getAccessToken(
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String,
        @Field("grant_type") grantType: String = "client_credentials",
        @Field("scope") scope: String = "partner.trips"
    ): Response<UberAuthResponse>

    @FormUrlEncoded
    @POST("oauth/v2/token")
    suspend fun getDriverToken(
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String,
        @Field("grant_type") grantType: String = "authorization_code",
        @Field("code") code: String,
        @Field("redirect_uri") redirectUri: String
    ): Response<UberAuthResponse>

    @GET("api/v1/partners/me")
    suspend fun getDriverProfile(
        @Header("Authorization") authToken: String
    ): Response<Map<String, Any>>

    @GET("api/v1/partners/trips/current")
    suspend fun getCurrentTrip(
        @Header("Authorization") authToken: String
    ): Response<UberTripStatus>

    companion object {
        // Use the correct base URL as per documentation
        private const val BASE_URL = "https://api.uber.com/"

        fun create(): UberApiService {
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(logger)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(UberApiService::class.java)
        }
    }
}
