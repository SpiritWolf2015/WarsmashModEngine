#!/usr/bin/env python3
"""自检 tools/ 下检查脚本的仓库约定。

轻量静态扫描：中文运行时输出、平台专属脚本后缀、shell=True、字符串命令、
以 python 之名调用解释器（应用 sys.executable），以及缺失中文 docstring。
注释与 docstring 用中文、运行时输出用英文，因此只检查函数体内的字符串常量。
"""
import ast
import re
from pathlib import Path

CHINESE = re.compile(r"[\u4e00-\u9fff]")
BAD_SUFFIXES = {".ps1", ".sh", ".bat", ".cmd"}
SUBPROCESS_CALLS = {"run", "Popen", "call", "check_call", "check_output", "getoutput"}
PYTHON_NAMES = {"python", "python3", "python.exe", "python3.exe", "py", "py.exe"}


def _docstring_constants(tree):
    out = set()
    for node in ast.walk(tree):
        if isinstance(node, (ast.Module, ast.ClassDef, ast.FunctionDef, ast.AsyncFunctionDef)):
            body = getattr(node, "body", [])
            if body and isinstance(body[0], ast.Expr) and isinstance(body[0].value, ast.Constant):
                out.add(id(body[0].value))
    return out


def _subprocess_calls(tree):
    for node in ast.walk(tree):
        if not isinstance(node, ast.Call) or not isinstance(node.func, ast.Attribute):
            continue
        owner = node.func.value
        if isinstance(owner, ast.Name) and owner.id == "subprocess" and node.func.attr in SUBPROCESS_CALLS:
            yield node
        elif isinstance(owner, ast.Name) and owner.id == "os" and node.func.attr in {"system", "popen"}:
            yield node


def _check_file(path, root):
    errors = []
    rel = path.relative_to(root).as_posix()
    text = path.read_text(encoding="utf-8", errors="replace")
    try:
        tree = ast.parse(text, filename=rel)
    except SyntaxError as exc:
        return ["%s:%d: Python syntax error: %s" % (rel, exc.lineno, exc.msg)]

    if not CHINESE.search(ast.get_docstring(tree) or ""):
        errors.append("%s:1: missing Chinese module docstring" % rel)

    docs = _docstring_constants(tree)

    def _visit(node, func_name):
        if isinstance(node, (ast.FunctionDef, ast.AsyncFunctionDef)):
            func_name = node.name
        if (func_name and isinstance(node, ast.Constant) and isinstance(node.value, str)
                and id(node) not in docs and CHINESE.search(node.value)):
            errors.append("%s:%d: Chinese runtime string in %s()" % (rel, node.lineno, func_name))
        for child in ast.iter_child_nodes(node):
            _visit(child, func_name)

    _visit(tree, None)

    for node in ast.walk(tree):
        if isinstance(node, ast.Call):
            for keyword in node.keywords:
                if keyword.arg == "shell" and isinstance(keyword.value, ast.Constant) and keyword.value.value is True:
                    errors.append("%s:%d: shell=True is not allowed" % (rel, node.lineno))

    for node in _subprocess_calls(tree):
        if not node.args:
            continue
        first = node.args[0]
        if isinstance(first, (ast.Constant, ast.JoinedStr)):
            errors.append("%s:%d: command passed as a string; use a list" % (rel, node.lineno))
            continue
        elements = first.elts if isinstance(first, (ast.List, ast.Tuple)) else []
        if elements and isinstance(elements[0], ast.Constant) and isinstance(elements[0].value, str):
            if elements[0].value.lower() in PYTHON_NAMES:
                errors.append("%s:%d: calls python by name instead of sys.executable" % (rel, node.lineno))

    return errors


def run(root):
    errors, notes = [], []
    tools = root / "tools"
    scripts = sorted(path for path in tools.rglob("*.py") if "__pycache__" not in path.parts)
    if not scripts:
        return ["no Python check scripts found under tools/"], []

    for path in scripts:
        errors.extend(_check_file(path, root))
    for path in sorted(tools.rglob("*")):
        if path.is_file() and path.suffix.lower() in BAD_SUFFIXES:
            errors.append("%s: platform-specific script extension is not allowed" % path.relative_to(root).as_posix())

    notes.append("%d Python check scripts inspected" % len(scripts))
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
