# 实施计划：物品管理系统

**分支**: `001-item-management` | **日期**: 2026-03-10 | **规格**: [spec.md](./spec.md)
**输入**: 来自 `/specs/001-item-management/spec.md` 的功能规格

**注意**: 此模板由 `/speckit.plan` 命令填写。有关执行工作流，请参阅 `.specify/templates/plan-template.md`。

## 概述

构建一个多平台物品管理系统，支持物品录入（手动和 AI 图像识别）、过期提醒、搜索功能以及实时多客户端同步。该系统面向 100-500 个并发用户，覆盖 Web (React)、Android App (Uni-app) 和微信小程序 (Uni-app) 平台，采用 Java 21 + Spring Boot 后端、Python AI 服务和 PostgreSQL 数据库。

## 技术背景

**语言/版本**:
- 后端: Java 21
- AI 服务: Python 3.11
- 前端 Web: TypeScript 5.x
- 前端移动端: TypeScript (Uni-app Vue 3)

**主要依赖**:
- 后端: Spring Boot 3.x, Spring Security 6, Spring Data JPA, Spring WebSocket, Quartz Scheduler, SpringDoc OpenAPI 3
- AI 服务: FastAPI 0.111, Ollama (LLaVA-13B), OpenCV, uvicorn
- 前端 Web: React 18, Vite 5, Zustand, React Query, Ant Design 5.x, TailwindCSS, react-dropzone
- 前端移动端: Uni-app (Vue 3), uview-plus, Pinia
- 存储: PostgreSQL 16, Redis 7, MinIO/OSS, Meilisearch
- 消息队列: RabbitMQ
- 测试: JUnit 5, pytest, Vitest/Jest

**存储**:
- 主数据库: PostgreSQL 16 (用户、物品、分类、提醒)
- 缓存: Redis 7 (短信验证码、JWT 黑名单、会话状态、热点数据)
- 搜索: Meilisearch (模糊搜索、拼音搜索、语义搜索)
- 文件: MinIO/OSS (物品图片，单个最大 10MB)

**测试**:
- 后端: JUnit 5, Spring Boot Test, Testcontainers
- AI 服务: pytest, pytest-asyncio
- 前端 Web: Vitest, React Testing Library, Playwright (E2E)
- 前端移动端: Uni-app test utils
- 契约: OpenAPI 验证测试

**目标平台**:
- 后端: Linux 服务器 (Docker 容器)
- AI 服务: 配备 NVIDIA GPU 的 Linux 服务器 (RTX 4070/16GB 显存, 84GB 内存)
- 前端 Web: 现代浏览器 (Chrome 90+, Firefox 88+, Safari 14+)
- 前端移动端: Android 8+, 微信小程序

**项目类型**: Web 应用 (前端 + 后端 + AI 服务)

**性能目标**:
- 100-500 并发用户
- API 响应 < 200ms p95
- 搜索结果 < 50ms
- 多客户端同步 < 3s 延迟
- 图像识别 < 5s
- 提醒投递 < 计划时间后 5 分钟

**约束条件**:
- AI 服务需要 GPU (RTX 4070/16GB 显存)
- 支持每个用户 10,000+ 件物品（采用游标分页 Cursor Pagination）
- 支持离线模式，重连时同步（采用 Last-Write-Wins LWW 策略）
- 并发编辑采用 **乐观锁** (版本号机制)
- 每页 20 件物品 (分页)
- 每件物品单张图片 (最大 10MB)
- 通过 JSON Merge Patch (RFC 7396) 支持部分更新
- 物品名称支持 Emoji 和 Unicode（数据库使用 utf8mb4 字符集，100 字符限制）
- 超过 1 万条物品时前端禁用物品录入功能
- 图片识别失败时前端展示带有明确错误提示的手动输入表单

**规模/范围**:
- 100-500 并发用户
- 每用户 10,000+ 件物品
- 多租户 (用户数据隔离)
- 3 个客户端平台 (Web, Android, 微信小程序)
- 跨设备实时同步
- 每日定时提醒

## 实现细节

### 乐观锁 (并发更新控制)

**策略**: 版本号机制处理并发修改

| 方面 | 实现方式 |
|------|----------|
| **版本字段** | 在 Item 实体添加 `version` 字段 (Integer, NOT NULL, DEFAULT 0) |
| **更新流程** | 客户端在更新请求中包含当前 `version` → 后端检查 `version` 是否匹配 → 若不匹配，返回 409 VERSION_CONFLICT |
| **冲突响应** | HTTP 409 + 错误码 `VERSION_CONFLICT` + 包含当前物品数据的消息 |
| **客户端处理** | 前端显示冲突消息，提供"刷新并重试"选项 |

**数据库模式**:
```sql
ALTER TABLE items ADD COLUMN version INTEGER NOT NULL DEFAULT 0;
-- 在应用层进行更新检查 (JPA @Version 注解)
```

### 游标分页 (Cursor Pagination)

**策略**: 基于游标的分页机制，适用于大数据量场景

| 方面 | 实现方式 |
|------|----------|
| **分页参数** | `cursor` (最后一条记录的 ID 或时间戳), `limit` (每页数量，默认 20) |
| **响应格式** | 返回数据列表 + `nextCursor` (下一页游标) + `hasMore` (是否有更多数据) |
| **性能优势** | 避免 OFFSET 性能问题，在 10,000+ 物品时仍保持高效 |
| **前端限制** | 物品数量超过 10,000 条时，前端禁用物品录入功能 |

**API 示例**:
```
GET /api/v1/items?cursor=eyJpZCI6MTAwfQ&limit=20
```

### 离线同步策略 (Last-Write-Wins)

**策略**: 采用 LWW 策略处理多客户端离线同步冲突

| 方面 | 实现方式 |
|------|----------|
| **时间戳生成** | 客户端在创建/更新时生成本地时间戳 |
| **冲突解决** | 服务端接收时比较客户端时间戳，以最新的为准 |
| **数据一致性** | 最终一致性模型，适合个人物品管理场景 |
| **边界情况** | 时钟漂移风险可通过 NTP 同步和合理的容差处理 |

### 字符集与特殊字符支持

**策略**: 支持 Emoji 和 Unicode 字符

| 方面 | 实现方式 |
|------|----------|
| **数据库字符集** | PostgreSQL 使用 `utf8mb4` 编码，支持完整 Unicode（包括 Emoji） |
| **长度限制** | 物品名称 100 字符（按字符计数，非字节） |
| **前端验证** | 使用 JavaScript `length` 属性计算字符数 |

**数据库模式**:
```sql
CREATE DATABASE item_manager WITH ENCODING 'UTF8';
-- PostgreSQL 默认支持 UTF-8，可存储 Emoji 和所有 Unicode 字符
```

### 验证层架构

**三层验证策略**:

| 层级 | 职责 | 示例 |
|------|------|------|
| **前端** | 即时格式反馈，阻止不必要的 API 调用 | 必填字段检查、最大长度、日期格式、文件类型/大小、数量范围（1-999999）、空白字符 trim |
| **后端** | 完整的业务规则验证、安全检查 | 跨字段验证 (过期时间 > 购买时间)、分类存在性、用户所有权、空白字符 trim、空字符串检查 |
| **数据库** | 数据完整性约束作为最后防线 | NOT NULL 约束、外键、CHECK 约束、字符集 utf8mb4 |

**实现方式**:
- 前端: React Hook Form / Ant Design Form 验证规则 + 即时 trim 处理
- 后端: Spring Bean Validation 注解 + 自定义验证器 (@NotBlank, @Size, @Min, @Max, @Pattern)
- 数据库: Flyway 迁移脚本包含显式约束

### 字段验证规则详细实现

**物品实体字段验证 (Item Entity)**:

| 字段 | 数据库约束 | 后端验证 (Bean Validation) | 前端验证 | 默认值 |
|------|-----------|---------------------------|---------|--------|
| name | VARCHAR(100) NOT NULL | @NotBlank(message = "请输入物品名称") @Size(max=100, message="物品名称不能超过100个字符") @Trim | required, maxLength: 100 | 无 |
| categoryId | BIGINT NOT NULL | @NotNull(message = "请选择物品类别") | required, 验证类别存在性 | 无 |
| quantity | INTEGER NOT NULL | @NotNull @Min(value=1, message="数量必须大于0") @Max(value=999999, message="数量不能超过999999") | required, min: 1, max: 999999 | 1 |
| purchaseDate | DATE NOT NULL | @NotNull @PastOrPresent(message="购买日期不能是未来日期") @JsonFormat(pattern="yyyy-MM-dd") | required, date format: YYYY-MM-DD | 当前日期 |
| expirationDate | DATE NULL | @JsonFormat(pattern="yyyy-MM-dd") @CustomDateValidator(afterField="purchaseDate") | optional, date format: YYYY-MM-DD | null |
| imageUrl | VARCHAR(500) NULL | @URL @Size(max=500) | optional, fileType: JPG/PNG, maxSize: 10MB | null |
| notes | VARCHAR(500) NULL | @Size(max=500, message="备注不能超过500个字符") @Trim | optional, maxLength: 500 | null |
| reminderEnabled | BOOLEAN NOT NULL | @NotNull | optional, boolean | true |
| version | INTEGER NOT NULL | @NotNull @Version (JPA 乐观锁) | required (更新时) | 0 |
| createdAt | TIMESTAMP NOT NULL | @NotNull @JsonFormat(pattern="yyyy-MM-dd'T'HH:mm:ss.SSS'Z'") | N/A | 客户端/服务端时间戳 |
| updatedAt | TIMESTAMP NOT NULL | @NotNull @JsonFormat(pattern="yyyy-MM-dd'T'HH:mm:ss.SSS'Z'") | N/A | 客户端/服务端时间戳 |

**自定义验证器实现**:

1. **@Trim 注解**：自动去除字符串前后空白字符
   - 实现: 使用 Hibernate Validator 的自定义约束
   - 应用位置: name, notes 字段
   - 逻辑: 在验证前执行 `String.trim()`

2. **@CustomDateValidator**：跨字段日期验证
   - 验证逻辑: `expirationDate >= purchaseDate`
   - 错误消息: "过期日期不能早于购买日期"
   - 应用位置: expirationDate 字段

3. **类别存在性验证**：
   - 实现: CategoryService 验证 categoryId 是否属于当前用户
   - 错误码: CATEGORY_NOT_FOUND

**数据库 CHECK 约束**:

```sql
-- Flyway 迁移脚本示例
ALTER TABLE items ADD CONSTRAINT chk_quantity_range
  CHECK (quantity >= 1 AND quantity <= 999999);

ALTER TABLE items ADD CONSTRAINT chk_expiration_date
  CHECK (expiration_date IS NULL OR expiration_date >= purchase_date);

-- 字符集设置（支持 Emoji 和 Unicode）
ALTER DATABASE item_manager SET CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### CRUD 操作 API 设计

**创建物品 (POST /api/v1/items)**:

| 方面 | 实现 |
|------|------|
| 请求体 | ItemCreateRequest DTO (仅包含可设置字段) |
| 验证流程 | 1. Bean Validation → 2. 类别存在性检查 → 3. 跨字段验证 → 4. 持久化 |
| 默认值注入 | Service 层注入默认值: quantity=1, purchaseDate=today, reminderEnabled=true, version=0 |
| 响应状态 | 201 Created + Location header + 完整 Item 对象 |
| 错误处理 | 400 Bad Request + 详细字段错误 (Map<String, String> fieldErrors) |

**读取物品列表 (GET /api/v1/items)**:

| 方面 | 实现 |
|------|------|
| 分页策略 | 游标分页 (Cursor Pagination): cursor=base64(itemId), limit=20 |
| 筛选参数 | categoryId, status, keyword (查询参数) |
| 排序参数 | sortBy (createdAt|updatedAt|name|expirationDate), sortOrder (asc|desc) |
| 响应格式 | PageResponse<Item>: {items: [], nextCursor: string, hasMore: boolean, total: number} |
| 性能优化 | 使用索引: (userId, updatedAt DESC), (userId, categoryId), (userId, status) |

**更新物品 (PATCH /api/v1/items/{id})**:

| 方面 | 实现 |
|------|------|
| Content-Type | application/merge-patch+json |
| 请求体 | JSON Merge Patch 格式 (仅包含要更新的字段) |
| 版本检查 | 从请求体提取 version，与数据库中的 version 比较，不匹配则返回 409 |
| 不可变字段保护 | Service 层过滤掉 id, userId, createdAt 字段 |
| 响应状态 | 200 OK + 更新后的完整 Item 对象 |
| 乐观锁处理 | JPA @Version 注解自动处理版本递增 |

**删除物品 (DELETE /api/v1/items/{id})**:

| 方面 | 实现 |
|------|------|
| 删除策略 | 硬删除 (物理删除记录) |
| 级联删除 | 提醒记录 (CASCADE), 图片文件 (手动删除) |
| 事务管理 | @Transactional 确保原子性 |
| 响应状态 | 204 No Content |
| 权限检查 | WHERE userId = currentUser.id |

**批量操作 (BATCH endpoints)**:

| 操作 | 端点 | 请求体 | 限制 | 事务 |
|------|------|--------|------|------|
| 批量创建 | POST /api/v1/items/batch | {items: [ItemCreateRequest]} | 最多100个 | @Transactional |
| 批量更新 | PATCH /api/v1/items/batch | {updates: [{id, version, ...fields}]} | 最多100个 | @Transactional |
| 批量删除 | DELETE /api/v1/items/batch | {itemIds: [number]} | 最多100个 | @Transactional |

**批量操作响应格式**:
```json
{
  "successCount": 95,
  "failedCount": 5,
  "successItems": [{id: 1, ...}, ...],
  "failedItems": [
    {index: 2, error: "ITEM_NAME_REQUIRED", message: "请输入物品名称"},
    ...
  ]
}
```

### 错误消息处理与本地化

**错误响应标准化**:

| 方面 | 实现 |
|------|------|
| 响应格式 | RFC 7807 Problem Details 标准的简化版本 |
| 字段 | timestamp, status, error, code, message, field, rejectedValue, path, details |
| 多字段错误 | 使用 `details` Map 聚合所有字段级错误 |
| HTTP 状态码 | 400 (Bad Request), 401 (Unauthorized), 403 (Forbidden), 404 (Not Found), 409 (Conflict) |

**本地化实现**:

| 方面 | 实现 |
|------|------|
| 语言检测 | 从 `Accept-Language` 请求头获取（zh-CN, en-US） |
| 消息源 | Spring MessageSource + i18n properties 文件 |
| 消息文件路径 | `classpath:i18n/messages_zh_CN.properties`, `classpath:i18n/messages_en_US.properties` |
| 错误码映射 | `ITEM_NAME_REQUIRED=请输入物品名称` / `ITEM_NAME_REQUIRED=Please enter item name` |
| 前端缓存 | 前端可缓存常用错误消息（localStorage），key = code + language |

**错误消息 properties 示例**:
```properties
# messages_zh_CN.properties
ITEM_NAME_REQUIRED=请输入物品名称
ITEM_NAME_TOO_LONG=物品名称不能超过{0}个字符
QUANTITY_INVALID=数量必须为大于0的整数
EXPIRATION_DATE_EARLIER=过期日期不能早于购买日期
VERSION_CONFLICT=该物品已被其他操作修改，请刷新后重试

# messages_en_US.properties
ITEM_NAME_REQUIRED=Please enter item name
ITEM_NAME_TOO_LONG=Item name cannot exceed {0} characters
QUANTITY_INVALID=Quantity must be a positive integer
EXPIRATION_DATE_EARLIER=Expiration date cannot be earlier than purchase date
VERSION_CONFLICT=This item has been modified by another operation, please refresh and retry
```

**后端实现（全局异常处理器）**:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    private MessageSource messageSource;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            Locale locale) {

        Map<String, FieldError> details = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String code = error.getDefaultMessage(); // 错误码
            String message = messageSource.getMessage(code, null, locale);
            details.put(error.getField(), new FieldError(code, message, error.getRejectedValue()));
        });

        ErrorResponse response = new ErrorResponse(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            "VALIDATION_FAILED",
            messageSource.getMessage("VALIDATION_FAILED", null, locale),
            null,
            null,
            request.getRequestURI(),
            details
        );

        return ResponseEntity.badRequest().body(response);
    }
}
```

**前端错误处理实现**:

| 平台 | 错误处理方式 |
|------|-------------|
| Web (React) | Axios 拦截器 + 全局错误处理器 + 字段级错误展示 |
| Android (Uni-app) | uni.request 拦截器 + uview-plus Toast + 表单验证 |
| 小程序 (Uni-app) | 与 Android 相同的错误处理流程 |

**前端错误处理示例（React）**:
```typescript
// axios 拦截器
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 400) {
      const { details, message, code } = error.response.data;

      if (details) {
        // 多字段错误：展示在表单字段下方
        Object.entries(details).forEach(([field, error]) => {
          form.setFields([
            { name: field, errors: [error.message] }
          ]);
        });
      } else {
        // 单字段错误或表单级错误：Toast 提示
        toast.error(message);
      }
    }
    return Promise.reject(error);
  }
);
```

### 验证规则一致性保证

**创建与更新验证一致性**:

| 方面 | 实现方式 |
|------|---------|
| 验证逻辑复用 | 创建和更新使用同一个 ItemValidator 类 |
| DTO 分离 | ItemCreateRequest 和 ItemUpdateRequest，但验证注解相同 |
| 验证规则集中管理 | 在 ItemValidationRules 常量类中定义所有规则 |
| 单元测试验证 | 测试创建和更新使用相同的验证规则 |

**验证规则常量类**:
```java
public class ItemValidationRules {
    public static final int NAME_MAX_LENGTH = 100;
    public static final int NOTES_MAX_LENGTH = 500;
    public static final int QUANTITY_MIN = 1;
    public static final int QUANTITY_MAX = 999999;

    // 用于前端和后端共享的验证规则
    public static final Map<String, Object> VALIDATION_RULES = Map.of(
        "nameMaxLength", NAME_MAX_LENGTH,
        "notesMaxLength", NOTES_MAX_LENGTH,
        "quantityMin", QUANTITY_MIN,
        "quantityMax", QUANTITY_MAX
    );
}
```

**多平台验证一致性保证**:

| 平台 | 验证规则来源 | 实现方式 |
|------|------------|---------|
| Web (React) | 后端 API `/api/v1/validation-rules` | Ant Design Form + React Hook Form |
| Android (Uni-app) | 与 Web 相同的验证规则 | uview-plus 表单验证 |
| 小程序 (Uni-app) | 与 Android 相同 | uview-plus 表单验证 |

**验证规则 API**:
```
GET /api/v1/validation-rules
Response:
{
  "nameMaxLength": 100,
  "notesMaxLength": 500,
  "quantityMin": 1,
  "quantityMax": 999999,
  "supportedImageFormats": ["JPG", "JPEG", "PNG"],
  "maxImageSizeMB": 10
}
```

**前端验证规则同步**:
- 前端在应用启动时调用 `/api/v1/validation-rules` 获取最新验证规则
- 将规则存储在 Zustand/Pinia 全局状态中
- 所有表单组件从全局状态读取验证规则，确保与后端一致

### 类别实体验证规则

**类别实体字段验证 (Category Entity)**:

| 字段 | 数据库约束 | 后端验证 (Bean Validation) | 前端验证 | 默认值 |
|------|-----------|---------------------------|---------|--------|
| name | VARCHAR(50) NOT NULL UNIQUE | @NotBlank @Size(max=50) @Pattern(regexp="^[\\u4e00-\\u9fa5a-zA-Z0-9_\\-\\s]+$") @Trim | required, maxLength: 50, pattern | 无 |
| userId | BIGINT NOT NULL | @NotNull | N/A | 当前用户ID |
| isSystem | BOOLEAN NOT NULL | @NotNull | N/A | false |
| createdAt | TIMESTAMP NOT NULL | @NotNull | N/A | 服务端时间戳 |

**类别唯一性约束**:
```sql
-- 数据库约束：同一用户的类别名称唯一（不区分大小写）
CREATE UNIQUE INDEX idx_category_name_user ON categories (LOWER(name), user_id) WHERE is_system = false;
```

**自定义验证器 - 类别名称唯一性**:
```java
@Constraint(validatedBy = CategoryNameUniqueValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface UniqueCategoryName {
    String message() default "CATEGORY_NAME_DUPLICATE";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

public class CategoryNameUniqueValidator implements ConstraintValidator<UniqueCategoryName, String> {
    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public boolean isValid(String name, ConstraintValidatorContext context) {
        if (name == null) return true;
        return !categoryRepository.existsByNameIgnoreCaseAndUserId(name, getCurrentUserId());
    }
}
```

### 部分更新支持

**策略**: JSON Merge Patch (RFC 7396) 用于物品部分更新

| 方面 | 实现方式 |
|------|----------|
| **API 方法** | `PATCH /api/v1/items/{id}` |
| **Content-Type** | `application/merge-patch+json` |
| **请求体** | 仅包含要更新的字段 (null 表示删除，省略表示忽略) |
| **不可变字段** | `id`, `userId`, `createdAt`, `version` 不能通过 patch 更新 |
| **版本处理** | patch 请求必须包含 `version` 以支持乐观锁 |

**请求示例**:
```json
PATCH /api/v1/items/123
Content-Type: application/merge-patch+json
If-Match: "1"

{
  "name": "Updated Item Name",
  "quantity": 5,
  "version": 3
}
```

### 错误响应标准

**错误响应格式**:
```json
{
  "code": "ERROR_CODE",
  "message": "User-friendly error message",
  "field": "fieldName",
  "rejectedValue": "invalid value",
  "timestamp": "2026-03-10T12:00:00Z"
}
```

**常见错误码**:
| 错误码 | HTTP 状态 | 场景 |
|--------|-----------|------|
| `ITEM_NAME_REQUIRED` | 400 | 物品名称为空 |
| `ITEM_NAME_TOO_LONG` | 400 | 物品名称超过 100 个字符 |
| `CATEGORY_REQUIRED` | 400 | 未选择分类 |
| `QUANTITY_INVALID` | 400 | 数量不是正整数 |
| `EXPIRATION_DATE_INVALID` | 400 | 过期日期早于购买日期 |
| `VERSION_CONFLICT` | 409 | 并发更新冲突 |
| `PARTIAL_UPDATE_INVALID` | 400 | 尝试更新不可变字段 |
| `ITEM_NOT_FOUND` | 404 | 物品不存在 |
| `UNAUTHORIZED_ACCESS` | 401 | 用户访问其他用户的物品 |

### 场景覆盖与边界情况实现

**物品生命周期实现（FR-046）**:

| 阶段 | Controller 方法 | Service 方法 | Repository 方法 |
|------|----------------|--------------|-----------------|
| 创建 | ItemController.createItem() | ItemService.create() | ItemRepository.save() |
| 读取（单个） | ItemController.getItem() | ItemService.getById() | ItemRepository.findByIdAndUserId() |
| 读取（列表） | ItemController.listItems() | ItemService.list() | ItemRepository.findByUserIdWithCursor() |
| 更新 | ItemController.updateItem() | ItemService.update() | ItemRepository.save() + @Version |
| 删除 | ItemController.deleteItem() | ItemService.delete() | ItemRepository.deleteByIdAndUserId() |

**异常流程处理实现**:

| 异常场景 | 实现方式 |
|---------|---------|
| 会话过期 | JwtAuthenticationFilter 捕获 TokenExpiredException → 返回 401 + TOKEN_EXPIRED |
| Token 被撤销 | Redis 黑名单检查 → 返回 401 + TOKEN_REVOKED |
| 网络故障 | 前端 Axios 拦截器捕获 NetworkError → 进入离线模式 → IndexedDB 存储操作队列 |
| 网络超时 | Axios timeout 配置 10s → 自动重试 3 次（幂等操作） |
| 服务端 5xx | GlobalExceptionHandler 捕获 Exception → 返回 500 + INTERNAL_ERROR |

**离线模式实现**:

```typescript
// 前端离线队列实现
class OfflineQueue {
  private db: IndexedDB;

  async enqueue(operation: OfflineOperation): Promise<void> {
    await this.db.put('offlineQueue', {
      ...operation,
      timestamp: Date.now(),
      synced: false
    });
  }

  async sync(): Promise<void> {
    const operations = await this.db.getAll('offlineQueue');
    for (const op of operations) {
      try {
        await this.executeOperation(op);
        await this.db.delete('offlineQueue', op.id);
      } catch (error) {
        // 乐观锁冲突处理
        if (error.code === 'VERSION_CONFLICT') {
          // 提示用户手动解决
        }
      }
    }
  }
}
```

**边界条件测试用例**:

```java
// 边界条件单元测试
@ParameterizedTest
@CsvSource({
  "1, true",      // 最小值
  "999999, true", // 最大值
  "0, false",     // 零
  "-1, false",    // 负数
  "1000000, false" // 超出范围
})
void testQuantityBoundary(int quantity, boolean isValid) {
    ItemCreateRequest request = new ItemCreateRequest();
    request.setQuantity(quantity);
    // ... 验证逻辑
}

@ParameterizedTest
@ValueSource(strings = {
  "a",                    // 1字符
  "12345...67890",        // 恰好100字符
  "12345...678901"        // 101字符
})
void testNameLengthBoundary(String name) {
    // ... 验证逻辑
}
```

### 数据完整性实现

**引用完整性约束实现**:

```sql
-- Flyway 迁移脚本 V3__add_foreign_key_constraints.sql

-- Item 外键约束
ALTER TABLE items
  ADD CONSTRAINT fk_items_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE;

ALTER TABLE items
  ADD CONSTRAINT fk_items_category
    FOREIGN KEY (category_id) REFERENCES categories(id)
    ON DELETE SET NULL;

-- Reminder 外键约束
ALTER TABLE reminders
  ADD CONSTRAINT fk_reminders_item
    FOREIGN KEY (item_id) REFERENCES items(id)
    ON DELETE CASCADE;

ALTER TABLE reminders
  ADD CONSTRAINT fk_reminders_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE;
```

**孤立数据清理定时任务**:

```java
@Component
public class DataCleanupScheduler {

  @Scheduled(cron = "0 0 3 * * ?") // 每日凌晨3点
  @Transactional
  public void cleanupOrphanedImages() {
    // 1. 查询数据库中所有图片URL
    // 2. 列出存储桶中所有图片
    // 3. 删除数据库中不存在的图片
    List<String> dbImageUrls = itemRepository.findAllImageUrls();
    storageService.listObjects().stream()
      .filter(obj -> !dbImageUrls.contains(obj.getUrl()))
      .forEach(storageService::delete);
  }

  @Scheduled(cron = "0 0 * * * ?") // 每小时
  @Transactional
  public void cleanupExpiredVerificationCodes() {
    verificationCodeRepository.deleteByExpiresAtBefore(Instant.now());
  }

  @Scheduled(cron = "0 0 4 * * ?") // 每日凌晨4点
  @Transactional
  public void cleanupOldFailedReminders() {
    reminderRepository.deleteByStatusAndCreatedAtBefore(
      ReminderStatus.FAILED,
      Instant.now().minus(7, ChronoUnit.DAYS)
    );
  }
}
```

**账户删除数据保留策略实现**:

```java
@Service
public class AccountDeletionService {

  @Transactional
  public void requestAccountDeletion(UUID userId) {
    User user = userRepository.findById(userId)
      .orElseThrow(() -> new UserNotFoundException());

    user.setStatus(UserStatus.PENDING_DELETION);
    user.setScheduledDeletionAt(Instant.now().plus(30, ChronoUnit.DAYS));

    userRepository.save(user);
  }

  @Scheduled(cron = "0 0 5 * * ?") // 每日凌晨5点
  @Transactional
  public void processScheduledDeletions() {
    List<User> usersToDelete = userRepository
      .findByStatusAndScheduledDeletionAtBefore(
        UserStatus.PENDING_DELETION,
        Instant.now()
      );

    for (User user : usersToDelete) {
      // 级联删除会自动处理物品、类别、提醒
      // 手动删除图片文件
      List<String> imageUrls = itemRepository.findAllImageUrlsByUserId(user.getId());
      imageUrls.forEach(storageService::delete);

      // 删除用户记录
      userRepository.delete(user);

      log.info("User {} and all associated data permanently deleted", user.getId());
    }
  }
}
```

**并发冲突处理实现**:

```java
@Service
public class ItemService {

  @Transactional
  public Item updateItem(UUID itemId, ItemUpdateRequest request, UUID userId) {
    Item item = itemRepository.findByIdAndUserId(itemId, userId)
      .orElseThrow(() -> new ItemNotFoundException());

    // 乐观锁检查（JPA @Version 自动处理）
    if (!item.getVersion().equals(request.getVersion())) {
      throw new VersionConflictException(
        "VERSION_CONFLICT",
        "该物品已被其他操作修改，请刷新后重试",
        item // 返回当前数据供前端对比
      );
    }

    // 更新字段
    updateFields(item, request);

    // JPA 保存时自动检查 version，不匹配则抛出 OptimisticLockException
    return itemRepository.save(item);
  }
}

@ResponseStatus(HttpStatus.CONFLICT)
public class VersionConflictException extends RuntimeException {
  private final String code;
  private final Item currentItem;

  // 构造函数...
}
```

**前端并发冲突处理**:

```typescript
// React 组件中处理冲突
const handleUpdateItem = async (item: Item, updates: Partial<Item>) => {
  try {
    await api.updateItem(item.id, { ...updates, version: item.version });
  } catch (error) {
    if (error.code === 'VERSION_CONFLICT') {
      const serverItem = error.currentItem;

      // 显示冲突对话框
      Modal.confirm({
        title: '数据冲突',
        content: `该物品已被修改。服务器版本: ${serverItem.updatedAt}`,
        okText: '使用服务器版本',
        cancelText: '取消',
        onOk: () => {
          // 用服务器数据更新表单
          form.setFieldsValue(serverItem);
        }
      });
    }
  }
};
```

**数据库约束完整定义**:

```sql
-- Flyway 迁移脚本 V4__add_check_constraints.sql

-- Item 表 CHECK 约束
ALTER TABLE items ADD CONSTRAINT chk_quantity_range
  CHECK (quantity >= 1 AND quantity <= 999999);

ALTER TABLE items ADD CONSTRAINT chk_dates_valid
  CHECK (expiration_date IS NULL OR expiration_date >= purchase_date);

ALTER TABLE items ADD CONSTRAINT chk_version_positive
  CHECK (version >= 0);

-- Category 表约束
ALTER TABLE categories ADD CONSTRAINT chk_name_not_empty
  CHECK (LENGTH(TRIM(name)) > 0);

-- 用户状态约束
ALTER TABLE users ADD CONSTRAINT chk_reminder_days_range
  CHECK (reminder_advance_days >= 1 AND reminder_advance_days <= 30);

-- 创建索引
CREATE INDEX idx_items_user_updated ON items(user_id, updated_at DESC);
CREATE INDEX idx_items_user_category ON items(user_id, category_id);
CREATE INDEX idx_items_user_status ON items(user_id, status);
CREATE INDEX idx_items_expiration ON items(expiration_date) WHERE expiration_date IS NOT NULL;

-- 类别名称唯一索引（用户范围内，不区分大小写）
CREATE UNIQUE INDEX idx_category_name_unique ON categories(LOWER(name), user_id) WHERE is_system = false;
```

## 宪章检查

*门槛: 必须在第 0 阶段研究前通过。第 1 阶段设计后重新检查。*

### I. 清晰的架构 ✓ 通过

- **分层结构**: 前端 (React/Uni-app) → 后端 API (Spring Boot) → 服务层 (领域) → 数据访问 (JPA/PostgreSQL)
- **单一职责**: 每个微服务边界清晰:
  - 后端 API: 业务逻辑、认证、数据管理
  - AI 服务: 仅负责图像识别
  - 前端客户端: 展示和用户交互
- **依赖方向**: 所有依赖向内流动；前端依赖后端 API，AI 服务独立隔离
- **模块边界**: 用户域、物品域、分类域、提醒域封装良好

**状态**: ✅ 符合要求

### II. 强类型 ✓ 通过

- **后端**: Java 21 严格类型，无原始类型
- **前端 Web**: TypeScript 5.x 严格模式
- **前端移动端**: TypeScript 配合 Uni-app
- **共享类型**: OpenAPI 3.x 规范生成类型安全的客户端 SDK
- **类型覆盖**: 公共 API 100% 显式类型 (OpenAPI 规范)，实现层 95%+

**状态**: ✅ 符合要求

### III. 严格的 API 契约 ✓ 通过

- **契约优先开发**: 实现前先定义 OpenAPI 3.x 规范
- **SpringDoc OpenAPI 3**: 自动生成 API 文档
- **版本管理**: REST API 语义化版本 (v1 端点)
- **破坏性变更**: 需要 MAJOR 版本升级和迁移指南
- **契约测试**: 自动化测试验证实现是否符合 OpenAPI 规范

**状态**: ✅ 符合要求

### IV. 自动化测试 ✓ 通过

- **测试金字塔**:
  - 单元测试: JUnit 5 (后端), pytest (AI), Vitest (前端) - 70% 目标
  - 集成测试: Spring Boot Test, Testcontainers - 20% 目标
  - E2E 测试: Playwright (Web), Uni-app testing - 10% 目标
- **TDD 实践**: 关键路径在实现前先编写测试
- **CI 集成**: 合并前所有测试必须通过 (GitHub Actions/GitLab CI)
- **测试隔离**: 测试使用隔离的 testcontainers 和模拟外部服务

**状态**: ✅ 符合要求

### V. 生产就绪 ✓ 通过

- **错误处理**: 全局异常处理器 (@RestControllerAdvice)，结构化错误响应
- **日志**: 结构化日志 (SLF4J + Logback) 配合关联 ID
- **监控**: Spring Boot Actuator 端点，Prometheus 指标，Grafana 仪表板
- **安全**: Spring Security 6 + JWT，输入验证 (Bean Validation)，限流 (Bucket4j)
- **配置**: 通过 application.yml、环境变量、Docker Compose 外部化
- **文档**: README, API 文档 (Swagger UI), 部署指南

**状态**: ✅ 符合要求

**总体门槛状态**: ✅ 通过 - 所有宪章原则已满足

## 项目结构

### 文档 (本功能)

```text
specs/001-item-management/
├── plan.md              # 本文件 (/speckit.plan 命令输出)
├── research.md          # 第 0 阶段输出 (/speckit.plan 命令)
├── data-model.md        # 第 1 阶段输出 (/speckit.plan 命令)
├── quickstart.md        # 第 1 阶段输出 (/speckit.plan 命令)
├── contracts/           # 第 1 阶段输出 (/speckit.plan 命令)
│   ├── openapi.yaml     # REST API 规范
│   └── websocket-events.md  # WebSocket 事件契约
└── tasks.md             # 第 2 阶段输出 (/speckit.tasks 命令 - 非 /speckit.plan 创建)
```

### 源代码 (仓库根目录)

```text
backend/
├── src/
│   ├── main/
│   │   ├── java/com/itemmanager/
│   │   │   ├── api/              # 控制器, DTO
│   │   │   ├── application/      # 服务层
│   │   │   ├── domain/           # 实体, 值对象
│   │   │   ├── infrastructure/   # 外部集成
│   │   │   │   ├── persistence/  # JPA 仓库
│   │   │   │   ├── redis/        # Redis 客户端
│   │   │   │   ├── meilisearch/  # 搜索客户端
│   │   │   │   ├── rabbitmq/     # 消息生产者
│   │   │   │   └── storage/      # MinIO/OSS 客户端
│   │   │   └── config/           # Spring 配置
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/     # Flyway 迁移
│   └── test/
│       ├── unit/
│       ├── integration/
│       └── contract/
├── pom.xml
└── Dockerfile

ai-service/
├── src/
│   ├── api/
│   │   ├── routes/               # FastAPI 端点
│   │   └── schemas/              # Pydantic 模型
│   ├── services/
│   │   ├── ocr_service.py        # OCR 处理
│   │   └── vision_service.py     # LLaVA 集成
│   ├── models/
│   │   └── ollama_client.py      # Ollama API 客户端
│   └── config/
│       └── settings.py
├── tests/
│   ├── unit/
│   └── integration/
├── requirements.txt
├── pyproject.toml
└── Dockerfile

frontend-web/
├── src/
│   ├── components/
│   │   ├── common/               # 共享 UI 组件
│   │   ├── items/                # 物品相关组件
│   │   ├── categories/           # 分类组件
│   │   └── reminders/            # 提醒组件
│   ├── pages/
│   │   ├── ItemsPage.tsx
│   │   ├── ItemDetailPage.tsx
│   │   ├── CategoriesPage.tsx
│   │   └── SettingsPage.tsx
│   ├── hooks/
│   │   ├── useAuth.ts
│   │   ├── useWebSocket.ts
│   │   └── useItems.ts
│   ├── services/
│   │   ├── api.ts                # API 客户端
│   │   └── websocket.ts          # WebSocket 客户端
│   ├── stores/
│   │   └── useStore.ts           # Zustand 状态存储
│   ├── types/
│   │   └── generated.ts          # OpenAPI 生成的类型
│   └── utils/
│       ├── offline.ts            # 离线队列
│       └── pinyin.ts             # 拼音转换
├── public/
├── tests/
│   ├── unit/
│   └── e2e/
├── package.json
├── vite.config.ts
├── tailwind.config.js
└── Dockerfile

frontend-mobile/
├── src/
│   ├── pages/
│   │   ├── items/
│   │   ├── categories/
│   │   └── settings/
│   ├── components/
│   ├── store/                    # Pinia 状态存储
│   ├── api/                      # 网络请求
│   ├── utils/
│   └── static/
├── pages.json                    # Uni-app 页面配置
├── manifest.json                 # Uni-app 清单
├── package.json
└── vite.config.ts

docker/
├── docker-compose.yml
├── docker-compose.dev.yml
├── nginx/
│   └── nginx.conf
├── prometheus/
│   └── prometheus.yml
└── grafana/
    └── dashboards/

monitoring/
├── prometheus/
│   └── alerts.yml
└── grafana/
    └── dashboards/
```

**结构决策**: 多项目 monorepo，包含三个主应用 (backend, ai-service, frontend-web, frontend-mobile) 以及共享的 docker/monitoring 基础设施。选择此结构的原因:
1. **清晰分离**: 每个服务有自己的技术栈和部署生命周期
2. **独立扩展**: AI 服务可与后端 API 分开扩展
3. **团队自主**: 前端和后端团队可独立工作
4. **共享基础设施**: Docker compose 和监控配置集中管理

## 复杂度跟踪

未检测到违规。所有宪章原则已满足。

| 违规项 | 为何需要 | 被拒绝的更简单替代方案及原因 |
|--------|----------|------------------------------|
| 无 | 无 | 无 |

---

## 设计后宪章检查

*第 1 阶段 (数据模型与契约) 完成后的重新评估*

### I. 清晰的架构 ✓ 通过

**设计验证**:
- ✅ 分层架构保持: 前端 → 后端 API → 服务层 → 数据访问
- ✅ 模块边界强制执行: 用户、物品、分类、提醒域清晰分离
- ✅ 依赖方向验证: 所有依赖向内流动
- ✅ AI 服务隔离: 独立服务，具有明确的 API 契约

**证据**:
- 数据模型显示清晰的实体边界 (data-model.md)
- API 契约定义明确的接口 (contracts/api/openapi.yaml)
- WebSocket 事件有定义的模式 (contracts/websocket/websocket-schemas.md)

### II. 强类型 ✓ 通过

**设计验证**:
- ✅ 后端: Java 21 所有实体严格类型
- ✅ 前端 Web: TypeScript 5.x 严格模式
- ✅ AI 服务: Python 3.11 配合 Pydantic 模型
- ✅ 共享类型: OpenAPI 3.x 生成类型安全的 SDK

**证据**:
- 实体字段显式类型 (data-model.md L53-137)
- OpenAPI 模式定义所有请求/响应类型 (contracts/api/openapi.yaml)
- Pydantic 模型强制运行时验证

### III. 严格的 API 契约 ✓ 通过

**设计验证**:
- ✅ OpenAPI 3.x 规范完整
- ✅ 所有端点都有请求/响应模式文档
- ✅ 版本管理策略: v1 端点
- ✅ 契约测试已规划 (quickstart.md L227)

**证据**:
- contracts/api/openapi.yaml 中完整的 OpenAPI 规范
- 认证流程已文档化 (quickstart.md L284-306)
- WebSocket 事件模式已定义 (contracts/websocket/websocket-schemas.md)

### IV. 自动化测试 ✓ 通过

**设计验证**:
- ✅ 测试金字塔定义: 70% 单元测试, 20% 集成测试, 10% E2E 测试
- ✅ 所有组件的测试框架已选定
- ✅ CI 集成已规划
- ✅ 测试隔离策略已定义 (Testcontainers)

**证据**:
- 测试命令已文档化 (quickstart.md L217-236)
- 集成测试使用 Testcontainers (research.md L333)
- AI 服务使用 pytest (research.md L337)
- E2E 使用 Playwright (research.md L342)

### V. 生产就绪 ✓ 通过

**设计验证**:
- ✅ 错误处理: 全局异常处理器已设计
- ✅ 日志: SLF4J 结构化日志
- ✅ 监控: Prometheus + Grafana + Loki 技术栈
- ✅ 安全: Spring Security 6 + JWT，限流
- ✅ 配置: 通过环境变量外部化
- ✅ 文档: 完整的快速入门指南

**证据**:
- 监控技术栈已定义 (quickstart.md L424-440)
- 安全措施已文档化 (research.md L285-310)
- 生产部署指南 (quickstart.md L383-421)
- 环境变量已文档化 (quickstart.md L410-421)

**设计后总体门槛状态**: ✅ 通过 - 所有宪章原则在设计阶段后已验证
