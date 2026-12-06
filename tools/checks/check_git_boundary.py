#!/usr/bin/env python3
"""机械校验 Git 操作边界的规范文本、工具层接线与拦截模式一致性。

检查单一权威文本、contributing 与 config 的引用、.codebuddy/settings.json 的
allow/deny/hook 结构、拦截脚本的模式集合与 is_blocked() 判定、CI 的 run 步骤、
显式门禁步骤与 settings.json 自身的编码基线；并内嵌通过/失败自测，覆盖每条
模式的拒绝样本、本地命令放行样本、移除 deny 项与断开 hook 的削弱样本。
"""
import ast
import copy
import importlib.util
import json
import subprocess
from pathlib import Path

SETTINGS_REL = ".codebuddy/settings.json"
GUARD_REL = "tools/guard_git_remote.py"
CODEBUDDY_REL = "CODEBUDDY.md"
CONTRIBUTING_REL = "docs/development/contributing.md"
CONFIG_REL = "openspec/config.yaml"
CI_REL = ".github/workflows/ci.yml"
HOOK_MATCHER = "^Bash$"
HOOK_COMMAND = "python tools/guard_git_remote.py"
CI_STEP_NAME = "Run Git operation boundary gate"

# 中文标记集中在模块级常量：函数体内只使用英文诊断，符合仓库的运行输出语言约定
CODEBUDDY_MARKERS = (
    ("## Git 操作边界", "Git operation boundary section"),
    ("单一权威", "single authority statement"),
    ("仅程序员手动执行", "human-only remote sync statement"),
    ("例外无", "no-exception statement"),
    ("未推送", "unpushed commit report statement"),
    ("禁止间接形式", "indirect route prohibition"),
    ("三层强制", "three-layer enforcement statement"),
    ("permissions.deny", "deny list reference"),
    ("PreToolUse", "PreToolUse hook reference"),
)
CONTRIBUTING_MARKERS = (
    ("Git 操作边界", "boundary section reference"),
    ("CODEBUDDY.md", "authoritative document link"),
    ("仅程序员手动执行", "human-only remote sync statement"),
    ("check_git_boundary.py", "boundary gate reference"),
    (CI_STEP_NAME, "explicit CI step reference"),
)
CONFIG_MARKERS = (
    ("Git operation boundary", "boundary context statement"),
    ("CODEBUDDY.md", "authoritative document reference"),
    ("no exception", "no-exception statement"),
    ("check_git_boundary.py", "boundary gate reference"),
)
CI_FETCH_COMMENT = "完整历史"

REQUIRED_ALLOW = (
    "Bash(git status*)",
    "Bash(git log*)",
    "Bash(git diff*)",
    "Bash(git show*)",
    "Bash(git blame*)",
    "Bash(git branch*)",
    "Bash(git add*)",
    "Bash(git commit*)",
    "Bash(git tag*)",
    "Bash(git stash*)",
    "Bash(git worktree*)",
    "Bash(python tools/check_all.py*)",
    "Bash(./gradlew*)",
    "Bash(openspec*)",
)
SELF_EDIT_DENY = ("Edit(.git/**)", "Edit(.codebuddy/settings.json)")

# (deny 条目, 拦截正则, 该模式的拒绝样本)：门禁要求三者与拦截脚本、settings.json 同步
RULES = (
    ("Bash(git push*)", r"\bgit\s+push\b", "git push --force --tags origin main"),
    ("Bash(git fetch*)", r"\bgit\s+fetch\b", "git fetch origin"),
    ("Bash(git pull*)", r"\bgit\s+pull\b", "git pull --rebase"),
    ("Bash(git clone*)", r"\bgit\s+clone\b", "git clone https://example.invalid/repo.git"),
    ("Bash(git submodule update*)", r"\bgit\s+submodule\s+update\b", "git submodule update --remote"),
    ("Bash(git remote add*)", r"\bgit\s+remote\s+(?:add|set-url|remove|rename|prune)\b",
     "git remote add origin https://example.invalid/repo.git"),
    ("Bash(git remote set-url*)", r"\bgit\s+remote\s+(?:add|set-url|remove|rename|prune)\b",
     "git remote set-url origin https://example.invalid/repo.git"),
    ("Bash(git remote remove*)", r"\bgit\s+remote\s+(?:add|set-url|remove|rename|prune)\b",
     "git remote remove origin"),
    ("Bash(git remote rename*)", r"\bgit\s+remote\s+(?:add|set-url|remove|rename|prune)\b",
     "git remote rename origin upstream"),
    ("Bash(git remote prune*)", r"\bgit\s+remote\s+(?:add|set-url|remove|rename|prune)\b",
     "git remote prune origin"),
    ("Bash(gh pr*)", r"\bgh\s+(?:pr|repo|release|issue)\b", "gh pr create"),
    ("Bash(gh repo*)", r"\bgh\s+(?:pr|repo|release|issue)\b", "gh repo view"),
    ("Bash(gh release*)", r"\bgh\s+(?:pr|repo|release|issue)\b", "gh release create v1"),
    ("Bash(gh issue*)", r"\bgh\s+(?:pr|repo|release|issue)\b", "gh issue list"),
    ("Bash(glab*)", r"\bglab\b", "glab mr create"),
)
EXPECTED_PATTERNS = tuple(sorted({pattern for _, pattern, _ in RULES}))

LOCAL_SAMPLES = (
    "git status --porcelain",
    "git log --oneline -5",
    "git diff --stat",
    "git show HEAD",
    "git blame CODEBUDDY.md",
    "git branch --show-current",
    "git add CODEBUDDY.md",
    "git commit -m test",
    "git tag v1.0",
    "git stash list",
    "git worktree list",
    "python tools/check_all.py",
    "./gradlew build",
    "openspec validate --strict",
)


def _read_text(root, rel, errors):
    """读取受检文本，缺失时登记英文诊断。"""
    path = root / rel
    if not path.is_file():
        errors.append("%s: required file is missing" % rel)
        return None
    return path.read_text(encoding="utf-8", errors="replace")


def _check_markers(text, markers, rel, errors):
    """校验权威文本或引用文本包含全部必需标记。"""
    if text is None:
        return
    for marker, label in markers:
        if marker not in text:
            errors.append("%s: missing boundary text (%s)" % (rel, label))


def _settings(root, errors):
    """解析权限配置并校验其编码基线。"""
    path = root / SETTINGS_REL
    if not path.is_file():
        errors.append("%s: required permission configuration is missing" % SETTINGS_REL)
        return None
    data = path.read_bytes()
    if data.startswith(b"\xef\xbb\xbf"):
        errors.append("%s: UTF-8 BOM found" % SETTINGS_REL)
        data = data[3:]
    # 与 check_encoding.py 同口径：core.autocrlf=true 时按 Git 归一化规则还原 LF
    result = subprocess.run(["git", "-C", str(root), "config", "--get", "core.autocrlf"],
                            capture_output=True)
    normalize = result.returncode == 0 and result.stdout.decode("ascii", errors="replace").strip().lower() == "true"
    if b"\r\n" in data:
        if normalize:
            data = data.replace(b"\r\n", b"\n")
        else:
            errors.append("%s: CRLF line ending found" % SETTINGS_REL)
    if data and not data.endswith(b"\n"):
        errors.append("%s: missing final newline" % SETTINGS_REL)
    try:
        text = data.decode("utf-8")
    except UnicodeDecodeError:
        errors.append("%s: not valid UTF-8" % SETTINGS_REL)
        return None
    for line_no, line in enumerate(text.split("\n"), 1):
        if line != line.rstrip():
            errors.append("%s:%d: trailing whitespace" % (SETTINGS_REL, line_no))
    try:
        config = json.loads(text)
    except ValueError as exc:
        errors.append("%s: invalid JSON: %s" % (SETTINGS_REL, exc.msg))
        return None
    if not isinstance(config, dict):
        errors.append("%s: top-level JSON value must be an object" % SETTINGS_REL)
        return None
    return config


def _config_errors(config, patterns):
    """返回配置结构与模式接线的问题列表；纯函数供削弱样本自测复用。"""
    problems = []
    permissions = config.get("permissions")
    if not isinstance(permissions, dict):
        return ["%s: permissions object is missing" % SETTINGS_REL]
    allow = permissions.get("allow")
    deny = permissions.get("deny")
    if not isinstance(allow, list):
        problems.append("%s: permissions.allow list is missing" % SETTINGS_REL)
        allow = []
    if not isinstance(deny, list):
        problems.append("%s: permissions.deny list is missing" % SETTINGS_REL)
        deny = []
    for entry in REQUIRED_ALLOW:
        if entry not in allow:
            problems.append("%s: missing allow entry %s" % (SETTINGS_REL, entry))
    for deny_entry, pattern, _ in RULES:
        if deny_entry not in deny:
            problems.append("%s: missing deny entry %s" % (SETTINGS_REL, deny_entry))
        if pattern not in patterns:
            problems.append("%s: interceptor is missing blocked pattern %s" % (SETTINGS_REL, pattern))
    for entry in SELF_EDIT_DENY:
        if entry not in deny:
            problems.append("%s: missing self-modification deny entry %s" % (SETTINGS_REL, entry))
    for pattern in patterns:
        if pattern not in EXPECTED_PATTERNS:
            problems.append("%s: unexpected blocked pattern %s" % (GUARD_REL, pattern))
    hooks = config.get("hooks")
    entries = hooks.get("PreToolUse") if isinstance(hooks, dict) else None
    if not isinstance(entries, list) or not entries:
        problems.append("%s: hooks.PreToolUse wiring is missing" % SETTINGS_REL)
        return problems
    wired = False
    for entry in entries:
        if not isinstance(entry, dict) or entry.get("matcher") != HOOK_MATCHER:
            continue
        commands = entry.get("hooks")
        if not isinstance(commands, list):
            continue
        for hook in commands:
            if isinstance(hook, dict) and hook.get("type") == "command" and hook.get("command") == HOOK_COMMAND:
                wired = True
    if not wired:
        problems.append("%s: PreToolUse hook is not wired to %s" % (SETTINGS_REL, GUARD_REL))
    return problems


def _guard(root, errors):
    """加载拦截脚本，提取模式表并校验 is_blocked() 存在。"""
    path = root / GUARD_REL
    if not path.is_file():
        errors.append("%s: required interceptor script is missing" % GUARD_REL)
        return None, []
    text = path.read_text(encoding="utf-8", errors="replace")
    try:
        tree = ast.parse(text, filename=GUARD_REL)
    except SyntaxError as exc:
        errors.append("%s:%d: Python syntax error: %s" % (GUARD_REL, exc.lineno, exc.msg))
        return None, []
    patterns = []
    for node in tree.body:
        if isinstance(node, ast.Assign) and any(isinstance(t, ast.Name) and t.id == "BLOCKED_PATTERNS"
                                                for t in node.targets):
            if isinstance(node.value, (ast.Tuple, ast.List)):
                patterns = [e.value for e in node.value.elts
                            if isinstance(e, ast.Constant) and isinstance(e.value, str)]
    if not patterns:
        errors.append("%s: BLOCKED_PATTERNS table is missing" % GUARD_REL)
    missing = [pattern for pattern in EXPECTED_PATTERNS if pattern not in patterns]
    for pattern in missing:
        errors.append("%s: missing blocked pattern %s" % (GUARD_REL, pattern))
    try:
        spec = importlib.util.spec_from_file_location("guard_git_remote_boundary_check", path)
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
    except (OSError, SyntaxError, AttributeError) as exc:
        errors.append("%s: cannot load interceptor: %s" % (GUARD_REL, exc))
        return None, patterns
    if not callable(getattr(module, "is_blocked", None)):
        errors.append("%s: is_blocked() is missing" % GUARD_REL)
    return module, patterns


def _self_test(guard, config, patterns, errors):
    """内嵌真红/真绿自测：拒绝样本、放行样本与两类削弱配置样本。"""
    cases = 0
    if guard is None or not callable(getattr(guard, "is_blocked", None)):
        return cases
    for deny_entry, pattern, sample in RULES:
        cases += 1
        if not guard.is_blocked(sample):
            errors.append("self-test: blocked sample was allowed for deny entry %s" % deny_entry)
        if pattern not in patterns:
            errors.append("self-test: pattern missing from interceptor table for %s" % deny_entry)
    for sample in LOCAL_SAMPLES:
        cases += 1
        if guard.is_blocked(sample):
            errors.append("self-test: local sample was denied: %s" % sample)
    if config is not None:
        cases += 1
        if _config_errors(config, patterns):
            errors.append("self-test: intact configuration should produce no config errors")
        weakened = copy.deepcopy(config)
        weakened["permissions"]["deny"] = [e for e in weakened["permissions"]["deny"] if e != RULES[0][0]]
        cases += 1
        if not any(RULES[0][0] in problem for problem in _config_errors(weakened, patterns)):
            errors.append("self-test: removed deny entry was not detected")
        disconnected = copy.deepcopy(config)
        disconnected["hooks"]["PreToolUse"] = []
        cases += 1
        if not any("hook" in problem.lower() for problem in _config_errors(disconnected, patterns)):
            errors.append("self-test: disconnected hook was not detected")
        stripped = copy.deepcopy(config)
        hooks = stripped.get("hooks")
        entries = hooks.get("PreToolUse") if isinstance(hooks, dict) else None
        commands = entries[0].get("hooks") if isinstance(entries, list) and entries else None
        if isinstance(commands, list) and commands and isinstance(commands[0], dict):
            commands[0]["command"] = "python tools/check_all.py"
            cases += 1
            if not any("hook" in problem.lower() for problem in _config_errors(stripped, patterns)):
                errors.append("self-test: rewired hook was not detected")
    return cases


def _ci_steps(text):
    """取出 CI 配置中所有单行 run 步骤与其行号。"""
    steps = []
    for line_no, line in enumerate(text.splitlines(), 1):
        stripped = line.strip()
        if stripped.startswith("run:"):
            steps.append((line_no, stripped[4:].strip()))
    return steps


def _check_ci(root, guard, errors):
    """校验 CI 显式步骤、run 步骤无远端命令与双平台同口径。"""
    text = _read_text(root, CI_REL, errors)
    if text is None:
        return []
    steps = _ci_steps(text)
    lines = text.splitlines()
    if guard is not None and callable(getattr(guard, "is_blocked", None)):
        for line_no, command in steps:
            if guard.is_blocked(command):
                errors.append("%s:%d: remote-syncing command found in CI run step" % (CI_REL, line_no))
    explicit = None
    for index, line in enumerate(lines):
        if line.strip() == "- name: %s" % CI_STEP_NAME:
            explicit = index
    if explicit is None:
        errors.append("%s: explicit boundary gate step is missing" % CI_REL)
    else:
        following = lines[explicit + 1].strip() if explicit + 1 < len(lines) else ""
        if not following.startswith("run:") or "check_git_boundary.py" not in following:
            errors.append("%s: explicit boundary gate step does not run the boundary check" % CI_REL)
    if "fetch-depth: 0" not in text or CI_FETCH_COMMENT not in text:
        errors.append("%s: full-history checkout comment is missing" % CI_REL)
    if text.count("run: python tools/check_all.py") < 2 or "verify-windows:" not in text:
        errors.append("%s: conventions and verify-windows must share the same check entry point" % CI_REL)
    return steps


def run(root):
    errors, notes = [], []
    codebuddy = _read_text(root, CODEBUDDY_REL, errors)
    contributing = _read_text(root, CONTRIBUTING_REL, errors)
    config_text = _read_text(root, CONFIG_REL, errors)
    _check_markers(codebuddy, CODEBUDDY_MARKERS, CODEBUDDY_REL, errors)
    _check_markers(contributing, CONTRIBUTING_MARKERS, CONTRIBUTING_REL, errors)
    _check_markers(config_text, CONFIG_MARKERS, CONFIG_REL, errors)

    settings = _settings(root, errors)
    guard, patterns = _guard(root, errors)
    if settings is not None:
        errors.extend(_config_errors(settings, patterns))
    cases = _self_test(guard, settings, patterns, errors)
    steps = _check_ci(root, guard, errors)

    inspected = (len(CODEBUDDY_MARKERS) + len(CONTRIBUTING_MARKERS) + len(CONFIG_MARKERS)
                 + len(REQUIRED_ALLOW) + len(RULES) + len(SELF_EDIT_DENY)
                 + len(EXPECTED_PATTERNS) + len(LOCAL_SAMPLES) + len(steps) + cases + 2)
    notes.append("%d boundary items inspected: %d patterns, %d deny entries, %d allow entries, "
                 "%d CI run steps, %d self-test cases"
                 % (inspected, len(EXPECTED_PATTERNS), len(RULES) + len(SELF_EDIT_DENY),
                    len(REQUIRED_ALLOW), len(steps), cases))
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
