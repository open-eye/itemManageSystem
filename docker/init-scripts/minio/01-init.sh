#!/bin/bash
set -e

# MinIO 初始化脚本
# 此脚本在 MinIO 容器首次启动时执行

# 等待 MinIO 服务启动
sleep 10

# 配置 mc 客户端
mc alias set myminio http://localhost:9000 "$MINIO_ROOT_USER" "$MINIO_ROOT_PASSWORD"

# 创建存储桶
mc mb myminio/item-images --ignore-existing

# 设置存储桶策略（公开读取）
mc anonymous set download myminio/item-images

# 输出初始化完成信息
echo "MinIO initialization completed successfully"
