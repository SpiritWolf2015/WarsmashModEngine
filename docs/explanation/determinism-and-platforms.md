---
title: 确定性与跨平台一致性
last_updated: 2026-12-04
status: complete
---

# 确定性与跨平台一致性

本文回答两个问题：帧同步是否使用定点数？它能否在 x86-64 / ARM、Windows / Linux / Android 之间保持一致？

**结论**：没有定点数，模拟完全基于 Java `float`/`double`；跨平台一致性理论上较高，但缺少验证机制，且 Android 不支持。

## 一、定点数：没有实现

- 项目里没有 `FixedPoint` / `Fxp` 之类的定点数类；`FixedIntersector.java` 是几何相交工具，与数值精度无关
- 仅 `simulation/` 目录下就有约 **1130 个** `float`/`double` 字段——模拟状态完全建立在浮点之上
- 唯一体现"作者关注过这个问题"的是 `MathSpeedBenchmark.java`：它用 `StrictMath.sqrt/atan2/cos` 对比两种距离算法的性能，但**只是基准测试，没有导出到生产模拟代码**

## 二、确定性的正面因素

**固定随机种子**（`War3MapViewer.java:242`）：

```java
private final Random seededRandom = new Random(1337L);
```

所有客户端使用同一个硬编码种子，且 `java.util.Random` 的算法由 Java 规范定义，跨平台一致。JASS 的 `GetRandomReal` / `GetRandomInt` 也走 `simulation.getSeededRandom()`（`Jass2.java:9588,9603`）。

**Java 浮点语义**：Java 语言规范要求 `float`/`double` 的基本 `+ - * /` 遵循 IEEE 754 严格语义，不像 C/C++ 允许编译器做 FMA 融合或重排。同一 JVM 上这些运算是位级确定的。

## 三、风险点

### 1. 超越函数用普通 `Math` 而非 `StrictMath`

模拟与 JASS 层有约 **114 处** `Math.sin/cos/sqrt/pow/atan...`，而全项目只有 2 处 `StrictMath`（`Jass2.java:10370,10374` 的 `toRadians/toDegrees`）。Java 规范只保证 `StrictMath` 位级可重现，`Math` 允许平台优化——HotSpot 通常给出相同结果，但理论上存在 1ulp 差异，跨 JVM 实现或版本时风险上升。

### 2. 作者已知 desync 点

`Jass2.java:2427` 和 `:4396-4397` 有明确注释：

```java
// PRONE TO DESYNC (?)
// PRONE TO DESYNC
```

都在音效时长/剩余时间相关逻辑，说明作者意识到某些路径会破坏一致性。

### 3. 没有状态校验机制

`mapChecksum` 是地图文件的 CRC32C（`War3Map.java:204`、`BattleNetUI.java:593`），用于大厅确认双方地图一致，**不是模拟状态哈希**。项目没有每 tick 的状态校验和或 desync 检测/恢复机制，见 [帧同步实现](lockstep-simulation.md)。

## 四、平台支持矩阵

| 平台 | 支持情况 | 依据 |
|---|---|---|
| Windows x86/x64 | 支持 | `gdx.dll` / `gdx64.dll` |
| Linux x64 / ARM / ARM64 | native 具备 | `libgdx64.so` / `libgdxarm.so` / `libgdxarm64.so` |
| macOS x64 / ARM64 | native 具备 | `libgdx64.dylib` / `libgdxarm64.dylib` |
| **Android** | **不支持** | `settings.gradle` 只有 6 个模块，无 android；`build.gradle` 只有 `gdx-backend-lwjgl`；无 `AndroidManifest.xml` |

LibGDX 的 `natives-desktop` 已覆盖主流桌面架构，所以 ARM Linux/macOS 在 native 层面可运行。但项目代码本身没有针对 ARM 的特殊适配，也没有任何跨平台一致性测试。

## 五、综合判断

| 场景 | 一致性判断 |
|---|---|
| 同机 / 同 JVM 环境 | 基本确定——固定种子 + Java 严格浮点语义 + 相同调用顺序 |
| 跨 CPU 架构（x86-64 ↔ ARM） | 大概率一致，但普通 `Math` 的理论差异 + 无校验和意味着"无法自证" |
| 跨操作系统 | 大概率一致，OpenGL 渲染差异不影响模拟状态 |
| 跨 JVM 实现 / 版本 | 风险上升，特别是 `Math` 超越函数 |
| Android | 需要完整移植（新 Gradle 模块、Android 后端、触控 UI），不在当前架构内 |

## 六、若要严格跨平台

需要做三件事：

1. 用定点数替换模拟层的 `float` / `double`（约 1130 个字段）
2. 把约 114 处 `Math` 超越函数换成 `StrictMath`
3. 增加每 tick 状态哈希与 desync 上报

这是不小的工程，且会显著改变现有模拟代码。结合 [JDK 25 迁移与虚拟线程评估](../development/jdk25-migration.md) 来看，这类底层改造的优先级需要慎重评估。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [帧同步实现](lockstep-simulation.md)
