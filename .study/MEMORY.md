# Java 后端 3 个月速成 · 跨设备主记忆交接档案（MEMORY）

> **致任何接手此工作区的新对话导师 / 考官**：你在本文件中读到的就是学员自 Day 1 至今的**全部完整上下文、能力画像、交互铁律、踩坑记录与精确断点**。如需查看某句话的完整原话，可查阅 `.study_memory/transcripts/` 下导出的 5 份完整对话存档。

---

## 一、学员画像与现实约束
- **编程背景**：学过 C / Python，基础语法与抽象逻辑直觉好（懂判空、`equals`、`POST`+统一 JSON、事务、`Map` 分组、Redis 缓存大方向），但早期依赖 AI 写代码导致 Java API 肌肉记忆与 Spring 注解细节生疏。经 Week 1–2 特训，**已突破纯手写 Java 的心理障碍**。
- **时间投入**：工作日每天稳定 **4 小时**，周末 **6 小时+**（每周约 30~34 小时）。
- **核心目标**：**3 个月内拿下 Java 后端开发实习 Offer**。
- **主线贯穿项目**：`PulseHub`（高并发内容社区与限量福利券后端系统，Spring Boot 3 + Java 21 + MyBatis-Plus + MySQL 8 + Redis + RabbitMQ + Docker + Spring AI 摘要/RAG）。
- **本地环境基线**：
  - JDK：**Java 21**（注意：老电脑 IDEA 曾误选 `openjdk-27`，新环境切勿选错，必须用 JDK 21）。
  - 构建：Maven（需配置阿里云镜像 `~/.m2/settings.xml`）。
  - 数据库：MySQL 8.0，库名 `pulsehub`，建表与练习 SQL 在 `pulsehub/src/main/resources/schema.sql`。
  - 工具链：IDEA（已练熟断点 Debug 与常用左手快捷键）、Git + GitHub（`https://github.com/Jiushihema/pulsehub.git`）、Apifox、数据库可视化客户端。

---

## 二、Phase 1 七轮能力摸底诊断（起点基线）
1. **Q1 集合遍历删除**：一眼抓出判空与 `==` 改 `equals`；初始盲区为误以为增强 `for` 里 `remove` 是多线程异步问题（实为单线程迭代器 fail-fast `ConcurrentModificationException`）——*Week 1 已攻克*。
2. **Q2 Spring POST 接口**：懂 POST 与统一返回 JSON `code`；初始盲区为漏看 `@RequestBody` 与手动 `new UserService()` 绕过 IoC 容器——*需在 Week 2 复测巩固*。
3. **Q3 SQL 编写**：懂基础 `SELECT`，初始曾把 `=` 写成 `==`、漏过滤条件与 `DESC`——*SQL 基本功已有明显提升，`GROUP BY` 维度需在复测巩固*。
4. **Q4 并发扣减**：有事务意识，缺并发竞争（TOCTOU 超卖）防御直觉——*待 Week 6 攻克*。
5. **Q5 异常堆栈定位**：初始从栈底找而忽略栈顶第一行自己业务代码——*Week 1 验收已达标（10 秒定位）*。
6. **Q6 分组统计**：懂用 `HashMap`，初始不熟 `getOrDefault`/`merge` 与 `BigDecimal` 精度——*`BigDecimal` 不可变与 `put` 写回需在复测巩固*。
7. **Q7 高并发热榜**：准确答出引入 Redis 与缓存一致性问题——*待 Week 7 攻克*。

---

## 三、学员明确要求的教学与出题铁律（必须严格遵守）
1. **绝不只甩代码不讲原理**：学员明确反对“没有解释直接给新框架代码”。每次引入新注解、新类或新写法，必须严格遵守根目录 `AGENTS.md` 中的 **6 步讲解结构**：
   - ① 它是什么 & 企业真实使用率（含 1 句话底层机制）
   - ② 先说用法（参数与常用选项清单）
   - ③ 再给例子（直接贴着 `pulsehub` 写短代码）
   - ④ 例子逐行拆解（明确标出 `[固定模板/死写法]` vs `[按业务改/活写法]`）
   - ⑤ 常见坑与报错排查
   - ⑥ 条件触发面试挂钩（仅高频且当前已学知识能答出时附 3 行）
2. **AI 协作红线**：样板代码、造 100 万条测试数据、解释原理可用 AI；核心 Service、SQL、并发锁、算法题**关掉整段 AI 生成**自己敲。遇到陌生函数式/Stream 语法时，用学员熟悉的 `for` 循环一比一对照讲。
3. **不卡自然周，按验收推进**：学员吸收远快于保守按周排期。只要周测/验收达标（**≥75 分且无关键概念错误**），直接推进下一阶段，省出时间提前加测试、MQ、AI 模块与投简历。
4. **出题与批改特殊规则（来自真实踩坑反馈）**：
   - **严禁换皮原题**：禁止对着 `NOTES_*.md` 把 `Order` 改名为 `RewardRecord` 原样凑题；必须出跨模块组合或真实线上变体（如 N+1、越权、分页边界、状态流转）。
   - **工作台盲打 vs IDEA 实操分工**：网页工作台里的代码填空只考 **3~8 行核心片段或 1 条 SQL**；超过 8 行的 Java 编码实战题，直接在 `pulsehub/src/test/java/com/example/demo/practice/` 下建骨架与自动判题单测，让学员在 IDEA 内享受正常提示与缩进写完。
   - **闭卷评分宽容度**：闭卷文字作答**不扣拼写/大小写/漏括号分**（如 `@Restcontroller`、`Interger` 只要意思正确不扣分），只严格扣**开着 IDEA 也不报红但上线必出事故的逻辑/注解/架构错误**；已采纳学员反馈，**永久不再闭卷考察低频 CLI 命令（如 `git rm --cached`）**。
5. **快捷键习惯**：学员笔记本键盘 `End` 不好按，不强制纯键盘流，采用“从上往下先写注解 + `Shift+Enter` 换行 + 顺手左手快捷键与鼠标混用”。
6. **单点总控接管**：即日起由**统一总控导师**单点统筹主线教学、出题批改、Code Review 与进度同步，不再拆多对话来回搬运上下文；对不切实际或偏离“3 个月拿实习 Offer”目标的需求可直接反驳并拉回主线。

---

## 四、当前进度总览（`15 / 76` 项，同步于 `PROGRESS.md`）

### 已完成模块
- **Week 1（核心通关）**：手写控制台 `week1/Order.java` + `OrderReconciler.java`（`Iterator` 安全删除、`HashSet` 去重、`HashMap`+`BigDecimal` 统计、`throw`/`try-catch`、`Stream` 三板斧），闭卷验收 100 分。（仅剩 `JUnit 5 单元测试 ≥6 个` 待顺手补齐）。
- **Week 2 + 补课全套（编码与工具已做完，待复测验收）**：
  - `pulsehub` 用户注册/查询接口 + `@Valid` 校验 + `GlobalExceptionHandler` + `Result<T>`。
  - Maven 阿里云镜像、Git 分支合并冲突演练 + GitHub 远端 `pull --rebase` 同步、Apifox 接口集。
  - **IDEA 断点 Debug**（`F7`/`F8`/`F9`、调用栈；实战验证 `insert` 后 JDBC `getGeneratedKeys()` 只回填自增 `id`，不回填数据库 `DEFAULT CURRENT_TIMESTAMP`）。
  - **自动化测试三件套**：`ResultTest`、`UserServiceTest`（`@ExtendWith(MockitoExtension.class)` + `@Mock` + `@InjectMocks` + `@BeforeEach`）、`UserControllerTest`（`@WebMvcTest` + `MockMvc` + `@MockitoBean`）。踩过 3 坑：把测试建在 `src/main` 下导致依赖爆红、漏 `@MockitoBean`、`@Email` 默认放行 `null` 需叠 `@NotBlank`。
  - **Lombok（`@Data`/`@Slf4j`）** 与 **SLF4J/Logback**（已配 `logging.file.name=logs/pulse.log` 与 `debug` 级别）。

---

## 五、当前活跃断点（2026-12-07 回家电脑无缝接续）

### 今日已完成（2026-12-07）
1. **第 1 轮定向短复测 `exam-retest-01`（得分 `53 / 100`，未通过待收尾）**：
   - 试卷与批改记录已写入 `workbench/exams.json`，答案与评分细则在 `exams/.answers/exam-retest-01_answer.md`，IDEA 真机练习在 `pulsehub/src/test/java/com/example/demo/practice/retest1/`。
   - **硬核突破**：`EventSignupController` + `SignupRequest` 在 IDEA 真机下 **5/5 Web 切片单测一次性全绿**，Spring Controller 构造器注入 + `@Valid @RequestBody` + SLF4J `{}` 占位符已彻底打通。
   - **剩余失分点**：`EventSignupService.sumRevenueByEvent` 分组累加、`new Service()` 破坏 Spring IoC 与 AOP 代理、`BigDecimal` 不可变、以及 SQL 聚合/分组/分页细节。
2. **下午专项补课 · MySQL 高频业务 SQL 全家桶**：
   - 系统讲透并沉淀进工作台知识手册（`mysql-groupby-having`）：5 大聚合函数（`COUNT(*)`/`COUNT(col)`/`COUNT(DISTINCT)`/`SUM`/`AVG`/`MAX`/`MIN`）、`GROUP BY` 铁律（`SELECT` 中非聚合普通列全抄进 `GROUP BY`）、`WHERE`（分桶前筛原始行，对应 Java `for` 内 `if`）vs `HAVING`（分桶后筛聚合结果，对应 `Map` 累加后 `if`）、`INNER JOIN` vs `LEFT JOIN`（右表条件误放 `WHERE` 会退化）、`IS NULL`/`IS NOT NULL`、`IFNULL`/`COALESCE`、`ORDER BY ... DESC, id ASC`、`LIMIT size OFFSET offset`（纠正与 Python `[start:end]` 切片混淆）。
   - 学员已完成 1 条多表 `JOIN + GROUP BY + LIMIT OFFSET` 练手 SQL（仅差补齐 `ORDER BY` 关键字与表名 `users` 拼写）。

### 遗留未完现场（回家打开第一眼必看！）
- **`EventSignupService.java` L51–52 处于未写完编译报错状态**：`pulsehub/src/test/java/com/example/demo/practice/retest1/EventSignupService.java` 下午改到一半停在半行（`rr.getOrDefault(...)` 和 `ans.put(rr.getEventId(),)`），刻意保留现场未代写，回家直接接着写完即可。
- **`PROGRESS.md` 保持 `15 / 76` 未虚勾**：不以学时长或听懂充数，等回家完成 5 分钟验证后再勾选 W2 剩余 2 项。

### 回家电脑接续精确顺序（拉取 `./pull_sync.ps1` 后直接照做）
1. **Step 1（5 分钟收官 W2）**：
   - 在 IDEA 修复 `EventSignupService.sumRevenueByEvent`（L51–52），把 `Retest01GradingTest` 调到 **6/6 全绿**；
   - 随后闭卷完成 **1 条综合 SQL 变体（`SUM` + `GROUP BY` + `HAVING` + `ORDER BY` + `LIMIT OFFSET`）+ 2 句快问（`new Service()` 破坏什么、`BigDecimal` 不可变）**，通过后即勾选 `PROGRESS.md` W2 剩余 2 项。
2. **Step 2（切回 W3 主线）**：
   - 完成 `LambdaQueryWrapper` 2 道 1 分钟小练：
     1. 查 `status = 1` 且当 `keyword` 非空时按 `title` 模糊匹配，**只查 `id` 和 `title` 两列**，按 `createdAt` 倒序返回列表；
     2. 统计 `userId` 在 `List<Long> userIds` 内且 `status != 0` 的帖子条数。
   - 顺手清掉 3 处历史代码小债：`pom.xml` 删 `<scope>compile</scope>` 的多余 `testng` 依赖；`UserController`/`UserService` 删误写的 `throws IllegalAccessException` 及无用 import；`schema.sql` 修正 `posts.title` 为 `VARCHAR(200)` 与 `updated_time -> updated_at`。
   - 开发 **Week 3 核心交付物**：`PulseHub` 帖子 + 评论全链路（发帖、编辑、删帖、按用户分页列表、帖子评论）+ `Mapper` 集成测试。

---

## 六、关键文件与对话存档索引
- 学习进度唯一真源：`PROGRESS.md`
- 网页工作台与交互测验：`workbench/index.html`（系统浏览器打开）、`workbench/template.html`、`workbench/knowledge.json`（35 篇全栈带教干货）、`workbench/exams.json`、`workbench/sync.ps1`
- 笔记与答案：`NOTES_week1.md`、`NOTES_catchup.md`、`exams/.answers/`
- 5 个完整历史对话原始存档：`.study_memory/transcripts/`
