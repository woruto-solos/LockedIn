package com.lockedin.lockedin.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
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