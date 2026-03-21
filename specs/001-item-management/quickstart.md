# Quickstart: 物品管理系统 (Item Management System)

**分支**: `001-item-management` | **日期**: 2026-03-10

本指南提供设置开发环境和运行物品管理系统的分步说明。

---

## 前置条件

### 所需软件

| 软件 | 版本 | 用途 |
|----------|---------|---------|
| Java JDK | 21+ | 后端运行环境 |
| Maven | 3.9+ | 后端构建工具 |
| Node.js | 20+ | 前端运行环境 |
| pnpm | 8+ | 前端包管理器 |
| Python | 3.11+ | AI 服务运行环境 |
| Docker | 24+ | 容器运行环境 |
| Docker Compose | 2.20+ | 多容器编排工具 |

### 硬件要求

#### 开发环境(不包含 AI)
- CPU: 4+ 核心
- 内存: 最低 8GB,推荐 16GB
- 硬盘: 20GB 可用空间

#### 开发环境(包含 AI)
- GPU: NVIDIA RTX 4070 (16GB VRAM) 或同等性能
- 内存: 84GB 系统内存
- 硬盘: 50GB 可用空间(用于模型权重)

---

## 快速开始 (Docker Compose)

### 1. 克隆并启动所有服务

```bash
# Clone the repository
git clone https://github.com/your-org/itemManageSystem.git
cd itemManageSystem

# Start all services
docker-compose up -d

# Check service status
docker-compose ps
```

### 2. 验证服务

| 服务 | URL | 用途 |
|---------|-----|---------|
| Backend API | http://localhost:8080 | REST API |
| API 文档 (Swagger) | http://localhost:8080/swagger-ui.html | API 文档 |
| Web 客户端 | http://localhost:3000 | React 前端 |
| MinIO 控制台 | http://localhost:9001 | 对象存储 UI |
| RabbitMQ 管理界面 | http://localhost:15672 | 消息队列 UI |
| Grafana | http://localhost:3001 | 监控仪表板 |

### 3. 默认凭据

| 服务 | 用户名 | 密码 |
|---------|----------|----------|
| MinIO | minioadmin | minioadmin |
| RabbitMQ | guest | guest |
| Grafana | admin | admin |
| PostgreSQL | postgres | postgres |

---

## 手动设置(开发环境)

### 1. 基础设施服务

```bash
# Start PostgreSQL, Redis, RabbitMQ, Meilisearch, MinIO
docker-compose up -d postgres redis rabbitmq meilisearch minio

# Wait for services to be healthy
docker-compose ps
```

### 2. 后端设置

```bash
cd backend

# Build all modules
mvn clean install -DskipTests

# Run database migrations (if using Flyway)
mvn flyway:migrate

# Start the application
mvn spring-boot:run -pl api
```

**后端配置** (`backend/api/src/main/resources/application-dev.yml`):
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/itemmanager
    username: postgres
    password: postgres

  data:
    redis:
      host: localhost
      port: 6379

  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

meilisearch:
  host: http://localhost:7700
  api-key: masterKey

minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket: items

sms:
  provider: aliyun
  access-key-id: ${ALIYUN_ACCESS_KEY}
  access-key-secret: ${ALIYUN_SECRET_KEY}

jwt:
  secret: your-dev-secret-key-at-least-256-bits
  access-token-expiry: 7200 # 2 hours
  refresh-token-expiry: 2592000 # 30 days
```

### 3. AI 服务设置

```bash
cd ai-service

# Create virtual environment
python -m venv venv
source venv/bin/activate  # Linux/macOS
# or: venv\Scripts\activate  # Windows

# Install dependencies
pip install -r requirements.txt

# Install Ollama and pull LLaVA model
# See: https://ollama.ai
ollama pull llava:13b

# Start the service
uvicorn app.main:app --reload --host 0.0.0.0 --port 8001
```

**AI 服务配置** (`ai-service/.env`):
```env
OLLAMA_HOST=http://localhost:11434
OLLAMA_MODEL=llava:13b
MAX_CONCURRENT_REQUESTS=4
LOG_LEVEL=INFO
```

### 4. Web 客户端设置

```bash
cd web-client

# Install dependencies
pnpm install

# Start development server
pnpm dev
```

**Web 客户端配置** (`web-client/.env.local`):
```env
VITE_API_URL=http://localhost:8080/api/v1
VITE_WS_URL=ws://localhost:8080/ws
```

### 5. 移动客户端设置

```bash
cd mobile-client

# Install dependencies
pnpm install

# Development (H5)
pnpm dev:h5

# Development (WeChat Mini Program)
pnpm dev:mp-weixin

# Build for Android (requires HBuilderX)
# Open project in HBuilderX -> Run -> Run to Phone or Emulator
```

**移动客户端配置** (`mobile-client/.env`):
```env
VITE_API_URL=http://localhost:8080/api/v1
VITE_WS_URL=ws://localhost:8080/ws
```

---

## 开发工作流

### 运行测试

```bash
# Backend unit tests
cd backend
mvn test

# Backend integration tests
mvn verify -Pintegration-test

# AI service tests
cd ai-service
pytest

# Web client unit tests
cd web-client
pnpm test

# Web client E2E tests
pnpm test:e2e
```

### 代码质量

```bash
# Backend (Checkstyle + SpotBugs)
cd backend
mvn checkstyle:check spotbugs:check

# Web client (ESLint + Prettier)
cd web-client
pnpm lint
pnpm format

# AI service (Black + mypy)
cd ai-service
black .
mypy app
```

### 数据库迁移

```bash
cd backend

# Create new migration
mvn flyway:info  # View current state

# Apply migrations
mvn flyway:migrate

# Rollback (if needed)
mvn flyway:undo  # Requires Flyway Teams
```

---

## API 开发

### 访问 Swagger UI

1. 启动后端服务
2. 访问 http://localhost:8080/swagger-ui.html
3. 直接从 UI 测试端点

### 认证流程

1. **发送短信验证码**:
   ```
   POST /api/v1/auth/sms/send
   { "phone": "13800138000" }
   ```

2. **登录**:
   ```
   POST /api/v1/auth/login
   { "phone": "13800138000", "code": "123456" }
   ```

3. **使用 Access Token**:
   ```
   GET /api/v1/items
   Authorization: Bearer <access_token>
   ```

4. **刷新 Token**:
   ```
   POST /api/v1/auth/refresh
   { "refreshToken": "<refresh_token>" }
   ```

---

## 调试

### 后端调试

```bash
# Start with remote debugging enabled
mvn spring-boot:run -pl api -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

将 IDE 调试器连接到端口 5005。

### 前端调试

- 使用浏览器开发者工具
- React DevTools 扩展
- Redux/Zustand DevTools

### AI 服务调试

```bash
# Enable debug logging
export LOG_LEVEL=DEBUG
uvicorn app.main:app --reload --log-level debug
```

---

## 故障排除

### 常见问题

#### PostgreSQL 连接被拒绝
```bash
# Check if PostgreSQL is running
docker-compose ps postgres

# View logs
docker-compose logs postgres

# Restart service
docker-compose restart postgres
```

#### Redis 连接问题
```bash
# Test Redis connection
docker-compose exec redis redis-cli ping
# Should return: PONG
```

#### Ollama 模型无法加载
```bash
# Check Ollama status
ollama list

# Pull model again
ollama pull llava:13b

# Check GPU memory
nvidia-smi
```

#### Meilisearch 索引问题
```bash
# Check Meilisearch health
curl http://localhost:7700/health

# Reset index (development only!)
curl -X DELETE http://localhost:7700/indexes/items
```

---

## 生产环境部署

### 构建生产环境产物

```bash
# Backend JAR
cd backend
mvn clean package -DskipTests
# Output: backend/api/target/api-1.0.0.jar

# Web client static files
cd web-client
pnpm build
# Output: web-client/dist/

# AI service Docker image
cd ai-service
docker build -t itemmanager-ai-service:latest .
```

### Docker Compose 生产环境

```bash
# Use production compose file
docker-compose -f docker-compose.prod.yml up -d
```

### 环境变量(生产环境)

| 变量 | 描述 | 必需 |
|----------|-------------|----------|
| `JWT_SECRET` | JWT 签名密钥(256+ 位) | 是 |
| `DB_PASSWORD` | PostgreSQL 密码 | 是 |
| `REDIS_PASSWORD` | Redis 密码 | 是 |
| `MINIO_ROOT_PASSWORD` | MinIO 密码 | 是 |
| `ALIYUN_ACCESS_KEY` | 阿里云短信访问密钥 | 是 |
| `ALIYUN_SECRET_KEY` | 阿里云短信密钥 | 是 |
| `MEILISEARCH_API_KEY` | Meilisearch API 密钥 | 是 |

---

## 监控

### 访问 Grafana

1. 访问 http://localhost:3001
2. 使用 admin/admin 登录
3. 从 `docker/grafana/dashboards/` 导入仪表板

### 关键监控指标

- 请求延迟(p50, p95, p99)
- 错误率
- 数据库连接池使用率
- Redis 命中率
- RabbitMQ 队列深度
- AI 服务 GPU 利用率

---

## 下一步

1. 查看 [data-model.md](./data-model.md) 了解实体定义
2. 查看 [contracts/api/openapi.yaml](./contracts/api/openapi.yaml) 了解 API 规范
3. 查看 [contracts/websocket/websocket-schemas.md](./contracts/websocket/websocket-schemas.md) 了解实时同步
4. 运行 `/speckit.tasks` 生成实现任务

---

## 常用命令参考

```bash
# Start all services
docker-compose up -d

# Stop all services
docker-compose down

# View logs
docker-compose logs -f [service-name]

# Rebuild services
docker-compose up -d --build

# Clean up volumes
docker-compose down -v

# Backend
cd backend && mvn spring-boot:run -pl api

# AI Service
cd ai-service && uvicorn app.main:app --reload

# Web Client
cd web-client && pnpm dev

# Run all tests
make test  # If Makefile exists
```
