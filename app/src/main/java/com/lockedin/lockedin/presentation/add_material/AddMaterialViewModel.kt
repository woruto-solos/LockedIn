package com.lockedin.lockedin.presentation.add_material

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lockedin.lockedin.data.remote.api.LockedInApi
import com.lockedin.lockedin.data.remote.dto.YouTubeQuestionRequest
import com.lockedin.lockedin.data.remote.dto.PDFQuestionRequest
import com.lockedin.lockedin.domain.model.Question
import com.lockedin.lockedin.domain.repository.QuestionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddMaterialViewModel @Inject constructor(
    private val api: LockedInApi,
    private val questionRepository: QuestionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddMaterialUiState())
    val uiState: StateFlow<AddMaterialUiState> = _uiState.asStateFlow()

    fun generateQuestionsFromYouTube(url: String, numQuestions: Int = 10) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                // Validate YouTube URL format before sending to backend
                if (!isValidYouTubeUrl(url)) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Please enter a valid YouTube URL (e.g., https://www.youtube.com/watch?v=...)"
                    )
                    return@launch
                }
                
                val request = YouTubeQuestionRequest(
                    url = url,
                    num_questions = numQuestions,
                    difficulty = "medium",
                    question_type = "multiple_choice"
                )
                val response = api.generateQuestionsFromYouTube(request)
                if (response.isSuccessful) {
                    val questionDtos = response.body()?.questions ?: emptyList()
                    val questions = questionDtos.map { dto ->
                        // Find the correct answer index from options
                        val correctAnswerIndex = if (dto.options != null) {
                            val index = dto.options.indexOf(dto.correct_answer)
                            if (index >= 0) index else 0
                        } else {
                            0
                        }
                        Question(
                            id = dto.id,
                            sourceTitle = url,
                            sourceType = "youtube",
                            questionText = dto.question,
                            type = dto.question_type,
                            options = dto.options ?: emptyList(),
                            correctAnswer = correctAnswerIndex,
                            explanation = dto.explanation,
                            difficulty = dto.difficulty,
                            createdAt = System.currentTimeMillis()
                        )
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        questions = questions,
                        success = true
                    )
                    
                    // Automatically save questions to database when generated
                    if (questions.isNotEmpty()) {
                        questionRepository.insertQuestions(questions)
                    }
                } else {
                    val errorMessage = when (response.code()) {
                        400 -> "Invalid request: ${response.message()}"
                        404 -> "Video not found or unavailable"
                        429 -> "Rate limit exceeded. Please try again later."
                        500 -> "Server error. Please try again later."
                        else -> "Error: ${response.code()} - ${response.message()}"
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = errorMessage
                    )
                }
            } catch (e: java.net.UnknownHostException) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Network error: Unable to connect to server. Check your internet connection."
                )
            } catch (e: java.net.SocketTimeoutException) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Request timeout: Server took too long to respond."
                )
            } catch (e: retrofit2.HttpException) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Server error: ${e.message()}"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unknown error occurred"
                )
            }
        }
    }

    private fun isValidYouTubeUrl(url: String): Boolean {
        val youtubePattern = "(?:https?:\\/\\/)?(?:www\\.|m\\.)?(?:youtube\\.com\\/watch\\?v=|youtu\\.be\\/|youtube\\.com\\/embed\\/|youtube\\.com\\/v\\/|youtube\\.com\\/shorts\\/|youtube\\.com\\/live\\/)[\\w-]+"
        return url.matches(Regex(youtubePattern, RegexOption.IGNORE_CASE))
    }

    fun generateQuestionsFromPDF(filePath: String, numQuestions: Int = 10) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val request = PDFQuestionRequest(
                    file_path = filePath,
                    num_questions = numQuestions,
                    difficulty = "medium",
                    question_type = "multiple_choice"
                )
                val response = api.generateQuestionsFromPDF(request)
                if (response.isSuccessful) {
                    val questionDtos = response.body()?.questions ?: emptyList()
                    val questions = questionDtos.map { dto ->
                        // Find the correct answer index from options
                        val correctAnswerIndex = if (dto.options != null) {
                            val index = dto.options.indexOf(dto.correct_answer)
                            if (index >= 0) index else 0
                        } else {
                            0
                        }
                        Question(
                            id = dto.id,
                            sourceTitle = filePath,
                            sourceType = "pdf",
                            questionText = dto.question,
                            type = dto.question_type,
                            options = dto.options ?: emptyList(),
                            correctAnswer = correctAnswerIndex,
                            explanation = dto.explanation,
                            difficulty = dto.difficulty,
                            createdAt = System.currentTimeMillis()
                        )
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        questions = questions,
                        success = true
                    )
                    
                    // Automatically save questions to database when generated
                    if (questions.isNotEmpty()) {
                        questionRepository.insertQuestions(questions)
                    }
                } else {
                    val errorMessage = when (response.code()) {
                        400 -> "Invalid request: ${response.message()}"
                        404 -> "File not found or unavailable"
                        429 -> "Rate limit exceeded. Please try again later."
                        500 -> "Server error. Please try again later."
                        else -> "Error: ${response.code()} - ${response.message()}"
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = errorMessage
                    )
                }
            } catch (e: java.net.UnknownHostException) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Network error: Unable to connect to server. Check your internet connection."
                )
            } catch (e: java.net.SocketTimeoutException) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Request timeout: Server took too long to respond."
                )
            } catch (e: retrofit2.HttpException) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Server error: ${e.message()}"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unknown error occurred"
                )
            }
        }
    }

    fun saveQuestionsToDatabase() {
        viewModelScope.launch {
            questionRepository.insertQuestions(_uiState.value.questions)
        }
    }

    fun clearState() {
        _uiState.value = AddMaterialUiState()
    }
}

data class AddMaterialUiState(
    val isLoading: Boolean = false,
    val questions: List<Question> = emptyList(),
    val error: String? = null,
    val success: Boolean = false
)