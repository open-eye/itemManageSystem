# Java 进程启动故障排查指南

## 问题 1：端口被占用 ✅ 已解决

### 症状
```
Web server failed to start. Port 8080 was already in use.
```

### 解决方案
```bash
# 查找占用端口的进程
lsof -i :8080

# 停止进程（替换 PID）
kill -9 <PID>

# 或者使用一键清理
pkill -9 -f item-manager
```

## 问题 2：数据库连接失败

### 症状
```
Unable to obtain connection from database
FATAL: password authentication failed
```

### 排查步骤

**1. 检查 Docker 容器状态**
```bash
docker ps | grep postgres
```

**期望输出**:
```
item-manager-postgres   Up 35 minutes (healthy)
```

**2. 检查数据库连接**
```bash
docker exec item-manager-postgres psql -U item_manager -d item_manager -c "SELECT 1"
```

**3. 验证密码**
```bash
# 查看 application-dev.yml 中的密码
cat src/main/resources/application-dev.yml | grep password

# 应该是: item_manager_dev_password
```

**4. 测试连接**
```bash
psql -h localhost -U item_manager -d item_manager
# 密码: item_manager_dev_password
```

## 问题 3：Flyway 迁移失败

### 症状
```
Migration V2__Create_Categories_Table.sql failed
relation "users" does not exist
```

### 解决方案

**方式 1：重置数据库**
```bash
# 进入项目目录
cd /data/projects/AiProjects/newSpecProject/services/backend

# 清理并重新迁移
/opt/maven/apache-maven-3.9.12/bin/mvn flyway:clean flyway:migrate \
  -Dflyway.url=jdbc:postgresql://localhost:5432/item_manager \
  -Dflyway.user=item_manager \
  -Dflyway.password=item_manager_dev_password
```

**方式 2：手动清理**
```bash
# 连接数据库
docker exec -it item-manager-postgres psql -U item_manager -d item_manager

# 删除所有表
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;

# 退出
\q

# 重新启动应用，Flyway 会自动迁移
```

## 问题 4：Java 版本错误

### 症状
```
Unsupported class file major version 65
```

### 排查
```bash
# 检查 Java 版本
java -version
javac -version

# 应该是: openjdk version "21.x.x"
```

### 解决方案
```bash
# 安装 Java 21
sudo apt update
sudo apt install openjdk-21-jdk

# 设置 JAVA_HOME
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH=$JAVA_HOME/bin:$PATH

# 验证
java -version
```

## 问题 5：依赖下载失败

### 症状
```
Could not resolve dependencies
Checksum validation failed
```

### 解决方案
```bash
# 清理 Maven 缓存
rm -rf /cache/maven/repository

# 重新下载
/opt/maven/apache-maven-3.9.12/bin/mvn clean install -U
```

## 问题 6：Redis 连接失败

### 症状
```
Unable to connect to Redis
```

### 排查
```bash
# 检查 Redis 容器
docker ps | grep redis

# 测试连接
redis-cli -h localhost ping
```

### 解决方案
```bash
# 重启 Redis 容器
docker restart item-manager-redis
```

## 快速启动步骤（无问题）

### 1. 检查环境
```bash
cd /data/projects/AiProjects/newSpecProject/services/backend

# 检查 Docker
docker ps | grep item-manager

# 检查端口
lsof -i :8080

# 检查 Java
java -version
```

### 2. 启动服务

**方式 A：使用启动脚本**
```bash
./start-dev.sh
```

**方式 B：使用 Maven**
```bash
/opt/maven/apache-maven-3.9.12/bin/mvn spring-boot:run \
  -Dspring-boot.run.arguments='--spring.profiles.active=dev'
```

**方式 C：使用 Makefile**
```bash
cd /data/projects/AiProjects/newSpecProject
make backend-run
```

### 3. 验证启动

**检查日志**:
```bash
# 应该看到:
# Started ItemManagerApplication in X.XXX seconds
# Tomcat started on port 8080 (http)
```

**访问健康检查**:
```bash
curl http://localhost:8080/api/actuator/health

# 期望输出:
# {"status":"UP"}
```

## 常用命令

### 停止所有 Java 进程
```bash
pkill -9 -f spring-boot
```

### 查看应用日志
```bash
# 实时查看
tail -f logs/spring.log

# 或者在启动时直接查看
mvn spring-boot:run | grep -E "ERROR|Started|Exception"
```

### 重启所有服务
```bash
# 停止所有
pkill -9 -f java
docker stop $(docker ps -q --filter "name=item-manager")

# 启动 Docker
cd /data/projects/AiProjects/newSpecProject/docker
./start.sh start

# 等待服务就绪
sleep 10

# 启动后端
cd ../services/backend
./start-dev.sh
```

## 成功启动的标志

```
✅ 数据库连接成功
✅ Flyway 迁移成功
✅ Redis 连接成功
✅ RabbitMQ 连接成功
✅ Tomcat 启动在 8080 端口
✅ 应用启动完成
```

## 获取帮助

如果以上方法都无法解决问题，请提供：

1. **完整的错误日志**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments='--spring.profiles.active=dev' 2>&1 | tee startup.log
```

2. **系统信息**
```bash
java -version
mvn -version
docker ps
lsof -i :8080
```

3. **数据库状态**
```bash
docker exec item-manager-postgres psql -U item_manager -d item_manager -c "\dt"
```
