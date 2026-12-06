---
title: 贡献指南
last_updated: 2026-12-05
status: complete
---

# 贡献指南

## 授权与署名

- 项目采用 **AGPL**，见 [ADR 0001](../explanation/decisions/0001-agpl-license.md) 与根目录 `LICENSE`。
- 大量代码转写自 mdx-m3-viewer、HiveWE 等开源项目。**修改转写文件时必须保留该文件自身的版权声明**。
- 文档与代码分别授权，见 [文档许可](../LICENSE)。

## 开发环境

- **JDK 25**（`JAVA_HOME` 指向该版本），源码仅用 Java 8 语法，见 [ADR 0002](../explanation/decisions/0002-why-java17.md)
- 根目录 `jars/` 必须存在，否则编译失败
- **Gradle 9.3.0 wrapper**（随仓库提供）
- Python 3（仅用标准库）用于运行仓库校验脚本

构建与测试见 [构建与测试](build-and-test.md)。

## 改动流程

1. 从 `main` 创建分支
2. 改动代码与对应文档（**docs-as-code**：文档与代码同 PR 更新）
3. 按 [代码风格](code-style.md) 检查格式、编码基线、注释语言、H1/H2/H3 结构、2000/200 有效行与版权头，并按 [架构设计原则](architecture-principles.md) 的检查表逐条自查 SRP/OCP/LSP/DIP/ISP/LoD/CARP；design.md 需写明「架构原则合规」声明，偏离原则时写明理由。新增源码目录需登记到 `check_comment_language.py` 的受管清单
4. 运行 `python tools/check_all.py` 通过全部静态校验：ini 配置、协议定义、文档链接、版权头、`.proto` 定义与引用、编码基线、检查脚本约定、**注释语言**、提交信息、OpenSpec 制品、**Java 热更形态**、**Java 源规模**。后两项为全量硬门禁，扫描全部手写 Java 源码（`build/generated-src` 与带生成器头的生成源码排除），无 allowlist、不按增量抽样。检查逐项打印 `[PASS]` / `[FAIL]` / `[SKIP]`，任一 FAIL 即非零退出；无 `.proto`、无提交 base、无 OpenSpec CLI 时对应检查打印 `[SKIP]` 而不阻断
5. 运行 `openspec validate --all --strict --no-interactive` 严格校验制品格式
6. 运行 `./gradlew build` 验证编译
7. 提交 PR，说明改了什么、为什么、如何验证；CI 会在 PR 与 `main` 推送上自动重跑第 4～6 步，任一失败即阻断合并

### CI 分层

`.github/workflows/ci.yml` 拆成三个 job，便于纯 Python 门禁失败快且结果单独可见：

| Job | 运行环境 | 内容 |
|---|---|---|
| `conventions` | Ubuntu + Python 3.12 | 不装 JDK/Gradle；只读权限与完整 checkout；`python tools/check_all.py`、提交信息增量检查、`openspec validate` 严格校验 |
| `build` | Ubuntu + Temurin 25 | `./gradlew build` |
| `verify-windows` | Windows + Python 3.12 | 重跑 `python tools/check_all.py`，复验检查入口的跨平台行为 |

`conventions` 固定 `@fission-ai/openspec@2.3.0` 与 Python 3.12，与本地使用同一检查入口，不在 YAML 里另写检查逻辑。CI 的 `run` 只放单行命令、不含 shell 语法。

### 本地 OpenSpec CLI

本地建议安装与 CI 同版本的 CLI：`npm install -g @fission-ai/openspec@2.3.0`，用 `openspec --version` 核对。未安装 CLI 时 `check_openspec.py` 打印 `[SKIP]`、不阻断本地检查，但 CI 显式安装后即为硬门禁；CLI 缺失时请用上面的 `openspec validate` 命令自行确认制品格式。

## 文档改动

- 遵循 [如何撰写文档](writing-docs.md) 的 Diátaxis 分类与硬性规则
- 一篇文档只做一件事
- 多语言：一次 PR 只改一种语言
- 每篇保留四向 `See also` 页脚，断链条目直接删掉

## 已知未落地事项

- `CODEOWNERS` 尚未配置
- markdownlint 尚未接入

CI 已接入编码基线、检查脚本约定、注释语言、提交信息、OpenSpec 制品、Java 热更形态、Java 源规模、文档链接、ini 配置、版权头与协议定义校验，见 [如何撰写文档](writing-docs.md) 的校验脚本一节。

### 整改期 CI 说明

`v0-0-2c-java-source-governance` 采用全量硬门禁 + 立即整改：在 278 个存量违规手写文件清零前，`python tools/check_all.py` 与 CI 的 `conventions` / `verify-windows` 会持续失败。整改按 H3 → H2 → H1c → H1b → 规模五批推进，每批跑 `./gradlew build` 与 `python tools/check_all.py`；PR 需说明当前所处的批次与预计阻断窗口。生成源码（ANTLR/Bison/JFlex/protobuf 输出）不在检查范围内，手写源码中注释里的 "auto-generated" 字样不构成豁免。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构决策记录](../explanation/decisions/README.md)
