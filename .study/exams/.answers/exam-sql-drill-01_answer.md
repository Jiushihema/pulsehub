# SQL 核心专项特训（`exam-sql-drill-01`）标准答案与评分细则

> 满分 100 分；**通过线：≥ 75 分且无关键概念错误**。  
> 闭卷评分宽容原则：不抠大小写、微小拼写（如表名少 `s`、关键字少字母）或等价写法；只严格扣逻辑、子句位置与语义错误。

---

## Q1 连表聚合 + 分页（25 分）

### 参考 SQL
```sql
SELECT ci.id AS column_id,
       ci.title,
       COUNT(co.id) AS order_count,
       SUM(co.pay_amount) AS total_sales
FROM columns_info ci
INNER JOIN column_orders co ON ci.id = co.column_id
WHERE ci.status = 1
  AND co.status = 1
GROUP BY ci.id, ci.title
ORDER BY total_sales DESC, column_id ASC
LIMIT 5 OFFSET 10;
```
*（等价写法：`COUNT(*)` 与 `COUNT(co.id)` 在 `INNER JOIN` 下等价；`LIMIT 10, 5` 与 `LIMIT 5 OFFSET 10` 等价；`ORDER BY total_sales DESC, ci.id ASC` 等价。）*

### 评分细则（25 分）
- `INNER JOIN column_orders co ON ci.id = co.column_id`（若用 `LEFT JOIN` 漏 `HAVING COUNT(...) >= 1` 扣 3 分）：**5 分**
- `WHERE ci.status = 1 AND co.status = 1`（漏其中一个条件扣 2.5 分）：**5 分**
- `SELECT`（含 `COUNT` + `SUM(co.pay_amount)` 及别名）与 `GROUP BY ci.id, ci.title`：**7 分**（错用 `COUNT` 算销售额扣 3 分；误按订单主键 `co.id` 分组扣 5 分）
- `ORDER BY total_sales DESC, column_id ASC`：**4 分**（漏 `DESC` 扣 2 分，漏 `column_id ASC` 兜底扣 2 分）
- 第 3 页每页 5 条：`LIMIT 5 OFFSET 10`（或 `LIMIT 10, 5`）：**4 分**（写反 `LIMIT 10, 5` 成 `LIMIT 5, 10` 或算错 `OFFSET` 扣 2~4 分）

---

## Q2 WHERE vs HAVING（25 分）

### 参考 SQL
```sql
SELECT buyer_id,
       COUNT(*) AS order_count,
       SUM(pay_amount) AS total_spent,
       MAX(paid_at) AS last_paid_at
FROM column_orders
WHERE status = 1
GROUP BY buyer_id
HAVING COUNT(*) >= 3
   AND SUM(pay_amount) >= 200
ORDER BY total_spent DESC;
```
*（等价写法：`HAVING order_count >= 3 AND total_spent >= 200` 在 MySQL 中合法且等价。）*

### 评分细则（25 分）
- `WHERE status = 1`（分组前先过滤已支付）：**5 分**
- `SELECT buyer_id, COUNT(*) AS order_count, SUM(pay_amount) AS total_spent, MAX(paid_at) AS last_paid_at`：**8 分**（`MAX(paid_at)` 占 3 分，`COUNT`/`SUM` 占 5 分）
- `GROUP BY buyer_id`：**4 分**
- `HAVING COUNT(*) >= 3 AND SUM(pay_amount) >= 200`：**6 分**（若错把聚合条件放进 `WHERE` 扣 5 分）
- `ORDER BY total_spent DESC`：**2 分**

---

## Q3 LEFT JOIN + 0 值兜底（25 分）

### 参考 SQL
```sql
SELECT c.id AS creator_id,
       c.nickname,
       COUNT(t.id) AS tip_count,
       IFNULL(SUM(t.amount), 0) AS total_tip
FROM creators c
LEFT JOIN tips t ON c.id = t.creator_id
WHERE c.level = 'VIP'
GROUP BY c.id, c.nickname
ORDER BY total_tip DESC, creator_id ASC;
```
*（等价写法：`COALESCE(SUM(t.amount), 0)` 与 `IFNULL(SUM(t.amount), 0)` 完全等价；`ORDER BY total_tip DESC, c.id ASC` 等价。）*

### 评分细则（25 分）
- `LEFT JOIN tips t ON c.id = t.creator_id`（确保 0 打赏创作者保留）：**6 分**
- `WHERE c.level = 'VIP'`：**4 分**
- `COUNT(t.id) AS tip_count`（**关键点**：若写成 `COUNT(*)` 会把 0 打赏错算成 `1`，扣 4 分）：**6 分**
- `IFNULL(SUM(t.amount), 0) AS total_tip`（或 `COALESCE(...)`；若只写 `SUM(t.amount)` 漏 0 值兜底扣 3 分）：**5 分**
- `GROUP BY c.id, c.nickname` + `ORDER BY total_tip DESC, creator_id ASC`：**4 分**

---

## Q4 SQL 排雷（25 分，3 处核心错误）

1. **第 1 行：`COUNT(*) AS comment_count`（8 分）**
   - **原因**：在 `LEFT JOIN` 下，没发过评论的用户会被保留 1 行且右表 `c.*` 全为 `NULL`；`COUNT(*)` 会把这行 `NULL` 占位行也算作 1 条，导致 0 评论用户错误显示成 `1`。
   - **改法**：改为 **`COUNT(c.id) AS comment_count`**（`COUNT(列名)` 会跳过 `NULL`，正确统计为 `0`）。

2. **第 5 行：`AND c.created_at >= '2026-01-01'` 放在了 `WHERE` 中（9 分）**
   - **原因**：`LEFT JOIN` 没匹配到评论的用户，其 `c.created_at` 为 `NULL`；一旦在 `WHERE` 里对右表列做 `c.created_at >= ...` 过滤，会把所有 `NULL` 行（0 评论用户）全部踢掉，导致 `LEFT JOIN` 悄悄退化成 `INNER JOIN`。
   - **改法**：把右表过滤条件挪到 `LEFT JOIN` 的 `ON` 子句里：`LEFT JOIN comments c ON u.id = c.user_id AND c.created_at >= '2026-01-01'`。

3. **第 6 行：`AND COUNT(*) < 5` 写在了 `WHERE` 中（8 分）**
   - **原因**：`WHERE` 执行在 `GROUP BY` 分组之前，此时还没有聚合出每组的计数，写在 `WHERE` 里会直接报 `Invalid use of group function` 语法/执行错误。
   - **改法**：从 `WHERE` 移到 `GROUP BY` 后面，改为 **`HAVING COUNT(c.id) < 5`**（注意这里也要用 `COUNT(c.id)` 或别名 `comment_count`）。

*（加分观察：若学员顺手指出第 7 行 `GROUP BY u.id` 建议写全成 `GROUP BY u.id, u.username` 以兼容各类严格模式，给予表扬。）*
