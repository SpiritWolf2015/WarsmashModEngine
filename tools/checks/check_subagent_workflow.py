#!/usr/bin/env python3
"""机械校验 Subagent 工作流的规范文本、角色所有权与编排配置一致性。

检查单一权威文本与引用、.codebuddy/agents/ 的 frontmatter 工具与可写范围、
两个工作流的评审维度集合、Git 操作边界未被削弱、CI 显式步骤与 run 步骤、
以及 .codebuddy/ 下新增配置的编码基线；并内嵌每个维度的真红/真绿自测。
"""
import importlib.util
import json
import re
import subprocess
from pathlib import Path

AGENTS_DIR = ".codebuddy/agents"
WORKFLOWS_DIR = ".codebuddy/workflows"
SETTINGS_REL = ".codebuddy/settings.json"
GUARD_REL = "tools/guard_git_remote.py"
BOUNDARY_CHECK_REL = "tools/checks/check_git_boundary.py"
CHANGE_REVIEW_REL = ".codebuddy/workflows/change-review.js"
PARALLEL_IMPLEMENT_REL = ".codebuddy/workflows/parallel-implement.js"
CODEBUDDY_REL = "CODEBUDDY.md"
CONTRIBUTING_REL = "docs/development/contributing.md"
CONFIG_REL = "openspec/config.yaml"
CI_REL = ".github/workflows/ci.yml"
CI_STEP_NAME = "Run subagent workflow gate"

# 中文标记集中在模块级常量：函数体内只使用英文诊断，符合仓库的运行输出语言约定
CODEBUDDY_MARKERS = (
    ("## Subagent 工作流", "Subagent workflow section"),
    ("单一权威", "single authority statement"),
    ("显式 opt-in", "explicit opt-in statement"),
    ("leader 只编排不写", "leader-only orchestration statement"),
    ("bypassPermissions", "bypass-permission prohibition"),
    ("permissions.deny", "deny list inheritance"),
    ("PreToolUse", "hook inheritance"),
    ("manifest", "disjoint manifest criterion"),
    ("shared", "shared file list"),
    ("三层强制", "three-layer enforcement statement"),
    ("重启 IDE/CLI", "session reload statement"),
)
CONTRIBUTING_MARKERS = (
    ("Subagent 工作流", "boundary section reference"),
    ("CODEBUDDY.md", "authoritative document link"),
    ("不拿沉默当授权", "human approval statement"),
    ("重走规格门", "spec gate re-approval statement"),
    ("check_subagent_workflow.py", "workflow gate reference"),
    (CI_STEP_NAME, "explicit CI step reference"),
)
CONFIG_MARKERS = (
    ("Subagent workflow", "boundary context statement"),
    ("CODEBUDDY.md", "authoritative document reference"),
    ("check_subagent_workflow.py", "workflow gate reference"),
)
CI_FETCH_COMMENT = "完整历史"

ROLE_NAMES = (
    "critic", "runtime-verifier", "spec-steward", "simulation-owner", "render-owner",
    "data-owner", "parser-owner", "net-owner", "gate-owner", "docs-owner",
)
READONLY_ROLES = ("critic", "runtime-verifier")
WRITABLE_ROLES = tuple(name for name in ROLE_NAMES if name not in READONLY_ROLES)
DIMENSION_KEYS = (
    "rule-compliance", "lockstep-thread", "hotswap-size", "format-encoding-language",
    "architecture-principles", "spec-task-consistency", "copyright-license", "gate-ci-impact",
)
SHARED_FILES = (
    "CODEBUDDY.md", "build.gradle", "settings.gradle",
    ".github/workflows/ci.yml", "tools/check_all.py",
)
WRITE_TOOLS = ("Write", "Edit", "MultiEdit", "NotebookEdit")
GATE_DIMENSIONS = (
    "authority-text", "role-definitions", "review-dimensions", "workflow-files",
    "git-boundary", "ci-config", "encoding-baseline",
)
# 角色定义必需小节与工作流关键接线标记（中文，模块级常量）
REQUIRED_SECTIONS = ("可写范围", "不得修改", "验收", "硬性规则", "禁止")
WORKFLOW_MARKERS = (
    (CHANGE_REVIEW_REL, ("parseJSON", "Scout", "对抗验证", "dimensions_not_covered")),
    (PARALLEL_IMPLEMENT_REL, ("inspectManifest", "leader_actions", "shared-file-in-parallel")),
)
SCOPE_SECTION_RE = re.compile(r"^## 可写范围\s*\n(.*?)(?=^## |\Z)", re.S | re.M)


def _read_text(root, rel, errors):
    """读取受检文本，缺失时登记英文诊断。"""
    path = root / rel
    if not path.is_file():
        errors.append("%s: required file is missing" % rel)
        return None
    return path.read_text(encoding="utf-8", errors="replace")


def _frontmatter(text):
    """按行解析 agent 定义的 YAML frontmatter（只用标准库）。"""
    lines = text.splitlines()
    if not lines or lines[0].strip() != "---":
        return {}
    end = next((i for i in range(1, len(lines)) if lines[i].strip() == "---"), None)
    if end is None:
        return {}
    result = {}
    current = None
    for line in lines[1:end]:
        stripped = line.strip()
        if stripped.startswith("- "):
            if current:
                result.setdefault(current, []).append(stripped[2:].strip())
            continue
        match = re.match(r"^([A-Za-z]+):\s*(.*)$", line)
        if match:
            current = match.group(1)
            if match.group(2):
                result[current] = match.group(2)
        else:
            current = None
    return result


def _scope(text):
    """取出「## 可写范围」下的反引号路径列表。"""
    match = SCOPE_SECTION_RE.search(text)
    if not match:
        return []
    return re.findall(r"^- `([^`]+)`", match.group(1), re.M)


def _text_errors(codebuddy, contributing, config):
    """规范文本与引用的一致性检查（纯函数，供自测复用）。"""
    problems = []
    for rel, text, markers in ((CODEBUDDY_REL, codebuddy, CODEBUDDY_MARKERS),
                               (CONTRIBUTING_REL, contributing, CONTRIBUTING_MARKERS),
                               (CONFIG_REL, config, CONFIG_MARKERS)):
        if text is None:
            problems.append("%s: required file is missing" % rel)
            continue
        for marker, label in markers:
            if marker not in text:
                problems.append("%s: missing workflow text (%s)" % (rel, label))
    return problems


def _role_errors(roles):
    """角色 frontmatter、只读工具与不相交可写范围检查（纯函数）。"""
    problems = []
    scopes = {}
    for name in ROLE_NAMES:
        info = roles.get(name)
        if info is None:
            problems.append("%s/%s.md: role definition is missing" % (AGENTS_DIR, name))
            continue
        meta, text = info
        if meta.get("name") != name:
            problems.append("%s/%s.md: frontmatter name does not match the file" % (AGENTS_DIR, name))
        tools = meta.get("tools") if isinstance(meta.get("tools"), list) else []
        if name in READONLY_ROLES:
            for tool in WRITE_TOOLS:
                if tool in tools:
                    problems.append("%s/%s.md: read-only role declares write tool %s"
                                   % (AGENTS_DIR, name, tool))
            if _scope(text):
                problems.append("%s/%s.md: read-only role declares a writable scope" % (AGENTS_DIR, name))
        else:
            if "Write" not in tools or "Edit" not in tools:
                problems.append("%s/%s.md: writable role lacks Write/Edit tools" % (AGENTS_DIR, name))
            if not _scope(text):
                problems.append("%s/%s.md: writable role has no writable scope" % (AGENTS_DIR, name))
        for field in REQUIRED_SECTIONS:
            if "## " + field not in text:
                problems.append("%s/%s.md: missing required section %s" % (AGENTS_DIR, name, field))
        for path in _scope(text):
            scopes.setdefault(path, []).append(name)
    for path in sorted(scopes):
        if len(scopes[path]) > 1:
            problems.append("ownership manifest has an overlap at %s: %s"
                            % (path, ", ".join(scopes[path])))
    for a in sorted(scopes):
        for b in sorted(scopes):
            if a != b and (a.startswith(b) or b.startswith(a)):
                problems.append("ownership scopes are nested: %s and %s" % (a, b))
    return problems, len(scopes)


def _dimension_errors(keys):
    """评审维度集合检查（纯函数）。"""
    problems = []
    for key in DIMENSION_KEYS:
        if key not in keys:
            problems.append("%s: missing review dimension %s" % (CHANGE_REVIEW_REL, key))
    for key in keys:
        if key not in DIMENSION_KEYS:
            problems.append("%s: unexpected review dimension %s" % (CHANGE_REVIEW_REL, key))
    return problems


def _workflow_errors(change_review, parallel):
    """工作流文件与关键接线检查（纯函数）。"""
    problems = []
    texts = {CHANGE_REVIEW_REL: change_review, PARALLEL_IMPLEMENT_REL: parallel}
    for rel, markers in WORKFLOW_MARKERS:
        text = texts[rel]
        if text is None:
            problems.append("%s: workflow file is missing" % rel)
            continue
        for marker in markers:
            if marker not in text:
                problems.append("%s: missing workflow wiring %s" % (rel, marker))
    return problems


def _boundary_module(root):
    """加载 Git 边界门禁，复用其配置校验与拦截模式集合。"""
    try:
        spec = importlib.util.spec_from_file_location("check_git_boundary_for_workflow", root / BOUNDARY_CHECK_REL)
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        guard_spec = importlib.util.spec_from_file_location("guard_git_remote_for_workflow", root / GUARD_REL)
        guard = importlib.util.module_from_spec(guard_spec)
        guard_spec.loader.exec_module(guard)
        return module, guard
    except (OSError, SyntaxError, AttributeError) as exc:
        return None, exc


def _boundary_errors(boundary, guard, settings):
    """Git 边界 deny 与 hook 接线未被削弱（纯函数）。"""
    if boundary is None or guard is None or settings is None:
        return ["%s: Git operation boundary gate cannot be loaded" % BOUNDARY_CHECK_REL]
    patterns = list(getattr(guard, "BLOCKED_PATTERNS", ()))
    return list(boundary._config_errors(settings, patterns))


def _ci_steps(text):
    """取出 CI 配置中所有单行 run 步骤与其行号。"""
    steps = []
    for line_no, line in enumerate(text.splitlines(), 1):
        stripped = line.strip()
        if stripped.startswith("run:"):
            steps.append((line_no, stripped[4:].strip()))
    return steps


def _ci_errors(ci_text, guard):
    """CI 显式步骤、run 步骤与双平台同口径检查（纯函数）。"""
    problems = []
    if ci_text is None:
        return ["%s: required file is missing" % CI_REL]
    lines = ci_text.splitlines()
    steps = _ci_steps(ci_text)
    if guard is not None and hasattr(guard, "is_blocked"):
        for line_no, command in steps:
            if guard.is_blocked(command):
                problems.append("%s:%d: remote-syncing command found in CI run step" % (CI_REL, line_no))
    explicit = next((i for i, line in enumerate(lines) if line.strip() == "- name: %s" % CI_STEP_NAME), None)
    if explicit is None:
        problems.append("%s: explicit workflow gate step is missing" % CI_REL)
    else:
        following = lines[explicit + 1].strip() if explicit + 1 < len(lines) else ""
        if not following.startswith("run:") or "check_subagent_workflow.py" not in following:
            problems.append("%s: explicit workflow gate step does not run the workflow check" % CI_REL)
    if "fetch-depth: 0" not in ci_text or CI_FETCH_COMMENT not in ci_text:
        problems.append("%s: full-history checkout comment is missing" % CI_REL)
    if ci_text.count("run: python tools/check_all.py") < 2 or "verify-windows:" not in ci_text:
        problems.append("%s: conventions and verify-windows must share the same check entry point" % CI_REL)
    return problems, steps


def _autocrlf(root):
    """与 check_encoding.py 同口径判断是否需要把 CRLF 还原成 LF。"""
    result = subprocess.run(["git", "-C", str(root), "config", "--get", "core.autocrlf"],
                            capture_output=True)
    return result.returncode == 0 and result.stdout.decode("ascii", errors="replace").strip().lower() == "true"


def _encoding_errors(files, normalize):
    """.codebuddy/ 下新增配置的编码基线检查（纯函数）。"""
    problems = []
    for rel, data in sorted(files.items()):
        if data.startswith(b"\xef\xbb\xbf"):
            problems.append("%s: UTF-8 BOM found" % rel)
            data = data[3:]
        if b"\r\n" in data:
            if normalize:
                data = data.replace(b"\r\n", b"\n")
            else:
                problems.append("%s: CRLF line ending found" % rel)
        if data and not data.endswith(b"\n"):
            problems.append("%s: missing final newline" % rel)
        try:
            text = data.decode("utf-8")
        except UnicodeDecodeError:
            problems.append("%s: not valid UTF-8" % rel)
            continue
        for line_no, line in enumerate(text.split("\n"), 1):
            if line != line.rstrip():
                problems.append("%s:%d: trailing whitespace" % (rel, line_no))
    return problems


def _self_test(codebuddy, contributing, config, roles, keys, change_review, parallel,
               boundary, guard, settings, ci_text, files, normalize):
    """每个门禁维度的真红/真绿自测：完整配置通过，削弱样本必须被点名。"""
    failures = []
    cases = 0

    def expect_clean(label, problems):
        nonlocal cases
        cases += 1
        if problems:
            failures.append("self-test: intact %s should produce no errors" % label)

    def expect_hit(label, problems, token):
        nonlocal cases
        cases += 1
        if not any(token in problem for problem in problems):
            failures.append("self-test: weakened %s was not detected" % label)

    expect_clean("authority text", _text_errors(codebuddy, contributing, config))
    cases += 1
    if not _text_errors(codebuddy.replace(CODEBUDDY_MARKERS[0][0], ""), contributing, config):
        failures.append("self-test: removed authority section was not detected")

    intact_roles, _ = _role_errors(roles)
    expect_clean("role definitions", intact_roles)
    weak_roles = dict(roles)
    weak_roles.pop("critic", None)
    expect_hit("missing role", _role_errors(weak_roles)[0], "critic.md")
    if "docs-owner" in roles:
        dup_roles = dict(roles)
        meta, text = dup_roles["docs-owner"]
        dup_roles["docs-owner"] = (meta, text.replace("- `docs/`", "- `openspec/`", 1))
        expect_hit("scope overlap", _role_errors(dup_roles)[0], "overlap")
    if "critic" in roles:
        ro_roles = dict(roles)
        ro_meta = dict(ro_roles["critic"][0])
        ro_meta["tools"] = list(ro_meta.get("tools", [])) + ["Write"]
        ro_roles["critic"] = (ro_meta, ro_roles["critic"][1])
        expect_hit("read-only write tool", _role_errors(ro_roles)[0], "read-only role")

    expect_clean("review dimensions", _dimension_errors(keys))
    expect_hit("missing dimension", _dimension_errors([k for k in keys if k != DIMENSION_KEYS[0]]),
               DIMENSION_KEYS[0])
    expect_clean("workflow files", _workflow_errors(change_review, parallel))
    expect_hit("empty workflow", _workflow_errors("", parallel), CHANGE_REVIEW_REL)

    expect_clean("git boundary", _boundary_errors(boundary, guard, settings))
    if settings is not None:
        weak_settings = json.loads(json.dumps(settings))
        weak_settings["permissions"]["deny"] = [e for e in weak_settings["permissions"]["deny"]
                                                if e != "Bash(git push*)"]
        expect_hit("weakened deny", _boundary_errors(boundary, guard, weak_settings), "Bash(git push*)")
        weak_hook = json.loads(json.dumps(settings))
        weak_hook["hooks"]["PreToolUse"] = []
        expect_hit("disconnected hook", _boundary_errors(boundary, guard, weak_hook), "hook")

    intact_ci, _ = _ci_errors(ci_text, guard)
    expect_clean("CI config", intact_ci)
    if ci_text:
        expect_hit("removed explicit step",
                   _ci_errors(ci_text.replace("- name: %s" % CI_STEP_NAME, "- name: removed"), guard)[0],
                   "explicit workflow gate step")
        expect_hit("remote command in CI",
                   _ci_errors(ci_text.replace("run: python tools/check_all.py",
                                             "run: git " + "push origin main", 1), guard)[0],
                   "remote-syncing command")

    expect_clean("encoding baseline", _encoding_errors(files, normalize))
    if files:
        first = sorted(files)[0]
        bad_files = dict(files)
        bad_files[first] = b"\xef\xbb\xbf" + bad_files[first]
        expect_hit("BOM", _encoding_errors(bad_files, normalize), first)
        bad_files = dict(files)
        bad_files[first] = bad_files[first].rstrip(b"\n") + b"  \n"
        expect_hit("trailing whitespace", _encoding_errors(bad_files, normalize), first)

    return failures, cases


def run(root):
    errors, notes = [], []
    codebuddy = _read_text(root, CODEBUDDY_REL, errors)
    contributing = _read_text(root, CONTRIBUTING_REL, errors)
    config = _read_text(root, CONFIG_REL, errors)
    change_review = _read_text(root, CHANGE_REVIEW_REL, errors)
    parallel = _read_text(root, PARALLEL_IMPLEMENT_REL, errors)
    ci_text = _read_text(root, CI_REL, errors)

    roles = {}
    for name in ROLE_NAMES:
        path = root / AGENTS_DIR / (name + ".md")
        if path.is_file():
            text = path.read_text(encoding="utf-8", errors="replace")
            roles[name] = (_frontmatter(text), text)
    keys = re.findall(r"key:\s*'([^']+)'", change_review or "")
    boundary, guard = _boundary_module(root)
    settings = None
    path = root / SETTINGS_REL
    if path.is_file():
        try:
            settings = json.loads(path.read_text(encoding="utf-8"))
        except ValueError as exc:
            errors.append("%s: invalid JSON: %s" % (SETTINGS_REL, exc.msg))
    files = {}
    for path in sorted((root / ".codebuddy").rglob("*")):
        if path.is_file() and path.suffix.lower() in (".md", ".js", ".json"):
            files[path.relative_to(root).as_posix()] = path.read_bytes()
    normalize = _autocrlf(root)

    errors.extend(_text_errors(codebuddy, contributing, config))
    role_problems, scope_count = _role_errors(roles)
    errors.extend(role_problems)
    errors.extend(_dimension_errors(keys))
    errors.extend(_workflow_errors(change_review, parallel))
    errors.extend(_boundary_errors(boundary, guard, settings))
    ci_problems, steps = _ci_errors(ci_text, guard)
    errors.extend(ci_problems)
    errors.extend(_encoding_errors(files, normalize))

    failures, cases = _self_test(codebuddy, contributing, config, roles, keys, change_review, parallel,
                                 boundary, guard, settings, ci_text, files, normalize)
    errors.extend(failures)

    inspected = (sum(len(m) for m in (CODEBUDDY_MARKERS, CONTRIBUTING_MARKERS, CONFIG_MARKERS))
                 + len(ROLE_NAMES) + scope_count + len(DIMENSION_KEYS) + len(GATE_DIMENSIONS)
                 + len(steps) + len(files) + cases)
    notes.append("%d workflow items inspected: %d roles, %d scope prefixes, %d review dimensions, "
                 "%d workflows, %d gate dimensions, %d CI run steps, %d encoding files, %d self-test cases"
                 % (inspected, len(ROLE_NAMES), scope_count, len(DIMENSION_KEYS), 2,
                    len(GATE_DIMENSIONS), len(steps), len(files), cases))
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
