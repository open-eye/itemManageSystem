# 任务清单：物品管理系统

**输入**：来自 `/specs/001-item-management/` 的设计文档
**前置条件**：plan.md、spec.md、data-model.md、contracts/、research.md、quickstart.md

**组织方式**：任务按用户故事分组，以便独立实现和测试每个故事。

## 格式说明：`[ID] [P?] [Story] 描述`

- **[P]**：可并行执行（不同文件，无依赖关系）
- **[Story]**：此任务所属的用户故事（例如：US1、US2、US3）
- 在描述中包含确切的文件路径

## 路径约定

- **后端**：`backend/src/main/java/com/itemmanager/`
- **AI 服务**：`ai-service/src/`
- **Web 前端**：`frontend-web/src/`
- **移动端**：`frontend-mobile/src/`
- **Docker**：`docker/`
- **测试**：`backend/src/test/`、`ai-service/tests/`、`frontend-web/tests/`

---

## 阶段 1：项目初始化（共享基础设施）

**目的**：项目初始化和基础结构

- [ ] T001 在仓库根目录按照 plan.md 创建根项目目录结构
- [ ] T002 [P] 在 backend/pom.xml 初始化后端 Maven 多模块项目
- [ ] T003 [P] 在 ai-service/pyproject.toml 和 ai-service/requirements.txt 初始化 Python AI 服务项目
- [ ] T004 [P] 在 frontend-web/package.json 使用 Vite + React + TypeScript 初始化 Web 前端项目
- [ ] T005 [P] 在 frontend-mobile/package.json 初始化移动端 Uni-app 项目
- [ ] T006 [P] 在 docker/docker-compose.yml 创建 Docker Compose 配置
- [ ] T007 [P] 在 docker/docker-compose.dev.yml 创建 Docker Compose 开发环境覆盖配置
- [ ] T008 [P] 在 docker/nginx/nginx.conf 配置 Nginx 反向代理
- [ ] T009 [P] 在 docker/prometheus/prometheus.yml 配置 Prometheus 监控
- [ ] T010 [P] 在仓库根目录为所有项目类型创建 .gitignore
- [ ] T011 [P] 在 .env.example 创建环境配置模板

---

## 阶段 2：基础设施（阻塞性前置条件）

**目的**：必须在任何用户故事工作之前完成的核心基础设施

**关键**：此阶段完成之前，不能开始任何用户故事工作

### 数据库与迁移

- [ ] T012 在 backend/src/main/resources/db/migration/V1__Create_Users_Table.sql 创建 users 表的 Flyway 迁移
- [ ] T013 在 backend/src/main/resources/db/migration/V2__Create_Categories_Table.sql 创建 categories 表的 Flyway 迁移
- [ ] T014 在 backend/src/main/resources/db/migration/V3__Create_Items_Table.sql 创建 items 表的 Flyway 迁移
- [ ] T015 在 backend/src/main/resources/db/migration/V4__Create_Reminders_Table.sql 创建 reminders 表的 Flyway 迁移
- [ ] T016 在 backend/src/main/resources/db/migration/V5__Create_Verification_Codes_Table.sql 创建 verification_codes 表的 Flyway 迁移

### 领域实体

- [ ] T017 [P] 在 backend/src/main/java/com/itemmanager/domain/entity/User.java 创建 User 实体
- [ ] T018 [P] 在 backend/src/main/java/com/itemmanager/domain/entity/Category.java 创建 Category 实体
- [ ] T019 [P] 在 backend/src/main/java/com/itemmanager/domain/entity/Item.java 创建带状态枚举的 Item 实体
- [ ] T020 [P] 在 backend/src/main/java/com/itemmanager/domain/entity/Reminder.java 创建 Reminder 实体
- [ ] T021 [P] 在 backend/src/main/java/com/itemmanager/domain/entity/VerificationCode.java 创建 VerificationCode 实体

### 基础设施层

- [ ] T022 [P] 在 backend/src/main/java/com/itemmanager/infrastructure/persistence/UserRepository.java 创建 UserRepository
- [ ] T023 [P] 在 backend/src/main/java/com/itemmanager/infrastructure/persistence/CategoryRepository.java 创建 CategoryRepository
- [ ] T024 [P] 在 backend/src/main/java/com/itemmanager/infrastructure/persistence/ItemRepository.java 创建 ItemRepository
- [ ] T025 [P] 在 backend/src/main/java/com/itemmanager/infrastructure/persistence/ReminderRepository.java 创建 ReminderRepository
- [ ] T026 [P] 在 backend/src/main/java/com/itemmanager/infrastructure/persistence/VerificationCodeRepository.java 创建 VerificationCodeRepository
- [ ] T027 [P] 在 backend/src/main/java/com/itemmanager/infrastructure/redis/RedisConfig.java 创建 Redis 配置
- [ ] T028 [P] 在 backend/src/main/java/com/itemmanager/infrastructure/storage/MinioClient.java 创建 MinIO 存储客户端
- [ ] T029 [P] 在 backend/src/main/java/com/itemmanager/infrastructure/meilisearch/MeilisearchClient.java 创建 Meilisearch 客户端
- [ ] T030 [P] 在 backend/src/main/java/com/itemmanager/infrastructure/rabbitmq/RabbitMQConfig.java 创建 RabbitMQ 配置

### 安全与认证

- [ ] T031 在 backend/src/main/java/com/itemmanager/infrastructure/security/JwtUtil.java 创建 JWT 工具类
- [ ] T032 在 backend/src/main/java/com/itemmanager/config/SecurityConfig.java 创建 Spring Security 配置
- [ ] T033 在 backend/src/main/java/com/itemmanager/infrastructure/security/JwtAuthenticationFilter.java 创建 JWT 认证过滤器
- [ ] T034 在 backend/src/main/java/com/itemmanager/infrastructure/sms/SmsService.java 创建短信服务客户端存根

### 通用 API 基础设施

- [ ] T035 在 backend/src/main/java/com/itemmanager/api/dto/ApiResponse.java 创建 ApiResponse 包装类
- [ ] T036 在 backend/src/main/java/com/itemmanager/api/dto/ErrorResponse.java 创建 ErrorResponse DTO
- [ ] T037 在 backend/src/main/java/com/itemmanager/api/exception/GlobalExceptionHandler.java 创建全局异常处理器
- [ ] T038 在 backend/src/main/resources/application.yml 创建应用配置

### WebSocket 基础设施

- [ ] T039 在 backend/src/main/java/com/itemmanager/config/WebSocketConfig.java 创建 WebSocket 配置
- [ ] T040 在 backend/src/main/java/com/itemmanager/infrastructure/redis/RedisPubSubService.java 创建 Redis Pub/Sub 服务

### 前端基础设施

- [ ] T041 [P] 在 frontend-web/src/services/api.ts 创建 API 客户端基类
- [ ] T042 [P] 在 frontend-web/src/stores/authStore.ts 创建认证状态存储
- [ ] T043 [P] 在 frontend-web/src/hooks/useWebSocket.ts 创建 WebSocket 钩子
- [ ] T044 [P] 在 frontend-web/src/types/generated.ts 从 OpenAPI 规范创建通用类型

**检查点**：基础设施完成 — 用户故事实现现在可以开始

---

## 阶段 3：用户故事 1 - 物品录入与管理（优先级：P1）MVP

**目标**：用户可以添加、查看、编辑和删除物品及分类

**独立测试**：用户可以独立完成物品 CRUD 操作并在列表中查看物品

### US1 后端实现

- [ ] T045 [P] [US1] 在 backend/src/main/java/com/itemmanager/application/service/CategoryService.java 创建 CategoryService
- [ ] T046 [P] [US1] 在 backend/src/main/java/com/itemmanager/application/service/ItemService.java 创建 ItemService
- [ ] T047 [P] [US1] 在 backend/src/main/java/com/itemmanager/application/service/AuthService.java 创建 AuthService
- [ ] T048 [US1] 在 backend/src/main/java/com/itemmanager/api/controller/AuthController.java 创建带短信发送/登录接口的 AuthController
- [ ] T049 [US1] 在 backend/src/main/java/com/itemmanager/api/controller/CategoryController.java 创建 CategoryController CRUD 接口
- [ ] T050 [US1] 在 backend/src/main/java/com/itemmanager/api/controller/ItemController.java 创建 ItemController CRUD 接口
- [ ] T051 [US1] 在 backend/src/main/java/com/itemmanager/api/controller/UserController.java 创建 UserController 个人资料接口
- [ ] T052 [US1] 在 backend/src/main/java/com/itemmanager/application/util/PinyinUtil.java 实现拼音生成工具
- [ ] T053 [US1] 在 ItemService 中实现物品状态计算逻辑
- [ ] T054 [US1] 在 ItemService 中实现乐观锁冲突处理
- [ ] T055 [US1] 在 backend/src/main/java/com/itemmanager/infrastructure/meilisearch/MeilisearchSyncListener.java 添加物品 CRUD 时的 Meilisearch 索引同步

### US1 Web 前端实现

- [ ] T056 [P] [US1] 在 frontend-web/src/pages/LoginPage.tsx 创建 LoginPage 组件
- [ ] T057 [P] [US1] 在 frontend-web/src/pages/ItemsPage.tsx 创建 ItemsPage 组件
- [ ] T058 [P] [US1] 在 frontend-web/src/pages/ItemDetailPage.tsx 创建 ItemDetailPage 组件
- [ ] T059 [P] [US1] 在 frontend-web/src/pages/CategoriesPage.tsx 创建 CategoriesPage 组件
- [ ] T060 [P] [US1] 在 frontend-web/src/pages/SettingsPage.tsx 创建 SettingsPage 组件
- [ ] T061 [P] [US1] 在 frontend-web/src/components/items/ItemForm.tsx 创建 ItemForm 组件
- [ ] T062 [P] [US1] 在 frontend-web/src/components/items/ItemList.tsx 创建 ItemList 组件
- [ ] T063 [P] [US1] 在 frontend-web/src/components/items/ItemCard.tsx 创建 ItemCard 组件
- [ ] T064 [P] [US1] 在 frontend-web/src/components/categories/CategoryForm.tsx 创建 CategoryForm 组件
- [ ] T065 [US1] 在 frontend-web/src/hooks/useAuth.ts 创建 useAuth 钩子
- [ ] T066 [US1] 在 frontend-web/src/hooks/useItems.ts 创建 useItems 钩子
- [ ] T067 [US1] 在 frontend-web/src/hooks/useCategories.ts 创建 useCategories 钩子
- [ ] T068 [US1] 在 frontend-web/src/App.tsx 配置带保护路由的 React Router
- [ ] T069 [US1] 使用 localStorage 实现认证状态持久化

### US1 移动端实现

- [ ] T070 [P] [US1] 在 frontend-mobile/src/pages/auth/login.vue 创建登录页面
- [ ] T071 [P] [US1] 在 frontend-mobile/src/pages/items/index.vue 创建物品列表页面
- [ ] T072 [P] [US1] 在 frontend-mobile/src/pages/items/detail.vue 创建物品详情页面
- [ ] T073 [P] [US1] 在 frontend-mobile/src/pages/items/form.vue 创建物品表单页面
- [ ] T074 [P] [US1] 在 frontend-mobile/src/pages/categories/index.vue 创建分类页面
- [ ] T075 [US1] 在 frontend-mobile/src/store/auth.ts 创建 Pinia 认证存储
- [ ] T076 [US1] 在 frontend-mobile/src/store/items.ts 创建 Pinia 物品存储
- [ ] T077 [US1] 在 frontend-mobile/src/api/request.ts 创建 API 客户端

**检查点**：用户故事 1 完成 — 物品 CRUD 可独立运行

---

## 阶段 4：用户故事 2 - 物品查询（优先级：P2）

**目标**：用户可以通过关键词搜索物品，按分类和状态筛选

**独立测试**：用户可以使用搜索和筛选功能查找物品

### US2 后端实现

- [ ] T078 [US2] 在 backend/src/main/java/com/itemmanager/application/service/SearchService.java 创建带 Meilisearch 集成的 SearchService
- [ ] T079 [US2] 在 backend/src/main/java/com/itemmanager/api/controller/SearchController.java 创建带搜索接口的 SearchController
- [ ] T080 [US2] 在 Meilisearch 索引设置中实现模糊搜索配置
- [ ] T081 [US2] 在 SearchService 中实现分类和状态筛选

### US2 Web 前端实现

- [ ] T082 [P] [US2] 在 frontend-web/src/components/items/SearchBar.tsx 创建 SearchBar 组件
- [ ] T083 [P] [US2] 在 frontend-web/src/components/items/FilterPanel.tsx 创建 FilterPanel 组件
- [ ] T084 [US2] 在 frontend-web/src/hooks/useSearch.ts 创建 useSearch 钩子
- [ ] T085 [US2] 将搜索和筛选集成到 ItemsPage

### US2 移动端实现

- [ ] T086 [P] [US2] 在 frontend-mobile/src/components/SearchBar.vue 创建搜索组件
- [ ] T087 [US2] 在 frontend-mobile/src/pages/items/index.vue 将搜索和筛选添加到物品列表页面

**检查点**：用户故事 2 完成 — 搜索功能可独立于其他功能运行

---

## 阶段 5：用户故事 3 - 临期提醒（优先级：P3）

**目标**：当物品即将过期时系统发送通知

**独立测试**：用户收到过期物品的提醒

### US3 后端实现

- [ ] T088 [US3] 在 backend/src/main/java/com/itemmanager/application/service/ReminderService.java 创建 ReminderService
- [ ] T089 [US3] 在 backend/src/main/java/com/itemmanager/infrastructure/scheduler/ExpirationCheckJob.java 创建每日过期扫描的 Quartz 任务
- [ ] T090 [US3] 在 backend/src/main/java/com/itemmanager/config/SchedulerConfig.java 创建 Quartz 调度器配置
- [ ] T091 [US3] 在 backend/src/main/java/com/itemmanager/infrastructure/rabbitmq/ReminderProducer.java 创建 RabbitMQ 提醒生产者
- [ ] T092 [P] [US3] 在 backend/src/main/java/com/itemmanager/infrastructure/rabbitmq/FcmPushConsumer.java 创建 FCM 推送消费者
- [ ] T093 [P] [US3] 在 backend/src/main/java/com/itemmanager/infrastructure/rabbitmq/WeChatPushConsumer.java 创建微信模板消息消费者
- [ ] T094 [P] [US3] 在 backend/src/main/java/com/itemmanager/infrastructure/rabbitmq/WebPushConsumer.java 创建 Web Push 消费者
- [ ] T095 [US3] 在 RabbitMQ 中实现死信队列处理
- [ ] T096 [US3] 在 UserService 中更新用户 reminder_advance_days

### US3 Web 前端实现

- [ ] T097 [P] [US3] 在 frontend-web/src/components/reminders/ReminderList.tsx 创建 ReminderList 组件
- [ ] T098 [US3] 在 frontend-web/src/pages/SettingsPage.tsx 将提醒设置添加到 SettingsPage
- [ ] T099 [US3] 在 frontend-web 中实现浏览器通知权限请求

### US3 移动端实现

- [ ] T100 [US3] 在 frontend-mobile/src/pages/reminders/index.vue 创建提醒页面
- [ ] T101 [US3] 在 frontend-mobile/src/pages/settings/index.vue 将提醒设置添加到设置页面

**检查点**：用户故事 3 完成 — 提醒功能可独立运行

---

## 阶段 6：用户故事 4 - 图片自动录入（优先级：P4）

**目标**：用户可以上传照片，AI 自动填充物品信息

**独立测试**：用户上传图片，系统建议物品详情

### US4 AI 服务实现

- [ ] T102 [P] [US4] 在 ai-service/src/main.py 创建 FastAPI 应用入口
- [ ] T103 [P] [US4] 在 ai-service/src/api/schemas/recognition.py 创建识别相关的 Pydantic 模式
- [ ] T104 [P] [US4] 在 ai-service/src/models/ollama_client.py 创建 Ollama 客户端
- [ ] T105 [P] [US4] 在 ai-service/src/services/ocr_service.py 创建用于日期提取的 OCR 服务
- [ ] T106 [US4] 在 ai-service/src/services/vision_service.py 创建用于物品识别的视觉服务
- [ ] T107 [US4] 在 ai-service/src/api/routes/recognition.py 创建识别 API 接口
- [ ] T108 [US4] 在 ai-service/src/config/settings.py 创建配置设置
- [ ] T109 [US4] 实现 AI 不可用时的降级响应
- [ ] T110 [US4] 在 ai-service/Dockerfile 创建 AI 服务的 Dockerfile

### US4 后端集成

- [ ] T111 [US4] 在 backend/src/main/java/com/itemmanager/infrastructure/ai/AiServiceClient.java 创建 AI 服务客户端
- [ ] T112 [US4] 在 backend/src/main/java/com/itemmanager/api/controller/AiController.java 创建 AI 控制器接口
- [ ] T113 [US4] 在 ItemController 中实现带 MinIO 的图片上传接口

### US4 Web 前端实现

- [ ] T114 [P] [US4] 在 frontend-web/src/components/items/ImageUploader.tsx 使用 react-dropzone 创建 ImageUploader 组件
- [ ] T115 [US4] 在 frontend-web/src/components/items/ItemForm.tsx 将图片识别集成到 ItemForm
- [ ] T116 [US4] 添加识别加载状态和降级 UI

### US4 移动端实现

- [ ] T117 [US4] 在 frontend-mobile/src/components/ImageCapture.vue 创建图片拍摄组件
- [ ] T118 [US4] 在 frontend-mobile/src/pages/items/form.vue 将图片识别集成到物品表单

**检查点**：用户故事 4 完成 — 图片识别可独立运行

---

## 阶段 7：用户故事 5 - 多客户端同步（优先级：P5）

**目标**：数据在 Web、Android 和小程序之间实时同步

**独立测试**：在一台设备上的更改在 3 秒内出现在其他设备上

### US5 后端实现

- [ ] T119 [US5] 在 backend/src/main/java/com/itemmanager/application/service/SyncService.java 创建用于变更事件的 SyncService
- [ ] T120 [US5] 在 backend/src/main/java/com/itemmanager/infrastructure/websocket/WebSocketEventPublisher.java 创建 WebSocket 事件发布者
- [ ] T121 [US5] 在 backend/src/main/java/com/itemmanager/api/controller/SyncController.java 创建用于增量同步的同步 API 接口
- [ ] T122 [US5] 实现用于多实例同步的 Redis Pub/Sub 广播
- [ ] T123 [US5] 在所有物品/分类 CRUD 操作中添加同步事件发布

### US5 Web 前端实现

- [ ] T124 [US5] 在 frontend-web/src/hooks/useWebSocket.ts 增强 useWebSocket 钩子，添加重连逻辑
- [ ] T125 [US5] 在 frontend-web/src/utils/offline.ts 创建离线队列服务
- [ ] T126 [US5] 在 frontend-web/src/utils/db.ts 实现用于离线数据的 IndexedDB 存储
- [ ] T127 [US5] 在 frontend-web/src/sw.js 创建 PWA Service Worker 配置
- [ ] T128 [US5] 在 WebSocket 事件上实现 React Query 缓存失效

### US5 移动端实现

- [ ] T129 [US5] 在 frontend-mobile/src/utils/websocket.ts 创建 WebSocket 服务
- [ ] T130 [US5] 在 frontend-mobile/src/utils/db.ts 使用 SQLite 实现离线存储
- [ ] T131 [US5] 网络恢复时添加后台同步

**检查点**：用户故事 5 完成 — 多设备同步可用

---

## 阶段 8：完善与横切关注点

**目的**：生产就绪性改进

### 文档

- [ ] T132 [P] 在仓库根目录创建 README.md
- [ ] T133 [P] 在 backend/README.md 创建 API 文档
- [ ] T134 [P] 在 docs/deployment.md 创建部署指南

### 测试基础设施

- [ ] T135 [P] 在 backend/src/test/unit/ 创建单元测试示例
- [ ] T136 [P] 在 backend/src/test/integration/ 创建集成测试配置
- [ ] T137 [P] 在 ai-service/tests/fixtures/ 创建 AI 服务测试固件
- [ ] T138 [P] 在 frontend-web/tests/e2e/ 创建 E2E 测试设置

### 监控与可观测性

- [ ] T139 [P] 在 docker/grafana/dashboards/ 配置 Grafana 仪表板
- [ ] T140 [P] 在 monitoring/prometheus/alerts.yml 创建 Prometheus 告警规则
- [ ] T141 [P] 在 docker/loki/ 配置 Loki 日志聚合

### 性能与安全

- [ ] T142 在 backend/src/main/java/com/itemmanager/infrastructure/ratelimit/ 使用 Bucket4j 实现限流
- [ ] T143 为所有控制器添加请求验证
- [ ] T144 配置多域名访问的 CORS
- [ ] T145 对依赖项运行安全审计

### 最终验证

- [ ] T146 运行 quickstart.md 验证 — 验证所有服务启动
- [ ] T147 验证 OpenAPI 规范与实现匹配
- [ ] T148 测试 spec.md 中的所有验收场景
- [ ] T149 使用 500 个并发用户进行性能测试
- [ ] T150 验证所有 5 个用户故事可独立运行

---

## 依赖关系与执行顺序

### 阶段依赖

- **项目初始化（阶段 1）**：无依赖 — 立即开始
- **基础设施（阶段 2）**：依赖项目初始化 — 阻塞所有用户故事
- **用户故事（阶段 3-7）**：全部依赖基础设施完成
- **完善（阶段 8）**：依赖所有所需的用户故事

### 用户故事依赖

- **US1（P1）**：阶段 2 后可开始 — 不依赖其他故事
- **US2（P2）**：阶段 2 后可开始 — 独立但增强 US1
- **US3（P3）**：阶段 2 后可开始 — 独立于 US1/US2
- **US4（P4）**：阶段 2 后可开始 — 独立的 AI 服务
- **US5（P5）**：阶段 2 后可开始 — 与 US1 数据集成

### 并行机会

在每个阶段内，标记 [P] 的任务可以并行运行：

**项目初始化阶段（阶段 1）**：
- T002、T003、T004、T005、T006、T007、T008、T009、T010、T011（全部并行）

**基础设施阶段（阶段 2）**：
- T017-T021（实体 — 并行）
- T022-T030（仓库和基础设施 — 并行）
- T041-T044（前端基础设施 — 并行）

**用户故事 1（阶段 3）**：
- T045、T046、T047（服务 — 并行）
- T056-T064（Web 组件 — 并行）
- T070-T074（移动端页面 — 并行）

---

## 并行示例：用户故事 1 后端

```bash
# 同时启动所有服务实现：
Task: "Create CategoryService in backend/src/main/java/com/itemmanager/application/service/CategoryService.java"
Task: "Create ItemService in backend/src/main/java/com/itemmanager/application/service/ItemService.java"
Task: "Create AuthService in backend/src/main/java/com/itemmanager/application/service/AuthService.java"

# 同时启动所有 Web 组件：
Task: "Create LoginPage component in frontend-web/src/pages/LoginPage.tsx"
Task: "Create ItemsPage component in frontend-web/src/pages/ItemsPage.tsx"
Task: "Create ItemDetailPage component in frontend-web/src/pages/ItemDetailPage.tsx"
```

---

## 实施策略

### MVP 优先（仅用户故事 1）

1. 完成阶段 1：项目初始化
2. 完成阶段 2：基础设施（关键）
3. 完成阶段 3：用户故事 1
4. **停止并验证**：独立测试物品 CRUD
5. 部署 MVP 以获取早期反馈

### 增量交付

| 里程碑 | 完成的故事 | 交付价值 |
|--------|-----------|----------|
| MVP | US1 | 基础物品管理 |
| v1.1 | US1 + US2 | 搜索和筛选 |
| v1.2 | US1 + US2 + US3 | 过期提醒 |
| v1.3 | + US4 | AI 图片录入 |
| v1.4 | + US5 | 多设备同步 |

### 团队并行化

有 3 名以上开发者时：
- **开发者 A**：后端重点（T045-T055）
- **开发者 B**：Web 前端重点（T056-T069）
- **开发者 C**：移动端重点（T070-T077）

阶段 2 完成后，所有人可以同时进行用户故事 1 的工作。

---

## 总结

| 指标 | 数量 |
|------|------|
| 总任务数 | 150 |
| 项目初始化阶段 | 11 |
| 基础设施阶段 | 33 |
| 用户故事 1（P1） | 33 |
| 用户故事 2（P2） | 10 |
| 用户故事 3（P3） | 14 |
| 用户故事 4（P4） | 17 |
| 用户故事 5（P5） | 13 |
| 完善阶段 | 19 |
| 并行机会 | 65+ 个任务 |

**建议 MVP**：阶段 1 + 阶段 2 + 阶段 3（用户故事 1）= 77 个任务
