#!/usr/bin/env python3
"""拒绝远端同步命令的 PreToolUse 钩子脚本。

从 stdin 读取工具调用钩子 JSON，取出 Bash 命令字符串，与禁止模式表比对；
命中时输出 permissionDecision: deny 及英文拒绝理由，本地命令不输出任何内容。
判定函数 is_blocked() 同时供 tools/checks/check_git_boundary.py 的门禁自测复用。
"""
import json
import re
import sys

# 远端同步命令模式表；新增远端入口时必须同步更新 .codebuddy/settings.json 的 deny 与门禁期望集
BLOCKED_PATTERNS = (
    r"\bgit\s+push\b",
    r"\bgit\s+fetch\b",
    r"\bgit\s+pull\b",
    r"\bgit\s+clone\b",
    r"\bgit\s+submodule\s+update\b",
    r"\bgit\s+remote\s+(?:add|set-url|remove|rename|prune)\b",
    r"\bgh\s+(?:pr|repo|release|issue)\b",
    r"\bglab\b",
)

_COMPILED = tuple(re.compile(pattern, re.IGNORECASE) for pattern in BLOCKED_PATTERNS)
_DENY_REASON = (
    "Remote synchronization is reserved for the human developer; "
    "AI must not run remote-syncing commands, with no exception and no indirect route."
)


def is_blocked(command):
    """判断命令是否属于远端同步命令。"""
    return any(pattern.search(command or "") for pattern in _COMPILED)


def _read_command():
    """从 stdin 的钩子 JSON 中取出待执行的 Bash 命令。"""
    try:
        payload = json.load(sys.stdin)
    except (ValueError, OSError):
        return ""
    tool_input = payload.get("tool_input")
    if not isinstance(tool_input, dict):
        return ""
    command = tool_input.get("command")
    return command if isinstance(command, str) else ""


def main():
    """钩子入口：命中禁止模式时输出 deny 决策，否则静默放行。"""
    if not is_blocked(_read_command()):
        return 0
    output = {
        "hookSpecificOutput": {
            "hookEventName": "PreToolUse",
            "permissionDecision": "deny",
            "permissionDecisionReason": _DENY_REASON,
        }
    }
    print(json.dumps(output, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    sys.exit(main())
