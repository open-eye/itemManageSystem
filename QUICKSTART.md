# 物品管理系统快速开始指南

## 系统要求

- **操作系统**: Linux / macOS / Windows (WSL2)
- **Docker**: 20.10+
- **Docker Compose**: 2.0+
- **Java**: 21 (用于本地开发)
- **Maven**: 3.9+ (用于本地开发)
- **Python**: 3.11+ (用于 AI 服务本地开发)

## 快速开始（5 分钟）

### 1. 克隆项目

```bash
git clone <repository-url>
cd newSpecProject
```

### 2. 配置环境变量

```bash
# 复制环境变量模板
cp .env.example .env

# 编辑 .env 文件（可选，使用默认配置即可）
vim .env
```

### 3. 启动中间件服务

```bash
# 方式一：使用 Makefile（推荐）
make docker-up

# 方式二：使用启动脚本
cd docker
./start.sh start

# 方式三：使用 Docker Compose 命令
docker-compose -f docker/docker-compose.yml -f docker/docker-compose.dev.yml up -d
```

### 4. 检查服务状态

```bash
# 查看服务状态
make docker-status

# 或
docker-compose -f docker/docker-compose.yml -f docker/docker-compose.dev.yml ps
```

### 5. 访问服务

| 服务 | 地址 | 说明 |
|------|------|------|
| PostgreSQL | `localhost:5432` | 数据库 |
| Redis | `localhost:6379` | 缓存 |
| RabbitMQ | `http://localhost:15672` | 消息队列管理界面 |
| MinIO | `http://localhost:9001` | 对象存储控制台 |
| Meilisearch | `http://localhost:7700` | 搜索引擎 |

**默认凭据**:
- PostgreSQL: `item_manager` / `item_manager_dev_password`
- RabbitMQ: `item_manager` / `item_manager_dev_password`
- MinIO: `minioadmin` / `minioadmin_dev_password`
- Meilisearch API Key: `item_manager_meili_master_key_dev`

## 开发指南

### 后端服务开发

```bash
# 编译项目
make backend-build

# 运行测试
make backend-test

# 启动服务（需要先启动中间件）
make backend-run

# 或使用 Maven 直接运行
cd services/backend
mvn spring-boot:run
```

**访问地址**:
- API: http://localhost:8080/api
- 健康检查: http://localhost:8080/api/actuator/health
- API 文档: http://localhost:8080/api/swagger-ui.html

### AI 服务开发

```bash
# 安装依赖
make ai-install

# 启动服务（需要 Ollama 环境）
make ai-run

# 或使用 uvicorn 直接运行
cd services/ai-service
uvicorn src.main:app --reload --port 8000
```

**访问地址**:
- API: http://localhost:8000
- API 文档: http://localhost:8000/docs
- 健康检查: http://localhost:8000/health

### 数据库迁移

```bash
# 查看迁移状态
cd services/backend
mvn flyway:info

# 运行迁移
make db-migrate

# 重置数据库（⚠️ 会删除所有数据）
make db-reset
```

## 常用命令

### Docker 管理

```bash
make docker-up        # 启动所有服务
make docker-down      # 停止所有服务
make docker-status    # 查看服务状态
make docker-logs      # 查看日志
make docker-clean     # 清理所有数据
```

### 开发命令

```bash
make install          # 安装所有依赖
make test             # 运行所有测试
make clean            # 清理构建文件
make dev              # 启动开发环境
```

### 后端命令

```bash
make backend-build    # 编译后端
make backend-test     # 运行测试
make backend-run      # 运行服务
make backend-clean    # 清理构建
```

### AI 服务命令

```bash
make ai-install       # 安装依赖
make ai-run           # 运行服务
make ai-test          # 运行测试
```

## 项目结构

```
.
├── services/
│   ├── backend/              # Java 后端服务
│   │   ├── src/
│   │   ├── pom.xml
│   │   └── ...
│   └── ai-service/           # Python AI 服务
│       ├── src/
│       ├── requirements.txt
│       └── ...
├── clients/
│   ├── web/                  # Web 前端（待开发）
│   └── mobile/               # 移动端（待开发）
├── docker/
│   ├── docker-compose.yml    # 基础配置
│   ├── docker-compose.dev.yml # 开发环境配置
│   ├── start.sh              # 快速启动脚本
│   └── init-scripts/         # 初始化脚本
├── monitoring/               # 监控配置（待开发）
├── .env.example              # 环境变量模板
├── Makefile                  # Make 命令
└── README.md
```

## 常见问题

### 1. 端口冲突

如果端口被占用，修改 `docker/docker-compose.dev.yml` 中的端口映射。

### 2. 权限问题（Linux）

```bash
sudo usermod -aG docker $USER
newgrp docker
```

### 3. 服务健康检查失败

```bash
# 查看日志
make docker-logs

# 重启服务
make docker-restart
```

### 4. 数据库连接失败

确保 PostgreSQL 服务已启动：

```bash
docker-compose -f docker/docker-compose.yml -f docker/docker-compose.dev.yml ps postgres
```

### 5. Java 版本不匹配

项目需要 Java 21，检查 Java 版本：

```bash
java -version
```

如果版本不对，安装 Java 21：

```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-21-jdk

# 或使用 SDKMAN
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk install java 21.0.2-tem
```

## 下一步

1. ✅ 启动中间件服务
2. ✅ 运行数据库迁移
3. ⏳ 启动后端服务
4. ⏳ 启动 AI 服务
5. ⏳ 开发前端界面
6. ⏳ 集成测试

## 技术支持

遇到问题？查看：
- [Docker 配置说明](docker/README.md)
- [API 文档](http://localhost:8080/api/swagger-ui.html)
- 项目 Issue: <repository-url>/issues
