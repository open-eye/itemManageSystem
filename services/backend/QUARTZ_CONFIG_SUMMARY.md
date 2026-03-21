# Quartz 配置总结

## ✅ 已完成的配置

### 1. 数据库层

#### Schema 隔离
- ✅ 独立的 `quartz` schema
- ✅ 12 张 Quartz 表已创建
- ✅ 完整的索引优化

#### 验证命令
```bash
# 检查 schema
docker exec item-manager-postgres psql -U item_manager -d item_manager -c "SELECT schema_name FROM information_schema.schemata WHERE schema_name = 'quartz';"

# 检查表
docker exec item-manager-postgres psql -U item_manager -d item_manager -c "\dt quartz.*"
```

### 2. 配置层

#### application.yml（生产环境）
```yaml
spring.quartz:
  job-store-type: jdbc
  jdbc:
    initialize-schema: never      # ✅ 禁用自动初始化
    schema: quartz                 # ✅ 使用 quartz schema
  properties:
    org.quartz:
      scheduler:
        instanceName: ItemManagerScheduler
        instanceId: AUTO
        skipUpdateCheck: true
      jobStore:
        class: org.quartz.impl.jdbcjobstore.JobStoreTX
        driverDelegateClass: org.quartz.impl.jdbcjobstore.PostgreSQLDelegate
        tablePrefix: QRTZ_
        isClustered: true              # ✅ 集群模式
        clusterCheckinInterval: 10000
        misfireThreshold: 60000
      threadPool:
        threadCount: 5                # ✅ 5个工作线程
```

#### application-dev.yml（开发环境）
```yaml
spring.quartz:
  job-store-type: jdbc
  jdbc:
    initialize-schema: never      # ✅ 禁用自动初始化
  properties:
    org.quartz:
      scheduler:
        instanceName: ItemManagerScheduler_Dev
      jobStore:
        isClustered: false           # ✅ 单机模式
        misfireThreshold: 60000
      threadPool:
        threadCount: 3               # ✅ 3个工作线程
```

### 3. 代码层

#### Job 实现类
- ✅ `ExpirationReminderJob` - 过期提醒任务
- ✅ `DataCleanupJob` - 数据清理任务

#### 配置类
- ✅ `QuartzConfig` - 注册 Job 和 Trigger

## 配置详解

### 核心配置项说明

| 配置项 | 生产环境 | 开发环境 | 说明 |
|--------|---------|---------|------|
| `job-store-type` | jdbc | jdbc | 使用数据库存储 |
| `initialize-schema` | never | never | 禁用自动初始化，使用 Flyway |
| `schema` | quartz | - | 使用 quartz schema |
| `isClustered` | true | false | 集群模式 |
| `threadCount` | 5 | 3 | 工作线程数 |
| `tablePrefix` | QRTZ_ | QRTZ_ | 表前缀 |

### 关键属性说明

#### 1. scheduler 配置
```yaml
scheduler:
  instanceName: ItemManagerScheduler    # 调度器名称
  instanceId: AUTO                      # 自动生成实例 ID
  skipUpdateCheck: true                 # 跳过更新检查
```

#### 2. jobStore 配置
```yaml
jobStore:
  class: org.quartz.impl.jdbcjobstore.JobStoreTX
  driverDelegateClass: org.quartz.impl.jdbcjobstore.PostgreSQLDelegate
  useProperties: false                  # 不使用 properties 存储
  tablePrefix: QRTZ_                    # 表前缀
  isClustered: true                     # 集群模式
  clusterCheckinInterval: 10000         # 集群检查间隔（毫秒）
  misfireThreshold: 60000               # 错过触发阈值（毫秒）
```

#### 3. threadPool 配置
```yaml
threadPool:
  class: org.quartz.simpl.SimpleThreadPool
  threadCount: 5                        # 线程数量
  threadPriority: 5                     # 线程优先级
  threadsInheritContextClassLoaderOfInitializingThread: true
```

## 预定义任务

### 任务 1：过期提醒
- **Job 类**: `ExpirationReminderJob`
- **Cron**: `0 0 2 * * ?`（每天 02:00）
- **功能**: 检查即将过期物品，发送提醒

### 任务 2：数据清理
- **Job 类**: `DataCleanupJob`
- **Cron**: `0 0 3 * * ?`（每天 03:00）
- **功能**: 清理孤立图片和过期验证码

## 启动验证

### 1. 检查日志
```bash
# 启动应用
make backend-run

# 查看日志中的 Quartz 信息
tail -f logs/spring.log | grep -i quartz
```

### 2. 检查数据库
```sql
-- 查看已注册的 Job
SELECT job_name, job_group, description
FROM quartz.QRTZ_JOB_DETAILS;

-- 查看触发器状态
SELECT trigger_name, trigger_state, next_fire_time
FROM quartz.QRTZ_TRIGGERS;

-- 查看下次执行时间
SELECT
    trigger_name,
    to_timestamp(next_fire_time/1000) as next_fire_time_readable
FROM quartz.QRTZ_TRIGGERS
ORDER BY next_fire_time;
```

### 3. 验证任务执行
```bash
# 等待任务执行后，检查日志
tail -f logs/spring.log | grep "Job"

# 检查任务执行历史（如果有配置）
SELECT * FROM quartz.QRTZ_FIRED_TRIGGERS ORDER BY fired_time DESC;
```

## 常见问题排查

### Q1: 任务没有执行
**检查步骤**：
1. 查看日志中是否有错误
2. 检查 `trigger_state` 是否为 `WAITING`
3. 验证 Cron 表达式

### Q2: 应用启动失败
**可能原因**：
1. 数据库连接失败
2. quartz schema 不存在
3. 表结构不完整

### Q3: 集群任务重复执行
**解决方案**：
1. 确保 `isClustered: true`
2. 检查数据库时间同步
3. 验证 instanceId 是否唯一

## 下一步

1. ✅ 配置已完成
2. ⏳ 实现业务逻辑（ItemRepository, ReminderService）
3. ⏳ 测试任务执行
4. ⏳ 监控和告警配置

## 相关文件

- **迁移脚本**: `src/main/resources/db/migration/V6__Create_Quartz_Tables.sql`
- **配置文件**: `src/main/resources/application.yml`, `application-dev.yml`
- **配置类**: `src/main/java/com/itemmanager/config/QuartzConfig.java`
- **Job 类**: `src/main/java/com/itemmanager/infrastructure/scheduler/`
- **使用文档**: `docs/QUARTZ_GUIDE.md`
