#!/usr/bin/env python3
"""全量校验手写源码的注释语言：自然语言注释用简体中文、运行时输出用英文。

扫描 java_source_common.java_source_files 的手写 Java 源码、tools 下 Python 脚本
与 shared/proto 下的 .proto 文件；生成源码、前 30 行的版权与许可声明注释、
Javadoc 标签行、纯符号行和注释掉的代码行豁免。
"""
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from java_source_common import java_source_files  # noqa: E402

CHINESE = re.compile(r"[\u4e00-\u9fff]")
COPYRIGHT = re.compile(
    r"copyright|license|licensed|agpl|gpl|apache|mit\b|redistribution|warranty|all rights reserved", re.I)
WORDS = re.compile(r"[A-Za-z]{2,}")
SYMBOLS = re.compile(r"^[^A-Za-z0-9]+$")
CODE_LIKE = re.compile(r"[;{}()]|\b\w+\s*\(")
JAVADOC_TAG = re.compile(r"^@[A-Za-z]+")
HEADER_LINES = 30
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


def _natural_english(text):
    """判断注释行是否为需要改成中文的自然语言英文。"""
    stripped = " ".join(text.split()).lstrip("* ").strip()
    if not stripped or CHINESE.search(stripped):
        return False
    if JAVADOC_TAG.match(stripped):
        return False
    if SYMBOLS.match(stripped) or CODE_LIKE.search(stripped):
        return False
    if " " not in stripped or re.match(r"^[A-Z0-9_$]+$", stripped):
        return False
    return len(WORDS.findall(stripped)) >= 2


def _check_text(text, rel):
    errors = []
    for line_no, comment in _comments(text):
        if line_no <= HEADER_LINES and COPYRIGHT.search(comment):
            continue
        if _natural_english(comment):
            errors.append("%s:%d: English-only comment; use Simplified Chinese" % (rel, line_no))
    return errors


def _managed_files(root):
    result = [path for _, path in java_source_files(root)]
    for path in sorted((root / "tools").rglob("*.py")):
        if not SKIP_PARTS.intersection(path.relative_to(root).parts):
            result.append(path)
    for path in sorted((root / "shared" / "proto").rglob("*.proto")):
        result.append(path)
    return result


def _self_test():
    """用构造样本验证判定逻辑，不依赖磁盘文件。"""
    han = chr(0x4e00)
    cases = (
        ("// plain English comment here\nclass A {}", "x/A.java", 1),
        ("// " + han + " comment\nclass A {}", "x/A.java", 0),
        ("/* " + han + " block */\nclass A {}", "x/A.java", 0),
        ("// Copyright 2010 Some Author\n// Licensed under Apache 2.0\nclass A {}", "x/A.java", 0),
        ("// @param width the viewport width\nclass A {}", "x/A.java", 0),
        ("// ========================================\nclass A {}", "x/A.java", 0),
        ("// Gdx.gl30.glBindVertexArray(this.VAO);\nclass A {}", "x/A.java", 0),
        ("String s = \"// plain English comment here\";\nclass A {}", "x/A.java", 0),
        ("// mapping\nclass A {}", "x/A.java", 0),
    )
    errors = []
    for text, rel, expected in cases:
        actual = len(_check_text(text, rel))
        if actual != expected:
            errors.append("self-test failed: %s expected %d error(s), got %d" % (rel, expected, actual))
    return errors


def run(root):
    errors = _self_test()
    files = _managed_files(root)
    if not files:
        return errors, ["SKIP: no handwritten source files"]
    for path in files:
        rel = path.relative_to(root).as_posix()
        errors.extend(_check_text(path.read_text(encoding="utf-8", errors="replace"), rel))
    notes = ["%d handwritten source files inspected" % len(files)]
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
