# Java 后端 12 周速成 · 进度清单

(勾选数 = 进度,完成度见 progress.html)

## W1 Java 核心避坑/集合/排错
- [x] 订单清洗对账工具(去重/安全删除/分组统计/BigDecimal)
- [ ] JUnit 5 单元测试 ≥6 个
- [x] Stream 三板斧(filter/map/collect)
- [x] 验收:读栈 10 秒定位 + 迭代器/getOrDefault 排雷
- [x] 周测:闭卷 2 题(抓 Bug + 读栈)

## W2 Git + Maven + Spring Boot IoC/MVC
- [x] PulseHub 项目 + 注册/登录/查询接口
- [x] Maven 阿里云镜像
- [x] Git 分支 + 亲手解决合并冲突
- [x] Apifox 接口集
- [x] IDEA 断点 Debug 练熟
- [x] git remote/push + .gitignore 推到 GitHub
- [x] MockMvc 测试 Controller
- [ ] 验收:口述为什么 new Service() 破坏 Spring 管理
- [ ] 周测:闭卷手写 Controller→Service

## W3 MySQL 建模 + SQL + MyBatis-Plus
- [x] 建表 users/posts/comments + 3 条核心 SQL
- [x] 数据库客户端连上 MySQL
- [ ] 按 Review 修正 SQL(status/VARCHAR 等)
- [x] Lombok(@Data/@Slf4j)
- [ ] 接入 MyBatis-Plus,接口真实落库
- [ ] 发帖/编辑/删帖/分页/评论全链路
- [ ] Mapper 集成测试
- [ ] 验收:手写多条件+排序+分页 SQL
- [ ] 周测:闭卷写 3 条 SQL

## W4 JWT + Spring Security + 事务 + 首月复盘
- [ ] JWT 登录 + 拦截器 + 仅作者可删帖
- [ ] 密码加盐哈希 + Spring Security 基础
- [ ] 安全基础:SQL 注入/XSS 防护
- [ ] 钱包转账 @Transactional + 异常回滚测试
- [ ] Mockito 测试 Service
- [ ] Apifox 后置脚本自动带 Token
- [x] SLF4J/Logback 规范日志
- [ ] 统一错误码 + 参数校验 + OpenAPI 文档
- [ ] 验收:无 Token 拒绝访问;异常 100% 回滚
- [ ] 月度复盘 + 周测

## W5 索引底层 + 百万级慢查询调优
- [ ] 灌入 100 万条数据
- [ ] EXPLAIN + 慢查询日志复现慢 SQL
- [ ] 联合索引 + 深分页优化到 50ms
- [ ] 调优实验报告
- [ ] 周测:看 EXPLAIN 判断是否走索引

## W6 并发基础 + 锁防超卖
- [ ] 抢购模块 + 200 并发复现超卖(JMeter/Apifox)
- [ ] 原子更新 / 乐观锁修复
- [ ] 多线程并发单元测试(CountDownLatch)
- [ ] 零超卖压测报告
- [ ] 周测:讲清 if(stock>0) 为何拦不住并发

## W7 Redis 热榜 + 缓存一致性
- [ ] ZSet 24h 热榜
- [ ] 详情缓存(防穿透/雪崩、先更 DB 再删缓存)
- [ ] Set 点赞
- [ ] Redis 可视化客户端
- [ ] Testcontainers 集成测试
- [ ] 加缓存前后 QPS 对比
- [ ] 周测

## W8 分布式锁 + MQ + 异步 + 限流(封版)
- [ ] Redisson 一人一单
- [ ] RabbitMQ 最小实验(异步通知)
- [ ] 自定义线程池
- [ ] 注解+AOP+Redis 限流
- [ ] 项目联调 + 架构图
- [ ] 周测

## W9 Linux + Docker + CI/CD + 可观测
- [ ] Dockerfile + docker-compose 一键启动
- [ ] SSH 终端 + tail/grep 翻日志
- [ ] mvn dependency:tree 排冲突
- [ ] GitHub Actions 自动构建 + 跑测试
- [ ] Actuator + 指标监控
- [ ] 对外可访问接口/Swagger
- [ ] 周测

## W10 AI 模块 + 算法手撕 + 原理深挖
- [ ] Spring AI 调用大模型(帖子摘要)
- [ ] RAG/语义搜索最小实现
- [ ] 审查并修正 AI 生成的代码(记录 Bug)
- [ ] 关 AI 刷 35 道高频题
- [ ] 《PulseHub 深挖 25 问》
- [ ] 简历初稿
- [ ] 验收:20 分钟手撕 Medium 题

## W11 简历 + 模拟面试 + 投递
- [ ] 1 页简历定稿 + GitHub 链接
- [ ] 1~2 场模拟面试
- [ ] 投出 30~50 份

## W12 面试复盘 + 冲刺 Offer
- [ ] 面试复盘本
- [ ] 弱项补漏
- [ ] 拿到 Offer

