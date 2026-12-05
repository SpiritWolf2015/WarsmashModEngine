#!/usr/bin/env python3
"""用 OpenSpec CLI 严格校验 change 与 spec 制品。

用 shutil.which() 解析可执行路径后以 subprocess 列表形式调用，
避免 Windows 上 .CMD 入口无法被 CreateProcess 直接找到的问题；
CLI 不可用或不在 PATH 时显式 SKIP，不误判为通过。
"""
import json
import shutil
import subprocess
from pathlib import Path


def _call(argv, root):
    return subprocess.run(argv, cwd=str(root), capture_output=True, text=True)


def run(root):
    exe = shutil.which("openspec")
    if not exe:
        return [], ["SKIP: openspec CLI not found in PATH"]

    version = _call([exe, "--version"], root).stdout.strip() or "unknown"
    result = _call([exe, "validate", "--all", "--strict", "--no-interactive", "--json"], root)
    errors = []
    try:
        report = json.loads(result.stdout)
    except (ValueError, TypeError):
        report = None

    if report is None:
        if result.returncode != 0:
            detail = result.stderr.strip() or result.stdout.strip() or "no diagnostics"
            errors.append("openspec validate --strict failed: %s" % detail)
        return errors, ["OpenSpec CLI %s, no JSON report" % version]

    items = report.get("items", [])
    for item in items:
        if item.get("valid"):
            continue
        issues = item.get("issues") or ["strict validation failed"]
        for issue in issues:
            if isinstance(issue, dict):
                location = issue.get("path", "?")
                if issue.get("line"):
                    location = "%s:%s" % (location, issue["line"])
                detail = "%s: %s" % (location, issue.get("message", "strict validation failed"))
            else:
                detail = str(issue)
            errors.append("%s (%s): %s" % (item.get("id", "?"), item.get("type", "?"), detail))
    if result.returncode != 0 and not errors:
        errors.append("openspec validate --strict exited with %d" % result.returncode)

    notes = ["OpenSpec CLI %s, %d items validated" % (version, len(items))]
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
