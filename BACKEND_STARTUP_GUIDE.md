# 后端项目启动完整指南

## 前置条件

1. ✅ Java 21 已安装
2. ✅ Maven 3.9.12 已配置
3. ✅ Docker 容器已启动（PostgreSQL, Redis, RabbitMQ, MinIO, Meilisearch）

## 快速启动步骤

### 方式一：使用 Makefile（推荐）

```bash
# 1. 进入项目根目录
cd /data/projects/AiProjects/newSpecProject

# 2. 启动 Docker 容器（如未启动）
make docker-up

# 3. 等待服务启动（约 10 秒）
sleep 10

# 4. 检查服务状态
make docker-status

# 5. 启动后端服务
make backend-run
```

### 方式二：手动启动

```bash
# 1. 确保 Docker 容器已启动
cd /data/projects/AiProjects/newSpecProject/docker
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up -d

# 2. 等待 PostgreSQL 就绪
docker exec item-manager-postgres pg_isready -U item_manager

# 3. 手动运行数据库迁移（首次启动）
cd /data/projects/AiProjects/newSpecProject/services/backend
/opt/maven/apache-maven-3.9.12/bin/mvn flyway:clean flyway:migrate

# 4. 启动后端服务
/opt/maven/apache-maven-3.9.12/bin/mvn spring-boot:run
```

### 方式三：IDEA 启动（开发环境）

1. **配置运行参数**:
   - Main class: `com.itemmanager.ItemManagerApplication`
   - VM options: `-Dspring.profiles.active=dev`
   - Working directory: `/data/projects/AiProjects/newSpecProject/services/backend`

2. **首次启动前需要手动迁移数据库**:
   ```bash
   cd /data/projects/AiProjects/newSpecProject/services/backend
   /opt/maven/apache-maven-3.9.12/bin/mvn flyway:clean flyway:migrate
   ```

3. **在 IDEA 中点击运行按钮**

## 数据库迁移管理

### 查看迁移状态

```bash
cd services/backend
mvn flyway:info
```

### 手动运行迁移

```bash
mvn flyway:migrate
```

### 重置数据库（⚠️ 会删除所有数据）

```bash
mvn flyway:clean flyway:migrate
```

## 访问地址

启动成功后，可以访问：

- **API 健康检查**: http://localhost:8080/api/actuator/health
- **API 文档**: http://localhost:8080/api/swagger-ui.html (待实现)
- **PostgreSQL**: localhost:5432
- **Redis**: localhost:6379
- **RabbitMQ 管理**: http://localhost:15672
- **MinIO 控制台**: http://localhost:9001
- **Meilisearch**: http://localhost:7700

## 默认凭据（开发环境）

- **PostgreSQL**:
  - 用户名: `item_manager`
  - 密码: `item_manager_dev_password`
  - 数据库: `item_manager`

- **RabbitMQ**:
  - 用户名: `item_manager`
  - 密码: `item_manager_dev_password`

- **MinIO**:
  - 用户名: `minioadmin`
  - 密码: `minioadmin_dev_password`

- **Meilisearch**:
  - API Key: `item_manager_meili_master_key_dev`

## 常见问题

### 1. 端口被占用

检查端口占用：
```bash
lsof -i :8080  # 后端
lsof -i :5432  # PostgreSQL
lsof -i :6379  # Redis
```

停止占用的进程或修改端口配置。

### 2. 数据库连接失败

检查 PostgreSQL 是否运行：
```bash
docker ps | grep postgres
docker exec item-manager-postgres pg_isready -U item_manager
```

### 3. Flyway 迁移失败

重置数据库：
```bash
cd services/backend
mvn flyway:clean flyway:migrate
```

### 4. 依赖下载失败

清理 Maven 缓存并重新下载：
```bash
rm -rf /cache/maven/repository
mvn clean install
```

## 开发建议

### 热重载（已启用）

后端服务已启用 Spring DevTools，修改代码后会自动重启。

### 日志查看

```bash
# 查看后端日志
make backend-logs

# 或直接查看 Docker 日志
docker logs item-manager-backend-dev -f
```

### 数据库管理

```bash
# 连接 PostgreSQL
docker exec -it item-manager-postgres psql -U item_manager -d item_manager

# 查看所有表
\dt

# 查看表结构
\d items

# 退出
\q
```

## 下一步

1. ✅ 后端服务启动成功
2. ⏳ 实现 Repository 层
3. ⏳ 实现 Service 层
4. ⏳ 实现 Controller 层
5. ⏳ 启动 AI 服务
6. ⏳ 开发前端界面

## 技术支持

如遇到其他问题，请检查：
1. Docker 日志: `docker logs <container-name>`
2. 应用日志: 控制台输出
3. 数据库日志: `docker logs item-manager-postgres`
