package com.lockedin.lockedin.domain.repository

import com.lockedin.lockedin.domain.model.Question
import kotlinx.coroutines.flow.Flow

interface QuestionRepository {
    fun getAllQuestions(): Flow<List<Question>>
    fun getQuestionsBySourceType(sourceType: String): Flow<List<Question>>
    suspend fun getQuestionById(id: String): Question?
    suspend fun insertQuestion(question: Question)
    suspend fun insertQuestions(questions: List<Question>)
    suspend fun updateQuestion(question: Question)
    suspend fun deleteQuestion(question: Question)
    suspend fun deleteAllQuestions()
    suspend fun getQuestionCount(): Int
    suspend fun getRandomQuestion(): Question?
}