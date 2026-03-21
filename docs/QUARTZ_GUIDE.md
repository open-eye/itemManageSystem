# Quartz Scheduler 配置指南

## 概述

本文档说明如何在物品管理系统中配置和使用 Quartz Scheduler。

## 架构设计

### Schema 隔离

Quartz 使用独立的 Schema (`quartz`) 来存储任务和触发器数据，与业务数据分离。

```
PostgreSQL 数据库
├── public schema          # 业务数据表
│   ├── users
│   ├── categories
│   ├── items
│   └── reminders
└── quartz schema          # Quartz 调度器表
    ├── QRTZ_JOB_DETAILS
    ├── QRTZ_TRIGGERS
    ├── QRTZ_CRON_TRIGGERS
    └── ...
```

### 为什么使用独立 Schema？

1. **数据隔离**：业务数据和调度数据分离
2. **权限控制**：可以为不同的 Schema 设置不同的权限
3. **备份策略**：可以分别备份业务数据和调度数据
4. **性能优化**：可以针对不同 Schema 进行独立的性能调优

## 数据库迁移

### Flyway 迁移脚本

位置：`src/main/resources/db/migration/V6__Create_Quartz_Tables.sql`

执行时机：首次启动应用时，Flyway 自动执行

### 验证迁移

```bash
# 运行验证脚本
./scripts/verify-quartz.sh

# 或手动验证
docker exec -it item-manager-postgres psql -U item_manager -d item_manager

# 查看 quartz schema 中的表
\dt quartz.*

# 查看特定表结构
\d quartz.qrtz_job_details
```

## 配置说明

### application.yml（生产环境）

```yaml
spring.quartz:
  job-store-type: jdbc
  jdbc:
    initialize-schema: never      # 生产环境不自动初始化
    schema: quartz                 # 使用 quartz schema
  properties:
    org:
      quartz:
        scheduler:
          instanceName: ItemManagerScheduler
          instanceId: AUTO
          skipUpdateCheck: true
        jobStore:
          class: org.quartz.impl.jdbcjobstore.JobStoreTX
          driverDelegateClass: org.quartz.impl.jdbcjobstore.PostgreSQLDelegate
          useProperties: false
          tablePrefix: QRTZ_       # 表前缀
          isClustered: true         # 支持集群
          clusterCheckinInterval: 10000
          misfireThreshold: 60000
        threadPool:
          class: org.quartz.simpl.SimpleThreadPool
          threadCount: 5
          threadPriority: 5
```

### application-dev.yml（开发环境）

```yaml
spring.quartz:
  job-store-type: jdbc
  jdbc:
    initialize-schema: always      # 开发环境自动初始化
  properties:
    org:
      quartz:
        scheduler:
          instanceName: ItemManagerScheduler_Dev
        jobStore:
          isClustered: false        # 开发环境不使用集群
        threadPool:
          threadCount: 3            # 减少线程数
```

## 预定义任务

### 1. 过期提醒任务 (ExpirationReminderJob)

**功能**：每天检查即将过期的物品，发送提醒通知

**执行时间**：每天凌晨 2:00

**Cron 表达式**：`0 0 2 * * ?`

**实现**：
```java
@Slf4j
@Component
public class ExpirationReminderJob implements Job {
    @Override
    public void execute(JobExecutionContext context) {
        // 查询即将过期的物品
        // 发送提醒通知
    }
}
```

### 2. 数据清理任务 (DataCleanupJob)

**功能**：清理孤立图片和过期验证码

**执行时间**：每天凌晨 3:00

**Cron 表达式**：`0 0 3 * * ?`

**实现**：
```java
@Slf4j
@Component
public class DataCleanupJob implements Job {
    @Override
    public void execute(JobExecutionContext context) {
        // 清理孤立图片
        // 清理过期验证码
    }
}
```

## 如何添加新的定时任务

### 步骤 1：创建 Job 类

```java
@Slf4j
@Component
public class MyCustomJob implements Job {

    @Autowired
    private SomeService someService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("执行自定义任务...");

        try {
            // 执行任务逻辑
            someService.doSomething();

            log.info("任务执行成功");
        } catch (Exception e) {
            log.error("任务执行失败", e);
            throw new JobExecutionException(e);
        }
    }
}
```

### 步骤 2：在 QuartzConfig 中注册

```java
@Configuration
public class QuartzConfig {

    @Bean
    public JobDetail myCustomJobDetail() {
        return JobBuilder.newJob(MyCustomJob.class)
                .withIdentity("myCustomJob", "custom-jobs")
                .withDescription("自定义任务描述")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger myCustomTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(myCustomJobDetail())
                .withIdentity("myCustomTrigger", "custom-triggers")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 4 * * ?")) // 每天凌晨 4:00
                .build();
    }
}
```

### 步骤 3：测试任务

```bash
# 启动应用
make backend-run

# 查看日志
tail -f logs/spring.log | grep "Quartz"

# 检查任务是否注册成功
# 访问：http://localhost:8080/api/actuator/scheduledtasks
```

## Cron 表达式参考

### 格式
```
秒 分 时 日 月 周 [年]
*  *  *  *  *  *   *
```

### 常用示例

| 表达式 | 说明 |
|--------|------|
| `0 0 2 * * ?` | 每天凌晨 2:00 |
| `0 0 */2 * * ?` | 每 2 小时 |
| `0 0 12 * * MON-FRI` | 工作日中午 12:00 |
| `0 0 0 1 * ?` | 每月 1 日午夜 |
| `0 0/5 * * * ?` | 每 5 分钟 |
| `0 0 0 * * ?` | 每天午夜 |

### 在线生成器

- [Cron 表达式生成器](https://crontab.guru/)
- [Quartz Cron Generator](http://www.quartz-scheduler.org/documentation/quartz-2.3.0/tutorials/crontrigger.html)

## 监控和管理

### Actuator 端点

```bash
# 查看所有定时任务
curl http://localhost:8080/api/actuator/scheduledtasks

# 查看 Quartz 详情
curl http://localhost:8080/api/actuator/quartz
```

### 数据库查询

```sql
-- 查看所有作业
SELECT * FROM quartz.QRTZ_JOB_DETAILS;

-- 查看所有触发器
SELECT
    trigger_name,
    trigger_group,
    trigger_state,
    next_fire_time,
    prev_fire_time
FROM quartz.QRTZ_TRIGGERS;

-- 查看下次执行时间
SELECT
    trigger_name,
    to_timestamp(next_fire_time/1000) as next_fire
FROM quartz.QRTZ_TRIGGERS
ORDER BY next_fire_time;

-- 查看正在执行的任务
SELECT * FROM quartz.QRTZ_FIRED_TRIGGERS;
```

## 故障排查

### 问题 1：任务没有执行

**检查步骤**：
1. 检查日志中是否有错误
2. 检查任务状态
   ```sql
   SELECT trigger_state FROM quartz.QRTZ_TRIGGERS WHERE trigger_name = 'expirationReminderTrigger';
   ```
3. 检查 Cron 表达式是否正确
4. 检查 Job 类是否被 Spring 管理（@Component）

### 问题 2：任务执行失败

**检查步骤**：
1. 查看异常日志
2. 检查依赖的服务是否正常
3. 检查数据库连接

### 问题 3：集群任务重复执行

**解决方案**：
1. 确保 `isClustered: true`
2. 确保所有实例使用相同的数据库
3. 确保服务器时间同步

## 最佳实践

1. **任务幂等性**：确保任务可以重复执行
2. **异常处理**：捕获并记录所有异常
3. **日志记录**：记录任务开始、结束和关键步骤
4. **性能监控**：监控任务执行时间
5. **资源清理**：确保任务执行完成后释放资源

## 相关文件

- **迁移脚本**：`src/main/resources/db/migration/V6__Create_Quartz_Tables.sql`
- **配置类**：`src/main/java/com/itemmanager/config/QuartzConfig.java`
- **Job 类**：`src/main/java/com/itemmanager/infrastructure/scheduler/`
- **配置文件**：`src/main/resources/application.yml`
- **验证脚本**：`scripts/verify-quartz.sh`

## 参考资料

- [Quartz Scheduler 官方文档](http://www.quartz-scheduler.org/)
- [Spring Boot Quartz 集成](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.quartz)
- [PostgreSQL Schema 文档](https://www.postgresql.org/docs/current/ddl-schemas.html)
