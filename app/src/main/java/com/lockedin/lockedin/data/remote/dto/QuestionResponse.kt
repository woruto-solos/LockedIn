package com.lockedin.lockedin.data.remote.dto

data class QuestionResponse(
    val questions: List<QuestionDto>,
    val source: String,
    val total_questions: Int
)