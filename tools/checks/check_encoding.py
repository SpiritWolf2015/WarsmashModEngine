#!/usr/bin/env python3
"""校验入库文本文件的编码基线。

用 git ls-files 取受版本控制的文件，按白名单与排除清单筛出受管文本文件，
检查 UTF-8 无 BOM、LF 行尾、末尾换行与行尾空格。
Windows 上 core.autocrlf=true 会把签出文件转成 CRLF，此时按 Git 的归一化
规则先还原成 LF；检查语义始终针对提交的字节，因此双平台结果一致。
"""
import subprocess
from pathlib import Path

INCLUDED_PREFIXES = ("tools/", "docs/", "openspec/", ".github/workflows/", "shared/proto/")
INCLUDED_FILES = {"CODEBUDDY.md"}
BINARY_SUFFIXES = {
    ".jar", ".pyc", ".class", ".png", ".jpg", ".jpeg", ".gif", ".ico", ".bmp",
    ".blp", ".dds", ".tga", ".mdx", ".w3x", ".pdf", ".zip", ".mp3", ".wav",
    ".flac", ".ogg",
}
SKIP_PARTS = {"__pycache__", "build", "node_modules", ".gradle", ".git"}


def _git(root, *args):
    return subprocess.run(["git", "-C", str(root)] + list(args), capture_output=True)


def _tracked(root):
    result = _git(root, "ls-files", "-z")
    if result.returncode != 0:
        return None
    return [rel for rel in result.stdout.decode("utf-8", errors="replace").split("\0") if rel]


def _autocrlf(root):
    result = _git(root, "config", "--get", "core.autocrlf")
    return result.returncode == 0 and result.stdout.decode("ascii", errors="replace").strip().lower() == "true"


def _included(rel):
    parts = Path(rel).parts
    if any(part in SKIP_PARTS for part in parts):
        return False
    if Path(rel).suffix.lower() in BINARY_SUFFIXES:
        return False
    return rel in INCLUDED_FILES or rel.startswith(INCLUDED_PREFIXES)


def run(root):
    files = _tracked(root)
    if files is None:
        return ["git ls-files failed; is this a git repository?"], []
    selected = [rel for rel in files if _included(rel)]
    if not selected:
        return ["no tracked text files selected by the encoding whitelist"], []

    errors, notes = [], []
    normalize = _autocrlf(root)
    for rel in selected:
        path = root / rel
        if not path.exists():
            errors.append("%s: tracked file missing from working tree" % rel)
            continue
        data = path.read_bytes()
        if data.startswith(b"\xef\xbb\xbf"):
            errors.append("%s: UTF-8 BOM found" % rel)
            data = data[3:]
        if b"\r\n" in data:
            if normalize:
                data = data.replace(b"\r\n", b"\n")
            else:
                errors.append("%s: CRLF line ending found" % rel)
        if data and not data.endswith(b"\n"):
            errors.append("%s: missing final newline" % rel)
        try:
            text = data.decode("utf-8")
        except UnicodeDecodeError:
            errors.append("%s: not valid UTF-8" % rel)
            continue
        for line_no, line in enumerate(text.split("\n"), 1):
            if line != line.rstrip():
                errors.append("%s:%d: trailing whitespace" % (rel, line_no))

    notes.append("%d tracked text files inspected, %d excluded" % (len(selected), len(files) - len(selected)))
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
