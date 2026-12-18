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
2. **Q2 Spring POST 接口**：懂 POST 与统一返回 JSON `code`；初始盲区为漏看 `@RequestBody` 与手动 `new UserService()` 绕过 IoC 容器——*Week 2 已攻克（IDEA Web 切片 5/5 全绿 + `new Service()` 原理口述通关）*。
3. **Q3 SQL 编写**：懂基础 `SELECT`，初始曾把 `=` 写成 `==`、漏过滤条件与 `DESC`——*日常 `INNER JOIN` / `GROUP BY` / `SUM` / `HAVING` / 多级 `ORDER BY` / `LIMIT OFFSET` 已打通（SQL 专项 Q1+Q2 拿 45/50），仅余 `LEFT JOIN` 右表 `NULL` 三连坑待在 W3 实战巩固*。
4. **Q4 并发扣减**：有事务意识，缺并发竞争（TOCTOU 超卖）防御直觉——*待 Week 6 攻克*。
5. **Q5 异常堆栈定位**：初始从栈底找而忽略栈顶第一行自己业务代码——*Week 1 验收已达标（10 秒定位）*。
6. **Q6 分组统计**：懂用 `HashMap`，初始不熟 `getOrDefault`/`merge` 与 `BigDecimal` 精度——*Week 2 收官已攻克（独立手写 `getOrDefault` + `BigDecimal.add` 接返回值 + `put` 写回，`Retest01GradingTest` 6/6 全绿）*。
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
7. **教学节奏（2026-12-11 学员明确修正）**：对已学的 DTO→Service→Mapper→Controller→接口验证，按完整功能一次给目标、涉及文件、业务规则和验收标准，不按类或几行代码拆成多轮“写好了”；只对真正新概念展开六步讲解。Review 先看业务/运行/安全，非阻塞清理不打断主线。核心代码仍由学员写，不以提速为由跳过实际验收。

---

## 四、当前进度总览（`19 / 76` 项，同步于 `PROGRESS.md`）

### 已完成模块
- **Week 1（`5 / 5` 全部通关）**：手写控制台 `week1/Order.java` + `OrderReconciler.java`（`Iterator` 安全删除、`HashSet` 去重、`HashMap`+`BigDecimal` 统计、`throw`/`try-catch`、`Stream` 三板斧），闭卷验收 100 分（`pulsehub` 已完成 7 个全绿 JUnit 5 单测）。
- **Week 2 + 补课全套（`9 / 9` 全部通关）**：
  - `pulsehub` 用户注册/查询接口 + `@Valid` 校验 + `GlobalExceptionHandler` + `Result<T>`。
  - Maven 阿里云镜像、Git 分支合并冲突演练 + GitHub 远端 `pull --rebase` 同步、Apifox 接口集。
  - **IDEA 断点 Debug**（`F7`/`F8`/`F9`、调用栈；实战验证 `insert` 后 JDBC `getGeneratedKeys()` 只回填自增 `id`，不回填数据库 `DEFAULT CURRENT_TIMESTAMP`）。
  - **自动化测试三件套**：`ResultTest`、`UserServiceTest`（`@ExtendWith(MockitoExtension.class)` + `@Mock` + `@InjectMocks` + `@BeforeEach`）、`UserControllerTest`（`@WebMvcTest` + `MockMvc` + `@MockitoBean`）。踩过 3 坑：把测试建在 `src/main` 下导致依赖爆红、漏 `@MockitoBean`、`@Email` 默认放行 `null` 需叠 `@NotBlank`。
  - **Lombok（`@Data`/`@Slf4j`）** 与 **SLF4J/Logback**（已配 `logging.file.name=logs/pulse.log` 与 `debug` 级别）。

---

## 五、当前活跃断点（2026-12-08 最新）

### 今日已完成（2026-12-08）
1. **SQL 核心专项特训 `exam-sql-drill-01`（得分 `71 / 100`，常规 SQL 已打通）**：
   - 试卷与批改记录已回写 `workbench/exams.json`，参考答案在 `exams/.answers/exam-sql-drill-01_answer.md`。
   - **硬核亮点**：Q1（23/25）+ Q2（22/25）合计拿下 **45/50（90%）**，日常 `INNER JOIN`、`WHERE`、`GROUP BY`、`SUM`、`HAVING`、多级 `ORDER BY`、`LIMIT OFFSET` 已通过「`W3 验收:手写多条件+排序+分页 SQL`」。
   - **待巩固细节**：`LEFT JOIN` 右表 `NULL` 三连铁律（左表主键分组、`COUNT(右表.id)`、`IFNULL` 兜底 0、右表条件放 `ON`）以及 `MAX(...)` 聚合时间。
2. **Week 2 正式全部通关（`9 / 9` 满绿）**：
   - 在 IDEA 中独立用 `getOrDefault` + `BigDecimal.add` 接返回值 + `put` 写回修复 `EventSignupService.sumRevenueByEvent`，`Retest01GradingTest` **6/6 全绿**（已勾选 W2 `周测:闭卷手写 Controller→Service`）。
   - 完成 `new PostService()` 口述验收（内部 `postMapper` 为 `null` 且破坏 `@Transactional` AOP 代理，已勾选 W2 `验收:口述为什么 new Service() 破坏 Spring 管理`）。

### 下一步精确顺序（直接切入 Week 3 主线）
1. **Step 1（`LambdaQueryWrapper` 2 道 1 分钟小练）**：
   - 查 `status = 1` 且当 `keyword` 非空时按 `title` 模糊匹配，**只查 `id` 和 `title` 两列**，按 `createdAt` 倒序返回列表；
   - 统计 `userId` 在 `List<Long> userIds` 内且 `status != 0` 的帖子条数。
2. **Step 2（清理 3 处历史代码小债）**：
   - `pom.xml` 删 `<scope>compile</scope>` 的多余 `testng` 依赖；`UserController`/`UserService` 删误写的 `throws IllegalAccessException` 及无用 import；`schema.sql` 修正 `posts.title` 为 `VARCHAR(200)` 与 `updated_time -> updated_at`。
3. **Step 3（Week 3 核心交付物 & SQL 周测收尾）**：
   - 开发 `PulseHub` 帖子 + 评论全链路（发帖、编辑、删帖、按用户分页列表、帖子评论）+ `Mapper` 集成测试，并在实战中巩固 `LEFT JOIN` 完成 `W3 周测:闭卷写 3 条 SQL`。

---

## 六、关键文件与对话存档索引
- 学习进度唯一真源：`PROGRESS.md`
- 网页工作台与交互测验：`workbench/index.html`（系统浏览器打开）、`workbench/template.html`、`workbench/knowledge.json`（35 篇全栈带教干货）、`workbench/exams.json`、`workbench/sync.ps1`
- 笔记与答案：`NOTES_week1.md`、`NOTES_catchup.md`、`exams/.answers/`
- 5 个完整历史对话原始存档：`.study_memory/transcripts/`
---

## 七、2026-12-11 接手核对（以本节覆盖上文冲突的旧记录）
- `PROGRESS.md` 实际为 **20 / 76** 项；W1、W2 已全部勾选，当前继续 W3。
- 当前代码配置：`pulsehub/pom.xml` 使用 **Spring Boot 4.0.10 + MyBatis-Plus 3.5.18（Boot 4 starter）+ Java 21**；上文 Spring Boot 3 是早期计划。
- Git 仓库位于 `pulsehub/`，外层 `java/` 是学习工作区。接手时有 6 个路径存在未提交改动，继续保留学员现场。
- 用户注册、按 ID 查询的 Service 已调用 `UserMapper`；帖子目前只有未完成的 `Post` 实体，尚无帖子 Mapper、Service、Controller，评论业务代码也尚未建立。
- `Post` 实体当前将自增主键注解放在 `userId` 上，缺少独立 `id`、创建及更新时间字段，`status` 为 `String`。下一次实操先由学员对照 posts 表修正实体，再衔接原有 Wrapper 小练和帖子业务。
- 历史代码小债中，`schema.sql` 的 `title VARCHAR(200)`、`updated_at` 已修正；TestNG compile 依赖、无关 `throws IllegalAccessException` 及无用 import 仍存在。这里只核对 SQL 文件，未验证实际数据库表结构。
- 当前终端默认 `java` 指向 `D:/java/jdk1.8/bin/java.exe`（Java 8）；本机已有 `C:/Users/cyberpeace/.jdks/openjdk-21.0.2`，直接执行其 `bin/java.exe -version` 已确认 Java 21。后续构建需在命令进程内选择 JDK 21；本次未改系统环境变量，未运行 Maven 测试或数据库联调。
- 本次接手只更新交接记忆，未替学员完成核心业务代码、未新增测验、未变更学习进度。

### 2026-12-11 下一步实操更新
- 学员已自行修正 Post 主键：独立 id 上标自增主键注解，userId 为普通作者属性；status 已改为 Long，属于可用数字类型，不应继续按 String 错误反馈。
- 已布置 `exam-w3-post-mapping-01`：参考 User 补齐 Post 两个时间属性，参考 UserMapper 创建 PostMapper；完成后直接读代码验收，再进入 Wrapper 小练。尚未作答或验收，不勾选进度。

### 2026-12-11 帖子映射练习首次检查
- 学员表示已完成后，读取磁盘文件确认 PostMapper 已正确声明 @Mapper 和 BaseMapper<Post>。Post.java 尚未包含两个时间属性或 LocalDateTime import，可能尚未保存，需补齐或保存后复查。
- `exam-w3-post-mapping-01` 已回写当前检查结果 50/100、未通过；只做静态检查，未运行编译和数据库测试，不推进进度。下一次先读取最新文件复核，完成后更新同一练习的评分，再接 Wrapper 小练。


### 2026-12-11 帖子时间字段要求纠正（覆盖上次检查结论）
- 学员明确希望暂不映射 Post 的 createdAt、updatedAt，此设计可行，不再强制添加。后续业务需要时间排序或展示时再说明对应需求；先继续现有实体可完成的业务。
- 导师先前将练习预设字段误作实体必需字段，已撤销 50 分，`exam-w3-post-mapping-01` 改为 100 分、静态检查通过。PostMapper 已完成；尚未编译、联调，不勾选 W3 整体交付物。


### 2026-12-11 Wrapper 小练已布置
- `exam-w3-post-wrapper-01` 已创建，未作答。Q1：status=1、可选 keyword 标题模糊匹配、仅查 id/title、按 id 倒序查列表（尊重暂不映射时间属性的选择，不再要求 createdAt）。Q2：在给定非空 userIds 中且 status!=0 的帖子数量，使用数据库计数。
- 两题均为 3～8 行核心片段，可在对话或工作台作答，可参考笔记；不要求完整 Service，不代写核心实现。每题 50 分，答案未提前展示。


### 2026-12-11 注入方式答疑
- 学员询问 Service 是否能用 @Autowired 注入 Mapper。答疑口径：字段注入可用，构造器注入是本项目建议；@Autowired 也可标在构造器，单构造器可省略注解。明确技术可行与项目建议的区别，避免再将推荐方式说成强制要求。
- 已更新知识手册 spring-ioc-di，纠正大厂规范一刀切及禁止一切手动 new 的旧表述；构造器可在纯单测里显式接收 mock。Wrapper 两题仍待作答，进度不变。


### 2026-12-11 Wrapper Q1 查询列辅导
- 学员已自行创建 PostService 与 PostController，均采用 @Autowired 字段注入。searchPost 当前 eq(status,1L)、无条件 like(title,keyword)、按 id 倒序、selectList，尚未指定查询列。
- 已按学员提问讲解 query.select(Post::getId, Post::getTitle) 与有条件 like；未改业务源码，等待学员修改。返回 List<Post> 不需改变，其他未选中属性通常为 null，不等于 JSON 必然只有两键。
- Controller 当前 GET + @RequestBody String keyword 且加非空限制，与 keyword 可选的需求不一致；本轮仅提醒，先完成 Service 查询，再处理入口参数绑定，避免一次堆多个概念。
- workbench/exams.json 的 Q1 已保存实际代码和过程反馈，整卷保持 open、未评分；Q2 待作答。


### 2026-12-11 PostController 检查与 RequestParam 答疑
- 学员要求检查 Controller。当前路由 /api/posts/getByKeyword、字段注入及 Result.success 委托结构可用；GET 参数使用 RequestBody 且加 Valid/NotNull/NotBlank，不符合 keyword 可选筛选需求。已讲解 RequestParam(name="keyword",required=false)、常见参数选项及 Query 传参，要求学员自行改源码。
- 最新 Service 已加 select(id,title)；like 布尔判断中 keyword!="" 是字符串引用比较，需换 !keyword.isEmpty() 并先判 null。已提醒，不再重复要求构造器注入或时间字段。
- 更新知识手册并回写 Q1 过程反馈，不给最终分、不改 Java 源码；编译和接口联调尚未运行。

### 2026-12-11 Controller 接参方式对照
- 学员询问 Controller 接参方法及区别。对照现有 UserController（PathVariable id、RequestBody CreateUserRequest）和 PostController（可选 keyword）讲解；本轮重点为路径变量与 JSON 请求体，RequestParam 复习，Header/Cookie/ModelAttribute/上传仅作概览。
- 强调按数据位置选择，不把 GET/POST 与接参注解强行绑定；选型建议不是硬性要求，未修改 Java 源码或验收进度。知识点保存为 spring-controller-binding-compare。

### 2026-12-11 Wrapper Q1 修正通过，转 Q2
- 读取最新磁盘代码：searchPost 的 keyword 判空、条件 like、选 id/title、id 倒序及 selectList 正确；PostController 已使用可选 RequestParam，与关键词可选规则一致。Q1 经辅导修正后静态检查通过（50/50），未运行构建或 HTTP/数据库验证。
- 整卷保持 open、最终分 null；继续已布置的 Q2：给定非 null、非空且无 null 元素的 userIds，数据库统计 userId 在集合中且 status!=0 的帖子数，只写 3～8 行。未代写 Service、未勾选新进度。

### 2026-12-11 Wrapper Q2 首次检查
- 学员 countPostByUserIds 已正确使用 in(userId,userIds)、selectCount 及 Long 返回；主要错误是将要求 status!=0 写成 eq(status,1L)，需自行改用 ne(status,0L)。
- select(userId) 在本题无须指定，建议移除但不当作必然报错；已核对 MP 3.5.18 源码，其可影响 COUNT 内表达式。未代改源码，整卷保持 open、分数 null，等待修正；仅静态审查。

### 2026-12-11 Wrapper 两题修正完成
- 最新 countPostByUserIds 使用 ne(status,0L)、in(userId,userIds)、selectCount 和 Long 返回，删除多余 select，Q2 静态通过。整卷 graded、100/100、passed=true，明确为经辅导修正后的开卷练习，不是闭卷或运行验收；PROGRESS 不新增勾选。
- 下一步先清理历史代码小债：pom 多余 TestNG 依赖（src Java 未找到 org.testng 引用）；UserService 与 UserController 各两个无关 throws IllegalAccessException；四个类的未使用 import。SQL 文件旧问题已修复，不重复布置。未替学员改业务源码。

### 2026-12-11 用户要求跳过非阻塞清理
- 学员明确不希望因未使用 import、多余依赖、无关异常声明等细枝末节停下主线。先跳过这批清理；只有实际阻塞构建、运行或业务正确性时再处理，不再作为继续学习的前置条件。
- 下一步进入真实发帖 POST /api/posts，先让学员参考 CreateUserRequest 建 CreatePostRequest：Long userId（NotNull）、String title/content（NotBlank），Data 沿用已有写法；不接收客户端 id/status/时间，发帖默认发布。尚未开始发帖核心实现，未新增考试或勾选进度。

### 2026-12-11 Request 与 DTO 命名答疑
- 学员询问为什么叫 Request 而非 DTO、命名标准是什么。解释 DTO 是传输对象的职责分类，Request 是输入用途的语义后缀，可同时成立；Java/Spring 不强制该后缀。延续已有 CreateUserRequest 命名建议，而非要求必须如此，允许团队一致采用 CreatePostDTO。
- 不引入额外 BO/VO 分层，也不要求再复制一层同字段 DTO；先完成 CreatePostRequest 输入对象的当前任务。知识手册保存 spring-dto-request-naming。

### 2026-12-11 发帖输入对象检查通过
- 实际文件名和 public 类名均为 createPostRequest（小写 c），两者一致；这不应误判为文件名不匹配或必须改名才能继续。按学员要求不因非阻塞命名风格停主线。
- DTO 的 Data、Long userId + NotNull、String title/content + NotBlank 均正确，未接收 id/status/时间。仅静态检查，未运行校验测试。
- 下一步学员在 PostService 中写 createPost(createPostRequest req)，核心约 7 行：创建 Post，将三个输入字段赋给实体、后端设置 status=1L、调用现有 postMapper.insert、返回 Post。先不加 Controller 或新的作者查询要求，避免额外依赖和多概念堆叠；未代写核心代码。

### 2026-12-11 教学节奏纠偏
- 学员指出最近 DTO、Service、Controller 被拆成多轮，重复已学流程导致推进过慢。确认不再这样拆：下一步一次完成发帖 POST /api/posts 的 Service、Controller 与 Apifox 验证，最后统一检查；DTO 已完成。
- 发帖本轮范围：接收 userId/title/content；由后端设置 status=1L；insert 后返回 Post 并使用 Result 包装；Valid 触发现有 DTO 校验；正常请求落库、缺作者/空白标题/空白正文不新增。暂不加入新鉴权、作者存在性查询或额外命名清理要求。
- 此次仅修正教学节奏并记录项目目标，未代写业务代码、未新增换皮测验，也未宣称接口验收通过。

### 2026-12-11 MySQL 常驻服务维护（不计学习进度）
- 项目使用 D:\mysql8，端口 3307，数据库 pulsehub。已将原手动实例平滑切换为 Windows 服务 MySQL8，启动类型 Automatic；配置异常失败后延迟 60 秒重启（3 个恢复动作，失败计数 86400 秒重置）。
- 已验证服务 Running/Auto、端口归属、恢复配置和使用现有项目凭据执行的只读 SQL；数据目录及配置保留，未改业务代码、表结构或密码。原 MariaDB 服务仍使用 3306，未改动。
- MySQL Windows 服务有监督父进程与实际监听子进程，检查端口归属应允许经 ParentProcessId 验证的服务后代，不能只比较服务 PID。修复经验 32404b1158314fb2 已通过回归并激活。
- 未实际重启操作系统或强制制造数据库崩溃；关机/休眠期间不承诺在线。后续正常开机不再需要手动启动 MySQL 批处理。


### 2026-12-11 发帖完整链路验收通过，进入编辑帖子
- 已审阅学员 CreatePostRequest、PostService.createPost、PostController：后端设置 status=1L、Mapper insert、返回实体及 Result 包装、RequestBody + Valid 均正确；未代写业务源码。
- 使用进程级 JDK21 完成 Maven compile；基于新 target/classes 临时启动 127.0.0.1:18081，不干扰原 8080 应用。真实 HTTP + MySQL 验证通过：正常发帖返回自增 id 并实际落库；缺作者/空白标题/空白正文返回业务 code400 且不插入；关键词搜索找到新帖，缺失及空 keyword 均可查询。不是全量单元测试结果。
- 仅创建带唯一标记的临时帖子，检查后精确删除；临时应用已停止，未修改原有帖子。报告位于 C:/Users/cyberpeace/.codex/tmp/pulsehub-post-review-20261211/review-result.json。
- PROGRESS 勾选 MyBatis-Plus 接口真实落库（21/76），发帖/编辑/删帖/分页/评论整体仍未完成。
- 下一完整任务：PUT /api/posts/{id} 编辑标题正文，一次完成 UpdatePostRequest、Service、Controller、Apifox 验证。DTO 仅 title/content + NotBlank；路径 id；Service selectById 检查不存在后更新，只改标题正文并保留 userId/status，使用 updateById；返回 Post + Result。不存在按当前异常处理返回业务400；不新增鉴权或作者查询。正常更新原记录不增加行数；无效字段和不存在 id 不改变数据。已讲 selectById/updateById，核心实现仍由学员写。

### 2026-12-11 教学粒度再次纠偏（覆盖单独编辑任务）
- 学员进一步指出：仅把 DTO/Service/Controller 合并仍太慢，updateById 这类薄知识点应与同类知识合并成业务模块，不该每个 CRUD API 单独占一轮。后续按知识增量与模块交付组织；1～2 个核心概念不是1～2个方法。
- 撤销上一条“只做编辑帖子”的独立任务划分，下一轮目标合并为帖子管理模块：详情、编辑、删除、带可选标题筛选的分页列表。常规 CRUD 做工具速查，分页机制集中讲；学员连贯实现，完成后统一验收。具体删除语义和分页配置在正式模块说明中明确，不以本条记录视为已教或已实现。
- 本次仅调整带教计划与持久规则，未改业务代码、未新增测验或完成勾选；进度仍21/76。


### 2026-12-11 帖子管理模块正式布置（待实现）
- 一次连续完成详情 GET /api/posts/{id}、编辑 PUT 同路由、物理删除 DELETE 同路由、分页 GET /api/posts；保留旧 getByKeyword。不再逐接口等待回复。
- 新机制集中讲分页插件注册与 Page 调用。已给同版本 mybatis-plus-jsqlparser:3.5.18 依赖、MybatisPlusConfig 完整模板（MYSQL、maxLimit50）和简短分页 API 示例，未替学员改 POM/Java，未宣称编译或验收通过。
- 分页合同：current默认1，size默认10；Service拒绝current<1或size不在1~50；status1、可选标题模糊匹配、id倒序、仅选id/userId/title/status，返回Result<Page<Post>>；不用内存分页。编辑DTO仅title/content且NotBlank，作者状态不变；不存在沿用业务400；删除成功data=null。
- 删除明确为物理删除，仅用新建无评论测试帖验证，评论关联清理留评论模块；不得把status0（草稿）冒充删除。暂不新增鉴权、时间字段或分页响应DTO。
- 统一验收：7条唯一前缀测试帖按size5分页得到5+2条且total7、倒序无重叠；详情/编辑/删除链路、无效字段/不存在id/非法分页；删除后total6。知识已同步，进度仍21/76；核心Service由学员编写。

### 2026-12-13 学习计时规则（新增，长期执行）
- 按 AGENTS.md“学习计时与 Muse 对账”执行：任务开始记名/时间/预估，结束记实际并展示日表；超过预估上限1.5倍或交互间隔超过30分钟，追问五类用途，原样记录回答，不美化不批评。
- 日志 `.study_memory/time_logs/YYYY-MM-DD.md`；续接时先读 `.study_memory/time_logs/STATE.md` 和当天日志。真实学习与非学习/未知空档分开；“今日汇总”输出任务起止、预估vs实际、超时原因、总学习时长（待确认另列）。不追溯编造此前时长，不创建后台提醒，原带学规则不变。
- 初始读取当前时间：2026-12-13 22:44:39+08:00；此前推送完成约22:09，与本次交互间隔约35分钟，已列待确认，不计入学习。计时规则维护不作为学员学习任务；帖子管理模块已有布置，但本轮未重新启动计时。


### 2026-12-14 继续帖子管理模块并启动计时
- 学员回复“3，现在开始带我学习吧”：原话“3”确认12月13日约22:09–22:44空档为摸鱼刷手机，已记入当日日志，不计学习。跨夜长间隔另待确认，不沿用此分类。
- 任务20261214-post-management于北京时间11:47:29（处理时间观测）启动，预估60～100分钟，目标为既有详情/编辑/删除/分页四接口和统一验收；未改核心业务代码，尚未完成验收，进度不新增。

### 2026-12-15 侧记与后续加练待办
- **已理清知识点（`ON` vs `WHERE` vs `HAVING` 三阶段过滤）**：`ON` 在 `LEFT JOIN` 连表匹配时过滤右表且保留左表行；`WHERE` 在连表后、`GROUP BY` 前过滤整行（若放右表条件会导致 `LEFT JOIN` 退化）；`HAVING` 在 `GROUP BY` 聚合后过滤统计值。
- **待加练习**：后续复测/W4 穿插出题时，补充 1 道 `LEFT JOIN` 右表条件放 `ON`（对比放 `WHERE`）+ `HAVING` 组合的变体练习巩固。
- **2026-12-18 新增定期抽查项（学员主动要求）**：W4 周测 Q2 遗忘点——**`@Transactional` 失效的 4 大场景**（同类 `this` 自调用绕过代理、方法内 `try-catch` 吞异常、非 `public` 方法、受检异常未配 `rollbackFor = Exception.class`），后续与 SQL `LEFT JOIN` 一样定期穿插抽查复习。
- **2026-12-18 新增定期抽查项（学员主动要求）**：W5 **MySQL 索引回表 & 覆盖索引 & 延迟关联**（二级索引薄书只有索引列+主键 `id`，跳回聚簇索引厚书拿整行叫「回表」；`Using index` 不回表；深分页配合二级索引先捞 `id` 再 `JOIN` 回表叫「延迟关联」），后续定期穿插抽查复习。
- **2026-12-18 新增定期抽查项（学员主动要求）**：W5 **`EXPLAIN` `type` 辨析与深分页原理**（`const/ref/range` 才是真走索引空降；`type = index` 虽然 `key` 不为空但实为从头扫整棵二级索引树，属于破坏最左前缀后的“假走索引”；`ALL` 为全表扫描；以及 `OFFSET` 因受 `WHERE`/缺号影响只能从头数并丢弃，而游标 `id < lastId` 可直接空降），后续定期穿插抽查出题巩固。
