from models import PDFRequest, QuestionResponse, Question
from services.pdf_service import pdf_service
from services.gemini_service import gemini_service
import logging

logger = logging.getLogger(__name__)

async def process_pdf_request(request: PDFRequest) -> QuestionResponse:
    """
    Process a PDF file request and generate questions
    """
    # Extract text from PDF
    text_content = await pdf_service.extract_text(request.file_path)
    
    # Generate questions using Gemini
    questions = await gemini_service.generate_questions(
        content=text_content,
        num_questions=request.num_questions,
        difficulty=request.difficulty,
        question_type=request.question_type,
        source=f"pdf:{request.file_path}"
    )
    
    # Create response
    response = QuestionResponse(
        questions=questions,
        source=f"pdf:{request.file_path}",
        total_questions=len(questions)
    )
    
    return response