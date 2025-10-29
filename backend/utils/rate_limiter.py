import time
from collections import defaultdict
from typing import Dict
import asyncio

class SimpleRateLimiter:
    def __init__(self, max_requests: int = 100, window: int = 60):
        self.max_requests = max_requests
        self.window = window  # in seconds
        self.requests: Dict[str, list] = defaultdict(list)
        self.lock = asyncio.Lock()
    
    async def is_allowed(self, identifier: str = "default") -> bool:
        """
        Check if a request is allowed based on rate limits
        """
        async with self.lock:
            now = time.time()
            # Clean old requests outside the window
            self.requests[identifier] = [
                req_time for req_time in self.requests[identifier]
                if now - req_time < self.window
            ]
            
            # Check if we're under the limit
            if len(self.requests[identifier]) < self.max_requests:
                # Add the current request
                self.requests[identifier].append(now)
                return True
            else:
                return False

# Global rate limiter instance
rate_limiter = SimpleRateLimiter(max_requests=100, window=60)  # 100 requests per minute