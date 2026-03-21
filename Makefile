# 物品管理系统 Makefile

.PHONY: help install start stop restart logs clean test build docker-up docker-down docker-logs

# 默认目标
.DEFAULT_GOAL := help

# 帮助信息
help:
	@echo "物品管理系统 - 可用命令"
	@echo ""
	@echo "Docker 相关:"
	@echo "  docker-up       启动所有 Docker 服务"
	@echo "  docker-down     停止所有 Docker 服务"
	@echo "  docker-logs     查看 Docker 日志"
	@echo "  docker-clean    清理 Docker 数据（包括数据卷）"
	@echo "  docker-status   查看 Docker 服务状态"
	@echo ""
	@echo "后端服务:"
	@echo "  backend-build   编译后端项目"
	@echo "  backend-test    运行后端测试"
	@echo "  backend-run     运行后端服务"
	@echo "  backend-clean   清理后端构建文件"
	@echo ""
	@echo "AI 服务:"
	@echo "  ai-install      安装 AI 服务依赖"
	@echo "  ai-run          运行 AI 服务"
	@echo "  ai-test         运行 AI 服务测试"
	@echo ""
	@echo "数据库:"
	@echo "  db-migrate      运行数据库迁移"
	@echo "  db-reset        重置数据库"
	@echo ""
	@echo "其他:"
	@echo "  install         安装所有依赖"
	@echo "  clean           清理所有构建文件"
	@echo "  test            运行所有测试"
	@echo ""

# Docker 相关命令
docker-up:
	@echo "启动 Docker 服务..."
	cd docker && ./start.sh start

docker-down:
	@echo "停止 Docker 服务..."
	cd docker && ./start.sh stop

docker-logs:
	cd docker && ./start.sh logs

docker-clean:
	@echo "⚠️  警告：此操作将删除所有数据！"
	@read -p "确认继续？(y/N): " confirm && [ "$$confirm" = "y" ] && cd docker && ./start.sh clean

docker-status:
	cd docker && ./start.sh status

docker-restart:
	cd docker && ./start.sh restart

# 后端相关命令
backend-build:
	@echo "编译后端项目..."
	cd services/backend && mvn clean compile

backend-test:
	@echo "运行后端测试..."
	cd services/backend && mvn test

backend-run:
	@echo "检查环境..."
	@lsof -i :8080 > /dev/null 2>&1 && echo "❌ 端口 8080 已被占用，请先运行: make backend-stop" && exit 1 || echo "✅ 端口 8080 可用"
	@echo "运行后端服务（开发环境）..."
	cd services/backend && /opt/maven/apache-maven-3.9.12/bin/mvn spring-boot:run \
		-Dspring-boot.run.arguments='--spring.profiles.active=dev --server.port=8080'

backend-stop:
	@echo "停止后端服务..."
	@pkill -9 -f spring-boot || echo "没有运行的后端服务"
	@echo "✅ 后端服务已停止"

backend-restart: backend-stop
	@sleep 2
	@$(MAKE) backend-run

backend-status:
	@echo "检查后端服务状态..."
	@lsof -i :8080 > /dev/null 2>&1 && echo "✅ 后端服务正在运行 (端口 8080)" || echo "❌ 后端服务未运行"
	@curl -s http://localhost:8080/api/actuator/health > /dev/null 2>&1 && echo "✅ 健康检查通过" || echo "❌ 健康检查失败"

backend-clean:
	@echo "清理后端构建文件..."
	cd services/backend && mvn clean

backend-package:
	@echo "打包后端项目..."
	cd services/backend && mvn clean package -DskipTests

# AI 服务相关命令
ai-install:
	@echo "安装 AI 服务依赖..."
	cd services/ai-service && pip install -r requirements.txt

ai-run:
	@echo "运行 AI 服务..."
	cd services/ai-service && uvicorn src.main:app --reload --host 0.0.0.0 --port 8000

ai-test:
	@echo "运行 AI 服务测试..."
	cd services/ai-service && pytest

ai-lint:
	@echo "代码检查..."
	cd services/ai-service && black src/ tests/ && isort src/ tests/

# 数据库相关命令
db-migrate:
	@echo "运行数据库迁移..."
	cd services/backend && mvn flyway:migrate

db-reset:
	@echo "重置数据库..."
	cd services/backend && mvn flyway:clean flyway:migrate

# 通用命令
install: backend-build ai-install
	@echo "所有依赖安装完成"

clean: backend-clean
	@echo "清理完成"

test: backend-test ai-test
	@echo "所有测试完成"

# 快速开发命令
dev: docker-up
	@echo "等待服务启动..."
	@sleep 10
	@echo "启动开发环境..."
	@make backend-run &

# 生产构建
prod-build: backend-package
	@echo "生产环境构建完成"
