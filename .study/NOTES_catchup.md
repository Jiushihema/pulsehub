# 补课学习笔记

## 1. IDEA 断点 Debug
- **原理**：IDEA 通过 JVM 的 **JDWP**（Java Debug Wire Protocol）调试协议连接进程，在指定行字节码处挂起线程，读取当前栈帧里的局部变量和对象字段。
- **核心快捷键**：
  - `F7`（Step Into）：钻进当前行调用的方法内部。
  - `F8`（Step Over）：把当前行当成一步执行完，停在下一行。
  - `F9`（Resume）：放行继续跑，直到下一个断点或请求结束。
  - `Alt + F8` / 调试面板求值框：暂停时动态执行表达式看结果。
- **实战收获**：`userMapper.insert(newUser)` 后，`id` 会通过 JDBC 的自增主键回填变成具体数字，但 `createdAt` 仍为 `null`（因为 MySQL 默认只返回自增主键，不会自动把 `DEFAULT CURRENT_TIMESTAMP` 查回来）。

## 2. Git 远端与 `.gitignore`
- **`.gitignore`**：在 `git status`/`git add` 时跳过匹配规则的**未追踪文件**（如 `target/`、`.idea/`）。若文件已被 `commit` 过，需先 `git rm --cached 文件名` 才能让忽略规则生效。
- **远端常用命令**：
  - `git remote add origin <URL>`：绑定远端仓库。
  - `git push -u origin master`：推送并记住上游分支关联，之后可直接 `git push`。
  - `git pull` / `git pull --rebase`：拉取远端更新并合并（`--rebase` 会把本地提交接到远端最新提交之后，提交历史更线性）。

## 3. JUnit 5 + Mockito + MockMvc
- **JUnit 5**：用 `@Test` 标记测试方法，用 `Assertions.assertEquals(期望, 实际)`、`assertNull`、`assertThrows(异常类, () -> ...)` 自动校验结果。
- **Mockito（测 Service）**：`@ExtendWith(MockitoExtension.class)` + `@Mock`（假 Mapper）+ `@InjectMocks`（自动注入假 Mapper 给 Service），用 `when(...).thenReturn(...)` 录制返回值。
- **MockMvc（测 Controller）**：`@WebMvcTest(XxxController.class)` 只拉起 Web 切片容器，配合 `@MockitoBean` 替换 Service，用 `mockMvc.perform(...)` 在内存里走完整 MVC 流程（路由、JSON 解析、`@Valid` 校验、`@RestControllerAdvice` 异常兜底）。
- **Jakarta 校验细节**：`@Email` 默认允许 `null`；若字段必填，必须同时加 `@NotBlank` / `@NotNull`。

## 4. Lombok（`@Data` / `@Slf4j`）
- **底层**：通过 JSR 269 编译期注解处理器在生成 `.class` 时直接写入 Getter/Setter/`toString`/`equals`/`hashCode`/无参构造器/静态 `log` 对象，运行时零性能损耗。
- **注意**：加了 `@AllArgsConstructor` 必须补 `@NoArgsConstructor`，否则 Spring/Jackson 反序列化 JSON 会失败。

## 5. SLF4J / Logback 规范日志
- **用法**：类上贴 `@Slf4j`，用 `{}` 占位符打参数（`log.info("创建成功, id={}", id)`），不要用 `+` 拼字符串或 `System.out.println`。
- **级别与堆栈**：预期内的业务拒绝/校验失败用 `log.warn("...", msg)`（打 1 行）；只有系统未知崩溃才用 `log.error("...", e)`（`e` 放最后且不占 `{}`，打印完整堆栈）。
