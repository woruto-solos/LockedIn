package com.lockedin.lockedin.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lockedin.lockedin.domain.repository.QuestionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class DashboardUiState(
    val questionsToday: Int = 0,
    val questionsThisWeek: Int = 0,
    val currentStreak: Int = 0,
    val accuracyRate: Float = 0f,
    val timeSaved: String = "0 min",
    val isLoading: Boolean = false,
    val recentSources: List<SourceStats> = emptyList()
)

data class SourceStats(
    val sourceTitle: String,
    val sourceType: String,
    val questionCount: Int
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val questionRepository: QuestionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Get all questions from repository
            questionRepository.getAllQuestions().collect { questions ->
                val today = Calendar.getInstance()
                today.set(Calendar.HOUR_OF_DAY, 0)
                today.set(Calendar.MINUTE, 0)
                today.set(Calendar.SECOND, 0)
                today.set(Calendar.MILLISECOND, 0)
                val todayStart = today.timeInMillis
                
                val weekStart = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                val questionsToday = questions.count { 
                    it.createdAt >= todayStart 
                }
                
                val questionsThisWeek = questions.count { 
                    it.createdAt >= weekStart 
                }
                
                // Calculate accuracy rate
                val accuracyRate = if (questions.isNotEmpty()) {
                    val totalAnswered = questions.sumOf { it.timesAnswered }
                    if (totalAnswered > 0) {
                        (questions.sumOf { it.timesCorrect }.toFloat() / totalAnswered) * 100
                    } else 0f
                } else 0f
                
                // Calculate current streak (simplified for demo)
                val currentStreak = calculateCurrentStreak(questions)
                
                // Calculate time saved (simplified for demo)
                val timeSaved = calculateTimeSaved(questions)
                
                // Get recent sources
                val recentSources = questions
                    .groupBy { it.sourceTitle }
                    .map { (sourceTitle, questionList) ->
                        SourceStats(
                            sourceTitle = sourceTitle,
                            sourceType = questionList.first().sourceType,
                            questionCount = questionList.size
                        )
                    }
                    .sortedByDescending { it.questionCount }
                    .take(5)

                _uiState.value = DashboardUiState(
                    questionsToday = questionsToday,
                    questionsThisWeek = questionsThisWeek,
                    currentStreak = currentStreak,
                    accuracyRate = accuracyRate,
                    timeSaved = timeSaved,
                    isLoading = false,
                    recentSources = recentSources
                )
            }
        }
    }

    private fun calculateCurrentStreak(questions: List<com.lockedin.lockedin.domain.model.Question>): Int {
        // Simplified streak calculation for demo
        return questions.filter { 
            it.timesAnswered > 0 
        }.size.coerceAtMost(7) // Max 7-day streak for demo
    }

    private fun calculateTimeSaved(questions: List<com.lockedin.lockedin.domain.model.Question>): String {
        // Simplified time calculation: assume 5 minutes saved per successful unlock
        val successfulUnlocks = questions.sumOf { it.timesCorrect }
        val minutesSaved = successfulUnlocks * 5 // 5 minutes per unlock saved from distractions
        val hours = minutesSaved / 60
        val minutes = minutesSaved % 60
        return if (hours > 0) {
            "${hours}h ${minutes}m"
        } else {
            "${minutes}m"
        }
    }
}