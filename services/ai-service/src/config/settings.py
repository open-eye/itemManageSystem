"""
配置管理模块
使用 pydantic-settings 管理环境变量和配置
"""
from typing import List
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """应用配置"""

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        case_sensitive=False
    )

    # 应用信息
    app_name: str = "Item Manager AI Service"
    app_version: str = "1.0.0"
    debug: bool = False

    # 服务器配置
    host: str = "0.0.0.0"
    port: int = 8000
    workers: int = 1

    # Ollama 配置
    ollama_host: str = "http://localhost:11434"
    ollama_model: str = "llava:13b"
    ollama_timeout: int = 30

    # 图像处理配置
    max_image_size_mb: int = 10
    max_image_dimension: int = 4096
    supported_formats: str = "jpg,jpeg,png"

    # OCR 配置
    ocr_enabled: bool = True
    ocr_language: str = "chi_sim+eng"

    # 日志配置
    log_level: str = "INFO"
    log_format: str = "json"

    # CORS 配置
    cors_origins: str = "http://localhost:3000,http://localhost:8080"

    # 性能配置
    max_concurrent_requests: int = 10
    request_timeout: int = 60

    @property
    def supported_formats_list(self) -> List[str]:
        """获取支持的图片格式列表"""
        return [fmt.strip().lower() for fmt in self.supported_formats.split(",")]

    @property
    def cors_origins_list(self) -> List[str]:
        """获取 CORS 允许的源列表"""
        return [origin.strip() for origin in self.cors_origins.split(",")]


# 全局配置实例
settings = Settings()
