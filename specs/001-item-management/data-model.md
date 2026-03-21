# 数据模型：物品管理系统 (Item Management System)

**分支**：`001-item-management` | **日期**：2026-03-10

本文档定义了物品管理系统的数据实体、它们的关系、验证规则和状态转换。

---

## 实体关系图

```
┌─────────────┐       ┌─────────────┐       ┌─────────────────┐
│    User     │       │   Category  │       │      Item       │
├─────────────┤       ├─────────────┤       ├─────────────────┤
│ id          │──┐    │ id          │──┐    │ id              │
│ phone       │  │    │ user_id (FK)│  │    │ user_id (FK)    │
│ nickname    │  │    │ name        │  │    │ category_id (FK)│
│ avatar_url  │  │    │ icon        │  │    │ name            │
│ reminder_   │  │    │ color       │  │    │ description     │
│   advance_  │  │    │ sort_order  │  │    │ quantity        │
│   days      │  │    │ created_at  │  │    │ purchase_date   │
│ created_at  │  │    │ updated_at  │  │    │ expire_date     │
│ updated_at  │  │    └─────────────┘  │    │ image_url       │
└─────────────┘  │                     │    │ status          │
                 │                     │    │ reminder_enabled│
                 │    ┌─────────────┐  │    │ pinyin          │
                 │    │  Reminder   │  │    │ version         │
                 │    ├─────────────┤  │    │ created_at      │
                 └───>│ id          │  │    │ updated_at      │
                      │ item_id(FK) │◄─┘    └─────────────────┘
                      │ user_id(FK) │
                      │ type        │       ┌─────────────────┐
                      │ status      │       │ VerificationCode│
                      │ sent_at     │       ├─────────────────┤
                      │ channels    │       │ id              │
                      │ created_at  │       │ phone           │
                      └─────────────┘       │ code            │
                                            │ expires_at      │
                                            │ used            │
                                            │ created_at      │
                                            └─────────────────┘
```

---

## 1. User 实体

### 描述
基于手机号认证的系统用户。每个用户拥有隔离的物品数据。

### 字段

| 字段 | 类型 | 约束 | 描述 |
|------|------|------|------|
| id | UUID | PK, NOT NULL, AUTO-GENERATED | 唯一用户标识符 |
| phone | VARCHAR(20) | UNIQUE, NOT NULL, INDEX | 用于登录的手机号 |
| nickname | VARCHAR(50) | NULLABLE | 显示名称 |
| avatar_url | VARCHAR(500) | NULLABLE | 头像图片 URL |
| reminder_advance_days | INTEGER | NOT NULL, DEFAULT 7 | 过期前多少天发送提醒 |
| created_at | TIMESTAMP | NOT NULL, AUTO-GENERATED | 账户创建时间 |
| updated_at | TIMESTAMP | NOT NULL, AUTO-UPDATE | 最后更新时间 |

### 验证规则
- `phone`：必须匹配中国手机号格式 `^1[3-9]\d{9}$`
- `nickname`：如果提供，最多 50 个字符
- `reminder_advance_days`：必须在 1 到 30 之间

### 索引
- `idx_user_phone` UNIQUE on `phone`

### 业务规则
- 新用户默认 `reminder_advance_days = 7`
- 手机号注册后不可更改
- 账户删除：数据保留 30 天，之后永久删除

---

## 2. Category 实体

### 描述
用户自定义的物品分类。每个用户拥有自己的分类列表。

### 字段

| 字段 | 类型 | 约束 | 描述 |
|------|------|------|------|
| id | UUID | PK, NOT NULL, AUTO-GENERATED | 唯一分类标识符 |
| user_id | UUID | FK(user.id), NOT NULL, INDEX | 分类所有者 |
| name | VARCHAR(50) | NOT NULL | 分类名称 |
| icon | VARCHAR(50) | NULLABLE | 图标标识符 |
| color | VARCHAR(20) | NULLABLE | 颜色十六进制代码 |
| sort_order | INTEGER | NOT NULL, DEFAULT 0 | 显示顺序 |
| created_at | TIMESTAMP | NOT NULL, AUTO-GENERATED | 创建时间 |
| updated_at | TIMESTAMP | NOT NULL, AUTO-UPDATE | 最后更新时间 |

### 验证规则
- `name`：必填，最多 50 个字符，不能为空
- `icon`：可选，如果提供必须是有效的图标标识符
- `color`：可选，如果提供必须是有效的十六进制颜色值（#RRGGBB）
- `sort_order`：必须 >= 0

### 索引
- `idx_category_user_id` on `user_id`
- `idx_category_user_name` UNIQUE on `(user_id, name)`

### 业务规则
- 每个用户的分类名称必须唯一
- 删除分类不会删除关联的物品（物品变为未分类）
- 新用户的分类列表为空（按规范无默认分类）

---

## 3. Item 实体

### 描述
表示用户物品的核心实体，包含追踪信息。

### 字段

| 字段 | 类型 | 约束 | 描述 |
|------|------|------|------|
| id | UUID | PK, NOT NULL, AUTO-GENERATED | 唯一物品标识符 |
| user_id | UUID | FK(user.id), NOT NULL, INDEX | 物品所有者 |
| category_id | UUID | FK(category.id), NULLABLE, INDEX | 物品分类 |
| name | VARCHAR(100) | NOT NULL, INDEX | 物品名称 |
| description | VARCHAR(500) | NULLABLE | 备注信息 |
| quantity | INTEGER | NOT NULL, DEFAULT 1 | 物品数量 |
| purchase_date | DATE | NOT NULL | 购买日期 |
| expire_date | DATE | NULLABLE, INDEX | 过期日期 |
| image_url | VARCHAR(500) | NULLABLE | 物品图片 URL |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'NORMAL', INDEX | 物品状态 |
| reminder_enabled | BOOLEAN | NOT NULL, DEFAULT TRUE | 是否启用提醒 |
| pinyin | VARCHAR(200) | NULLABLE, INDEX | 用于搜索的拼音 |
| version | INTEGER | NOT NULL, DEFAULT 0 | 乐观锁版本号 |
| created_at | TIMESTAMP | NOT NULL, AUTO-GENERATED | 创建时间 |
| updated_at | TIMESTAMP | NOT NULL, AUTO-UPDATE | 最后更新时间 |

### 状态值（枚举）
| 值 | 描述 |
|----|------|
| NORMAL | 物品处于正常期内 |
| EXPIRING_SOON | 物品将在 reminder_advance_days 内过期 |
| EXPIRED | 物品已超过 expire_date |

### 验证规则
- `name`：必填，最多 100 个字符
- `description`：如果提供，最多 500 个字符
- `quantity`：必须是正整数 >= 1
- `purchase_date`：必填，不能是未来日期
- `expire_date`：可选，如果提供且早于购买日期，提示用户确认
- `image_url`：可选，最多 500 个字符，必须是有效的 URL
- `status`：必须是以下之一：NORMAL, EXPIRING_SOON, EXPIRED

### 索引
- `idx_item_user_id` on `user_id`
- `idx_item_category_id` on `category_id`
- `idx_item_expire_date` on `expire_date`
- `idx_item_status` on `status`
- `idx_item_name` on `name`
- `idx_item_pinyin` on `pinyin`

### 业务规则
- `status` 根据 `expire_date` 和用户的 `reminder_advance_days` 自动计算
- `pinyin` 从 `name` 自动生成，用于搜索
- 通过 `version` 字段实现乐观锁以处理并发更新（后写入者胜出）
- 用户物品数量无硬性限制（分页处理大列表）
- 图片上传限制：每张图片最大 10MB

### 状态转换

```
                    ┌─────────────────┐
                    │     NORMAL      │
                    └────────┬────────┘
                             │
              expire_date - reminder_advance_days <= today
                             │
                             ▼
                    ┌─────────────────┐
                    │ EXPIRING_SOON   │
                    └────────┬────────┘
                             │
                    expire_date < today
                             │
                             ▼
                    ┌─────────────────┐
                    │    EXPIRED      │
                    └─────────────────┘

注意：如果 expire_date 被延长，状态可以恢复为 NORMAL
```

---

## 4. Reminder 实体

### 描述
发送给用户的过期物品提醒通知记录。

### 字段

| 字段 | 类型 | 约束 | 描述 |
|------|------|------|------|
| id | UUID | PK, NOT NULL, AUTO-GENERATED | 唯一提醒标识符 |
| item_id | UUID | FK(item.id), NOT NULL, INDEX | 关联的物品 |
| user_id | UUID | FK(user.id), NOT NULL, INDEX | 提醒接收者 |
| type | VARCHAR(20) | NOT NULL | 提醒类型 |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'PENDING' | 投递状态 |
| channels | JSONB | NOT NULL | 使用的推送渠道 |
| sent_at | TIMESTAMP | NULLABLE | 实际发送时间 |
| error_message | TEXT | NULLABLE | 投递失败时的错误信息 |
| created_at | TIMESTAMP | NOT NULL, AUTO-GENERATED | 创建时间 |

### 类型值（枚举）
| 值 | 描述 |
|----|------|
| EXPIRATION_WARNING | 物品过期前的提醒 |

### 状态值（枚举）
| 值 | 描述 |
|----|------|
| PENDING | 等待投递 |
| SENT | 投递成功 |
| FAILED | 投递失败 |

### 验证规则
- `channels`：必须是有效的渠道名称 JSON 数组（例如：`["fcm", "wechat", "webpush"]`）

### 索引
- `idx_reminder_item_id` on `item_id`
- `idx_reminder_user_id` on `user_id`
- `idx_reminder_status` on `status`

### 业务规则
- 每个物品每天只发送一条提醒（去重）
- 失败的提醒进入死信队列重试
- 如果 `item.reminder_enabled = FALSE`，则不创建提醒

---

## 5. VerificationCode 实体

### 描述
用于基于手机号认证的短信验证码。

### 字段

| 字段 | 类型 | 约束 | 描述 |
|------|------|------|------|
| id | UUID | PK, NOT NULL, AUTO-GENERATED | 唯一验证码标识符 |
| phone | VARCHAR(20) | NOT NULL, INDEX | 手机号 |
| code | VARCHAR(6) | NOT NULL | 6 位数字验证码 |
| expires_at | TIMESTAMP | NOT NULL, INDEX | 过期时间 |
| used | BOOLEAN | NOT NULL, DEFAULT FALSE | 验证码是否已使用 |
| created_at | TIMESTAMP | NOT NULL, AUTO-GENERATED | 创建时间 |

### 验证规则
- `phone`：必须匹配中国手机号格式
- `code`：必须是精确的 6 位数字
- `expires_at`：必须是未来的时间戳

### 索引
- `idx_verification_code_phone` on `phone`
- `idx_verification_code_expires_at` on `expires_at`

### 业务规则
- 验证码 5 分钟后过期
- 速率限制：每个手机号每分钟 1 条短信
- 验证码成功使用后失效
- 每个手机号每小时最多 5 个验证码（防止滥用）

---

## 6. RefreshToken 实体（Redis 存储）

### 描述
用于会话管理的 JWT 刷新令牌。存储在 Redis 中并设置 TTL。

### 字段（Redis Hash）

| 字段 | 类型 | 约束 | 描述 |
|------|------|------|------|
| token_id | String | PK | 唯一令牌标识符 |
| user_id | String | NOT NULL, INDEX | 关联的用户 |
| expires_at | Timestamp | NOT NULL | 令牌过期时间 |
| created_at | Timestamp | NOT NULL | 令牌创建时间 |
| revoked | Boolean | NOT NULL, DEFAULT FALSE | 令牌是否已撤销 |

### Redis 键结构
- `refresh_token:{token_id}` - 令牌数据
- `user_tokens:{user_id}` - 用户的 token_id 集合

### 业务规则
- Refresh token 30 天后过期
- Access token 2 小时后过期
- 已撤销的令牌加入 JWT 黑名单
- 每个用户最多 5 个活跃会话

---

## 搜索索引模式（Meilisearch）

### 物品索引

```json
{
  "id": "uuid",
  "userId": "uuid",
  "categoryId": "uuid",
  "name": "string",
  "description": "string",
  "category": "string",
  "pinyin": "string",
  "status": "string",
  "expireDate": "timestamp",
  "createdAt": "timestamp"
}
```

### 配置

```json
{
  "searchableAttributes": ["name", "description", "category", "pinyin"],
  "filterableAttributes": ["userId", "categoryId", "status", "expireDate"],
  "sortableAttributes": ["createdAt", "expireDate"],
  "typoTolerance": {
    "enabled": true,
    "minWordSizeForTypos": {
      "oneTypo": 4,
      "twoTypos": 8
    }
  }
}
```

---

## 数据迁移策略

### 初始设置
1. 创建包含所有表的 PostgreSQL 模式
2. 创建索引
3. 使用配置初始化 Meilisearch 索引
4. 无需初始数据填充（用户从空白开始）

### 后续迁移
- 使用 Flyway 进行数据库迁移
- 版本控制的迁移脚本
- 生产环境零停机迁移策略

---

## 性能考虑

1. **分页**：所有列表接口使用基于游标的分页（默认每页 20 条）
2. **索引**：所有外键和频繁查询的字段都已建立索引
3. **反规范化**：`pinyin` 字段反规范化以提升搜索性能
4. **乐观锁**：`version` 字段防止并发场景下的更新丢失
5. **软删除**：未实现 — 使用硬删除以简化（用户数据隔离）

---

## 安全考虑

1. **数据隔离**：所有查询在 Repository 层按 `user_id` 过滤
2. **输入验证**：所有输入在持久化之前在 API 层进行验证
3. **敏感数据**：不存储敏感数据（仅存储手机号，无密码）
4. **审计追踪**：所有实体都有 `created_at` 和 `updated_at`
