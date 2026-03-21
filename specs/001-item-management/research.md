# 研究：物品管理系统 (Item Management System)

**分支**: `001-item-management` | **日期**: 2026-03-10

本文档整合了物品管理系统的研究发现和技术决策。

## 研究摘要

所有技术决策已由用户基于详细的需求分析预先确定。本文档作为所选技术栈的理由参考。

---

## 1. 后端技术栈

### 决策：Java 21 + Spring Boot 3.x

**理由:**
- 企业应用最成熟的生态系统
- 与 Spring Security (JWT 认证)、Spring Data JPA (ORM)、Spring WebSocket (实时同步) 原生集成
- 内置 Quartz Scheduler 用于定时提醒
- 对 Redis、RabbitMQ 集成提供一流支持
- SpringDoc OpenAPI 3 用于自动生成 API 文档
- 强类型配合编译时检查

**考虑过的替代方案:**
| 替代方案 | 拒绝原因 |
|---------|---------|
| Node.js + NestJS | ORM 生态系统不够成熟，类型较弱 |
| Go + Gin | 内置功能较少，样板代码更多 |
| Python + Django | 并发请求性能较低 |

---

## 2. 前端 Web 技术栈

### 决策：React 18 + TypeScript + Vite 5

**理由:**
- React 生态系统是复杂 SPA 最成熟的选择
- TypeScript 提供类型安全和更好的 IDE 支持
- Vite 提供最快的构建时间和热模块替换
- Zustand 轻量级 (1KB) 用于全局状态管理
- React Query 处理服务器状态缓存和同步
- Ant Design 5.x 提供全面的 PC 端组件，支持 i18n

**考虑过的替代方案:**
| 替代方案 | 拒绝原因 |
|---------|---------|
| Vue 3 + Vite | 移动端已选择 (Uni-app)，Web 端选择不同技术以实现团队专业化 |
| Next.js | 此认证 SPA 不需要 SSR |
| Angular | 学习曲线更陡，更冗长 |

### 状态管理：Zustand + React Query

**理由:**
- Zustand: 最小样板代码，无需 providers，出色的 TypeScript 支持
- React Query: 内置缓存、后台重新获取、乐观更新
- 清晰分离：Zustand 用于客户端状态，React Query 用于服务器状态

---

## 3. 移动端/小程序技术栈

### 决策：Uni-app (Vue 3 + Composition API)

**理由:**
- 单一代码库可编译为微信小程序、Android APK 和 H5
- 节省约 60% 的跨平台开发成本
- HBuilderX 云打包用于生成 APK
- uview-plus 提供多平台兼容的 UI 组件
- Pinia (Vue 生态系统) 与 Uni-app SSR 兼容

**考虑过的替代方案:**
| 替代方案 | 拒绝原因 |
|---------|---------|
| Flutter | 无法编译为微信小程序 |
| React Native | 小程序支持有限 |
| 原生开发 (Kotlin + Swift) | 分离平台的开发成本是 3 倍 |

---

## 4. 图像识别服务

### 决策：Python 3.11 + FastAPI + Ollama (LLaVA-13B)

**理由:**
- 需求中指定：Ollama 本地 LLM 部署
- LLaVA-13B 支持多模态理解 (图像 + 文本)
- FastAPI 提供异步高性能 API
- OpenCV 用于图像预处理 (去噪、对比度增强)
- Tesseract OCR 用于日期提取，配合正则表达式解析
- 优雅降级：模型不可用时返回 HTTP 503

**考虑过的替代方案:**
| 替代方案 | 拒绝原因 |
|---------|---------|
| 云 API (Google Vision, Azure) | 需求指定本地 Ollama 部署 |
| YOLO + 独立 OCR | 更复杂，LLaVA 同时处理识别和 OCR |

### 性能优化:
- Ollama keep_alive=-1 保持模型在 GPU 内存中
- asyncio + 信号量将并发请求限制为 4
- 基于 GPU 密集型操作的队列请求处理

---

## 5. 数据库选择

### 决策：PostgreSQL 16

**理由:**
- JSONB 用于灵活的扩展属性 (如自定义字段)
- 内置全文搜索 (补充 Meilisearch)
- LISTEN/NOTIFY 用于实时事件
- ACID 事务用于物品 + 提醒记录
- 成熟的 Spring Data JPA 集成

**考虑过的替代方案:**
| 替代方案 | 拒绝原因 |
|---------|---------|
| MySQL | JSON 支持较弱，无 LISTEN/NOTIFY |
| MongoDB | 关系型数据 (物品 + 提醒) 更适合 SQL |
| CockroachDB | 对 100-500 并发用户来说过于复杂 |

---

## 6. 搜索引擎

### 决策：Meilisearch

**理由:**
- 通过 charabia 实现原生中文分词
- 内置容错 (oneTypo=4 字符, twoTypos=8 字符)
- 索引更新延迟 <50ms
- 部署简单 (单个二进制文件)
- 支持向量搜索 (v1.6+) 用于语义匹配
- 通过后端生成的拼音字段实现拼音搜索

**考虑过的替代方案:**
| 替代方案 | 拒绝原因 |
|---------|---------|
| Elasticsearch | 部署更重，对 100-500 用户来说过于复杂 |
| Algolia | 供应商锁定，大规模时成本较高 |
| PostgreSQL FTS | 无容错功能，无向量搜索 |

### 搜索配置:
```yaml
searchableAttributes: [name, description, category, pinyin]
filterableAttributes: [userId, categoryId, status, expireDate]
sortableAttributes: [createdAt, expireDate]
typoTolerance:
  enabled: true
  minWordSizeForTypos:
    oneTypo: 4
    twoTypos: 8
```

---

## 7. 缓存层

### 决策：Redis 7 (集群/哨兵)

**理由:**
- 短信验证码 TTL 存储
- JWT refresh token + 黑名单存储
- 热点物品列表缓存
- WebSocket 会话状态用于多实例同步
- Pub/Sub 频道用于跨实例消息广播

**考虑过的替代方案:**
| 替代方案 | 拒绝原因 |
|---------|---------|
| Memcached | 无持久化，无 Pub/Sub |
| Hazelcast | 对当前规模来说过于复杂 |

---

## 8. 消息队列

### 决策：RabbitMQ

**理由:**
- 将提醒任务与业务逻辑解耦
- 死信队列用于失败的推送重试
- 轻量且可靠
- 当前规模不需要 Kafka 的复杂性

**考虑过的替代方案:**
| 替代方案 | 拒绝原因 |
|---------|---------|
| Kafka | 对 100-500 用户来说过于复杂，运维复杂度更高 |
| Redis Streams | 消费者组支持不够成熟 |
| AWS SQS | 供应商锁定，大规模时成本较高 |

---

## 9. 对象存储

### 决策：MinIO (开发) / 阿里云 OSS (生产)

**理由:**
- MinIO 用于零成本的本地开发
- S3 兼容 API 可无缝切换到阿里云 OSS
- 单张图片限制：10MB
- 预签名 URL 用于前端直接访问

**考虑过的替代方案:**
| 替代方案 | 拒绝原因 |
|---------|---------|
| 本地文件系统 | 无可扩展性，备份复杂 |
| AWS S3 | 从中国访问延迟较高 |

---

## 10. 短信服务

### 决策：阿里云短信 / 腾讯云短信

**理由:**
- 手机 + 短信验证登录的核心依赖
- 阿里云在中国有更好的稳定性和延迟
- 预估日访问量的成本可控

**考虑过的替代方案:**
| 替代方案 | 拒绝原因 |
|---------|---------|
| Twilio | 成本较高，未针对中国优化 |
| 自建短信网关 | 可靠性问题 |

---

## 11. 推送通知

### 决策：FCM (Android) + 微信模板消息 + Web Push

**理由:**
- 平台原生推送通道是必需的
- 统一的 RabbitMQ 消费者架构
- 只需添加消费者即可添加新通道

**架构:**
```
提醒服务 -> RabbitMQ -> 消费者 (Android/FCM)
                       -> 消费者 (小程序/微信)
                       -> 消费者 (Web/Web Push)
```

---

## 12. API 网关

### 决策：Nginx 1.26

**理由:**
- 反向代理 + SSL 终止
- Web 客户端 SPA 的静态资源服务
- 限流 (limit_req 模块)
- WebSocket 升级透传
- 当前规模不需要 Kong/APISIX

---

## 13. 容器化

### 决策：Docker + Docker Compose

**理由:**
- 当前规模 (100-500 用户) 不需要 Kubernetes
- Compose 用一条命令启动所有服务
- 运维和调试更简单

**docker-compose.yml 中的服务:**
1. PostgreSQL 16
2. Redis 7
3. RabbitMQ
4. Meilisearch
5. MinIO
6. 后端 (Spring Boot)
7. AI 服务 (FastAPI)

---

## 14. 监控技术栈

### 决策：Prometheus + Grafana + Loki

**理由:**
- Spring Boot Actuator 暴露指标
- Loki 聚合日志
- Grafana 统一仪表板
- AlertManager 用于异常告警

---

## 待定事项 / 需要澄清

所有技术决策已解决。无待处理的澄清事项。

---

## 下一步

1. **第 1 阶段**: 生成 data-model.md (实体定义)
2. **第 1 阶段**: 生成 contracts/ (OpenAPI 规范, WebSocket 模式)
3. **第 1 阶段**: 生成 quickstart.md (开发环境搭建指南)
