package com.lockedin.lockedin.data.remote.dto

data class QuestionDto(
    val id: String,
    val question: String,
    val options: List<String>?,
    val correct_answer: String,
    val explanation: String,
    val difficulty: String,
    val question_type: String
)