---
title: 可复用片段
last_updated: 2026-12-04
---

# 可复用片段（includes）

借鉴微软 docs 仓库的做法：把多处重复的说明（如环境要求、版本警告、版权声明）提取成片段，避免复制粘贴导致不一致。

## 用法

片段文件放在本目录，正文中用相对路径链接引用，例如：

```markdown
参见 JDK 17 要求（../includes/jdk-requirement.md）。
```

## 候选片段（待提取）

- JDK 17 与环境要求
- "路径必须用正斜杠 `/`" 警告
- 1.33+ 不支持说明
- 转写代码版权声明模板

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [架构总览](../explanation/architecture.md)
