package com.grnphnx.ridevip

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TriviaRepository(private val context: Context) {
    // Database access
    private val triviaDao = TriviaDatabase.getDatabase(context).triviaDao()

    // API service
    private val apiService = TriviaApiService.create()

    // Get questions from API
    suspend fun getQuestionsFromApi(
        amount: Int = 10,
        difficulty: String = "medium",
        type: String = "multiple",
        category: String? = null
    ): Result<List<TriviaQuestion>> = withContext(Dispatchers.IO) {
        try {
            // Convert category string to ID if provided
            val categoryId = if (category != null) {
                TriviaApiService.CATEGORY_MAP[category]
            } else null

            val response = apiService.getQuestions(amount, difficulty, type, categoryId)
            val questions = response.results.map { it.toDomainModel() }
            Result.success(questions)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get questions from local database
    suspend fun getQuestionsFromDatabase(limit: Int = 10): List<TriviaQuestion> = withContext(Dispatchers.IO) {
        triviaDao.getRandomQuestions(limit).map { it.toDomainModel() }
    }

    // Save questions to database
    suspend fun saveQuestions(questions: List<TriviaQuestion>) = withContext(Dispatchers.IO) {
        val entities = questions.map { it.toEntity("api") }
        triviaDao.insertAll(entities)
    }

    // Get a single question by ID
    suspend fun getQuestionById(id: Int): TriviaQuestion? = withContext(Dispatchers.IO) {
        val entity = triviaDao.getQuestionById(id)
        entity?.toDomainModel()
    }

    // Delete all questions
    suspend fun deleteAllQuestions() = withContext(Dispatchers.IO) {
        triviaDao.deleteAll()
    }

    // Get available categories
    suspend fun getAvailableCategories(): List<String> = withContext(Dispatchers.IO) {
        // First try to get categories from database
        val dbCategories = triviaDao.getCategories()

        if (dbCategories.isNotEmpty()) {
            return@withContext dbCategories
        }

        // If no categories in database, return default list
        return@withContext TriviaApiService.CATEGORY_MAP.keys.toList()
    }
}
