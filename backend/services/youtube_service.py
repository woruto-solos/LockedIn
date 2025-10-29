import logging
from youtube_transcript_api import YouTubeTranscriptApi, NoTranscriptFound, TranscriptsDisabled, VideoUnavailable, NotTranslatable
from youtube_transcript_api.formatters import TextFormatter
from typing import Optional
import re

logger = logging.getLogger(__name__)

class YouTubeService:
    def __init__(self):
        pass
    
    async def get_transcript(self, video_id: str) -> Optional[str]:
        """
        Get the transcript of a YouTube video with comprehensive error handling
        """
        try:
            # Validate video ID format
            if not video_id or len(video_id) != 11:
                raise Exception(f"Invalid YouTube video ID: {video_id}")
            
            # Create a YouTubeTranscriptApi instance and get the transcript
            # Using the correct API method: YouTubeTranscriptApi().list(video_id)
            # Wrap in try-catch to handle any API changes or issues
            try:
                transcript_list = YouTubeTranscriptApi().list(video_id)
            except AttributeError as e:
                # This catches the specific error we're seeing
                if 'list_transcripts' in str(e):
                    raise Exception(f"Outdated YouTube API call detected: {str(e)}. Please check YouTube API compatibility.")
                else:
                    raise e
            
            # List of preferred languages in order of preference
            preferred_langs = ['en', 'en-US', 'en-GB', 'es', 'fr', 'de', 'it', 'pt', 'ru', 'ja', 'ko', 'zh', 'zh-Hans', 'zh-Hant']
            
            transcript = None
            lang_used = None
            
            # Try to find a transcript in one of the preferred languages
            for lang in preferred_langs:
                try:
                    transcript = transcript_list.find_transcript([lang])
                    lang_used = lang
                    break
                except NoTranscriptFound:
                    continue
            
            # If no preferred language found, use the first available transcript
            if transcript is None:
                transcript = next(iter(transcript_list))
                lang_used = transcript.language_code
            
            # Fetch and format the transcript
            transcript_data = transcript.fetch()
            
            # Check if transcript is empty
            if not transcript_data or len(transcript_data) == 0:
                raise Exception(f"Transcript is empty for video {video_id}")
            
            # Format the transcript as plain text
            formatter = TextFormatter()
            transcript_text = formatter.format_transcript(transcript_data)
            
            # Validate the transcript content
            if not transcript_text or len(transcript_text.strip()) == 0:
                raise Exception(f"Formatted transcript is empty for video {video_id}")
            
            logger.info(f"Successfully retrieved transcript for video {video_id} in {lang_used}")
            return transcript_text
            
        except TranscriptsDisabled:
            logger.error(f"Transcripts are disabled for video {video_id}")
            raise Exception(f"Transcripts are disabled for video {video_id}")
        except VideoUnavailable:
            logger.error(f"Video {video_id} is unavailable")
            raise Exception(f"Video {video_id} is unavailable")
        except NotTranslatable:
            logger.error(f"Transcript for video {video_id} is not translatable")
            raise Exception(f"Transcript for video {video_id} is not translatable")
        except NoTranscriptFound:
            logger.error(f"No transcript found for video {video_id}")
            raise Exception(f"No transcript found for video {video_id}")
        except Exception as e:
            logger.error(f"Error retrieving transcript for {video_id}: {str(e)}", exc_info=True)
            raise Exception(f"Could not retrieve transcript for video {video_id}: {str(e)}")
    
    def extract_video_id(self, url: str) -> str:
        """
        Extract the video ID from a YouTube URL
        """
        # More comprehensive regex to handle various YouTube URL formats
        youtube_regex = (
            r'(?:https?:\/\/)?(?:www\.|m\.)?'
            r'(?:youtube\.com\/(?:watch\?v=|embed\/|v\/|attribution_link\?a=|shorts\/|live\/)|youtu\.be\/)'
            r'([^&\n?\#]+)'
        )
        
        match = re.search(youtube_regex, url)
        if match:
            video_id = match.group(1)
            # Clean the video ID in case it contains extra parameters
            video_id = video_id.split('&')[0].split('?')[0]
            if len(video_id) == 11:  # YouTube video IDs are 11 characters
                return video_id
            else:
                raise ValueError(f"Invalid YouTube video ID: {video_id}")
        else:
            raise ValueError(f"Invalid YouTube URL: {url}")

# Global instance of the YouTube service
youtube_service = YouTubeService()