package com.lockedin.lockedin.data.remote.api

import com.lockedin.lockedin.data.remote.dto.QuestionResponse
import com.lockedin.lockedin.data.remote.dto.YouTubeQuestionRequest
import com.lockedin.lockedin.data.remote.dto.PDFQuestionRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface LockedInApi {
    @POST("generate/youtube")
    suspend fun generateQuestionsFromYouTube(
        @Body request: YouTubeQuestionRequest
    ): Response<QuestionResponse>

    @POST("generate/pdf")
    suspend fun generateQuestionsFromPDF(
        @Body request: PDFQuestionRequest
    ): Response<QuestionResponse>

    @POST("health")
    suspend fun healthCheck(): Response<Map<String, Any>>
}