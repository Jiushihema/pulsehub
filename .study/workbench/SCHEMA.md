# PulseHub 学习工作台 · 数据写入规范（供对话 Agent 读取）

## 1. 数据源位置（均相对当前 `Java` 工作区根目录）
- **学习进度源**：`PROGRESS.md`
  - 周标题格式：`## W1 标题`
  - 任务项格式：`- [x] 已完成任务` 或 `- [ ] 未完成任务`
- **知识手册源**：`workbench/knowledge.json`
- **测验数据源**：`workbench/exams.json`

## 2. `knowledge.json` 结构规范
按全栈工程常用度维护（只写最常用的做法与带教实战经验，不写生僻 API）。往 `topics` 数组追加或更新记录（支持 `` `行内代码` `` 和 `**加粗**`）：

```json
{
  "topics": [
    {
      "id": "mp-mapper-wrapper",
      "week": "W3",
      "module": "持久层与事务",
      "title": "MyBatis-Plus 高频 CRUD 与 Wrapper",
      "summary": "1~2 句大白话讲清解决什么工程问题。",
      "code": "// [固定模板] ...\n// [按业务改] ...",
      "points": [
        "最常用核心用法 1",
        "最常用核心用法 2"
      ],
      "tips": [
        "老兵带教工程实践经验 1",
        "老兵带教工程实践经验 2"
      ],
      "pitfalls": [
        "常见线上/新手翻车坑 1"
      ],
      "interview": "问：...\n答：...（非高频留空字符串 \"\"）"
    }
  ]
}
```
可选 `module` 取值：`Java 核心`、`Spring Web`、`MySQL 实战`、`持久层与事务`、`鉴权与安全`、`并发与锁`、`Redis 实战`、`MQ 与测试`、`部署与 AI`。

## 3. `exams.json` 结构规范
出题或批改时，读取并更新工作区下的 `workbench/exams.json`（UTF-8 编码）：

```json
{
  "exams": [
    {
      "id": "w1",
      "week": "W1",
      "title": "Week 1 周测 · 集合、判空与异常读栈",
      "durationMinutes": 30,
      "status": "open",
      "score": null,
      "passed": null,
      "summaryFeedback": "",
      "questions": [
        {
          "id": "q1",
          "type": "bug",
          "tag": "抓 Bug",
          "points": 25,
          "prompt": "阅读下面方法，指出其中隐藏的 Bug 并说明原因（支持 `行内代码`）：",
          "code": "public void demo(List<String> list) {\n    ...\n}",
          "options": [],
          "userAnswer": "",
          "feedback": "",
          "referenceAnswer": ""
        }
      ]
    }
  ]
}
```

### 字段说明 & 出题约束
- `status`：`"open"`（待作答）或 `"graded"`（已批改）。
- `type`：
  - `"choice"`：选择题，配合非空 `options` 数组（如 `["A. ...", "B. ...", "C. ...", "D. ..."]`）。
  - `"bug"` / `"trace"` / `"code"` / `"design"` / `"oral"`：主观/代码题，`options` 传 `[]`，工作台会渲染代码/文本作答框（其中 `"code"` 仅限 **3~8 行核心片段或单条 SQL**；超过 8 行的 Java 编码题请直接在 `pulsehub/src/test/java/com/example/demo/practice/` 下建骨架与自动判题单测，让学员在 IDEA 内完成）。
- **反换皮原则**：严禁只改类名/变量名复刻 `NOTES_*.md` 里的原错题清单，必须结合业务变体或跨模块组合设计新题。
- **出题阶段**：`score`、`passed` 设为 `null`，`feedback`、`referenceAnswer` 留空字符串 `""`（避免提前泄题；标准答案可暂存至 `exams/.answers/`）。
- **批改阶段**：学员在工作台中点击「复制答卷」粘贴到对话后，批改者将总分 `score`（0~100）、是否通过 `passed`（`true`/`false`）、总评 `summaryFeedback`、以及每题的 `userAnswer`、`feedback`、`referenceAnswer` 回写进 `exams.json`，并将 `status` 改为 `"graded"`。

## 4. 同步命令（必跑）
每次修改 `PROGRESS.md`、`workbench/knowledge.json` 或 `workbench/exams.json` 后，在工作区根目录执行以下命令更新网页工作台：

```powershell
powershell -ExecutionPolicy Bypass -File "./workbench/sync.ps1"
```

> 若终端沙箱拦截对 `.gemini\antigravity\brain\...` 目录的写入，可在沙箱外重跑一次该命令；网页独立版 `workbench/index.html` 始终可用浏览器打开。
