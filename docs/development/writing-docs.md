---
title: 如何撰写文档
last_updated: 2026-12-05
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

另有 `development/`（贡献者指南）、`explanation/decisions/`（ADR）与
`references/` / `porting/`（参考项目事实层与推导层知识库）四个特殊分区。
后两者的写作约定见 [参考项目知识库索引](../porting/00-索引.md)：仍守 front matter、
四向页脚与编码基线，另加 `status` / `owner` / `token` 三字段、九段结构、
`[已核]` / `[待核]` / `[取舍]` 状态标记与 `token/相对路径:行号` 锚；
参考项目矩阵以 [只读参考项目清单与任务矩阵](../references/UPSTREAM.md) 为唯一权威。

## 硬性规则

1. **front matter**：每篇必须包含 `title` 与 `last_updated`；未完成的条目可加 `status: draft`。
2. **四向页脚**：每篇结尾放 `## See also`，列出 Tutorial / How-to / Reference / Explanation 各一条链接；链接必须真实存在，失效条目直接删掉。
3. **单一职责**：一篇只做一件事；超过 7 个并列条目就拆成子目录。
4. **导航层级 ≤2**：`docs/index.md` 只链接到各分区 README，不堆砌深层链接。
5. **命名**：文件名与目录名用 kebab-case、全小写；图片放 `media/<文章名>/`。
6. **docs-as-code**：文档与相关代码同 PR 更新。
7. **多语言**：镜像主树结构，一次 PR 只改一种语言。
8. **授权**：文档与代码分别授权，见 [LICENSE](../LICENSE) 与项目根目录 `LICENSE`。

## 校验脚本

仓库提供统一校验入口，只需 Python 标准库：

```bash
python tools/check_all.py
```

也可以用 `--root` 显式指定仓库根：

```bash
python tools/check_all.py --root .
```

该入口自动发现 `tools/checks/check_*.py` 并调用 `run(root)`，聚合 ini 配置、协议定义与代码常量一致性、文档相对链接、第三方版权头、`.proto` 定义与引用、编码基线（BOM / CRLF / 末尾换行 / 行尾空格）、检查脚本约定、注释语言、提交信息增量校验、OpenSpec 制品严格校验，以及 Java 热更形态（`check_java_hotswap_shape.py`）与 Java 源规模（`check_java_size.py`）两项全量硬门禁。后两者扫描全部手写 Java 源码，排除生成源码与构建产物，且不使用 allowlist。每项打印 `[PASS]` / `[FAIL]` / `[SKIP]` 与英文诊断（含文件名与行号），任一 FAIL 即非零退出；无 `.proto`、无提交 base 或无 OpenSpec CLI 时对应项打印 `[SKIP]` 且不阻断。

文档改动后可在提交前单独跑链接检查：

```bash
python tools/checks/check_doc_links.py
```

PR 上的 CI 使用同一入口，见 [贡献指南](contributing.md)。

## 治理

已落地：

- 文档相对链接检查（`check_doc_links.py`）
- 第三方版权头、ini 配置与网络协议常量校验
- 编码基线（`check_encoding.py`）与检查脚本约定自检（`check_script_conventions.py`）
- 注释语言（`check_comment_language.py`）：全量手写 Java / Python 源码与 `.proto` 的注释须为中文、运行时输出为英文；生成源码、许可与版权声明、Javadoc 标签与符号行豁免
- 提交信息增量校验（`check_commit_messages.py`）与 OpenSpec 制品严格校验（`check_openspec.py`）
- Java 热更形态全量门禁（`check_java_hotswap_shape.py`）：一文件一主体、禁 lambda/方法引用、禁 switch
- Java 源规模全量门禁（`check_java_size.py`）：单类 2000 / 单方法 200 有效行，只剔注释与空行
- 架构原则层 [架构设计原则](architecture-principles.md) 与 `openspec/config.yaml` 的产物注入
- 统一入口 `python tools/check_all.py` 的 `[PASS]` / `[FAIL]` / `[SKIP]` 三态与 `openspec validate --strict` 制品门禁
- CI 分层：`conventions`（纯 Python）、`build`（JDK 25）、`verify-windows`，见 [贡献指南](contributing.md)

待落地：

- `CODEOWNERS` 指定 docs owner
- markdownlint
- 定期按 `last_updated` 审计新鲜度，过时文档主动删除

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [reference 索引](../reference/README.md)
- Explanation → [explanation 索引](../explanation/README.md)
