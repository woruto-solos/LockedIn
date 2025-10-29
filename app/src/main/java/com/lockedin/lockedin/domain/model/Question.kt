package com.lockedin.lockedin.domain.model

data class Question(
    val id: String,
    val sourceTitle: String,
    val sourceType: String, // "youtube" or "pdf"
    val questionText: String,
    val type: String, // "multiple_choice"
    val options: List<String>,
    val correctAnswer: Int, // Index of correct option
    val explanation: String,
    val difficulty: String,
    val timesAnswered: Int = 0,
    val timesCorrect: Int = 0,
    val createdAt: Long
)