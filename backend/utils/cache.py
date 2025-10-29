import asyncio
import time
from typing import Any, Optional
from cachetools import TTLCache

class InMemoryCache:
    def __init__(self, maxsize: int = 1000, ttl: int = 3600):
        self.cache = TTLCache(maxsize=maxsize, ttl=ttl)
        self.lock = asyncio.Lock()
    
    async def get(self, key: str) -> Optional[Any]:
        """Get a value from the cache"""
        async with self.lock:
            return self.cache.get(key)
    
    async def set(self, key: str, value: Any, ttl: Optional[int] = None):
        """Set a value in the cache"""
        async with self.lock:
            if ttl:
                # For TTL updates we need to create a new cache with the new TTL
                # For simplicity, we'll just use the default TTL for this implementation
                pass
            self.cache[key] = value
    
    async def delete(self, key: str):
        """Delete a key from the cache"""
        async with self.lock:
            if key in self.cache:
                del self.cache[key]
    
    async def clear(self):
        """Clear all cache"""
        async with self.lock:
            self.cache.clear()

# Global cache instance
cache = InMemoryCache(maxsize=1000, ttl=3600)  # 1000 items, 1 hour TTL