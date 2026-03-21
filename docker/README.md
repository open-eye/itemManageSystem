# Docker Compose 配置说明

## 快速开始

### 1. 环境准备

确保已安装以下软件：
- Docker Engine 20.10+
- Docker Compose 2.0+

### 2. 配置环境变量

```bash
# 复制环境变量模板
cd docker
cp ../.env.example ../.env

# 编辑 .env 文件，根据需要修改配置
vim ../.env
```

### 3. 启动服务

**方式一：使用快速启动脚本（推荐）**

```bash
# 启动所有服务
./start.sh start

# 查看服务状态
./start.sh status

# 查看日志
./start.sh logs

# 查看特定服务日志
./start.sh logs postgres

# 停止服务
./start.sh stop

# 重启服务
./start.sh restart
```

**方式二：使用 Docker Compose 命令**

```bash
# 启动所有服务（开发环境）
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up -d

# 查看服务状态
docker-compose -f docker-compose.yml -f docker-compose.dev.yml ps

# 查看日志
docker-compose -f docker-compose.yml -f docker-compose.dev.yml logs -f

# 停止服务
docker-compose -f docker-compose.yml -f docker-compose.dev.yml down

# 停止并删除数据卷
docker-compose -f docker-compose.yml -f docker-compose.dev.yml down -v
```

## 服务说明

### 1. PostgreSQL (数据库)

- **端口**: 5432
- **用户名**: item_manager
- **密码**: item_manager_dev_password
- **数据库**: item_manager

**连接示例**:
```bash
psql -h localhost -U item_manager -d item_manager
```

### 2. Redis (缓存)

- **端口**: 6379

**连接示例**:
```bash
redis-cli -h localhost -p 6379
```

### 3. RabbitMQ (消息队列)

- **AMQP 端口**: 5672
- **管理界面**: http://localhost:15672
- **用户名**: item_manager
- **密码**: item_manager_dev_password

**管理界面**: 浏览器访问 http://localhost:15672

### 4. MinIO (对象存储)

- **API 端口**: 9000
- **控制台**: http://localhost:9001
- **用户名**: minioadmin
- **密码**: minioadmin_dev_password
- **存储桶**: item-images

**控制台**: 浏览器访问 http://localhost:9001

**mc 客户端配置**:
```bash
mc alias set myminio http://localhost:9000 minioadmin minioadmin_dev_password
mc ls myminio/
```

### 5. Meilisearch (搜索引擎)

- **端口**: 7700
- **API Key**: item_manager_meili_master_key_dev
- **健康检查**: http://localhost:7700/health

**API 示例**:
```bash
curl -X GET 'http://localhost:7700/health' \
  -H 'Authorization: Bearer item_manager_meili_master_key_dev'
```

### 6. Backend (后端服务 - 仅开发环境)

- **端口**: 8080
- **健康检查**: http://localhost:8080/api/actuator/health

### 7. AI Service (AI 服务 - 仅开发环境)

- **端口**: 8000
- **API 文档**: http://localhost:8000/docs

## 数据持久化

所有数据存储在 Docker 数据卷中：

- `postgres_data`: PostgreSQL 数据
- `redis_data`: Redis 数据
- `rabbitmq_data`: RabbitMQ 数据
- `minio_data`: MinIO 数据
- `meilisearch_data`: Meilisearch 数据

**查看数据卷**:
```bash
docker volume ls | grep item-manager
```

**备份数据**:
```bash
# PostgreSQL 备份
docker exec item-manager-postgres pg_dump -U item_manager item_manager > backup.sql

# Redis 备份
docker exec item-manager-redis redis-cli SAVE
docker cp item-manager-redis:/data/dump.rdb ./redis-backup.rdb
```

## 常见问题

### 1. 端口冲突

如果端口被占用，修改 `docker-compose.dev.yml` 中的端口映射：

```yaml
services:
  postgres:
    ports:
      - "5433:5432"  # 将本地端口改为 5433
```

### 2. 权限问题

Linux 系统可能需要将当前用户添加到 docker 组：

```bash
sudo usermod -aG docker $USER
newgrp docker
```

### 3. 内存不足

如果内存不足，可以调整 Docker 的内存限制：

```yaml
services:
  postgres:
    deploy:
      resources:
        limits:
          memory: 512M
```

### 4. 服务健康检查失败

查看服务日志：

```bash
docker-compose logs postgres
docker-compose logs redis
# ...
```

### 5. 重置所有数据

**⚠️ 警告：此操作将删除所有数据！**

```bash
./start.sh clean
# 或
docker-compose -f docker-compose.yml -f docker-compose.dev.yml down -v
```

## 生产环境部署

生产环境部署时需要注意：

1. **修改所有默认密码**
2. **配置 SSL/TLS**
3. **设置资源限制**
4. **配置备份策略**
5. **启用日志收集**
6. **配置监控告警**

创建 `docker-compose.prod.yml` 覆盖生产配置：

```yaml
version: '3.8'

services:
  postgres:
    environment:
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
    deploy:
      resources:
        limits:
          memory: 2G
```

## 监控和日志

### 查看容器状态

```bash
docker-compose ps
docker stats
```

### 查看日志

```bash
# 所有服务日志
docker-compose logs -f

# 特定服务日志
docker-compose logs -f postgres
docker-compose logs -f backend
```

### 进入容器

```bash
# PostgreSQL
docker exec -it item-manager-postgres psql -U item_manager -d item_manager

# Redis
docker exec -it item-manager-redis redis-cli

# Backend
docker exec -it item-manager-backend-dev bash
```

## 网络配置

所有服务都在 `item-manager-network` 网络中，可以通过服务名称互相访问：

- `postgres:5432`
- `redis:6379`
- `rabbitmq:5672`
- `minio:9000`
- `meilisearch:7700`

## 下一步

1. 启动所有中间件服务
2. 运行数据库迁移
3. 启动后端应用
4. 启动前端应用
5. 访问应用

## 技术支持

如有问题，请查看：
- Docker 日志: `docker-compose logs`
- 服务健康检查: `docker inspect <container_name>`
- 网络连接: `docker network inspect item-manager-network`
