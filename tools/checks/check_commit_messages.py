#!/usr/bin/env python3
"""按增量校验提交信息描述含中文。

只检查 <base>..HEAD 范围内的提交；本地没有 base 时显式 SKIP，
CI 通过 --base 提供 origin/main 并配合 fetch-depth: 0 做硬门禁。
base 也可由环境变量 CHECK_COMMIT_BASE 提供，供统一入口复用。
"""
import argparse
import os
import re
import subprocess
from pathlib import Path

CHINESE = re.compile(r"[\u4e00-\u9fff]")
BASE_ENV = "CHECK_COMMIT_BASE"


def _git(root, *args):
    return subprocess.run(["git", "-C", str(root)] + list(args), capture_output=True, text=True)


def _commits(root, base):
    result = _git(root, "log", "%s..HEAD" % base, "--format=%h %s")
    if result.returncode != 0:
        return None
    return [line for line in result.stdout.splitlines() if line.strip()]


def run(root, base=None):
    base = base or os.environ.get(BASE_ENV)
    if not base:
        return [], ["SKIP: no commit base supplied (use --base or %s)" % BASE_ENV]

    commits = _commits(root, base)
    if commits is None:
        return ["git log failed for base %s" % base], []

    errors = []
    for line in commits:
        sha, _, subject = line.partition(" ")
        if not CHINESE.search(subject):
            errors.append("%s: commit subject has no Chinese description: %s" % (sha, subject))
    notes = ["%d commits newer than %s inspected" % (len(commits), base)]
    return errors, notes


def main(argv=None):
    parser = argparse.ArgumentParser(description="Check commit messages after a base commit.")
    parser.add_argument("--base", help="base commit; commits after it are inspected")
    parser.add_argument("--root", default=str(Path(__file__).resolve().parents[2]), help="repository root")
    args = parser.parse_args(argv)
    errors, notes = run(Path(args.root).resolve(), args.base)
    for line in notes:
        print(line)
    for line in errors:
        print("ERROR: " + line)
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
