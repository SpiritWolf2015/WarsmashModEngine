#!/usr/bin/env python3
"""校验 .proto 定义、引用与字段编号基线；当前仓库无 .proto 时显式跳过。

检查 import 的文件存在、字段引用的自定义类型能找到定义，
并对每个 message 的字段编号做 reserved 冲突与已发布基线比对：
复用的编号、改义或删除的已发布字段都会报错，新增字段允许演进。
"""
import json
import re
from pathlib import Path

SCALARS = {
    "double", "float", "int32", "int64", "uint32", "uint64", "sint32", "sint64",
    "fixed32", "fixed64", "sfixed32", "sfixed64", "bool", "string", "bytes",
    "map", "repeated", "optional", "required",
}
DEFINITION = re.compile(r"^\s*(message|enum)\s+(\w+)", re.M)
IMPORT = re.compile(r"^\s*import\s+(?:public\s+|weak\s+)?\"([^\"]+)\"\s*;", re.M)
FIELD = re.compile(
    r"^\s*(?:repeated|optional|required)?\s*([A-Za-z_][\w.]*)\s+(\w+)\s*=\s*(\d+)\s*;", re.M)
MESSAGE_START = re.compile(r"^\s*message\s+(\w+)\s*\{")
RESERVED_RANGE = re.compile(r"^\s*reserved\s+(\d+)\s+to\s+(\d+)\s*;")
RESERVED_LIST = re.compile(r"^\s*reserved\s+([\d,\s]+);")
SKIP_DIRS = {"build", ".git", "node_modules", ".gradle"}
BASELINE = Path(__file__).resolve().parent / "proto_baseline.json"


def _proto_files(root):
    out = []
    for path in root.rglob("*.proto"):
        if not SKIP_DIRS.intersection(path.relative_to(root).parts):
            out.append(path)
    return sorted(out)


def _message_blocks(text):
    """返回 [(message 名, 块内文本)]，按大括号深度配对。"""
    result = []
    name = None
    depth = 0
    lines = []
    for line in text.splitlines():
        start = MESSAGE_START.match(line)
        if start is not None and name is None:
            name = start.group(1)
            depth = 1
            lines = []
            continue
        if name is not None:
            depth += line.count("{") - line.count("}")
            if depth <= 0:
                result.append((name, "\n".join(lines)))
                name = None
                continue
            lines.append(line)
    return result


def _reserved_numbers(block):
    numbers = set()
    for line in block.splitlines():
        span = RESERVED_RANGE.match(line)
        if span is not None:
            numbers.update(range(int(span.group(1)), int(span.group(2)) + 1))
            continue
        listed = RESERVED_LIST.match(line)
        if listed is not None:
            for token in listed.group(1).split(","):
                token = token.strip()
                if token.isdigit():
                    numbers.add(int(token))
    return numbers


def _fields(block):
    return {name: (int(number), type_name) for type_name, name, number in FIELD.findall(block)}


def _collect(files, root):
    """返回 {(相对路径, message 名): (字段表, reserved 编号集合)}。"""
    messages = {}
    for path in files:
        text = path.read_text(encoding="utf-8", errors="replace")
        rel = path.relative_to(root).as_posix()
        for name, block in _message_blocks(text):
            messages[(rel, name)] = (_fields(block), _reserved_numbers(block))
    return messages


def _check_baseline(messages, errors):
    if not BASELINE.exists():
        errors.append("proto baseline missing: tools/checks/proto_baseline.json")
        return 0
    data = json.loads(BASELINE.read_text(encoding="utf-8"))
    checked = 0
    for key, expected_fields in data.items():
        rel, message = key.split("|", 1)
        entry = messages.get((rel, message))
        if entry is None:
            errors.append("%s: message %s from baseline is missing" % (rel, message))
            continue
        fields, reserved = entry
        for field_name, expected in expected_fields.items():
            number, type_name = expected["number"], expected["type"]
            checked += 1
            actual = fields.get(field_name)
            if actual is None:
                if number not in reserved:
                    errors.append("%s: message %s removed field %s (=%d) without reserving its number"
                                  % (rel, message, field_name, number))
                else:
                    errors.append("%s: message %s field %s repurposed or removed"
                                  % (rel, message, field_name))
            elif actual != (number, type_name):
                errors.append("%s: message %s field %s changed from =%d %s to =%d %s"
                              % (rel, message, field_name, number, type_name, actual[0], actual[1]))
    return checked


def _write_baseline(files, root):
    """从当前 .proto 集合生成已发布字段基线，供首次落地或显式更新时使用。"""
    messages = _collect(files, root)
    data = {}
    for (rel, message), (fields, _) in sorted(messages.items()):
        data["%s|%s" % (rel, message)] = {
            name: {"number": number, "type": type_name}
            for name, (number, type_name) in sorted(fields.items())
        }
    BASELINE.write_text(json.dumps(data, indent=2, sort_keys=True) + "\n", encoding="utf-8")


def run(root):
    files = _proto_files(root)
    if not files:
        return [], ["SKIP: no .proto files (reserved for the v0.0.3 Protobuf migration)"]

    errors = []
    definitions = {}
    for path in files:
        text = path.read_text(encoding="utf-8", errors="replace")
        definitions[path] = {name for _, name in DEFINITION.findall(text)}

    known = set()
    for names in definitions.values():
        known.update(names)

    for path in files:
        text = path.read_text(encoding="utf-8", errors="replace")
        rel = path.relative_to(root)
        for imported in IMPORT.findall(text):
            if not (path.parent / imported).exists() and not (root / imported).exists():
                errors.append("%s: imported file not found: %s" % (rel, imported))
        for type_name in FIELD.findall(text):
            base = type_name[0].rsplit(".", 1)[-1]
            if base in SCALARS or base in known:
                continue
            errors.append("%s: field type not defined: %s" % (rel, type_name[0]))

    messages = _collect(files, root)
    for (rel, message), (fields, reserved) in sorted(messages.items()):
        for field_name, (number, _) in fields.items():
            if number in reserved:
                errors.append("%s: message %s field %s uses reserved field number %d"
                              % (rel, message, field_name, number))

    checked = _check_baseline(messages, errors)
    notes = ["%d .proto files, %d message/enum definitions" % (len(files), len(known)),
             "%d published proto fields checked against baseline" % checked]
    return errors, notes


if __name__ == "__main__":
    import sys
    root = Path(__file__).resolve().parents[2]
    if len(sys.argv) > 1 and sys.argv[1] == "--update-baseline":
        _write_baseline(_proto_files(root), root)
        print("proto baseline updated")
        raise SystemExit(0)
    errs, nts = run(root)
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
