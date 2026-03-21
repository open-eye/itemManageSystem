"""
识别相关的 Pydantic 模型
"""
from typing import List, Optional
from pydantic import BaseModel, Field
from datetime import datetime


class ImageRecognitionRequest(BaseModel):
    """图像识别请求"""

    image_base64: Optional[str] = Field(
        None,
        description="Base64 编码的图片数据"
    )
    image_url: Optional[str] = Field(
        None,
        description="图片 URL"
    )

    class Config:
        json_schema_extra = {
            "example": {
                "image_base64": "data:image/jpeg;base64,/9j/4AAQSkZJRg...",
                "image_url": None
            }
        }


class RecognizedItem(BaseModel):
    """识别出的物品"""

    name: str = Field(..., description="物品名称", min_length=1, max_length=100)
    category: str = Field(..., description="物品类别", min_length=1, max_length=50)
    confidence: float = Field(..., description="识别置信度", ge=0.0, le=1.0)

    class Config:
        json_schema_extra = {
            "example": {
                "name": "牛奶",
                "category": "食品",
                "confidence": 0.95
            }
        }


class DateExtraction(BaseModel):
    """提取的日期信息"""

    expiration_date: Optional[str] = Field(
        None,
        description="过期日期（YYYY-MM-DD 格式）"
    )
    production_date: Optional[str] = Field(
        None,
        description="生产日期（YYYY-MM-DD 格式）"
    )
    purchase_date: Optional[str] = Field(
        None,
        description="购买日期（YYYY-MM-DD 格式）"
    )

    class Config:
        json_schema_extra = {
            "example": {
                "expiration_date": "2026-12-31",
                "production_date": "2026-01-01",
                "purchase_date": None
            }
        }


class ImageRecognitionResponse(BaseModel):
    """图像识别响应"""

    success: bool = Field(..., description="识别是否成功")
    items: List[RecognizedItem] = Field(
        default_factory=list,
        description="识别出的物品列表"
    )
    dates: Optional[DateExtraction] = Field(
        None,
        description="提取的日期信息"
    )
    suggestions: List[str] = Field(
        default_factory=list,
        description="建议的类别列表（最多3个）"
    )
    error: Optional[str] = Field(None, description="错误信息")
    processing_time_ms: float = Field(..., description="处理时间（毫秒）")

    class Config:
        json_schema_extra = {
            "example": {
                "success": True,
                "items": [
                    {
                        "name": "牛奶",
                        "category": "食品",
                        "confidence": 0.95
                    }
                ],
                "dates": {
                    "expiration_date": "2026-12-31",
                    "production_date": None,
                    "purchase_date": None
                },
                "suggestions": ["食品", "饮料", "乳制品"],
                "error": None,
                "processing_time_ms": 1234.56
            }
        }


class HealthCheckResponse(BaseModel):
    """健康检查响应"""

    status: str = Field(..., description="服务状态")
    version: str = Field(..., description="服务版本")
    ollama_status: str = Field(..., description="Ollama 服务状态")
    timestamp: datetime = Field(default_factory=datetime.utcnow)

    class Config:
        json_schema_extra = {
            "example": {
                "status": "healthy",
                "version": "1.0.0",
                "ollama_status": "connected",
                "timestamp": "2026-03-10T12:00:00Z"
            }
        }
