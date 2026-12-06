#!/usr/bin/env python3
"""校验网络协议文档与 .proto 定义一致。

解析 docs/reference/network-protocol.md 的四个消息表，
与 game_protocol.proto / lobby_protocol.proto 的 envelope oneof 字段编号逐项比对。
SECTIONS 的第一项是文档小节的中文标题，第四项是用于英文诊断的标签。
"""
import re
from pathlib import Path

ROW = re.compile(r"^\|\s*(\d+)\s*\|\s*`(\w+)`\s*\|", re.M)
FIELD = re.compile(r"^\s*[\w.]+\s+(\w+)\s*=\s*(\d+)\s*;", re.M)
MESSAGE_START = re.compile(r"^\s*message\s+(\w+)\s*\{")
HANDSHAKE_FIELD = "protocol_version"

SECTIONS = (
    ("客户端 → 服务器", "shared/proto/game_protocol.proto", "ClientToServerEnvelope", "game-client-to-server"),
    ("服务器 → 客户端", "shared/proto/game_protocol.proto", "ServerToClientEnvelope", "game-server-to-client"),
    ("大厅客户端 → 服务器", "shared/proto/lobby_protocol.proto", "LobbyClientToServerEnvelope", "lobby-client-to-server"),
    ("大厅服务器 → 客户端", "shared/proto/lobby_protocol.proto", "LobbyServerToClientEnvelope", "lobby-server-to-client"),
)


def _message_block(text, name):
    """返回指定 message 的块内文本，按大括号深度配对。"""
    depth = 0
    lines = []
    found = False
    for line in text.splitlines():
        start = MESSAGE_START.match(line)
        if start is not None and not found:
            if start.group(1) != name:
                continue
            found = True
            depth = 1
            continue
        if found:
            depth += line.count("{") - line.count("}")
            if depth <= 0:
                break
            lines.append(line)
    return "\n".join(lines) if found else None


def _proto_envelope(root, rel, envelope):
    path = root / rel
    if not path.exists():
        return None
    block = _message_block(path.read_text(encoding="utf-8", errors="replace"), envelope)
    if block is None:
        return None
    return {name: int(number) for name, number in FIELD.findall(block) if name != HANDSHAKE_FIELD}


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
    for title, rel, envelope, label in SECTIONS:
        constants = _proto_envelope(root, rel, envelope)
        rows = _doc_rows(text, title)
        if constants is None:
            errors.append("protocol envelope missing: %s in %s" % (envelope, rel))
            continue
        if rows is None:
            errors.append("protocol document missing section: %s" % label)
            continue
        for name, value in rows.items():
            checked += 1
            if name not in constants:
                errors.append("%s: doc message `%s` not found in %s" % (label, name, envelope))
            elif constants[name] != value:
                errors.append("%s: `%s` doc value %d differs from proto value %d"
                              % (label, name, value, constants[name]))
        for name in constants:
            if name not in rows:
                errors.append("%s: proto message `%s` missing from the doc table" % (label, name))

    notes.append("%d doc/proto protocol entries" % checked)
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
