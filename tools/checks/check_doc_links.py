#!/usr/bin/env python3
"""校验 docs/ 下 Markdown 文档的相对链接是否存在。"""
import re
from pathlib import Path

LINK = re.compile(r"!?\[[^\]]*\]\(([^)]+)\)")


def run(root):
    errors, notes = [], []
    docs = sorted((root / "docs").rglob("*.md"))
    if not docs:
        return ["No Markdown documents found under docs/"], []

    checked = 0
    for doc in docs:
        for line_no, line in enumerate(doc.read_text(encoding="utf-8", errors="replace").splitlines(), 1):
            for match in LINK.finditer(line):
                target = match.group(1).strip()
                if target.startswith(("http://", "https://", "mailto:", "#", "<")):
                    continue
                if " " in target and target.endswith('"'):
                    target = target.split('"', 1)[0]
                path_part = target.split("#", 1)[0]
                if not path_part:
                    continue
                resolved = (doc.parent / path_part).resolve()
                checked += 1
                if not resolved.exists():
                    errors.append("%s:%d: broken link %s" % (doc.relative_to(root), line_no, path_part))

    notes.append("%d documents, %d relative links" % (len(docs), checked))
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
