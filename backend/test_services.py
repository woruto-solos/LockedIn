import asyncio
import os
from dotenv import load_dotenv

# Load environment variables
load_dotenv()

from services.gemini_service import GeminiService
from services.youtube_service import YouTubeService
from services.pdf_service import PDFService

def test_services():
    """Test that all services can be instantiated"""
    print("Testing service instantiation...")
    
    # Test Gemini service
    gemini_service = GeminiService()
    print(f"Gemini service initialized: {gemini_service is not None}")
    print(f"Gemini API key loaded: {bool(gemini_service.api_key)}")
    
    # Test YouTube service
    youtube_service = YouTubeService()
    print(f"YouTube service initialized: {youtube_service is not None}")
    
    # Test PDF service
    pdf_service = PDFService()
    print(f"PDF service initialized: {pdf_service is not None}")
    
    print("\nAll services instantiated successfully!")

if __name__ == "__main__":
    test_services()