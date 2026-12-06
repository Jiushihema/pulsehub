# Week 1 学习笔记:Java 核心避坑 / 集合 / 排错

## 1. 字符串比较
- `==` 比较的是引用,字符串内容要用 `equals`。
- 防空指针要把常量放前面:`"PAID".equals(o.getStatus())`,不要写 `o.getStatus().equals("PAID")`。
- 判空可用 `Objects.equals(a, b)`。

## 2. 遍历时删除集合元素
- 增强 `for` 里直接调用 `list.remove(...)` 会抛 `ConcurrentModificationException`。
- 这和多线程无关,是迭代器的 fail-fast 机制。单线程也会触发。
- 正确做法是用 `Iterator`:
```java
Iterator<Order> it = list.iterator();
while (it.hasNext()) {
    Order o = it.next();
    if (invalid(o)) it.remove();   // 用迭代器自己的 remove
}
```
- 也可以用 `list.removeIf(o -> invalid(o))`。

## 3. 去重与分组统计
- 去重用 `HashSet`,时间复杂度 O(n)。
- 分组累加用 `HashMap<String, BigDecimal>`。
- **`getOrDefault` 只读不写**:取出来加完要 `put` 写回,否则等于白算。
```java
BigDecimal old = total.getOrDefault(uid, BigDecimal.ZERO);
total.put(uid, old.add(amount));
// 或 total.merge(uid, amount, BigDecimal::add);
```
- `BigDecimal` 不可变,`add` 返回新对象,必须接住返回值。
- 金额用 `BigDecimal`,不要用 `double`。比较大小用 `compareTo`。

## 4. 异常与读栈
- 读栈从上往下,找**第一行自己的业务代码**(例如 `OrderReconciler.java:72`)。那一行通常就是出问题的位置。
- `NullPointerException` 的根因往往在上一层返回了 `null`,例如 `getAmount()` 返回 null。
- `catch` 要精确捕获,例如 `IllegalArgumentException`。少用 `catch (Exception e)`,它会把意外的空指针一起吞掉。
- 用 `throw new IllegalArgumentException("...")` 主动抛出非法参数。
- 求最大值不要用 `Integer.MIN_VALUE` 当哨兵,用 `null` 判断更稳。

## 5. Stream 基础
- Lambda `o -> ...` 就是一次性的小函数,`o` 相当于 `for (Order o : orders)` 里的 `o`。
- 流水线固定三步:`filter` 留下符合条件的,`map` 取值或转换,`collect` 收集结果。
```java
return orders.stream()
        .filter(o -> o != null && "PAID".equals(o.getStatus()))
        .map(Order::getOrderId)
        .distinct()
        .collect(Collectors.toList());
```
- **Stream 不会修改原集合**,它产出新结果,必须用变量接住或 `return`。
- `.distinct()` 可以直接去重。

## 6. 踩过的坑(自查清单)
- [ ] 遍历删除用了增强 for。
- [ ] `getOrDefault` 后没有 `put`。
- [ ] `BigDecimal.add` 没接返回值。
- [ ] 传错了变量:去重后应该传 `unique`,不是原来的 `list`。
- [ ] `if (map.containsKey(...))` 的外壳没删干净,导致新用户永远进不去。

## 7. 面试一句话
- 为什么遍历删除会报错?迭代器 fail-fast,`modCount` 和期望值不一致。
- 为什么金额用 `BigDecimal`?`double` 有精度丢失。
- 怎么快速定位异常?看栈顶第一行自己的代码。

---
*Week 1 通关 ✅ 下一步:Week 2 初始化 PulseHub(Spring Boot 3)*
