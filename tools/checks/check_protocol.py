#!/usr/bin/env python3
"""校验网络协议文档与 Java 常量定义一致。

解析 docs/reference/network-protocol.md 的两个消息表，
与 ClientToServerProtocol / ServerToClientProtocol 中的常量值逐项比对。
SECTIONS 的第一项是文档小节的中文标题，第三项是用于英文诊断的标签。
"""
import re
from pathlib import Path

CONST = re.compile(r"public\s+static\s+final\s+int\s+(\w+)\s*=\s*(\d+)\s*;")
ROW = re.compile(r"^\|\s*(\d+)\s*\|\s*`(\w+)`\s*\|", re.M)

SECTIONS = (
    ("客户端 → 服务器", "shared/src/com/etheller/warsmash/networking/ClientToServerProtocol.java", "client-to-server"),
    ("服务器 → 客户端", "shared/src/com/etheller/warsmash/networking/ServerToClientProtocol.java", "server-to-client"),
)


def _java_constants(root, rel):
    path = root / rel
    if not path.exists():
        return None
    return {name: int(value) for name, value in CONST.findall(path.read_text(encoding="utf-8", errors="replace"))}


def _doc_rows(text, title):
    start = text.find("## " + title)
    if start < 0:
        return None
    end = text.find("\n## ", start + 3)
    block = text[start:end if end >= 0 else len(text)]
    return {name: int(value) for value, name in ROW.findall(block)}


def run(root):
    errors, notes = [], []
    doc = root / "docs/reference/network-protocol.md"
    if not doc.exists():
        return ["protocol document missing: docs/reference/network-protocol.md"], []
    text = doc.read_text(encoding="utf-8", errors="replace")

    checked = 0
    for title, rel, label in SECTIONS:
        constants = _java_constants(root, rel)
        rows = _doc_rows(text, title)
        if constants is None:
            errors.append("protocol constants file missing: %s" % rel)
            continue
        if rows is None:
            errors.append("protocol document missing section: %s" % label)
            continue
        for name, value in rows.items():
            checked += 1
            if name not in constants:
                errors.append("%s: doc constant `%s` not found in %s" % (label, name, Path(rel).name))
            elif constants[name] != value:
                errors.append("%s: `%s` doc value %d differs from code value %d" % (label, name, value, constants[name]))
        for name in constants:
            if name not in rows:
                errors.append("%s: code constant `%s` missing from the doc table" % (label, name))

    notes.append("%d doc/code protocol constant entries" % checked)
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
