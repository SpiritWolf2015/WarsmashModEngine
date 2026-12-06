---
title: 架构决策记录
last_updated: 2026-12-04
---

# 架构决策记录（ADR）

记录"为什么做这个选择"，而不是"做了什么"。每条决策独立成文件，编号递增，一旦接受不再修改（如有变更，新增一条并标记取代关系）。

- [0001 — 采用 AGPL 授权](0001-agpl-license.md)
- [0002 — 使用 Java 17 但只用 Java 8 语法](0002-why-java17.md)（已修订：JDK 25 编译、可热更 Java 25 语法子集，见该 ADR 末尾修订段）
- [0003 — 引入 GraalVM Native Image AOT 产物与许可复核](0003-graalvm-native-image.md)（proposed：许可复核完成前 native 产物不作为对外默认发布物）

## 模板

新建 ADR 使用以下结构：

```markdown
---
title: <决策标题>
last_updated: YYYY-MM-DD
status: proposed | accepted | superseded
---

# <编号> — <决策标题>

## 背景
## 决策
## 后果（正面 / 负面）
## 备选方案
```

## See also

- Explanation → [explanation 索引](../README.md)
- Development → [贡献指南](../../development/README.md)
- Reference → [模块职责](../../reference/modules.md)
