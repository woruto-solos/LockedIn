package com.lockedin.lockedin.data.remote.dto

data class PDFQuestionRequest(
    val file_path: String,
    val num_questions: Int = 10,
    val difficulty: String = "medium",
    val question_type: String = "multiple_choice"
)