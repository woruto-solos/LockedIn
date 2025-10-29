from models import YouTubeRequest, QuestionResponse, Question
from services.youtube_service import youtube_service
from services.gemini_service import gemini_service
import logging
from typing import List

logger = logging.getLogger(__name__)

async def process_youtube_request(request: YouTubeRequest) -> QuestionResponse:
    """
    Process a YouTube URL request and generate questions with comprehensive error handling
    """
    try:
        # Validate the request object
        if not request.url or len(request.url.strip()) == 0:
            raise ValueError("YouTube URL is required")
        
        if request.num_questions <= 0:
            raise ValueError("Number of questions must be greater than 0")
        
        # Extract video ID from URL
        video_id = youtube_service.extract_video_id(request.url)
        
        # Get transcript from YouTube
        transcript = await youtube_service.get_transcript(video_id)
        
        # Validate transcript content
        if not transcript or len(transcript.strip()) == 0:
            raise ValueError("No transcript available for this video. The video may be private, have no captions, or be age-restricted.")
        
        # Limit transcript length to prevent exceeding Gemini context window
        max_transcript_length = 8000  # Increased from 4000 to allow more content
        if len(transcript) > max_transcript_length:
            # Try to get the most relevant part of the transcript
            # For now, we'll take the first part, but in future could implement better strategies
            transcript = transcript[:max_transcript_length]
        
        # Validate that there's still meaningful content after truncation
        if len(transcript.strip()) < 50:  # Minimum 50 characters to generate meaningful questions
            raise ValueError("Transcript is too short to generate meaningful questions.")
        
        # Generate questions using Gemini
        questions = await gemini_service.generate_questions(
            content=transcript,
            num_questions=request.num_questions,
            difficulty=request.difficulty,
            question_type=request.question_type,
            source=f"youtube:{video_id}"
        )
        
        # Validate that questions were generated
        if not questions or len(questions) == 0:
            raise ValueError("No questions could be generated from the video content.")
        
        # Create response
        response = QuestionResponse(
            questions=questions,
            source=f"youtube:{request.url}",
            total_questions=len(questions)
        )
        
        logger.info(f"Successfully processed YouTube video {video_id}, generated {len(questions)} questions")
        return response
        
    except ValueError as ve:
        logger.error(f"ValueError processing YouTube request: {str(ve)}")
        raise
    except Exception as e:
        logger.error(f"Unexpected error processing YouTube request: {str(e)}", exc_info=True)
        raise Exception(f"An error occurred while processing the YouTube video: {str(e)}")