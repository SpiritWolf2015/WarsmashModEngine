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
3. 按 [代码风格](code-style.md) 检查格式与版权头
4. 运行 `python tools/check_all.py` 通过全部静态校验（ini 配置、协议定义、文档链接、版权头、`.proto`）
5. 运行 `./gradlew build` 验证编译
6. 提交 PR，说明改了什么、为什么、如何验证；CI 会在 PR 上自动重跑第 4、5 步（`.github/workflows/ci.yml`，Temurin 25），任一失败即阻断合并

## 文档改动

- 遵循 [如何撰写文档](writing-docs.md) 的 Diátaxis 分类与硬性规则
- 一篇文档只做一件事
- 多语言：一次 PR 只改一种语言
- 每篇保留四向 `See also` 页脚，断链条目直接删掉

## 已知未落地事项

- `CODEOWNERS` 尚未配置
- markdownlint 尚未接入

CI 已接入文档链接检查、ini 配置、版权头与协议定义校验，见 [如何撰写文档](writing-docs.md) 的校验脚本一节。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构决策记录](../explanation/decisions/README.md)
