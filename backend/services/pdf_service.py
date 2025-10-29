import pdfplumber
import logging
from typing import Optional
import os

logger = logging.getLogger(__name__)

class PDFService:
    def __init__(self):
        pass
    
    async def extract_text(self, file_path: str) -> Optional[str]:
        """
        Extract text content from a PDF file
        """
        if not os.path.exists(file_path):
            raise FileNotFoundError(f"PDF file does not exist: {file_path}")
        
        try:
            text_content = ""
            
            with pdfplumber.open(file_path) as pdf:
                for page_num, page in enumerate(pdf.pages, start=1):
                    page_text = page.extract_text()
                    if page_text:
                        text_content += page_text + "\n"
            
            logger.info(f"Successfully extracted text from PDF: {file_path}")
            logger.info(f"Extracted {len(text_content)} characters from {len(pdf.pages)} pages")
            
            return text_content
            
        except Exception as e:
            logger.error(f"Error extracting text from PDF {file_path}: {str(e)}")
            raise

pdf_service = PDFService()