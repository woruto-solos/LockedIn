package com.lockedin.lockedin.domain.usecase

import com.lockedin.lockedin.domain.model.Question
import com.lockedin.lockedin.domain.repository.QuestionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetAllQuestionsUseCase @Inject constructor(
    private val repository: QuestionRepository
) {
    operator fun invoke(): Flow<List<Question>> {
        return repository.getAllQuestions().map { entities ->
            entities.map { entity ->
                Question(
                    id = entity.id,
                    sourceTitle = entity.sourceTitle,
                    sourceType = entity.sourceType,
                    questionText = entity.questionText,
                    type = entity.type,
                    options = entity.options,
                    correctAnswer = entity.correctAnswer,
                    explanation = entity.explanation,
                    difficulty = entity.difficulty,
                    timesAnswered = entity.timesAnswered,
                    timesCorrect = entity.timesCorrect,
                    createdAt = entity.createdAt
                )
            }
        }
    }
}