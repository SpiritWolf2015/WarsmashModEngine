# Tasks

## 1. 规范文档与 config.yaml

- [x] 1.1 在 `CODEBUDDY.md` 增补「仓库校验与工具脚本约定」小节（UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格、中文注释与 docstring、英文运行时输出、仅用 Python 标准库且跨平台、禁 `.ps1/.sh/.bat/.cmd` 入仓、提交信息中文描述），验证 `python tools/check_all.py` 仍通过且该小节与 `contributing.md` 无冲突
- [x] 1.2 更新 `openspec/config.yaml`：context 补充 `python tools/check_all.py` 入口与 `checks/check_*.py` 的 `run(root)` 契约，apply/archive guidance 补 `python tools/check_all.py` 与 `openspec validate --strict`，验证 `openspec instructions create --json` 能读到新 context
- [x] 1.3 修正 `docs/development/code-style.md` 的「Java 17 编译」为 JDK 25，并把编码与工具脚本约定写入硬性规则，验证 `check_doc_links.py` 通过且四向 `See also` 链接有效
- [x] 1.4 更新 `docs/development/contributing.md` 的改动流程与「已知未落地事项」，加入新检查项、CI 分层说明与本地 OpenSpec CLI 版本提示，验证文中命令可直接执行
- [x] 1.5 更新 `docs/development/writing-docs.md` 的「校验脚本」与「治理 / 已落地」清单，验证 `check_doc_links.py` 通过且文档给出的命令可直接执行

## 2. 检查入口与脚本输出英文化

- [x] 2.1 给 `tools/check_all.py` 增加 `--root` 参数与三态 `[PASS]/[FAIL]/[SKIP]`（由 notes 的 `SKIP:` 前缀识别），保持 `run(root)` 与退出码契约不变，验证默认 root 与显式 `--root` 运行结果一致
- [x] 2.2 把 `tools/checks/check_ini.py`、`check_doc_links.py`、`check_copyright.py`、`check_protocol.py`、`check_proto.py` 的 notes/errors 运行输出改为英文（docstring 与注释保持中文），验证 `python tools/check_all.py` 打印全英文诊断且通过
- [x] 2.3 验证 `check_all.py` 的 SKIP 状态在 `check_proto.py` 无 `.proto` 时被显式打印，并临时注入一个定义与引用不一致的 `.proto` 使检查真红后恢复，验证恢复后再次 PASS

## 3. 新增 Python 检查

- [x] 3.1 新增 `tools/checks/check_encoding.py`（`git ls-files` + 二进制/生成物排除清单，检查 BOM / CRLF / 末尾换行 / 行尾空格），验证干净仓库通过，并临时给一个受控文本文件加 BOM 与 CRLF 使检查真红后恢复
- [x] 3.2 新增 `tools/checks/check_script_conventions.py`（扫 `tools/**/*.py` 的中文运行时输出、平台专属脚本后缀、`shell=True`、字符串命令、非 `sys.executable` 调用），验证干净仓库通过，并临时把一条诊断改回中文使检查真红后恢复
- [x] 3.3 新增 `tools/checks/check_commit_messages.py`（`--base` 增量 + 无 base SKIP），验证无 base 时打印 SKIP 且不阻断，并以含/不含中文的构造提交验证真红与恢复
- [x] 3.4 新增 `tools/checks/check_openspec.py`（`subprocess` 列表形式调 `openspec validate --strict`，CLI 不可用时 SKIP），验证本机 `openspec --version` 为 2.3.0 时检查通过，并临时破坏一个场景格式使严格校验真红后恢复

## 4. CI 分层流水线

- [x] 4.1 改 `.github/workflows/ci.yml`：加 `permissions: contents: read`、`fetch-depth: 0`、固定 `python-version: '3.12'`、`on.push.branches: [main]`，拆 `conventions` 与 `build` 两个 job，验证 YAML 可解析且 `conventions` 不依赖 JDK/Gradle
- [x] 4.2 在 `conventions` job 固定 `@fission-ai/openspec@2.3.0` 并加入 `openspec validate --strict` 与提交信息检查，所有 `run` 保持单行命令、不含 shell 语法，验证本地按序复现全部命令通过
- [x] 4.3 增加 `verify-windows` job 重跑 `python tools/check_all.py`，验证检查脚本无平台专属写法（必要时先设 `continue-on-error` 并在 `contributing.md` 说明），并核对 `check_script_conventions.py` 通过

## 5. 集成验证

- [x] 5.1 在干净工作区执行 `python tools/check_all.py` 与 `./gradlew build`，验证全量检查与构建均通过且无新增未跟踪产物
- [x] 5.2 运行 `openspec validate "v0-0-2b-repo-governance" --strict`，验证两份 delta spec 的 `## Purpose`、MODIFIED 完整 requirement 块与全部 `#### Scenario` 合规
- [x] 5.3 对照 `specs/repository-conventions/spec.md` 与 `specs/repository-checks/spec.md` 逐条复现场景（编码缺陷、中文诊断、无 base SKIP、`--root`、双平台检查入口、conventions 失败快、push main），验证每个场景有对应检查与可观察结果

## Workflow follow-up

- 评审通过后使用 `/openspec-archive-change` 归档，把 `repository-conventions` 新建为主 spec、`repository-checks` 的 MODIFIED 需求合并进 `openspec/specs/repository-checks/spec.md`
- 归档后按里程碑继续 v0.0.3 网络栈替换（Netty + Protobuf）
