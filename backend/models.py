from pydantic import BaseModel, Field
from typing import List, Optional
from enum import Enum


class DifficultyLevel(str, Enum):
    EASY = "easy"
    MEDIUM = "medium"
    HARD = "hard"


class QuestionType(str, Enum):
    MULTIPLE_CHOICE = "multiple_choice"
    SHORT_ANSWER = "short_answer"


class YouTubeRequest(BaseModel):
    url: str = Field(..., description="URL of the YouTube video")
    num_questions: int = Field(default=10, ge=1, le=50, description="Number of questions to generate (1-50)")
    difficulty: DifficultyLevel = Field(default=DifficultyLevel.MEDIUM, description="Difficulty level of questions")
    question_type: QuestionType = Field(default=QuestionType.MULTIPLE_CHOICE, description="Type of questions to generate")


class PDFRequest(BaseModel):
    file_path: str = Field(..., description="Path to the PDF file")
    num_questions: int = Field(default=10, ge=1, le=50, description="Number of questions to generate (1-50)")
    difficulty: DifficultyLevel = Field(default=DifficultyLevel.MEDIUM, description="Difficulty level of questions")
    question_type: QuestionType = Field(default=QuestionType.MULTIPLE_CHOICE, description="Type of questions to generate")


class Question(BaseModel):
    id: str
    question: str
    options: Optional[List[str]] = None  # For multiple choice
    correct_answer: str
    explanation: str
    difficulty: DifficultyLevel
    question_type: QuestionType


class QuestionResponse(BaseModel):
    questions: List[Question]
    source: str
    total_questions: int