---
title: 采用 AGPL 授权
last_updated: 2026-12-04
status: accepted
---

# 0001 — 采用 AGPL 授权

## 背景

早期版本采用 MIT 许可。但项目包含 GPL 许可的依赖，按 GPL 条款，使用 GPL 代码作为依赖的项目自身也需采用 GPL 兼容许可。此外大量代码转写自 mdx-m3-viewer、HiveWE 等开源项目，各有自己的版权声明。

## 决策

将 Warsmash 的许可变更为 AGPL，保留各源文件自身的版权声明。

## 后果

- 正面：消除许可证冲突的混淆，符合依赖与转写来源的授权要求。
- 负面：对再分发和网络使用施加更严格义务。

## 备选方案

- 保持 MIT — 与 GPL 依赖冲突，已否决。

## See also

- Explanation → [架构决策记录](README.md)
- Development → [贡献指南](../../development/README.md)
- Development → [代码风格](../../development/code-style.md)
