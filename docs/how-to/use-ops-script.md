---
title: 使用一站式运维脚本
last_updated: 2026-12-19
status: complete
---

# 使用一站式运维脚本

**目标**：克隆仓库后，只操作 `tools/warsmash.py` 一个 Python 脚本完成构建、运行、校验、发布与排障。

脚本只用 Python 标准库，Windows 与 Linux/macOS 同一入口；根目录由脚本自身位置锚定，可在任意工作目录执行：

```bash
python tools/warsmash.py --help          # 全部子命令
python tools/warsmash.py commands        # 按分组列出子命令
python tools/warsmash.py help run        # 查看某个子命令的参数
python tools/warsmash.py version
```

## 按任务选命令

| 我要…… | 命令 |
|---|---|
| 编译全项目 | `build` |
| 启动游戏 | `run` |
| 运行 Native Image 二进制 | `run-native` |
| 按默认操作序列自测一局 | `play` |
| 启动 MDX 模型查看器 | `viewer` |
| 带调试器启动 | `debug` |
| 运行对局服务器 | `server` |
| 启动大厅服务器 | `lobby` |
| 跑单测 | `test` |
| 产出 jlink 发布镜像 | `runtime` |
| 打包 fat jar / 服务器 jar | `dist` / `server-dist` |
| 构建 Native Image | `native` |
| 跑仓库门禁 | `check` |
| 跑 Java 格式门禁 | `java-format` |
| 汇总覆盖率并执行门禁 | `coverage` |
| 跑 OpenSpec 校验 | `openspec` |
| 一次跑完校验与编译 | `verify` |
| 清理生成物 | `clean` |
| 检查本机环境 | `doctor`（或 `env`） |
| 看本地 git 状态 | `status` |
| 核对 Gradle 版本 | `gradle-version` |

每个命令都可以加 `--help` 查看自身参数，例如 `python tools/warsmash.py clean --help`。

## 启动游戏

```bash
python tools/warsmash.py run --window
python tools/warsmash.py run --window --nolog --loadfile WorldEditTestMap.w3x --ini my.ini
```

`--window`、`--nolog`、`--loadfile`、`--ini` 会被拼成单个 `-Pargs=` 属性传给 Gradle，再由 `desktop/build.gradle` 还原为 `DesktopLauncher` 参数；参数全集见 [CLI 参数](../reference/cli-arguments.md)。`run` / `viewer` 的 `--ini` 可以是 `core/assets` 下不含空格的相对文件名，也可以是**绝对路径**（统一正斜杠、不含空格与 shell 元字符）；`run-native` / `play` 的 `--ini` 相对 `core/assets` 或绝对路径，因其工作目录是 native 产物目录，**推荐绝对路径**且 ini 内 `[DataSources]` 也写绝对路径。`viewer` 接受同样的选项。

游戏是前台进程，按 `Ctrl+C` 结束；`debug` 会开启 JDWP 5005 端口。

`lobby` 启动 uberserver 大厅服务器（`GamingNetworkServerMain`，TCP 6119），不必直接调用 Gradle 任务：

```bash
python tools/warsmash.py lobby
```

它与 `server`（旧式对局服务器 `WarsmashServer`，UDP 6115）不是同一套；联机大厅链路只需 `lobby`，房主点「开始游戏」时大厅会自动内嵌对局服务器并下发地址。详见 [运行联机服务器](run-server.md)。

## Linux 图形环境与绝对路径 ini

Debian 13 VM 用 GraalVM CE 作 JVM 时，其 `libjawt.so` 不带 `SUNWprivate_1.1` 版本符号，HotSpot 路径（`run` / `desktop:runGame`）直接启动会报 `UnsatisfiedLinkError ... version SUNWprivate_1.1 not found`，连带 `NoClassDefFoundError: org.lwjgl.Sys`。仓库的 `native-run-lib/libjawt.so` 是带该版本符号的 stub，把它放进 `LD_LIBRARY_PATH` 可越过该阻断、启动引擎：

```bash
cd /srv/WarsmashModEngine
LD_LIBRARY_PATH=/srv/WarsmashModEngine/native-run-lib:$LD_LIBRARY_PATH \
  python3 tools/warsmash.py run --window --nolog --ini /srv/WarsmashModEngine/warsmash-linux.ini
```

要点：

- Debian 13 只有 `python3`，没有 `python` 别名。
- VM 的 Linux ini 在**仓库根**（`warsmash-linux.ini`），不在 `core/assets`；`run` 的 `-ini` 相对工作目录 `core/assets` 解析，所以这里必须传绝对路径，否则 `DesktopLauncher` 报 `FileNotFoundException: warsmash-linux.ini`。可用 `doctor --ini <路径>` 做只读自检。
- `run-native` / `play` 由脚本的 `native_environment()` 自动把 `native-run-lib` 加入 `LD_LIBRARY_PATH` 并补齐 `DISPLAY` / `XAUTHORITY`，无需手动设置；完整可玩验证用 `play --mode native`（见 [构建与测试](../development/build-and-test.md)）。
- Linux 下 native 二进制的版本化元数据必须包含 `java.awt.GraphicsEnvironment`、`sun.awt.X11.*` 等 `jniAccessible` 登记，否则会报 `NoClassDefFoundError: java/awt/GraphicsEnvironment`；补齐登记后需重新 `native` 构建，细节见 [构建与测试](../development/build-and-test.md)。

## 运行 Native Image 二进制

`native` 产出的单可执行文件不带 JRE，用 `run-native` 直接启动；脚本以产物目录为工作目录、列表形式传参，不经 Gradle `-Pargs=` 转义，因此地图路径可以含空格或括号：

```bash
python tools/warsmash.py run-native --window --nolog \
  --loadfile "/path/to/Maps/FrozenThrone/(4)LostTemple.w3x" --ini my.ini
```

启动前脚本用 Python 标准库幂等补齐运行依赖：从 Gradle 缓存的 `lwjgl-platform-*-natives-<平台>.jar` 解压原生库到产物目录、把 `core/assets/resources` 链接（Windows 下复制）为产物目录的 `resources`、在 Linux 上复制 `native-run-lib/libjawt.so`（GraalVM CE 的 `libjawt.so` 缺 `SUNWprivate_1.1` 版本符号）并设置 `DISPLAY`、`XAUTHORITY` 与 `LD_LIBRARY_PATH`。`XAUTHORITY` 从 `/proc` 里的 Xorg `-auth` 参数探测，可用 `--display` 覆盖显示；`--arg` 可重复追加原生参数。Linux 上缺少 stub 时脚本给出英文 WARN，不生成 ELF 文件。

`--ini` 相对 `core/assets` 解析，也可传绝对路径（统一正斜杠）；`--dry-run` 只打印将执行的命令行，不校验产物是否存在。产物缺失时先用 `native` 构建。

## 构建与资源限制

构建类命令（`build`、`test`、`runtime`、`dist`、`server-dist`、`native`、`verify`）默认走 `--lite`：4 个 worker、低进程优先级、不常驻 daemon、Gradle 堆上限 4 GiB（并让 Gradle JVM 只识别 4 核），不会占满本机 CPU 与内存：

```bash
python tools/warsmash.py build                  # 默认 lite（4 核 / 4 GiB 上限）
python tools/warsmash.py build --lite          # 显式声明，与默认等价
python tools/warsmash.py build --full          # 不加资源限制，隔离的 VM 上可用
python tools/warsmash.py test --full           # 单测同样适用
```

`--lite` 与 `--full` 互斥，只能选一个，不传默认 `--lite`。Debian 13 VM 已设为 4 核 CPU / 8 GiB 内存且与宿主机隔离，可放心用 `--full` 编译（例如 `python3 tools/warsmash.py native --full`）。资源限制的具体 Gradle 选项与作用范围见 [构建与测试](../development/build-and-test.md)。`run`、`run-native`、`play`、`viewer`、`debug`、`server`、`lobby` 等启动类命令不受影响，不会把游戏进程一起降到低优先级。`play` 额外接受 `--mode native|hotspot`、`--scenario default|lobby`、`--wait`（等待加载标记）、`--steps`（输入后运行时长）、`--out`（日志与截图目录），用法见 [构建与测试](../development/build-and-test.md)。`--scenario lobby` 为联机入口场景：激活窗口后点击 Battle.net 按钮，断言日志无 `NoClassDefFoundError` / `Exception in thread` 且大厅 TCP 6119 有 ESTABLISHED 连接；无 X11 自动化工具或连接状态不可读时给出英文 WARN / SKIP，不伪装通过。

`native` 在 `nativeCompile` 成功后还会做**构建期诊断后处理**：读取 `reports/` 下由 `--diagnostics` 开启 `--diagnostics-mode` 产出的诊断报告（或已有的诊断报告）与实际构建命令行记录，断言 `io.netty.buffer.ByteBufAllocator`、`WarsmashConstants` 等关键类不在构建期初始化、上游库自带的 `META-INF/native-image` 配置未被 `--exclude-config` 排除；命中缺口时给出英文 `ERROR:` 并返回非零，报告缺失或不可解析时给出英文 `WARN:` / `SKIP:` 且不阻断。`--diagnostics` 显式开启诊断报告（Debian 13 VM 上默认开启会拖慢并卡住编译阶段，故默认不启用），`--dry-run` 只打印 Gradle 命令行、不触发解析。静态口径由第 16 项门禁的兼容矩阵、agent 路径覆盖清单与关键类白名单校验，详见 [构建与测试](../development/build-and-test.md)。

首次构建前先跑 `doctor` 确认 JDK 25、Gradle wrapper、`jars/`、资产 ini 是否就绪；它会如实报出 `[DataSources]` 中不存在的路径，但不修改任何配置。`doctor --verbose` 额外报告三类发布产物。

## 先预览再执行

所有会调用外部命令的子命令都支持 `--dry-run`，只打印将执行的操作、不触发环境校验：

```bash
python tools/warsmash.py build --dry-run
python tools/warsmash.py run --dry-run --window --ini my.ini
python tools/warsmash.py run-native --dry-run --window --ini my.ini
python tools/warsmash.py clean --dry-run
```

`clean` 另有分级清理：`--level build`（默认，删各模块 `build/`）、`--level logs`（删 `Logs/`）、`--level all`。删除目标限定在仓库内，不会触碰 `.git/`、`jars/`、`resources/`、`*.ini` 等。

## 提交前的校验链

```bash
python tools/warsmash.py check          # 转发 python tools/check_all.py
python tools/warsmash.py java-format    # Java 增量格式门禁
python tools/warsmash.py openspec       # openspec validate --strict
python tools/warsmash.py coverage      # 汇总覆盖率并执行 ratchet 与变更行门禁
python tools/warsmash.py verify         # check + openspec + coverage + build，任一失败即停
python tools/warsmash.py status         # 本地只读 git status 与 log
```

`check` 可加 `--root <路径>`；`java-format` 可加 `--base <基线>`，默认 `origin/main`。`verify` 依次执行 `check`、`openspec`、`coverage` 与 `build`，`verify --skip-build` 只跑前三者、不编译；任一非零立即停止。`coverage` 可加 `--min <下限>`（总行下限的诊断注入）、`--exclude-generated`（额外打印排除 ANTLR / JFlex-Bison / protoc 生成源码后的手写源码数值）与 `--skip-changed-lines`（仅当次绕过变更行门禁，不改变版本化默认值）；`--dry-run` 只打印 Gradle 命令行，不读取 git diff 与 XML 报告。

`coverage` 还执行**变更行覆盖率门禁**：以 `git merge-base origin/main HEAD` 解析基线，`git diff --unified=0 <基线> -- '*.java'` 的新增/修改行与 JaCoCo XML 的 `<line>` 表相交，只统计被插桩的生产代码变更行；生成源码、测试源码与非插桩行不计入分母。低于 80.0%（`CHANGED_LINE_MIN`）时给出英文 `ERROR:` 并点名文件与未覆盖行号、返回 2；基线不可解析、git 不可用、0 条可覆盖变更行或少于 20 条（`CHANGED_LINE_MIN_COVERABLE`）时输出英文 `SKIP:` 且不阻断，报告缺失仍为 `ERROR:`。该门禁与 `COVERAGE_MIN` 一样在本地 ops 链生效，CI 现有 run 步骤不执行 `warsmash.py coverage` / `verify`，进 CI 需另起人拍板变更；门禁通过不代表整体覆盖率达标。

## 使用约定

- 运行时输出一律英文，前缀为 `RUN:` / `ERROR:` / `WARN:` / `HINT:` / `DRY-RUN:` / `OK:`。
- 退出码：`0` 正常（`doctor` 与 `--dry-run` 恒 `0`）、`2` 环境或参数校验失败、`127` 命令缺失，其余透传底层命令退出码。
- 脚本**不包装任何远端同步命令**，也不提供任意命令透传入口；`status` 只做本地只读 `git status` 与 `git log`。远端同步由程序员手动执行。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](build-release.md)
- Reference → [CLI 参数](../reference/cli-arguments.md)
- Explanation → [架构总览](../explanation/architecture.md)
