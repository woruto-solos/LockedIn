import google.generativeai as genai
import logging
from typing import List, Dict, Any
from config import settings
from models import Question, QuestionType, DifficultyLevel
import json
import re
import uuid

logger = logging.getLogger(__name__)

class GeminiService:
    def __init__(self):
        self.api_key = settings.gemini_api_key
        self.model_name = settings.gemini_model
        
        if not self.api_key:
            raise ValueError("GEMINI_API_KEY is not set in environment variables")
        
        genai.configure(api_key=self.api_key)
        self.model = genai.GenerativeModel(self.model_name)
    
    async def generate_questions(
        self, 
        content: str, 
        num_questions: int = 10, 
        difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
        question_type: QuestionType = QuestionType.MULTIPLE_CHOICE,
        source: str = ""
    ) -> List[Question]:
        """
        Generate questions from content using Gemini API with comprehensive error handling
        """
        try:
            # Validate inputs
            if not content or len(content.strip()) == 0:
                raise ValueError("Content is empty or None")
            
            if num_questions <= 0:
                raise ValueError("Number of questions must be greater than 0")
            
            if num_questions > 50:  # Prevent too many questions
                logger.warning(f"Requested {num_questions} questions, limiting to 50")
                num_questions = 50
            
            # Create the prompt for question generation
            prompt = self._create_question_generation_prompt(
                content, 
                num_questions, 
                difficulty, 
                question_type
            )
            
            logger.info(f"Sending request to Gemini API for {num_questions} questions")
            
            # Generate content using Gemini with comprehensive error handling
            try:
                response = await self.model.generate_content_async(prompt)
                
                if not response:
                    raise Exception("Gemini API returned None response")
                
                if not hasattr(response, 'text') or not response.text:
                    raise Exception("Gemini API returned empty response text")
                
                # Extract and parse the response
                questions_data = self._parse_questions_from_response(response.text)
                
                # Limit to the requested number of questions
                questions_data = questions_data[:num_questions]
                
                # Convert to Question objects
                questions = []
                for q_data in questions_data:
                    try:
                        question = self._create_question_object(q_data, difficulty, question_type)
                        questions.append(question)
                    except Exception as question_error:
                        logger.error(f"Error creating question object: {str(question_error)}", exc_info=True)
                        # Skip invalid questions but continue processing others
                        continue
                
                if len(questions) == 0:
                    raise Exception("No valid questions could be generated from the content")
                
                logger.info(f"Generated {len(questions)} questions successfully")
                return questions
                
            except Exception as gemini_error:
                logger.error(f"Error with Gemini API: {str(gemini_error)}", exc_info=True)
                raise Exception(f"Gemini API error: {str(gemini_error)}")
            
        except ValueError as ve:
            logger.error(f"Validation error in Gemini service: {str(ve)}")
            raise
        except Exception as e:
            logger.error(f"Unexpected error generating questions with Gemini: {str(e)}", exc_info=True)
            raise
    
    def _create_question_generation_prompt(
        self, 
        content: str, 
        num_questions: int, 
        difficulty: DifficultyLevel, 
        question_type: QuestionType
    ) -> str:
        """
        Create the prompt for Gemini API to generate questions
        """
        difficulty_text = {
            DifficultyLevel.EASY: "basic level",
            DifficultyLevel.MEDIUM: "intermediate level", 
            DifficultyLevel.HARD: "advanced level"
        }[difficulty]
        
        question_format = {
            QuestionType.MULTIPLE_CHOICE: "multiple choice questions with 4 options (A, B, C, D) where only one is correct",
            QuestionType.SHORT_ANSWER: "short answer questions that require brief explanations"
        }[question_type]
        
        prompt = f"""
        You are an expert educator. Generate {num_questions} {difficulty_text} {question_format} based on the following content. 

        Content: {content[:4000]}  # Limit content to avoid exceeding context window
        
        For each question, provide:
        1. The question text
        2. For multiple choice: 4 options (A, B, C, D) with only one correct answer
        3. The correct answer
        4. An explanation of why the answer is correct
        
        Format the response as JSON with the following structure:
        {{
          "questions": [
            {{
              "question": "The actual question text",
              "options": ["Option A", "Option B", "Option C", "Option D"], // Include this only for multiple choice
              "correct_answer": "A", // Or the text for short answer
              "explanation": "Explanation of why this is the correct answer"
            }}
          ]
        }}
        
        Make sure the questions test understanding rather than just memorization.
        Focus on key concepts, main ideas, and important details from the content.
        """
        return prompt
    
    def _parse_questions_from_response(self, response_text: str) -> List[Dict[str, Any]]:
        """
        Parse the JSON response from Gemini API with error handling
        """
        try:
            # Clean up the response text to extract JSON
            # Remove any markdown code block markers
            cleaned_text = re.sub(r'```json\s*', '', response_text)
            cleaned_text = re.sub(r'```\s*$', '', cleaned_text)
            
            # Parse JSON
            data = json.loads(cleaned_text.strip())
            
            # Extract questions
            questions = data.get("questions", [])
            
            # Validate the structure of each question
            validated_questions = []
            for q in questions:
                if isinstance(q, dict):
                    # Validate required fields exist
                    if 'question' in q and 'correct_answer' in q and 'explanation' in q:
                        validated_questions.append(q)
                    else:
                        logger.warning(f"Question missing required fields: {q}")
                else:
                    logger.warning(f"Invalid question format: {q}")
            
            return validated_questions
        except json.JSONDecodeError as e:
            logger.error(f"Error parsing JSON response: {str(e)}")
            logger.debug(f"Response text: {response_text}")
            # Try to extract questions using regex if JSON parsing fails
            return self._extract_questions_regex(response_text)
        except Exception as e:
            logger.error(f"Unexpected error parsing response: {str(e)}")
            raise
    
    def _extract_questions_regex(self, response_text: str) -> List[Dict[str, Any]]:
        """
        Fallback method to extract questions using regex if JSON parsing fails
        """
        try:
            questions = []
            
            # Look for question patterns in the response
            # More robust pattern matching
            question_pattern = r'(\d+)\.\s*(.*?)(?=\n\d+\.|\n[A-D]\.|\nCorrect Answer:|$)'
            parts = re.split(question_pattern, response_text, flags=re.DOTALL)
            
            # Process pairs of (number, question_text)
            for i in range(1, len(parts), 3):  # Skip the separator elements
                if i + 1 < len(parts):
                    question_num = parts[i].strip() if parts[i].strip() else "1"
                    question_text = parts[i + 1].strip()
                    
                    if question_text:
                        # Extract options (A, B, C, D)
                        options = self._extract_options(question_text)
                        
                        # Extract correct answer
                        correct_answer = self._extract_correct_answer(question_text)
                        
                        # Extract explanation
                        explanation = self._extract_explanation(question_text)
                        
                        question_obj = {
                            "question": question_text,
                            "options": options,
                            "correct_answer": correct_answer,
                            "explanation": explanation
                        }
                        questions.append(question_obj)
            
            return questions
        except Exception as e:
            logger.error(f"Error extracting questions with regex: {str(e)}")
            return []

    def _extract_options(self, text: str) -> List[str]:
        """
        Extract multiple choice options (A, B, C, D) from text
        """
        options = []
        option_patterns = [r'A\.\s*(.*?)(?=B\.|C\.|D\.|\n|$)', 
                          r'B\.\s*(.*?)(?=C\.|D\.|A\.|\n|$)', 
                          r'C\.\s*(.*?)(?=D\.|A\.|B\.|\n|$)', 
                          r'D\.\s*(.*?)(?=A\.|B\.|C\.|\n|$)']
        
        for i, pattern in enumerate(option_patterns):
            match = re.search(pattern, text, re.DOTALL)
            if match:
                option = match.group(1).strip()
                if option:
                    options.append(option)
            else:
                options.append(f"Option {chr(65+i)}")  # Default to A, B, C, D if not found
        
        return options

    def _extract_correct_answer(self, text: str) -> str:
        """
        Extract the correct answer from text
        """
        answer_match = re.search(r'(?:Correct Answer:|Answer:)\s*([A-D])', text, re.IGNORECASE)
        if answer_match:
            return answer_match.group(1).upper()
        else:
            # Default to A if no answer is specified
            return "A"

    def _extract_explanation(self, text: str) -> str:
        """
        Extract the explanation from text
        """
        explanation_match = re.search(r'(?:Explanation:|Reason:)\s*(.*?)(?=Question \d+\.|$)', text, re.DOTALL)
        if explanation_match:
            return explanation_match.group(1).strip()
        else:
            return "Explanation not provided."

    def _create_question_object(self, q_data: Dict[str, Any], difficulty: DifficultyLevel, question_type: QuestionType) -> Question:
        """
        Create a Question object from the parsed data with validation
        """
        # Generate a unique ID for the question
        question_id = str(uuid.uuid4())
        
        # Validate and extract data safely
        question_text = q_data.get("question", "").strip()
        if not question_text:
            raise ValueError("Question text is empty")
        
        options = q_data.get("options", [])
        correct_answer = q_data.get("correct_answer", "A")
        explanation = q_data.get("explanation", "No explanation provided")
        
        # Create the Question object based on the type
        return Question(
            id=question_id,
            question=question_text,
            options=options,
            correct_answer=correct_answer,
            explanation=explanation,
            difficulty=difficulty,
            question_type=question_type
        )

# Global instance of the Gemini service
gemini_service = GeminiService()