from fastapi import FastAPI, HTTPException, Depends, BackgroundTasks, Request
from fastapi.middleware.cors import CORSMiddleware
from contextlib import asynccontextmanager
import logging
import sys
from api.youtube import process_youtube_request
from api.pdf import process_pdf_request
from models import YouTubeRequest, PDFRequest, QuestionResponse
from config import settings
from utils.rate_limiter import rate_limiter
from utils.cache import cache
import hashlib

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
    handlers=[
        logging.StreamHandler(sys.stdout),
        logging.FileHandler("api.log")
    ]
)

logger = logging.getLogger(__name__)

@asynccontextmanager
async def lifespan(app: FastAPI):
    # Startup
    logger.info("Starting Locked In API...")
    # Add any startup logic here
    yield
    # Shutdown
    logger.info("Shutting down Locked In API...")
    # Add any cleanup logic here

# Initialize FastAPI app
app = FastAPI(
    title="Locked In API",
    description="API for generating study questions from YouTube videos and PDFs",
    version="1.0.0",
    lifespan=lifespan
)

# Add CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # In production, replace with specific origins
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/")
async def root():
    return {"message": "Welcome to Locked In API"}

@app.post("/generate/youtube", response_model=QuestionResponse)
async def generate_questions_from_youtube(request: YouTubeRequest, request_obj: Request):
    """
    Generate questions from a YouTube video URL with comprehensive error handling and logging
    """
    try:
        logger.info(f"Received YouTube request: URL={request.url}, num_questions={request.num_questions}")
        
        # Rate limiting
        client_ip = request_obj.client.host
        if not await rate_limiter.is_allowed(client_ip):
            logger.warning(f"Rate limit exceeded for IP: {client_ip}")
            raise HTTPException(status_code=429, detail="Rate limit exceeded. Please try again later.")
        
        # Validate request parameters
        if not request.url or len(request.url.strip()) == 0:
            logger.warning("Empty YouTube URL received")
            raise HTTPException(status_code=400, detail="YouTube URL is required")
        
        if request.num_questions <= 0 or request.num_questions > 50:  # Reasonable limit
            logger.warning(f"Invalid number of questions requested: {request.num_questions}")
            raise HTTPException(status_code=400, detail="Number of questions must be between 1 and 50")
        
        # Create cache key - make sure to handle potential encoding errors
        try:
            cache_key = f"youtube_{hashlib.md5((request.url + str(request.num_questions) + request.difficulty.value + request.question_type.value).encode()).hexdigest()}"
        except UnicodeEncodeError as e:
            logger.error(f"Cache key encoding error: {str(e)}")
            raise HTTPException(status_code=400, detail="Invalid URL encoding")
        
        # Check cache first
        cached_result = await cache.get(cache_key)
        if cached_result:
            logger.info(f"Returning cached result for YouTube URL: {request.url}")
            return cached_result
        
        logger.info(f"Processing YouTube request for URL: {request.url}")
        response = await process_youtube_request(request)
        
        # Cache the result
        await cache.set(cache_key, response)
        logger.info(f"Successfully processed YouTube request for URL: {request.url}, generated {len(response.questions)} questions")
        
        return response
    except HTTPException as he:
        # Re-raise HTTP exceptions (400, 429, etc.) as they are already properly formatted
        logger.warning(f"HTTP error in YouTube endpoint: {he.status_code} - {he.detail}")
        raise
    except ValueError as ve:
        logger.error(f"Validation error processing YouTube request: {str(ve)}", exc_info=True)
        raise HTTPException(status_code=400, detail=f"Invalid request: {str(ve)}")
    except Exception as e:
        logger.error(f"Unexpected error processing YouTube request: {str(e)}", exc_info=True)
        raise HTTPException(status_code=500, detail="Server error: An unexpected error occurred")

@app.post("/generate/pdf", response_model=QuestionResponse)
async def generate_questions_from_pdf(request: PDFRequest, request_obj: Request):
    """
    Generate questions from a PDF file with comprehensive error handling
    """
    try:
        # Rate limiting
        client_ip = request_obj.client.host
        if not await rate_limiter.is_allowed(client_ip):
            raise HTTPException(status_code=429, detail="Rate limit exceeded. Please try again later.")
        
        # Validate request parameters
        if not request.file_path or len(request.file_path.strip()) == 0:
            raise HTTPException(status_code=400, detail="PDF file path is required")
        
        if request.num_questions <= 0 or request.num_questions > 50:  # Reasonable limit
            raise HTTPException(status_code=400, detail="Number of questions must be between 1 and 50")
        
        # Create cache key - make sure to handle potential encoding errors
        try:
            cache_key = f"pdf_{hashlib.md5((request.file_path + str(request.num_questions) + request.difficulty.value + request.question_type.value).encode()).hexdigest()}"
        except UnicodeEncodeError:
            raise HTTPException(status_code=400, detail="Invalid file path encoding")
        
        # Check cache first
        cached_result = await cache.get(cache_key)
        if cached_result:
            logger.info(f"Returning cached result for PDF file: {request.file_path}")
            return cached_result
        
        logger.info(f"Processing PDF request for file: {request.file_path}")
        response = await process_pdf_request(request)
        
        # Cache the result
        await cache.set(cache_key, response)
        
        return response
    except HTTPException:
        # Re-raise HTTP exceptions (400, 429, etc.) as they are already properly formatted
        raise
    except ValueError as ve:
        logger.error(f"Validation error processing PDF request: {str(ve)}")
        raise HTTPException(status_code=400, detail=f"Invalid request: {str(ve)}")
    except Exception as e:
        logger.error(f"Unexpected error processing PDF request: {str(e)}", exc_info=True)
        raise HTTPException(status_code=500, detail="Server error: An unexpected error occurred")

@app.get("/health")
async def health_check():
    """
    Health check endpoint
    """
    return {"status": "healthy", "api_key_set": bool(settings.gemini_api_key)}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)