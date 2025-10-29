import pytest
import asyncio
from fastapi.testclient import TestClient
from main import app
from models import YouTubeRequest, PDFRequest, DifficultyLevel, QuestionType

client = TestClient(app)

def test_root():
    """Test the root endpoint"""
    response = client.get("/")
    assert response.status_code == 200
    assert response.json() == {"message": "Welcome to Locked In API"}

def test_health():
    """Test the health endpoint"""
    response = client.get("/health")
    assert response.status_code == 200
    data = response.json()
    assert "status" in data
    assert data["status"] == "healthy"

@pytest.mark.asyncio
async def test_generate_questions_from_youtube_invalid_url():
    """Test YouTube endpoint with invalid URL"""
    request_data = {
        "url": "invalid_url",
        "num_questions": 5,
        "difficulty": "medium",
        "question_type": "multiple_choice"
    }
    
    response = client.post("/generate/youtube", json=request_data)
    # Should return an error for invalid URL
    assert response.status_code >= 400

@pytest.mark.asyncio
async def test_generate_questions_from_pdf_invalid_path():
    """Test PDF endpoint with invalid file path"""
    request_data = {
        "file_path": "/invalid/path.pdf",
        "num_questions": 5,
        "difficulty": "medium",
        "question_type": "multiple_choice"
    }
    
    response = client.post("/generate/pdf", json=request_data)
    # Should return an error for invalid file path
    assert response.status_code >= 400

# Note: Actual successful tests for YouTube and PDF endpoints require:
# 1. Valid API key in environment
# 2. Valid YouTube URL with transcript
# 3. Valid PDF file
# These are integration tests that would be run separately