package com.grnphnx.ridevip

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TriviaDao {
    @Query("SELECT * FROM trivia_questions WHERE id = :id")
    suspend fun getQuestionById(id: Int): TriviaQuestionEntity?

    @Query("SELECT * FROM trivia_questions ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomQuestions(limit: Int): List<TriviaQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<TriviaQuestionEntity>)

    @Query("DELETE FROM trivia_questions")
    suspend fun deleteAll()

    @Query("SELECT DISTINCT category FROM trivia_questions")
    suspend fun getCategories(): List<String>

    @Query("SELECT * FROM trivia_questions WHERE category LIKE '%' || :category || '%' ORDER BY RANDOM() LIMIT :limit")
    suspend fun getQuestionsByCategory(category: String, limit: Int): List<TriviaQuestionEntity>
}
