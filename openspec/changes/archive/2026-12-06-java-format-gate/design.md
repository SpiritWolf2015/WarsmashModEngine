# Design

## Context

见 proposal.md 的 Why。补充现状约束：

- `tools/check_all.py` 自动发现 `tools/checks/check_*.py` 并调用 `run(root) -> (errors, notes)`；现有 12 项检查全部是 Python 标准库脚本，`check_script_conventions.py` 还强制中文注释与 docstring、英文运行时字符串、禁止平台专属脚本与 `shell=True`。
- `java_source_common.java_source_files()` 已提供 4100 个手写 Java 文件的统一范围与生成源码排除口径，`clean_java()` / `strip_comments()` 提供词法清理（把注释、字符串、字符字面量替换为等长空格并保留换行），`check_java_hotswap_shape.py` 与 `check_java_size.py` 复用它们。
- `check_encoding.py` 的 `INCLUDED_PREFIXES` 不含 `<module>/src`，因此 Java 文件的 BOM、LF、末尾换行、行尾空白目前**没有**门禁覆盖。
- CI 已有三个 job，`conventions` 与 `verify-windows` 均跑 `python tools/check_all.py`，且 `actions/checkout` 都是 `fetch-depth: 0`；`conventions` 另有 `check_commit_messages.py --base origin/main`，说明基线的解析方式已有先例。
- 参考项目 `java_last-war` 用 Maven + Spotless + Checkstyle + Eclipse formatter 配置，其 CI 靠 `scripts/ci/check_all.py` 调用 `mvn` 完成第 7、8 步；本项目没有 Maven，也不希望为格式检查引入 JDK 依赖到 `conventions` job。

## Goals / Non-Goals

**Goals:**

- 形成一份可执行、可复现的 Java 格式规范：TAB 缩进基线、禁用空格缩进、可枚举排版/import/命名规则与明确例外。
- 一个与现有 12 项门禁同源、零第三方依赖、双平台一致的增量检查脚本，并由 CI 明确执行。
- 让 IDE（`.editorconfig`）、规范文档、`CODEBUDDY.md`、贡献清单与门禁口径一致。

**Non-Goals:**

- 不批量重写 4100 个存量 Java 文件的格式；不做一次性「格式基线 commit」。
- 不引入 Spotless、Checkstyle、Eclipse formatter 或任何 Gradle 插件与第三方依赖。
- 不改动 20 Hz 锁步、渲染线程状态所有权、Java 热更结构门禁与源码规模门禁。
- 不扩展 `check_encoding.py` 的白名单去检查 Java（避免行尾空白被两项门禁重复报错）。

## Decisions

**D1 用纯 Python 标准库门禁，不引入 Spotless/Checkstyle。** 依据：本项目检查体系是 `check_all.py` 自动发现 Python 脚本，而非 Maven 生命周期；`conventions` job 不装 JDK，若照搬参考项目就得给该 job 增加 JDK 与 Gradle 缓存、下载 Eclipse formatter，违反 `Prefer minimal dependencies` 与「检查脚本只用标准库且跨平台」。所选方案让 CI 的 `conventions`/`verify-windows` 无需任何改动即可自动获得新门禁，另加一个显式步骤满足「CI 流水线检测」的可观察性。代价是可枚举规则少于 Checkstyle 全量语义检查，靠内嵌自测与词法清理控制误判。

**D2 TAB 为缩进基线，禁用空格缩进。** 依据：实测 3931/4100 文件为 tab-only 缩进，仅 27 个 space-only；参考项目的「4 空格」与本项目存量相反。规则判定「非空行的缩进前缀若含空格则报错」，但用 `clean_java()` 排除注释与字面量内容，避免把 Javadoc 的 ` * ` 前缀或字符串里的空格误判为缩进。续行一律追加 TAB，不设续行空格宽度。

**D3 增量 ratchet，默认基线 `origin/main`。** 依据：存量摸底中 4055 文件含 TAB、2003 文件 import 顺序不合规、1562 文件单行语句无大括号，全量硬门禁必然失败且需要无业务价值的巨量 diff。脚本接受 `--base` 参数与 `CHECK_JAVA_FORMAT_BASE` 环境变量，用 `git merge-base` + `git diff --name-only <base>...HEAD -- '*.java'` 取变更文件，再与 `java_source_files()` 的结果取交集；无可用基线或没有变更 Java 文件时返回 `SKIP:` note 而不阻断（与 `check_commit_messages.py` 一致）。

**D4 规则集分层与例外。** 检查项限定为可用词法清理可靠判定的规则：缩进、行尾空白、末尾换行、连续空行、120 行宽（package/import/URL/不可折行长字符串例外）、通配符与未使用 import、import 分组顺序、命名（包/类/方法/常量）、控制语句必带大括号、Javadoc 与元素之间有空行。参考项目 `checkstyle.xml` 的 `LineLength.ignorePattern` 例外口径照搬；`MissingJavadocMethod` / `JavadocVariable` 这类存量缺口大的检查只进规范文档、不进门禁，避免与「只查变更文件」的初衷冲突。

**D5 CI 可观察性。** `conventions` job 在 `Run repository checks (including .proto)` 之后新增 `Run Java source format gate (ratchet origin/main)` 显式步骤；`verify-windows` 通过 `check_all.py` 自动发现跑同一脚本，构成双平台同口径；保留 `fetch-depth: 0` 并在注释中说明增量基线依赖完整历史。

**D6 文档与 IDE 对齐。** 新增 `docs/development/java-code-format.md`（按 `writing-docs.md` 的 front matter 与四向 See also），修正 `code-style.md` 中「格式化配置」表格与「4 空格缩进」的过时描述，把格式规范加入 `CODEBUDDY.md` 的仓库校验小节与 `contributing.md` 检查清单；新增 `.editorconfig` 声明 `indent_style = tab`、UTF-8、LF、末尾换行、去行尾空格。

**D7 不改 `check_encoding.py`。** Java 文件的行尾空白、末尾换行由新门禁在增量范围内覆盖，编码白名单保持原样，避免同一缺陷产生两条诊断、也避免把 4100 个文件的存量空白问题一次性引入编码门禁。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 新脚本只负责 Java 格式规则判定，文件范围、词法清理分别复用 `java_source_common`；基线解析与规则判定分开为小函数 |
| OCP | 是 | 规则以数据表/小函数登记，新增规则不改扫描主流程；`check_all.py` 自动发现机制无需修改 |
| LSP | 否 | 不引入类型层次或可替换实现 |
| DIP | 是 | 门禁依赖 `java_source_files()` 抽象范围与 `git` 输出，不直接假设模块目录结构 |
| ISP | 是 | 新脚本只暴露 `run(root)`，与其它检查脚本接口一致 |
| LoD | 是 | 只与 `java_source_common` 与 `git` 交互，不深入其它检查脚本内部 |
| CARP | 是 | 以组合方式复用词法清理与范围判定，不继承、不复制其实现 |

以上原则**不放宽** Java 热更结构门禁、源码规模门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。

## Risks / Trade-offs

- [正则近似误判注释、字符串或 Javadoc 中的空格与长行] → 复用 `clean_java()` / `strip_comments()` 做词法清理再判定；内嵌自测对每条规则都有真红样本；长字符串与 URL 例外与参考项目一致。
- [基线不可用时门禁被绕过] → 明确返回 `SKIP` 并在 notes 中报告，CI 的 `fetch-depth: 0` 与显式 `--base origin/main` 保证 PR 场景始终有基线；与 `check_commit_messages.py` 的 SKIP 语义一致，不伪装成全绿。
- [存量格式缺陷长期不被检查] → 规范明确「改动到哪个文件就收敛哪个文件」，不做全库重写；这与参考项目 `ratchetFrom` 的破窗策略一致。
- [Windows 工作副本 CRLF 导致行尾空白/缩进判定偏差] → 读取后统一把 `\r\n` 归一化为 `\n`，与 `check_encoding.py` 的归一化口径一致。
- [新增门禁与 `check_script_conventions.py` 冲突] → 脚本用中文 docstring/注释、英文诊断与 notes、`subprocess` 列表形式、`shutil.which`/`sys.executable`，不走 shell。
- [规则数少于参考项目 Checkstyle] → 只纳入可用标准库可靠判定的规则；结构性命名与 Javadoc 完整性放进规范文档由 review 负责，并在规范中写明这一分工。

## Migration Plan

无数据或 API 迁移。上线顺序：规范文档与 `.editorconfig` → 新检查脚本与自测 → CI 显式步骤 → 本地与 CI 复现全绿。回滚只需移除新脚本与 CI 步骤，其余门禁不受影响。
