#!/usr/bin/env python3
"""校验 .proto 定义与引用一致；当前仓库无 .proto 时显式跳过。

为 v0.0.3 的 Protobuf 迁移预留：检查 import 的文件存在，
以及字段引用的自定义类型能在同文件或被 import 的文件中找到定义。
"""
import re
from pathlib import Path

SCALARS = {
    "double", "float", "int32", "int64", "uint32", "uint64", "sint32", "sint64",
    "fixed32", "fixed64", "sfixed32", "sfixed64", "bool", "string", "bytes",
    "map", "repeated", "optional", "required",
}
DEFINITION = re.compile(r"^\s*(message|enum)\s+(\w+)", re.M)
IMPORT = re.compile(r"^\s*import\s+(?:public\s+|weak\s+)?\"([^\"]+)\"\s*;", re.M)
FIELD = re.compile(r"^\s*(?:repeated|optional|required)?\s*([A-Za-z_][\w.]*)\s+\w+\s*=\s*\d+\s*;", re.M)
SKIP_DIRS = {"build", ".git", "node_modules", ".gradle"}


def _proto_files(root):
    out = []
    for path in root.rglob("*.proto"):
        if not SKIP_DIRS.intersection(path.relative_to(root).parts):
            out.append(path)
    return sorted(out)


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
            base = type_name.rsplit(".", 1)[-1]
            if base in SCALARS or base in known:
                continue
            errors.append("%s: field type not defined: %s" % (rel, type_name))

    return errors, ["%d .proto files, %d message/enum definitions" % (len(files), len(known))]


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
