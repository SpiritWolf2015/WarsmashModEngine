---
title: 如何撰写文档
last_updated: 2026-12-04
---

# 如何撰写文档

本文是 `docs/` 知识库的元文档（对应 Linux 的 `Documentation/doc-guide/` 与微软的写作规范）。

## 分类：Diátaxis 四象限

每篇文档只能属于其中一类，不混写：

| 类型 | 回答的问题 | 本库目录 |
|---|---|---|
| Tutorial | "我要学会" | `getting-started/` |
| How-to | "我要完成某任务" | `how-to/` |
| Reference | "某个事实是什么" | `reference/` |
| Explanation | "为什么这样设计" | `explanation/` |

另有 `development/`（贡献者指南）与 `explanation/decisions/`（ADR）两个特殊分区。

## 硬性规则

1. **front matter**：每篇必须包含 `title` 与 `last_updated`；未完成的条目可加 `status: draft`。
2. **四向页脚**：每篇结尾放 `## See also`，列出 Tutorial / How-to / Reference / Explanation 各一条链接；链接必须真实存在，失效条目直接删掉。
3. **单一职责**：一篇只做一件事；超过 7 个并列条目就拆成子目录。
4. **导航层级 ≤2**：`docs/index.md` 只链接到各分区 README，不堆砌深层链接。
5. **命名**：文件名与目录名用 kebab-case、全小写；图片放 `media/<文章名>/`。
6. **docs-as-code**：文档与相关代码同 PR 更新。
7. **多语言**：镜像主树结构，一次 PR 只改一种语言。
8. **授权**：文档与代码分别授权，见 [LICENSE](../LICENSE) 与项目根目录 `LICENSE`。

## 治理（待落地）

- `CODEOWNERS` 指定 docs owner
- CI 跑链接检查与 markdownlint
- 定期按 `last_updated` 审计新鲜度，过时文档主动删除

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [reference 索引](../reference/README.md)
- Explanation → [explanation 索引](../explanation/README.md)
