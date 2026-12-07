# 第 1 轮定向短复测（`exam-retest-01`）标准答案与评分细则

> 满分 100 分；**通过线：≥ 75 分且无关键概念错误**。  
> 批改时每题标注扣分类型：**概念错误** / **粗心漏看** / **尚未学到**。  
> **闭卷评分宽容原则（Q1~Q3）**：不扣拼写、大小写、少括号、精确 API 名记忆偏差分（如写 `@post`、漏大写字母等，只要语义和位置准确均不扣分）；只严格扣**开着 IDEA 也不报红但上线必出事故的逻辑/注解/架构错误**。

---

## Q1 PR 代码审查（20 分）

1. **第 4 行：`private AuditService auditService = new AuditService();`（7 分）**
   - **后果与根因**：手动 `new` 出的 `AuditService` 脱离了 Spring IoC 容器，Spring 不会为其注入内部的 Mapper/其他依赖 Bean，运行到 `auditService.submitBatch(payoutMap)` 内部调用依赖时极大概率抛 `NullPointerException`；同时该对象享受不到 Spring 的单例管理与 AOP 事务/代理能力。
   - **改法**：删掉 `= new AuditService()`，改为 `private final AuditService auditService;` 并通过构造器注入（或类上加 `@RequiredArgsConstructor`），同时确保 `AuditService` 贴有 `@Service`。

2. **第 12~13 行：`net.subtract(net.multiply(feeRate));`（7 分）**
   - **后果与根因**：`BigDecimal` 是不可变对象，`subtract(...)` 会返回一个扣除手续费后的新 `BigDecimal`，原 `net` 变量值完全没变。导致程序把未扣手续费的原金额写进 `payoutMap`，上线造成多打钱的资金损失。
   - **改法**：必须接住返回值——`net = net.subtract(net.multiply(feeRate));`（或直接写 `BigDecimal net = item.getAmount().subtract(item.getAmount().multiply(feeRate));`）。
   - *（注：第 14 行已用 `payoutMap.merge(...)` 正确累加写回，无需再改 `put`。）*

3. **第 15 行：`log.debug("提现核算 userId=" + item.getUserId() + ", net=" + net);`（6 分）**
   - **后果与根因**：使用 `+` 拼接日志字符串，即使线上日志级别设为 `INFO`（不输出 `DEBUG` 日志），Java 也会在进入 `log.debug` 前提前把字符串和 `BigDecimal.toString()` 拼完再丢弃，循环体中白白消耗 CPU 与内存（触发无谓 GC）。
   - **改法**：改用 SLF4J `{}` 占位符惰性求值：`log.debug("提现核算 userId={}, net={}", item.getUserId(), net);`。

---

## Q2 业务 SQL 变体（20 分）

### 参考 SQL
```sql
SELECT c.id AS campaign_id,
       c.title,
       COUNT(r.id) AS redeem_count,
       SUM(r.discount_amount) AS total_discount
FROM coupon_campaigns c
INNER JOIN coupon_redemptions r ON c.id = r.campaign_id
WHERE c.status = 1
GROUP BY c.id, c.title
ORDER BY total_discount DESC, campaign_id ASC
LIMIT 5 OFFSET 5;
```
*（等价写法说明：`COUNT(*)` 与 `COUNT(r.id)` 在 `INNER JOIN` 下等价；`LIMIT 5, 5` 与 `LIMIT 5 OFFSET 5` 等价；`ORDER BY total_discount DESC, c.id ASC` 等价；若用 `LEFT JOIN` 则必须配合 `HAVING COUNT(r.id) >= 1` 才能满足“已有核销记录”。）*

### 评分细则（20 分）
- 两表关联 `INNER JOIN coupon_redemptions r ON c.id = r.campaign_id`（若用 `LEFT JOIN` 漏 `HAVING COUNT(...) >= 1` 扣 3 分）：**5 分**
- 过滤进行中 `WHERE c.status = 1`（写成 `==` 扣 1 分，漏写扣 3 分）：**3 分**
- 正确查询 `campaign_id`、`title`、`COUNT(...) AS redeem_count`、`SUM(r.discount_amount) AS total_discount` 且按活动主体 `GROUP BY c.id, c.title`：**6 分**
  - *核心红线*：若误按核销流水主键 `r.id` 分组（`GROUP BY r.id`），属严重概念错误，本项扣 4 分。
- 排序 `ORDER BY total_discount DESC, campaign_id ASC`：**4 分**（漏 `DESC` 或写反扣 2 分；漏金额相同时的 `campaign_id ASC` 兜底排序扣 2 分）
- 分页第 2 页每页 5 条 `LIMIT 5 OFFSET 5`（或 `LIMIT 5, 5`）：**2 分**

---

## Q3 排查快问快答（20 分）

1. **【W2 核心口述验收 · 8 分】**
   - **(a)（4 分）**：最可能是 `PostService` 内部注入的成员依赖（例如 `postMapper` / `UserMapper` / 其他注入的 Service Bean）为 `null`。因为手动 `new PostService()` 出来的对象不在 Spring IoC 容器托管范围内，Spring 不会执行依赖注入，这些字段保持默认值 `null`。
   - **(b)（4 分）**：破坏了 Spring **AOP 动态代理**能力（如 `@Transactional` 事务自动提交/回滚失效、切面拦截/异步 `@Async` 失效）以及 **单例 Bean 生命周期/配置注入**（如 `@Value` 失效、每次请求重复创建对象）。答出其中任意 1 项核心能力且表述准确即给满分。

2. **【建表 Review · 7 分】**
   - **`reason_tag TEXT NOT NULL`（3.5 分）**：短文本（≤ 30 字）不应使用 `TEXT`。因为 `TEXT` 可能产生表外溢出页、无法直接建普通 B+ 树索引（只能前缀索引）、且临时表排序内存开销大、无法做长度约束。**改法**：改为 `VARCHAR(30)`（或 `VARCHAR(50)`）`NOT NULL`。
   - **`FOREIGN KEY (reporter_id) REFERENCES users(id)`（3.5 分）**：生产/互联网高并发项目通常**不建物理外键**。因为每次插入/更新/删除都会给父表行加锁校验，高并发下极易引起锁等待或死锁、存在级联误删隐患，且未来分库分表时跨库外键无法支持。**改法**：删掉 `FOREIGN KEY` 约束，保留普通字段 `reporter_id BIGINT NOT NULL` 并建普通索引 `INDEX idx_reporter_id (reporter_id)`，关联一致性由 Java 业务代码维护。

3. **【Git 急救 · 5 分】**
   - **原因（2.5 分）**：`.gitignore` 只对**未追踪（untracked）**的文件生效；`local-secret.env` 已经被 `git commit` 进版本库，处于已追踪（tracked）状态，所以后续修改仍会被检测到。
   - **命令（2.5 分）**：`git rm --cached local-secret.env`（然后提交一次 `commit`，即可保留本地工作区文件并停止 Git 追踪）。

---

## Q4 IDEA 真机实战（40 分）

> **批改前必做**：考官必须用 `read_file` 直接读取以下 4 个文件复核源码，严禁只看学员口头汇报「6/6 全绿」就给满分：
> - `pulsehub/src/test/java/com/example/demo/practice/retest1/SignupRequest.java`
> - `pulsehub/src/test/java/com/example/demo/practice/retest1/EventSignupService.java`
> - `pulsehub/src/test/java/com/example/demo/practice/retest1/EventSignupController.java`
> - `pulsehub/src/test/java/com/example/demo/practice/retest1/Retest01GradingTest.java`（确认判题单测未被篡改或跳过）

### 1. 自动化判题单测得分（30 分，6 个用例 × 5 分）
- `test1_controllerUsesConstructorInjectionAndSlf4j`（5 分）：`@RestController` + 构造器注入 + 无字段 `@Autowired` + `private final` 字段 + `@Slf4j`
- `test2_signupSuccess`（5 分）：`POST /api/events/{eventId}/signups` + `@PathVariable` + `@RequestBody` + `Result.success(...)`
- `test3_rejectNullEmail`（5 分）：`@Valid` 与 `@NotBlank` + `@Email` 联动拦截 `contactEmail: null`
- `test4_rejectBlankNicknameAndInvalidSeats`（5 分）：`nickname` `@NotBlank` 与 `seats` `@Min(1)` 生效
- `test5_businessExceptionHandledByGlobalHandler`（5 分）：`GlobalExceptionHandler` 接管 `IllegalArgumentException` 返回 `code=400`
- `test6_sumRevenueByEvent`（5 分）：`BigDecimal` 不可变、`Map` 写回/合并、`"CONFIRMED".equals(...)` 防 NPE 及空值/无效座位数过滤

### 2. 源码人工复核规范分（10 分）
- **`SignupRequest.java`（3 分）**：确认 `seats` 上同时贴了 `@NotNull` 和 `@Min(1)`（`Retest01GradingTest` 未直接传入 `seats: null`，需人工检查防漏 `@NotNull`）。
- **`EventSignupController.java`（4 分）**：确认使用 SLF4J `{}` 占位符打 `INFO` 日志（记录 `eventId` 和新记录 `id`），未使用 `+` 拼字符串或 `System.out.println`。
- **`EventSignupService.java` & 整体风格（3 分）**：确认未修改 `register(...)` 陷阱桩、未修改 `Retest01GradingTest.java`、`sumRevenueByEvent` 逻辑清晰简洁无重复冗余。

### 3. 参考完成版代码（批改后供对照）
```java
// SignupRequest.java
@Data
public class SignupRequest {
    @NotBlank(message = "报名昵称不能为空")
    private String nickname;

    @NotBlank(message = "联系邮箱不能为空")
    @Email(message = "联系邮箱格式不正确")
    private String contactEmail;

    @NotNull(message = "报名座位数不能为空")
    @Min(value = 1, message = "报名座位数至少为 1")
    private Integer seats;
}

// EventSignupService.java -> sumRevenueByEvent
public Map<Long, BigDecimal> sumRevenueByEvent(List<SignupRecord> records) {
    Map<Long, BigDecimal> revenueMap = new HashMap<>();
    if (records == null || records.isEmpty()) {
        return revenueMap;
    }
    for (SignupRecord r : records) {
        if (r == null
                || !"CONFIRMED".equals(r.getStatus())
                || r.getEventId() == null
                || r.getUnitPrice() == null
                || r.getSeats() == null
                || r.getSeats() <= 0) {
            continue;
        }
        BigDecimal amount = r.getUnitPrice().multiply(BigDecimal.valueOf(r.getSeats()));
        revenueMap.merge(r.getEventId(), amount, BigDecimal::add);
    }
    return revenueMap;
}

// EventSignupController.java
@Slf4j
@RestController
@RequestMapping("/api/events")
public class EventSignupController {

    private final EventSignupService eventSignupService;

    public EventSignupController(EventSignupService eventSignupService) {
        this.eventSignupService = eventSignupService;
    }

    @PostMapping("/{eventId}/signups")
    public Result<SignupRecord> signup(@PathVariable Long eventId,
                                       @Valid @RequestBody SignupRequest req) {
        SignupRecord record = eventSignupService.register(eventId, req);
        log.info("活动报名成功, eventId={}, recordId={}", eventId, record.getId());
        return Result.success(record);
    }
}
```

---

## 批改通过后的联动动作
若本轮复测总分 **≥ 75 分且无关键概念错误**：
1. 在 `PROGRESS.md` 中勾选 Week 2 剩余两项：
   - `- [x] 验收:口述为什么 new Service() 破坏 Spring 管理`
   - `- [x] 周测:闭卷手写 Controller→Service`
2. 回写 `workbench/exams.json` 并执行 `powershell -ExecutionPolicy Bypass -File "./workbench/sync.ps1"`；
3. 提示学员回到主线陪跑导师继续 Week 3（`LambdaQueryWrapper` 2 道小练 + 帖子全链路）。
