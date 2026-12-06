#!/usr/bin/env python3
"""校验受管新增源码的注释语言：注释用简体中文、运行时输出用英文。

受管清单以白名单前缀方式落地，避免存量转写源码的英文注释误报；
提取注释前先把字符串与字符字面量替换为空格，避免把日志文本当作注释。
"""
import re
from pathlib import Path

CHINESE = re.compile(r"[\u4e00-\u9fff]")
PROTO_DIR = "shared/proto/"
MANAGED_PREFIXES = (
    "shared/src/com/etheller/warsmash/networking/codec/",
    "shared/src/com/etheller/warsmash/networking/transport/",
    "shared/test/",
    "server/test/",
    "server/src/com/etheller/warsmash/networking/uberserver/LobbyServerBootstrap.java",
    "server/src/com/etheller/warsmash/networking/uberserver/LobbyServerPipeline.java",
    "core/src/com/etheller/warsmash/networking/uberserver/LobbyClientBootstrap.java",
)
SKIP_PARTS = {"build", "__pycache__", ".git", ".gradle"}


def _comments(text):
    """返回 [(起始行号, 注释文本)]，跳过字符串与字符字面量。"""
    out = []
    index = 0
    size = len(text)
    state = "code"
    quote = ""
    buf = []
    start_line = 1
    line = 1
    while index < size:
        ch = text[index]
        nxt = text[index + 1] if index + 1 < size else ""
        if state == "code":
            if ch == "/" and nxt == "/":
                state = "line"
                buf = []
                start_line = line
                index += 2
                continue
            if ch == "/" and nxt == "*":
                state = "block"
                buf = []
                start_line = line
                index += 2
                continue
            if ch == '"' or ch == "'":
                state = "literal"
                quote = ch
                index += 1
                continue
            if ch == "\n":
                line += 1
            index += 1
            continue
        if state == "line":
            if ch == "\n":
                out.append((start_line, "".join(buf)))
                state = "code"
                line += 1
                index += 1
                continue
            buf.append(ch)
            index += 1
            continue
        if state == "block":
            if ch == "*" and nxt == "/":
                out.append((start_line, "".join(buf)))
                state = "code"
                index += 2
                continue
            buf.append(ch)
            if ch == "\n":
                line += 1
            index += 1
            continue
        if ch == "\\":
            index += 2
            continue
        if ch == quote:
            state = "code"
            index += 1
            continue
        if ch == "\n":
            line += 1
        index += 1
    if state in ("line", "block"):
        out.append((start_line, "".join(buf)))
    return out


def _check_text(text, rel, require_chinese_comment):
    errors = []
    has_chinese = False
    for line_no, comment in _comments(text):
        stripped = comment.strip()
        if not stripped or stripped.startswith("!"):
            continue
        if CHINESE.search(stripped):
            has_chinese = True
        else:
            errors.append("%s:%d: English-only comment; use Simplified Chinese" % (rel, line_no))
    if require_chinese_comment and not has_chinese:
        errors.append("%s: missing Simplified Chinese comment in managed source" % rel)
    return errors


def _managed_files(root):
    result = []
    for path in sorted((root / PROTO_DIR).rglob("*.proto")):
        result.append((path, False))
    for path in sorted(root.rglob("*.java")):
        rel = path.relative_to(root).as_posix()
        if SKIP_PARTS.intersection(path.relative_to(root).parts):
            continue
        if any(rel.startswith(prefix) for prefix in MANAGED_PREFIXES):
            result.append((path, True))
    return result


def _self_test():
    """用构造样本验证判定逻辑，不依赖磁盘文件。"""
    han = chr(0x4e00)
    cases = (
        ("// plain English comment\nclass A {}", "x/A.java", True, 2),
        ("// " + han + " comment\nclass A {}", "x/A.java", True, 0),
        ("/* " + han + " block */\nclass A {}", "x/A.java", True, 0),
        ("String s = \"// plain English\";\nclass A {}", "x/A.java", False, 0),
        ("String s = \"// " + han + "\";\n// " + han + "\nclass A {}", "x/A.java", True, 0),
    )
    errors = []
    for text, rel, require, expected in cases:
        actual = len(_check_text(text, rel, require))
        if actual != expected:
            errors.append("self-test failed: %s expected %d error(s), got %d" % (rel, expected, actual))
    return errors


def run(root):
    errors = _self_test()
    files = _managed_files(root)
    if not files:
        return errors, ["SKIP: no managed source files"]
    for path, require in files:
        rel = path.relative_to(root).as_posix()
        errors.extend(_check_text(path.read_text(encoding="utf-8", errors="replace"), rel, require))
    notes = ["%d managed source files inspected" % len(files)]
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
