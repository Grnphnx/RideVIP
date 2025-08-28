package com.grnphnx.ridevip

import android.text.Html
import android.os.Build
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

// Function to decode HTML entities
fun String.decodeHtml(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        Html.fromHtml(this, Html.FROM_HTML_MODE_LEGACY).toString()
    } else {
        @Suppress("DEPRECATION")
        Html.fromHtml(this).toString()
    }
}

// API response models
data class TriviaApiResponse(
    @SerializedName("response_code") val responseCode: Int,
    @SerializedName("results") val results: List<TriviaApiQuestion>
)

data class TriviaApiQuestion(
    @SerializedName("category") val category: String,
    @SerializedName("type") val type: String,
    @SerializedName("difficulty") val difficulty: String,
    @SerializedName("question") val question: String,
    @SerializedName("correct_answer") val correctAnswer: String,
    @SerializedName("incorrect_answers") val incorrectAnswers: List<String>
)

// Database entity
@Entity(tableName = "trivia_questions")
data class TriviaQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val question: String,
    val options: String, // Stored as a delimited string
    val correctAnswerIndex: Int,
    val category: String,
    val difficulty: String,
    val source: String // "local" or "api"
)

// Domain model (used in UI)
data class TriviaQuestion(
    val id: Int = 0,
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val category: String,
    val difficulty: String = "medium"
)

// Mapping functions
fun TriviaQuestionEntity.toDomainModel(): TriviaQuestion {
    return TriviaQuestion(
        id = id,
        question = question,
        options = options.split("|||"),
        correctAnswerIndex = correctAnswerIndex,
        category = category,
        difficulty = difficulty
    )
}

fun TriviaQuestion.toEntity(source: String = "local"): TriviaQuestionEntity {
    return TriviaQuestionEntity(
        id = id,
        question = question,
        options = options.joinToString("|||"),
        correctAnswerIndex = correctAnswerIndex,
        category = category,
        difficulty = difficulty,
        source = source
    )
}

fun TriviaApiQuestion.toDomainModel(): TriviaQuestion {
    val allOptions = incorrectAnswers.map { it.decodeHtml() }.toMutableList()
    val correctIndex = (0..incorrectAnswers.size).random()
    allOptions.add(correctIndex, correctAnswer.decodeHtml())

    return TriviaQuestion(
        question = question.decodeHtml(),
        options = allOptions,
        correctAnswerIndex = correctIndex,
        category = category,
        difficulty = difficulty
    )
}
