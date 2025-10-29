# Locked In API Backend

This is the FastAPI backend for the Locked In application that generates study questions from YouTube videos and PDF documents using AI.

## Features

- Generate multiple-choice and short-answer questions from YouTube videos
- Generate questions from PDF documents
- Uses Google's Gemini AI for question generation
- Rate limiting to prevent API abuse
- Caching to reduce API calls and improve response time
- Proper error handling and logging

## Tech Stack

- FastAPI - Web framework
- Google Generative AI - For question generation
- youtube-transcript-api - For YouTube transcript extraction
- pdfplumber - For PDF text extraction
- Redis (optional) - For caching (using in-memory cache by default)
- Pydantic - For request/response validation

## Setup

1. Make sure you have Python 3.8+ installed

2. Navigate to the backend directory:
   ```bash
   cd backend
   ```

3. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```

4. Make sure your `.env` file contains your Gemini API key:
   ```
   GEMINI_API_KEY=your_api_key_here
   ```

## Usage

### Running the API

```bash
python main.py
```

The API will start on `http://0.0.0.0:8000`

### API Endpoints

#### Generate Questions from YouTube Video

- **POST** `/generate/youtube`
- Request body:
  ```json
  {
    "url": "https://www.youtube.com/watch?v=video_id",
    "num_questions": 10,
    "difficulty": "medium",  // "easy", "medium", or "hard"
    "question_type": "multiple_choice"  // "multiple_choice" or "short_answer"
  }
  ```

#### Generate Questions from PDF

- **POST** `/generate/pdf`
- Request body:
  ```json
  {
    "file_path": "/path/to/your/file.pdf",
    "num_questions": 10,
    "difficulty": "medium",  // "easy", "medium", or "hard"
    "question_type": "multiple_choice"  // "multiple_choice" or "short_answer"
  }
  ```

#### Health Check

- **GET** `/health`

### Example Usage

```bash
curl -X POST "http://localhost:8000/generate/youtube" \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
    "num_questions": 5,
    "difficulty": "medium",
    "question_type": "multiple_choice"
  }'
```

## Configuration

The application can be configured via the `.env` file:

- `GEMINI_API_KEY`: Your Google Gemini API key
- Default model is set to `gemini-1.5-flash` in config.py
- Cache TTL is set to 1 hour (3600 seconds)
- Rate limit is set to 100 requests per minute per IP

## Project Structure

```
backend/
├── main.py              # Main FastAPI application
├── requirements.txt     # Python dependencies
├── .env                 # Environment variables
├── config.py            # Configuration settings
├── models.py            # Pydantic models for request/response validation
├── api/                 # API route handlers
│   ├── youtube.py       # YouTube processing endpoints
│   └── pdf.py           # PDF processing endpoints
├── services/            # Business logic services
│   ├── gemini_service.py # Gemini AI integration
│   ├── youtube_service.py # YouTube transcript extraction
│   └── pdf_service.py   # PDF text extraction
└── utils/               # Utility functions
    ├── cache.py         # Caching utilities
    └── rate_limiter.py  # Rate limiting utilities
```

## Environment Variables

Create a `.env` file in the backend directory with the following content:

```
GEMINI_API_KEY=your_actual_api_key_here
```

## Development

To run the application in development mode with auto-reload:

```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

## Error Handling

The API includes comprehensive error handling:

- 429 errors for rate limiting
- 500 errors for internal server errors
- Proper logging for debugging
- Input validation with Pydantic models