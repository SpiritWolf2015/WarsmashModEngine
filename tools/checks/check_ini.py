#!/usr/bin/env python3
"""校验 core/assets/*.ini 的 [DataSources] 段。

检查 Count 与 TypeNN/PathNN 配对、类型合法、路径使用正斜杠、
CASC 的 Prefixes 存在，以及每个配置都包含必需的 resources 文件夹。
"""
from pathlib import Path

VALID_TYPES = {"MPQ", "CASC", "Folder"}
RESOURCES = {"../../resources", "..\\..\\resources"}


def _fields(text):
    out = {}
    for line in text.splitlines():
        line = line.strip()
        if not line or line.startswith(("//", ";", "[")):
            continue
        if "=" in line:
            key, value = line.split("=", 1)
            out[key.strip()] = value.strip().strip('"')
    return out


def _index(i):
    return "%02d" % i if i < 10 else str(i)


def run(root):
    errors, notes = [], []
    ini_files = sorted((root / "core" / "assets").glob("*.ini"))
    if not ini_files:
        return ["No core/assets/*.ini files found"], []

    path_count = 0
    for ini in ini_files:
        fields = _fields(ini.read_text(encoding="utf-8", errors="replace"))
        count = fields.get("Count")
        if count is None or not count.isdigit():
            errors.append("%s: [DataSources] missing or invalid Count" % ini.name)
            continue
        for i in range(int(count)):
            key = _index(i)
            kind, path = fields.get("Type" + key), fields.get("Path" + key)
            if kind is None or path is None:
                errors.append("%s: missing Type%s / Path%s" % (ini.name, key, key))
                continue
            if kind not in VALID_TYPES:
                errors.append("%s: Type%s has invalid type %r" % (ini.name, key, kind))
            if "\\" in path:
                errors.append("%s: Path%s must use forward slashes '/': %s" % (ini.name, key, path))
            path_count += 1
        for key, value in fields.items():
            if key.startswith("Type") and value == "CASC":
                suffix = key[4:]
                if "Prefixes" + suffix not in fields:
                    errors.append("%s: CASC Type%s missing Prefixes%s" % (ini.name, suffix, suffix))
        if not RESOURCES.intersection(fields.values()):
            errors.append("%s: missing required resources folder data source" % ini.name)

    notes.append("%d ini files, %d Path entries" % (len(ini_files), path_count))
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
