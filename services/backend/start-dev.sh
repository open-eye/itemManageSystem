#!/bin/bash

# 后端服务启动脚本（开发环境）

set -e

echo "================================"
echo "启动物品管理系统后端服务"
echo "================================"
echo ""

# 检查 Java 版本
echo "检查 Java 版本..."
java -version
echo ""

# 检查 PostgreSQL 是否运行
echo "检查 PostgreSQL 连接..."
if docker exec item-manager-postgres pg_isready -U item_manager > /dev/null 2>&1; then
    echo "✅ PostgreSQL 正在运行"
else
    echo "❌ PostgreSQL 未运行，请先启动 Docker 容器"
    echo "运行: cd ../../docker && ./start.sh start"
    exit 1
fi
echo ""

# 检查端口是否被占用
echo "检查端口 8080..."
if lsof -i :8080 > /dev/null 2>&1; then
    echo "❌ 端口 8080 已被占用"
    echo "占用进程:"
    lsof -i :8080
    echo ""
    echo "请先停止占用端口的进程"
    exit 1
else
    echo "✅ 端口 8080 可用"
fi
echo ""

# 启动应用
echo "启动 Spring Boot 应用..."
echo "使用配置: dev"
echo "日志级别: DEBUG"
echo ""

/opt/maven/apache-maven-3.9.12/bin/mvn spring-boot:run \
  -Dspring-boot.run.arguments='--spring.profiles.active=dev --server.port=8080' \
  -DskipTests
