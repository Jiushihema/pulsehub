# 阶段综合测验 01（`exam-w1-w2-catchup`）标准答案与评分细则

> 满分 100 分；**通过线：≥ 75 分且无关键概念错误**。  
> 批改时每题标注扣分类型：**概念错误** / **粗心漏看** / **尚未学到**。

---

## Q1 抓 Bug（20 分，4 处 × 5 分）

1. **第 5~8 行：增强 `for` 循环中直接调用 `records.remove(r)`（5 分）**
   - **后果与根因**：运行时抛 `ConcurrentModificationException`（单线程也会触发）。增强 `for` 底层走 `Iterator`，直接调用集合的 `remove` 会修改 `modCount`，导致与迭代器的 `expectedModCount` 不一致，触发 fail-fast 机制。
   - **改法**：用 `Iterator` 遍历并调 `it.remove()`，或直接写 `records.removeIf(r -> r == null || r.getAmount() == null || r.getAmount().compareTo(BigDecimal.ZERO) <= 0);`。
2. **第 12 行：`r.getStatus().equals("APPROVED")` 常量未前置（5 分）**
   - **后果与根因**：当某条记录的 `status` 为 `null` 时，直接抛出 `NullPointerException`。
   - **改法**：常量前置 `"APPROVED".equals(r.getStatus())`（或 `Objects.equals("APPROVED", r.getStatus())`）。
3. **第 13~14 行：`getOrDefault` 未写回 + `BigDecimal.add` 未接返回值（5 分）**
   - **后果与根因**：① `BigDecimal` 是不可变对象，`current.add(...)` 返回新对象而不改原值；② `Map.getOrDefault` 只读不写，未调用 `totals.put(...)` 写回，最终返回的 `totals` 永远是空 `Map`（`{}`）。
   - **改法**：`totals.put(r.getUserId(), current.add(r.getAmount()));` 或 `totals.merge(r.getUserId(), r.getAmount(), BigDecimal::add);`。
   - *（评分说明：只说出其中半个问题扣 2 分，两个点都点出给满 5 分。）*
4. **第 15 行：`log.debug("已累加用户奖励: " + r.getUserId())` 使用 `+` 拼字符串（5 分）**
   - **后果与根因**：即使线上日志级别设为 `INFO`（该行不会输出），Java 也会在进入 `log.debug` 前先执行字符串拼接，白白浪费 CPU 和内存。
   - **改法**：使用 SLF4J 占位符 `log.debug("已累加用户奖励: {}", r.getUserId());`。
- *额外加分观察*：若顺手指出未对 `records == null` 或元素 `r == null` / `r.getUserId() == null` 判空，给予口头表扬（不超总分）。

---

## Q2 读报错定位（20 分）

### 场景 A（10 分）
1. **读栈定位（4 分）**：
   - 优先看 `Caused by:` 后**第一行自己包名的业务代码**：`CouponService.java` 第 **28** 行（由 `CouponController.java` 第 **19** 行调用进入），忽略 Spring/JDK 框架帧。
   - 直接原因：在 `CouponService.getCoupon` 里调用 `this.couponMapper.selectById(...)` 时，成员变量 `couponMapper` 为 `null`，触发 `NullPointerException`。
2. **Spring IoC 根因与改法（6 分，每点 3 分，答出任意 2 种合理根因即满分）**：
   - **可能原因 1（最典型）**：`CouponController` 里手动写了 `new CouponService()`（而不是通过构造器注入 Spring 托管的 Bean），导致 Spring 无法给这个脱离容器的对象注入 `couponMapper`，字段保持 `null`。**改法**：在 Controller 中用 `private final CouponService couponService;` + 构造器注入，并确保 `CouponService` 贴了 `@Service`。
   - **可能原因 2**：`CouponService` 里声明了 `couponMapper` 字段但忘了写构造器注入（或漏加 `@Autowired` / `@RequiredArgsConstructor`），或者 `CouponMapper` 接口漏加 `@Mapper`（或扫描配置）导致没注入进去。**改法**：使用 `private final CouponMapper couponMapper;` + 构造器注入，并确保 Mapper 被 Spring 扫描注册。

### 场景 B（10 分）
1. **DTO 注解角度（5 分）**：
   - `ClaimCouponRequest.notifyEmail` 只贴了 `@Email`，而 Jakarta Validation 的 **`@Email` 默认允许 `null`**（只校验非空时的邮箱格式），所以传入 `notifyEmail: null` 时校验通过，请求正常走到 Controller 返回 200。
   - **改法**：在 `notifyEmail` 上同时叠加 `@NotBlank(message = "通知邮箱不能为空")`（或 `@NotNull`）。
2. **Controller 方法参数角度（5 分）**：
   - Controller 的方法入参虽然写了 `@RequestBody ClaimCouponRequest req`，但**漏加了 `@Valid`** 注解，导致 DTO 上所有校验注解根本不会生效（即使传空值或坏格式也会直接放行）。
   - **改法**：在 Controller 方法参数前加上 `@Valid`（即 `@Valid @RequestBody ClaimCouponRequest req`）。

---

## Q3 手写微实战（25 分）

### Part A · 手写 `CommentController`（15 分）
参考答案：
```java
@Slf4j
@RestController
@RequestMapping("/api/posts")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/{postId}/comments")
    public Result<Comment> createComment(@PathVariable Long postId,
                                         @Valid @RequestBody CreateCommentRequest req) {
        Comment comment = commentService.createComment(postId, req);
        log.info("发表评论成功, postId={}, commentId={}", postId, comment.getId());
        return Result.success(comment);
    }
}
```
*（注：类上用 `@RequiredArgsConstructor` 替代手写构造器、或 `@RequestMapping("/api/posts/{postId}/comments")` + `@PostMapping` 均完全正确。）*

评分细则（15 分）：
- 类注解 `@RestController` + `@RequestMapping` + `@Slf4j`（3 分）
- 构造器注入 `private final CommentService`（无手动 `new`）（3 分）
- 方法注解 `@PostMapping` 路由拼接正确（2 分）
- 参数注解 `@PathVariable Long postId` + `@Valid @RequestBody CreateCommentRequest req`（4 分；漏 `@Valid` 或 `@RequestBody` 各扣 2 分）
- `log.info` 使用 `{}` 占位符记录 `postId` 和 `comment.getId()` + `return Result.success(comment)`（3 分；用 `+` 拼接扣 1 分）

### Part B · 手写业务 SQL（10 分）
参考答案（`INNER JOIN` 写法，最简洁）：
```sql
SELECT p.id AS post_id, p.title, COUNT(c.id) AS comment_count
FROM posts p
INNER JOIN comments c ON p.id = c.post_id
WHERE p.status = 1
GROUP BY p.id, p.title
ORDER BY comment_count DESC
LIMIT 5;
```
*（注：`COUNT(*)` 与 `COUNT(c.id)` 在 `INNER JOIN` 下等价；若用 `LEFT JOIN` 则必须补 `HAVING COUNT(c.id) >= 1` 才满足“至少 1 条评论”。）*

评分细则（10 分）：
- 正确两表关联 `INNER JOIN comments c ON p.id = c.post_id`（若用 `LEFT JOIN` 但漏写 `HAVING` 过滤 0 评论扣 2 分）（3 分）
- 正确过滤已发布 `WHERE p.status = 1`（写成 `==` 扣 1 分，漏写扣 2 分）（2 分）
- 正确 `GROUP BY p.id, p.title` 与 `COUNT(...) AS comment_count`（含列别名 `post_id`、`comment_count`）（3 分）
- 正确 `ORDER BY comment_count DESC LIMIT 5`（2 分）

---

## Q4 工程场景与取舍（20 分）

1. **测试分层取舍（7 分）**：
   - **(a) 测 Controller 为什么用 `MockMvc`（4 分）**：直接 `new CommentController(...)` 调用只是普通 Java 方法调用，**完全绕过了 Spring MVC 链路**，测不到 HTTP 路径映射（`@PostMapping`/`@PathVariable`）、JSON 反序列化（`@RequestBody`）、`@Valid` 参数校验以及 `@RestControllerAdvice` 全局异常兜底；`MockMvc` 能在内存里不启 Tomcat 端口、不连真实数据库就完整走通这整条 Web 链路。
   - **(b) 测 Service 为什么 `@Mock` Mapper（3 分）**：单元测试要求**快速、可重复、环境隔离**；如果连真实 MySQL，测试慢且依赖本地库状态/脏数据（跑一次插一条下次唯一约束就挂），也不好精准模拟“查不到/抛异常”等边界分支；`@Mock` 可以按 `when(...).thenReturn(...)` 毫秒级精确控制每种分支。
2. **日志级别与异常堆栈（7 分）**：
   - **情况 A（3.5 分）**：用 **`log.warn`**，**不需要**把完整异常对象 `e` 传进去打印堆栈（只打 `e.getMessage()` 等一行摘要即可）。理由：这是**预期内的用户输入错误/业务拦截**，不是系统 Bug；如果打 `log.error(..., e)`，线上正常用户的误操作会把错误日志刷屏、触发无意义的报警并淹没真正故障。
   - **情况 B（3.5 分）**：用 **`log.error`**，且**必须**把异常对象 `e` 放在最后一个参数位置（不占 `{}`，如 `log.error("系统未知异常", e)`）。理由：这是**非预期的系统崩溃/代码 Bug**，需要最高级别告警并打印完整异常堆栈，否则事后根本无法定位具体出错的代码行号。
3. **建表规范审查（6 分）**：
   - **`title TEXT NOT NULL`（3 分）**：短文本（≤100 字）不应该用 `TEXT`，因为 `TEXT` 数据可能存在表外溢出页、不能直接建普通索引（只能前缀索引）、排序临时表开销大且无法限制长度。**改法**：改为 `VARCHAR(100)` 或 `VARCHAR(200) NOT NULL`。
   - **`FOREIGN KEY (creator_id) REFERENCES users(id)`（3 分）**：互联网/高并发后端通常**不建物理外键**，因为外键会带来额外的行锁竞争/死锁风险、级联删除隐患，且未来分库分表无法支持。**改法**：删掉 `FOREIGN KEY` 约束，保留普通 `creator_id BIGINT NOT NULL` 字段，按查询需要建普通索引 `INDEX idx_creator_id (creator_id)`，由 Java 业务代码维护关联一致性。

---

## Q5 间隔复习 + 边界探测（15 分）

1. **Git 与 Debug 细节（5 分）**：
   - **(a)（2.5 分）**：`.gitignore` **只对未追踪（untracked）文件生效**，已经 `commit` 进 Git 仓库的文件仍在追踪列表里。命令：`git rm --cached application-local.properties`（然后 commit 一次即可保留本地文件并停止追踪）。
   - **(b)（2.5 分）**：MySQL + JDBC 的 `getGeneratedKeys()` 默认**只会把自增主键 `id` 回填到 Java 对象**，不会自动把数据库生成的 `DEFAULT CURRENT_TIMESTAMP` 等默认值查回来，所以 `createdAt` 仍为 `null`（需要的话得再 `selectById` 查一次）。
2. **Lombok 与 Stream 细节（5 分）**：
   - **(a)（2.5 分）**：Java 规则中，一旦显式定义了有参构造器（`@AllArgsConstructor`），编译器和 `@Data` 就**不再生成默认无参构造器**；而 Jackson 反序列化 JSON 默认需要先调无参构造器创建对象再调 Setter，因此报错。补上 **`@NoArgsConstructor`** 即可解决。
   - **(b)（2.5 分）**：**不会**。Stream 是无副作用的流水线操作，**不会修改原集合**，它产出一个新的结果列表；由于没有用变量接住 `.toList()` 的返回值，过滤结果被直接丢弃，原 `names` 保持不变。
3. **边界探测 · 事务直觉（5 分；未学内容允许答“不知道”，批改时标“尚未学到”但不影响概念底线判定）**：
   - **(a)（2.5 分）**：会出现**数据不一致/平白丢钱**——A 账户已经被扣了 100 元并落库，但 B 账户没加钱，资金凭空蒸发。
   - **(b)（2.5 分）**：**不能回滚**（会正常提交，依然导致 A 扣钱 B 没加钱）。因为 Spring `@Transactional` 底层靠 AOP 动态代理捕获方法**向外抛出的异常**来决定回滚；内部 `try-catch` 把异常吞掉后，代理以为方法正常执行完毕，就会直接 `COMMIT`。
