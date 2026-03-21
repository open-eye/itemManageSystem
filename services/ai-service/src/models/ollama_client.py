"""
Ollama 客户端封装
"""
import httpx
from typing import Dict, Any, Optional
import logging

from src.config.settings import settings

logger = logging.getLogger(__name__)


class OllamaClient:
    """Ollama API 客户端"""

    def __init__(self):
        self.base_url = settings.ollama_host
        self.model = settings.ollama_model
        self.timeout = settings.ollama_timeout

    async def generate(
        self,
        prompt: str,
        image_base64: Optional[str] = None
    ) -> Dict[str, Any]:
        """
        调用 Ollama 生成接口

        Args:
            prompt: 提示词
            image_base64: Base64 编码的图片（可选）

        Returns:
            生成结果
        """
        url = f"{self.base_url}/api/generate"

        payload = {
            "model": self.model,
            "prompt": prompt,
            "stream": False
        }

        # 如果有图片，添加到 payload
        if image_base64:
            # 移除 data:image/jpeg;base64, 前缀
            if "," in image_base64:
                image_base64 = image_base64.split(",")[1]
            payload["images"] = [image_base64]

        try:
            async with httpx.AsyncClient(timeout=self.timeout) as client:
                response = await client.post(url, json=payload)
                response.raise_for_status()
                return response.json()
        except httpx.HTTPStatusError as e:
            logger.error(f"Ollama HTTP error: {e}")
            raise
        except httpx.RequestError as e:
            logger.error(f"Ollama request error: {e}")
            raise

    async def check_health(self) -> bool:
        """
        检查 Ollama 服务是否可用

        Returns:
            服务是否健康
        """
        url = f"{self.base_url}/api/tags"

        try:
            async with httpx.AsyncClient(timeout=5) as client:
                response = await client.get(url)
                return response.status_code == 200
        except Exception as e:
            logger.error(f"Ollama health check failed: {e}")
            return False

    async def list_models(self) -> Dict[str, Any]:
        """
        列出可用的模型

        Returns:
            模型列表
        """
        url = f"{self.base_url}/api/tags"

        try:
            async with httpx.AsyncClient(timeout=5) as client:
                response = await client.get(url)
                response.raise_for_status()
                return response.json()
        except Exception as e:
            logger.error(f"Failed to list Ollama models: {e}")
            raise
