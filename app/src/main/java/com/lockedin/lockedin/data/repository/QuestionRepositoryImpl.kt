package com.lockedin.lockedin.data.repository

import com.lockedin.lockedin.data.local.dao.QuestionDao
import com.lockedin.lockedin.data.local.entities.QuestionEntity
import com.lockedin.lockedin.data.local.entities.toDomain
import com.lockedin.lockedin.data.local.entities.toEntity
import com.lockedin.lockedin.domain.model.Question
import com.lockedin.lockedin.domain.repository.QuestionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class QuestionRepositoryImpl @Inject constructor(
    private val questionDao: QuestionDao
) : QuestionRepository {
    override fun getAllQuestions(): Flow<List<Question>> {
        return questionDao.getAllQuestions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getQuestionsBySourceType(sourceType: String): Flow<List<Question>> {
        return questionDao.getQuestionsBySourceType(sourceType).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getQuestionById(id: String): Question? {
        return questionDao.getQuestionById(id)?.toDomain()
    }

    override suspend fun insertQuestion(question: Question) {
        questionDao.insertQuestion(question.toEntity())
    }

    override suspend fun insertQuestions(questions: List<Question>) {
        questionDao.insertQuestions(questions.map { it.toEntity() })
    }

    override suspend fun updateQuestion(question: Question) {
        questionDao.updateQuestion(question.toEntity())
    }

    override suspend fun deleteQuestion(question: Question) {
        questionDao.deleteQuestion(question.toEntity())
    }

    override suspend fun deleteAllQuestions() {
        questionDao.deleteAllQuestions()
    }

    override suspend fun getQuestionCount(): Int {
        return questionDao.getQuestionCount()
    }

    override suspend fun getRandomQuestion(): Question? {
        return questionDao.getRandomQuestion()?.toDomain()
    }
}