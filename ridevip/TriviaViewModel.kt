package com.grnphnx.ridevip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider

class TriviaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TriviaRepository(application)

    private val _uiState = MutableStateFlow<TriviaUiState>(TriviaUiState.Loading)
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    private var questions: List<TriviaQuestion> = emptyList()
    private var currentQuestionIndex = 0
    private var score = 0
    private var timer: kotlinx.coroutines.Job? = null
    private var selectedCategory: String? = null

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = TriviaUiState.Loading

            try {
                // Get available categories
                val categories = listOf(
                    "General Knowledge",
                    "Entertainment",
                    "Science",
                    "Sports",
                    "History",
                    "Geography",
                    "Art & Literature",
                    "Technology"
                )

                _uiState.value = TriviaUiState.CategorySelection(categories)
            } catch (e: Exception) {
                _uiState.value = TriviaUiState.Error("Failed to load categories: ${e.message}")
            }
        }
    }

    fun selectCategory(category: String) {
        selectedCategory = if (category == "Random") null else category
        loadQuestions()
    }

    fun loadQuestions() {
        viewModelScope.launch {
            _uiState.value = TriviaUiState.Loading

            try {
                // Try to get questions from API
                val apiResult = repository.getQuestionsFromApi()

                if (apiResult.isSuccess) {
                    questions = apiResult.getOrNull() ?: emptyList()

                    // Filter by category if selected
                    if (selectedCategory != null) {
                        questions = questions.filter {
                            it.category.contains(selectedCategory!!, ignoreCase = true)
                        }
                    }

                    // Save questions to database for offline use
                    if (questions.isNotEmpty()) {
                        repository.saveQuestions(questions)
                    }
                } else {
                    // If API fails, try to get questions from database
                    questions = repository.getQuestionsFromDatabase()

                    // Filter by category if selected
                    if (selectedCategory != null) {
                        questions = questions.filter {
                            it.category.contains(selectedCategory!!, ignoreCase = true)
                        }
                    }
                }

                if (questions.isNotEmpty()) {
                    startNewGame()
                } else {
                    _uiState.value = TriviaUiState.Error("No questions available for the selected category. Please try another category or check your internet connection.")
                }
            } catch (e: Exception) {
                _uiState.value = TriviaUiState.Error("Failed to load questions: ${e.message}")
            }
        }
    }

    fun startNewGame() {
        currentQuestionIndex = 0
        score = 0

        if (questions.isNotEmpty()) {
            showCurrentQuestion()
        } else {
            loadQuestions()
        }
    }

    fun selectAnswer(answerIndex: Int) {
        val currentState = _uiState.value as? TriviaUiState.Playing ?: return

        // Stop the timer
        timer?.cancel()

        // Update state to show selected answer
        _uiState.value = currentState.copy(
            selectedAnswer = answerIndex,
            isAnswerRevealed = true
        )

        // Check if answer is correct
        if (answerIndex == currentState.currentQuestion.correctAnswerIndex) {
            score += 10
        }

        // Move to next question after delay
        viewModelScope.launch {
            delay(2000) // 2 second delay to show correct/incorrect

            if (currentQuestionIndex < questions.size - 1) {
                currentQuestionIndex++
                showCurrentQuestion()
            } else {
                _uiState.value = TriviaUiState.GameOver(finalScore = score)
            }
        }
    }

    private fun showCurrentQuestion() {
        val currentQuestion = questions[currentQuestionIndex]

        _uiState.value = TriviaUiState.Playing(
            currentQuestion = currentQuestion,
            currentQuestionIndex = currentQuestionIndex,
            totalQuestions = questions.size,
            score = score,
            selectedAnswer = null,
            isAnswerRevealed = false,
            timeLeft = 15
        )

        // Start timer
        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()

        timer = viewModelScope.launch {
            val maxTime = 15
            var timeLeft = maxTime

            while (timeLeft > 0) {
                delay(1000)
                timeLeft--

                val currentState = _uiState.value as? TriviaUiState.Playing ?: return@launch

                if (!currentState.isAnswerRevealed) {
                    _uiState.value = currentState.copy(timeLeft = timeLeft)
                }
            }

            // Time's up - reveal answer and move to next question
            val currentState = _uiState.value as? TriviaUiState.Playing ?: return@launch

            if (!currentState.isAnswerRevealed) {
                _uiState.value = currentState.copy(isAnswerRevealed = true)

                delay(2000)

                if (currentQuestionIndex < questions.size - 1) {
                    currentQuestionIndex++
                    showCurrentQuestion()
                } else {
                    _uiState.value = TriviaUiState.GameOver(finalScore = score)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timer?.cancel()
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TriviaViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return TriviaViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

// Updated UI state to include category selection
sealed class TriviaUiState {
    object Loading : TriviaUiState()
    data class CategorySelection(val categories: List<String>) : TriviaUiState()
    data class Error(val message: String) : TriviaUiState()
    data class Playing(
        val currentQuestion: TriviaQuestion,
        val currentQuestionIndex: Int,
        val totalQuestions: Int,
        val score: Int,
        val selectedAnswer: Int?,
        val isAnswerRevealed: Boolean,
        val timeLeft: Int,
        val maxTime: Int = 15
    ) : TriviaUiState()
    data class GameOver(val finalScore: Int) : TriviaUiState()
}
