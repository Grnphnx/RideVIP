package com.grnphnx.ridevip

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface TriviaApiService {
    @GET("api.php")
    suspend fun getQuestions(
        @Query("amount") amount: Int,
        @Query("difficulty") difficulty: String,
        @Query("type") type: String,
        @Query("category") category: Int? = null
    ): TriviaApiResponse

    companion object {
        private const val BASE_URL = "https://opentdb.com/"

        // Category IDs from Open Trivia DB
        val CATEGORY_MAP = mapOf(
            "General Knowledge" to 9,
            "Entertainment" to 11, // Entertainment: Film
            "Science" to 17, // Science & Nature
            "Sports" to 21,
            "History" to 23,
            "Geography" to 22,
            "Art & Literature" to 10, // Books
            "Technology" to 18 // Science: Computers
        )

        fun create(): TriviaApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TriviaApiService::class.java)
        }
    }
}
