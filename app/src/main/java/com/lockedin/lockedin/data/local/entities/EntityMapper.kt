package com.lockedin.lockedin.data.local.entities

import com.lockedin.lockedin.domain.model.Question
import com.lockedin.lockedin.domain.model.LockedApp

fun Question.toEntity(): QuestionEntity {
    return QuestionEntity(
        id = id,
        sourceTitle = sourceTitle,
        sourceType = sourceType,
        questionText = questionText,
        type = type,
        options = options,
        correctAnswer = correctAnswer,
        explanation = explanation,
        difficulty = difficulty,
        timesAnswered = timesAnswered,
        timesCorrect = timesCorrect,
        createdAt = createdAt
    )
}

fun QuestionEntity.toDomain(): Question {
    return Question(
        id = id,
        sourceTitle = sourceTitle,
        sourceType = sourceType,
        questionText = questionText,
        type = type,
        options = options,
        correctAnswer = correctAnswer,
        explanation = explanation,
        difficulty = difficulty,
        timesAnswered = timesAnswered,
        timesCorrect = timesCorrect,
        createdAt = createdAt
    )
}

fun LockedApp.toEntity(): LockedAppEntity {
    return LockedAppEntity(
        packageName = packageName,
        appName = appName,
        isLocked = isLocked,
        schedule = schedule
    )
}

fun LockedAppEntity.toDomain(): LockedApp {
    return LockedApp(
        packageName = packageName,
        appName = appName,
        isLocked = isLocked,
        schedule = schedule
    )
}