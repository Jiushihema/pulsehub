# PulseHub · 高并发内容社区与福利券秒杀后端

基于 **Spring Boot 4 + JDK 21 + MySQL 8 + Redis 7 + Redisson + RabbitMQ** 构建的后端实战项目，覆盖内容社区 CRUD、百万级数据索引与游标分页、防超卖与一人一单并发控制、多级缓存一致性、分布式锁、异步消息与延迟死信队列、自定义线程池及 AOP 接口限流等核心工程场景。

---

## 系统架构图

```mermaid
flowchart LR
    Client["Web / Apifox / Swagger UI"] --> Auth["JWT AuthInterceptor\n(ThreadLocal UserContext)"]
    Auth --> AOP["@RateLimit AOP 切面\n(Redis 固定窗口限流 429)"]
    AOP --> Ctrl["REST Controllers\n(User / Post / Comment / Wallet / Coupon)"]

    Ctrl --> PostSvc["PostService\n(详情缓存 + 游标分页 + 点赞/热榜)"]
    Ctrl --> CmtSvc["CommentService\n(评论落库 + MQ 投递)"]
    Ctrl --> CouponLock["Redisson 分布式锁\n(couponId + userId)"]
    Ctrl --> WalletSvc["WalletService\n(@Transactional 原子转账)"]

    CouponLock --> CouponSvc["CouponService\n(原子扣库存 + 唯一索引兜底)"]
    PostSvc -. "@Async 异步审计" .-> Pool["自定义线程池\n(pulseAsyncExecutor)"]

    PostSvc --> Redis[("Redis 7\nString/Set/ZSet/List")]
    AOP --> Redis
    CouponLock --> Redis

    PostSvc --> MySQL[("MySQL 8\n百万级 posts + 联合索引")]
    CmtSvc --> MySQL
    CouponSvc --> MySQL
    WalletSvc --> MySQL

    CmtSvc --> MQ["RabbitMQ\nDirectExchange + 5s Delay + DLQ"]
    MQ --> Consumer["NotificationConsumer\n(手动 ACK + messageId 幂等)"]
    Consumer --> Redis
```

---

## 核心技术栈

| 分类 | 技术选型 |
|---|---|
| 核心框架 | Java 21、Spring Boot 4.0.10、Spring Web MVC、Spring AspectJ (AOP) |
| 数据存储 | MySQL 8.0、MyBatis-Plus 3.5.18、HikariCP |
| 缓存与锁 | Redis 7、Spring Data Redis (`StringRedisTemplate`)、Redisson 3.43.0 |
| 消息队列 | RabbitMQ 3（`spring-boot-starter-amqp`，DirectExchange + 手动 ACK + TTL 延迟/死信队列） |
| 安全与文档 | JJWT 0.12.6（Bearer Token）、BCrypt 密码加密、HTML XSS 转义、SpringDoc OpenAPI 3.1.1 |
| 测试与容器 | JUnit 5、Mockito、Testcontainers 2（临时 Redis 容器隔离测试）、Docker |

---

## 核心工程亮点与实测压测数据

| 优化/工程模块 | 核心方案 | 实测量化效果 |
|---|---|---|
| **百万级 SQL 慢查询优化** | 为 `posts`（100 万行）建立联合索引 `idx_user_status_id(user_id, status, id)`，结合游标分页 `WHERE id < lastId` 消除深分页回表与 `COUNT(*)` | 典型列表查询耗时 **`2,322 ms → 8 ms`**（提速 ~290 倍），游标分页 `0` 次 `COUNT(*)` |
| **高并发秒杀防超卖 & 一人一单** | **Redisson 分布式锁（锁包事务外 + WatchDog 续期）**前置拦并发 + **MySQL `stock > 0` 原子更新** + **`uk_coupon_user` 唯一索引**物理兜底 | 200 并发抢 10 库存从超卖 `99` 单降至 **`0` 超卖（10 单、库存归 0）**；同用户 20 并发抢券 19 次在 Redis 层直接拦截 |
| **热点详情缓存与一致性** | Cache-Aside（先更 DB 再删缓存）+ 空值占位防穿透 + 随机 TTL（`300+0~59s`）防雪崩；Redis `Set` 点赞 + `ZSet` 24h 热榜 | 32 并发 3,200 次详情压测，QPS 由 **`1,208 → 4,954`**（提升 **~4.1 倍**，总耗时下降 **75.6%**） |
| **RabbitMQ 异步通知与延迟死信** | 评论落库后异步投递 MQ，消费端开启 **手动 ACK** + `messageId` Redis `SETNX` 幂等防重 + 写入 Redis 站内信；配置 `TTL(5s) + DLQ` 延迟队列 | 评论主接口毫秒级返回；5 秒延迟消息实测 **`5.026 s`** 精准路由至死信消费者 |
| **自定义线程池与 AOP 限流** | 自定义 `ThreadPoolTaskExecutor`（核心 4 / 最大 8 / 有界队列 100 / `CallerRunsPolicy`）；自定义 `@RateLimit` + `@Around` 切面实现 Redis 限流 | 窗口内超限自动拦截返回统一 `429` 业务码，业务代码零侵入 |

---

## 本地快速启动

1. **启动基础设施**（MySQL 8 端口 `3307`，Docker Redis `6379` & RabbitMQ `5672/15672`）：
   ```powershell
   docker start redis rabbitmq
   ```
2. **启动应用**（JDK 21）：
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
3. **接口文档与调试**：
   - Swagger UI：`http://localhost:8080/swagger-ui/index.html`
   - RabbitMQ 管理后台：`http://localhost:15672`（`guest / guest`）
   - 静态联调页面：`http://localhost:8080/index.html`
