#!/usr/bin/env python3
"""增量校验手写 Java 源码的可枚举格式规则。

按 java-source-format 规格对相对基线有变更的手写 Java 文件做 ratchet 检查：
基线由 --base、CHECK_JAVA_FORMAT_BASE 或默认的 origin/main 提供，经 git
merge-base 解析后用 git diff --name-only 取变更 Java 文件，再与
java_source_common.java_source_files() 的手写源码范围取交集。
注释与字面量内容由 clean_java() 词法清理后再参与缩进等判定；诊断与 notes
一律英文并带文件名、行号与规则标识，注释与 docstring 用中文。
基线不可解析或无变更 Java 文件时返回 SKIP: 且不阻断。
"""
import argparse
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from java_source_common import (  # noqa: E402
    GENERATED_FILES, clean_java, is_generated, java_source_files,
)

BASE_ENV = "CHECK_JAVA_FORMAT_BASE"
DEFAULT_BASE = "origin/main"
MAX_LINE_LENGTH = 120

INDENT = "FMT_INDENT"
TRAILING = "FMT_TRAILING"
FINAL_NEWLINE = "FMT_FINAL_NEWLINE"
BLANK_LINES = "FMT_BLANK_LINES"
LINE_LENGTH = "FMT_LINE_LENGTH"
WILDCARD_IMPORT = "FMT_WILDCARD_IMPORT"
UNUSED_IMPORT = "FMT_UNUSED_IMPORT"
IMPORT_ORDER = "FMT_IMPORT_ORDER"
NAMING = "FMT_NAMING"
BRACES = "FMT_BRACES"
COMMENT_GAP = "FMT_COMMENT_GAP"

IMPORT = re.compile(r"^\s*import\s+(static\s+)?([\w.]+?)(\.\*)?\s*;")
PACKAGE = re.compile(r"^\s*package\s+([\w.]+)\s*;")
TYPE_DECL = re.compile(r"(?<![\w$])(?:class|interface|enum|@interface)\s+(\w+)")
METHOD_DECL = re.compile(r"\b([A-Za-z_$][\w$<>\[\],.?]*)\s+([A-Za-z_$][\w$]*)\s*\(")
CONST_DECL = re.compile(
    r"\b(?:static\s+final|final\s+static)\s+[\w.<>\[\],?\s]+?\s+([A-Za-z_$][\w$]*)\s*[=;]")
JAVADOC_REF = re.compile(r"\{@link\s+(?:[\w.]+\.)?(\w+)|@see\s+(?:[\w.]+\.)?(\w+)")
CONTROL = re.compile(r"\b(if|for|while)\s*\(")
EXEMPT_PACKAGE_IMPORT = re.compile(r"^\s*(package|import)\s")
EXEMPT_URL = re.compile(r"(?:https?|ftp)://")
EXEMPT_LONG_STRING = re.compile(r"[\"'][^\"']{40,}[\"']")
EXEMPT_LONG_TOKEN = re.compile(r"[A-Za-z0-9_/+&=.:?-]{40,}")
PASCAL_CASE = re.compile(r"^[A-Z][A-Za-z0-9]*$")
# 既有机械拆分产物的类型名形态，命名判定的窄豁免；不放宽 PASCAL_CASE 本身
MECHANICAL_SPLIT_TYPE = re.compile(r"^(?:JassNative\d+_[A-Z][A-Za-z0-9]*|Jass2Anon\d+)$")
UPPER_SNAKE_CASE = re.compile(r"^[A-Z][A-Z0-9_]*$")
KEYWORDS = {
    "if", "for", "while", "switch", "catch", "return", "new", "do", "try",
    "synchronized", "super", "this", "else", "throw", "assert",
}


def _git(root, *args):
    """以列表形式调用 git 并返回完成结果；调用方负责检查返回码。"""
    return subprocess.run(["git", "-C", str(root)] + list(args), capture_output=True)


def _output(result):
    """按 UTF-8 解码 git 输出，与编码基线的跨平台口径一致。"""
    return result.stdout.decode("utf-8", errors="replace")


def _base_revision(root, base):
    """把基线解析为与 HEAD 的共同祖先；git 缺失或基线不可解析时返回 None。"""
    if shutil.which("git") is None:
        return None
    result = _git(root, "merge-base", base, "HEAD")
    if result.returncode != 0:
        return None
    lines = _output(result).splitlines()
    return lines[0].strip() if lines else None


def _changed_java(root, mergebase):
    """返回相对基线有变更的 Java 文件相对路径集合与可能的错误信息。

    不带第二个 revision 的 git diff 同时覆盖已提交差异与工作区未提交改动，
    便于本地注入缺陷验证；未跟踪的新 Java 文件也纳入，避免绕过门禁。
    """
    result = _git(root, "diff", "--name-only", mergebase, "--", "*.java")
    if result.returncode != 0:
        return set(), "git diff failed for base %s" % mergebase
    names = {line.strip() for line in _output(result).splitlines() if line.strip().endswith(".java")}
    untracked = _git(root, "ls-files", "--others", "--exclude-standard", "--", "*.java")
    if untracked.returncode == 0:
        names.update(line.strip() for line in _output(untracked).splitlines()
                     if line.strip().endswith(".java"))
    return names, None


def _skip_note(reason):
    """构造 SKIP 前缀的英文 note，供统一入口判定为 [SKIP]。"""
    return "SKIP: " + reason


def _normalize(text):
    """把 CRLF 归一化为 LF，保证双平台判定一致。"""
    return text.replace("\r\n", "\n")


def _lines(text):
    """按行切分并去掉末尾换行产生的空哨兵元素。"""
    lines = text.split("\n")
    if lines and lines[-1] == "":
        lines.pop()
    return lines


def _indent_issues(ctx):
    """TAB 缩进基线：词法清理后的非空行，其缩进前缀不得含空格。"""
    issues = []
    for line_no, line in enumerate(ctx["cleaned_lines"], 1):
        if not line.strip():
            # 注释与字面量内容已被替换为等长空格，不参与缩进判定。
            continue
        prefix = re.match(r"[ \t]*", line).group(0)
        if " " in prefix:
            issues.append((line_no, "space indentation; use TAB characters"))
    return issues


def _trailing_issues(ctx):
    """行尾不得残留空格或制表符。"""
    return [(line_no, "trailing whitespace") for line_no, line in enumerate(ctx["lines"], 1)
            if line != line.rstrip()]


def _final_newline_issues(ctx):
    """文件须以恰好一个换行结尾。"""
    text = ctx["text"]
    line_no = max(1, len(ctx["lines"]))
    if text.endswith("\n\n"):
        return [(line_no, "more than one final newline")]
    if text and not text.endswith("\n"):
        return [(line_no, "missing final newline")]
    return []


def _blank_lines_issues(ctx):
    """连续空行不得超过两行，只报首个违规行。"""
    issues = []
    run = 0
    for line_no, line in enumerate(ctx["lines"], 1):
        if line.strip():
            run = 0
            continue
        run += 1
        if run == 3:
            issues.append((line_no, "more than two consecutive blank lines"))
    return issues


def _line_exempt(line):
    """120 行宽的例外：package/import、URL、不可折行长字符串与长常量 token。"""
    return bool(EXEMPT_PACKAGE_IMPORT.match(line) or EXEMPT_URL.search(line)
                or EXEMPT_LONG_STRING.search(line) or EXEMPT_LONG_TOKEN.search(line))


def _line_length_issues(ctx):
    """超长行判定，例外行不报。"""
    issues = []
    for line_no, line in enumerate(ctx["lines"], 1):
        if len(line) > MAX_LINE_LENGTH and not _line_exempt(line):
            issues.append((line_no, "line exceeds %d characters (%d)" % (MAX_LINE_LENGTH, len(line))))
    return issues


def _parse_imports(lines):
    """解析 import 行，返回 [(行号, 是否 static, 全名, 是否通配符)]。"""
    out = []
    for line_no, line in enumerate(lines, 1):
        match = IMPORT.match(line)
        if match:
            out.append((line_no, bool(match.group(1)), match.group(2), bool(match.group(3))))
    return out


def _wildcard_import_issues(ctx):
    """禁止通配符导入。"""
    return [(line_no, "wildcard import is not allowed: %s.*" % name)
            for line_no, _, name, wildcard in ctx["imports"] if wildcard]


def _unused_import_issues(ctx):
    """用词法清理后的正文与 Javadoc 引用判定 import 是否被使用。"""
    body = "\n".join(line for line_no, line in enumerate(ctx["cleaned_lines"], 1)
                     if not IMPORT.match(ctx["lines"][line_no - 1])
                     and not PACKAGE.match(ctx["lines"][line_no - 1]))
    refs = {match.group(1) or match.group(2) for match in JAVADOC_REF.finditer(ctx["text"])}
    issues = []
    for line_no, _, name, wildcard in ctx["imports"]:
        if wildcard:
            continue
        simple = name.rsplit(".", 1)[-1]
        if not re.search(r"\b%s\b" % re.escape(simple), body) and simple not in refs:
            issues.append((line_no, "unused import %s" % name))
    return issues


def _import_group(static, name):
    """分组顺序：static 组、java./javax. 组、其它组。"""
    if static:
        return 0
    if name.startswith(("java.", "javax.")):
        return 1
    return 2


def _import_order_issues(ctx):
    """组内按字典序升序、组号不得回退、组间留一个空行。"""
    issues = []
    previous = None
    for line_no, static, name, _ in ctx["imports"]:
        group = _import_group(static, name)
        if previous:
            prev_line, prev_group, prev_name = previous
            if group < prev_group:
                issues.append((line_no, "import group out of order: %s follows group %d" % (name, prev_group)))
            elif group == prev_group and name < prev_name:
                issues.append((line_no,
                               "imports are not in lexicographic order: '%s' follows '%s'" % (name, prev_name)))
            if group != prev_group and line_no - prev_line == 1:
                issues.append((line_no, "import groups must be separated by a blank line"))
        previous = (line_no, group, name)
    return issues


def _naming_issues(ctx):
    """包名全小写、类名 PascalCase、方法 camelCase、常量 UPPER_SNAKE_CASE。"""
    issues = []
    type_names = {match.group(1) for line in ctx["cleaned_lines"] for match in TYPE_DECL.finditer(line)}
    for line_no, line in enumerate(ctx["cleaned_lines"], 1):
        package = PACKAGE.match(line)
        if package and package.group(1) != package.group(1).lower():
            issues.append((line_no, "package name must be lower case: %s" % package.group(1)))
        for match in TYPE_DECL.finditer(line):
            if not PASCAL_CASE.match(match.group(1)) and not MECHANICAL_SPLIT_TYPE.match(match.group(1)):
                issues.append((line_no, "type name must be PascalCase: %s" % match.group(1)))
        for match in METHOD_DECL.finditer(line):
            # 构造表达式 new <Type>( 不是方法声明，跳过方法名判定
            if match.group(1) == "new":
                continue
            name = match.group(2)
            if name in KEYWORDS or name in type_names:
                continue
            if "_" in name or name[0].isupper():
                issues.append((line_no, "method name must be camelCase: %s" % name))
        for match in CONST_DECL.finditer(line):
            if not UPPER_SNAKE_CASE.match(match.group(1)):
                issues.append((line_no, "constant name must be UPPER_SNAKE_CASE: %s" % match.group(1)))
    return issues


def _closing_paren(line, start):
    """返回与 start 处左括号配对的右括号下标，跨行或未闭合返回 -1。"""
    depth = 0
    for index in range(start, len(line)):
        if line[index] == "(":
            depth += 1
        elif line[index] == ")":
            depth -= 1
            if depth == 0:
                return index
    return -1


def _next_code_line(lines, index):
    """返回 index 之后（含 index）的第一个非空行内容；没有则返回空串。"""
    for line in lines[index:]:
        if line.strip():
            return line.strip()
    return ""


def _braces_issues(ctx):
    """K&R 与控制体必带大括号；词法清理避免注释与字面量误判。"""
    lines = ctx["cleaned_lines"]
    issues = []
    for line_no, line in enumerate(lines, 1):
        for match in CONTROL.finditer(line):
            closing = _closing_paren(line, match.end() - 1)
            if closing < 0:
                continue
            tail = line[closing + 1:].strip()
            if tail:
                if not tail.startswith("{"):
                    issues.append((line_no, "control body must be enclosed in braces"))
            elif not _next_code_line(lines, line_no).startswith("{"):
                issues.append((line_no, "control body must be enclosed in braces"))
        else_match = re.search(r"\belse\b(.*)$", line)
        if else_match:
            tail = else_match.group(1).strip()
            if tail and not tail.startswith(("{", "if")):
                issues.append((line_no, "'else' body must be enclosed in braces"))
        do_match = re.search(r"\bdo\b(.*)$", line)
        if do_match:
            tail = do_match.group(1).strip()
            if tail and not tail.startswith("{"):
                issues.append((line_no, "'do' body must be enclosed in braces"))
        if re.match(r"^\s*\{\s*$", line):
            previous = _next_code_line(list(reversed(lines[:line_no - 1])), 0)
            if not previous.rstrip().endswith(("=", "(", ",", "{")):
                issues.append((line_no, "opening brace must be on the declaring line (K&R)"))
        if re.match(r"^\s*else\b", line):
            previous = _next_code_line(list(reversed(lines[:line_no - 1])), 0)
            if previous.rstrip().endswith("}"):
                issues.append((line_no, "'else' must follow '}' on the same line"))
    return issues


def _comment_gap_issues(ctx):
    """Javadoc 与注释须紧贴元素；文件头版权块后接 package/import 的情形豁免。"""
    lines = ctx["lines"]
    issues = []
    for index, line in enumerate(lines):
        stripped = line.strip()
        if stripped.startswith("//"):
            if index + 1 < len(lines) and lines[index + 1].lstrip().startswith("//"):
                continue
        elif not stripped.endswith("*/"):
            continue
        gap = index + 1
        if gap >= len(lines) or lines[gap].strip():
            continue
        target = _next_code_line(lines, gap)
        if not target or target.startswith(("package ", "import ", "}")):
            continue
        issues.append((gap + 1, "blank line between comment and declaration"))
    return issues


RULES = (
    (INDENT, _indent_issues),
    (TRAILING, _trailing_issues),
    (FINAL_NEWLINE, _final_newline_issues),
    (BLANK_LINES, _blank_lines_issues),
    (LINE_LENGTH, _line_length_issues),
    (WILDCARD_IMPORT, _wildcard_import_issues),
    (UNUSED_IMPORT, _unused_import_issues),
    (IMPORT_ORDER, _import_order_issues),
    (NAMING, _naming_issues),
    (BRACES, _braces_issues),
    (COMMENT_GAP, _comment_gap_issues),
)


def _check_text(text, cleaned, rel):
    """返回 [(行号, 规则, 英文诊断)]；rel 保留供规则扩展使用。"""
    lines = _lines(text)
    ctx = {"cleaned_lines": _lines(cleaned), "lines": lines, "text": text, "rel": rel,
           "imports": _parse_imports(lines)}
    issues = []
    for rule, checker in RULES:
        for line_no, message in checker(ctx):
            issues.append((line_no, rule, message))
    return sorted(set(issues))


def _green_source():
    """构造一份满足全部已登记规则的手写 Java 源码样本。"""
    return ("package sample;\n"
            "\n"
            "import java.util.ArrayList;\n"
            "\n"
            "/** Javadoc. */\n"
            "class Sample {\n"
            "\tprivate static final int LIMIT = 4;\n"
            "\n"
            "\tpublic int getValue() {\n"
            "\t\tArrayList<String> items = new ArrayList<>();\n"
            "\t\tif (items.size() > 0) {\n"
            "\t\t\treturn items.size();\n"
            "\t\t}\n"
            "\t\treturn LIMIT;\n"
            "\t}\n"
            "}\n")


def _self_test():
    """规则真红自测：逐条覆盖通过/失败样本、字面量与 SKIP 口径。"""
    errors = []
    green = _green_source()
    rel = "sample/Sample.java"
    hits = _check_text(green, clean_java(green), rel)
    if hits:
        errors.append("SELFTEST CLEAN_FILE_PASSES failed: %d unexpected issue(s)" % len(hits))

    def hit(text, rule):
        text = _normalize(text)
        return any(item[1] == rule for item in _check_text(text, clean_java(text), rel))

    def change(old, new):
        return green.replace(old, new, 1)

    long_comment = "\t// " + "word " * 30
    long_url = "\tString url = \"https://example.com/" + "a" * 120 + "\";"
    long_string = "\tString sql = \"" + "SELECT " * 20 + "\";"
    long_package = "package " + "a." * 70 + "sample;"
    header = "/* Copyright notice. */\n\npackage sample;\n\n" + green.split("\n\n", 1)[1]
    grouped_imports = change("import java.util.ArrayList;",
                             "import static java.lang.Math.abs;\n\nimport java.util.ArrayList;")
    grouped_no_blank = change("import java.util.ArrayList;",
                              "import static java.lang.Math.abs;\nimport java.util.ArrayList;")
    javadoc_ref = change("import java.util.ArrayList;",
                         "import java.util.ArrayList;\nimport java.util.List;").replace(
                             "/** Javadoc. */", "/** {@link java.util.List} Javadoc. */")

    cases = [
        ("TAB_INDENT_PASSES", not hit(green, INDENT)),
        ("SPACE_INDENT_FAILS", hit(change("\t\treturn LIMIT;", "        return LIMIT;"), INDENT)),
        ("NO_TRAILING_PASSES", not hit(green, TRAILING)),
        ("TRAILING_WHITESPACE_FAILS", hit(change("\t\treturn LIMIT;", "\t\treturn LIMIT;  \t"), TRAILING)),
        ("FINAL_NEWLINE_PASSES", not hit(green, FINAL_NEWLINE)),
        ("MISSING_FINAL_NEWLINE_FAILS", hit(green.rstrip("\n"), FINAL_NEWLINE)),
        ("EXTRA_FINAL_NEWLINE_FAILS", hit(green + "\n", FINAL_NEWLINE)),
        ("CRLF_NORMALIZED", not hit(green.replace("\n", "\r\n"), TRAILING)),
        ("BLANK_LINES_PASSES", not hit(green, BLANK_LINES)),
        ("THREE_BLANK_LINES_FAILS", hit(change("\tprivate static final int LIMIT = 4;\n",
                                              "\tprivate static final int LIMIT = 4;\n\n\n\n"), BLANK_LINES)),
        ("LINE_LENGTH_PASSES", not hit(green, LINE_LENGTH)),
        ("LONG_LINE_FAILS", hit(change("\tpublic int getValue() {",
                                      long_comment + "\n\tpublic int getValue() {"), LINE_LENGTH)),
        ("URL_EXEMPT", not hit(change("\tpublic int getValue() {",
                                     long_url + "\n\tpublic int getValue() {"), LINE_LENGTH)),
        ("LONG_STRING_EXEMPT", not hit(change("\tpublic int getValue() {",
                                             long_string + "\n\tpublic int getValue() {"), LINE_LENGTH)),
        ("PACKAGE_LINE_EXEMPT", not hit(change("package sample;", long_package), LINE_LENGTH)),
        ("NO_WILDCARD_PASSES", not hit(green, WILDCARD_IMPORT)),
        ("WILDCARD_IMPORT_FAILS", hit(change("import java.util.ArrayList;", "import java.util.*;"),
                                     WILDCARD_IMPORT)),
        ("USED_IMPORT_PASSES", not hit(green, UNUSED_IMPORT)),
        ("UNUSED_IMPORT_FAILS", hit(change("import java.util.ArrayList;",
                                          "import java.util.ArrayList;\nimport java.util.List;"), UNUSED_IMPORT)),
        ("JAVADOC_REF_COUNTS_AS_USED", not hit(javadoc_ref, UNUSED_IMPORT)),
        ("IMPORT_ORDER_PASSES", not hit(green, IMPORT_ORDER)),
        ("GROUPED_IMPORTS_PASSES", not hit(grouped_imports, IMPORT_ORDER)),
        ("IMPORT_ORDER_FAILS", hit(change("import java.util.ArrayList;",
                                         "import java.util.ArrayList;\nimport java.io.File;"), IMPORT_ORDER)),
        ("IMPORT_GROUP_SEPARATION_FAILS", hit(grouped_no_blank, IMPORT_ORDER)),
        ("IMPORT_GROUP_ROLLBACK_FAILS", hit(change("import java.util.ArrayList;",
                                                   "import sample.Thing;\nimport java.util.ArrayList;"),
                                           IMPORT_ORDER)),
        ("NAMING_PASSES", not hit(green, NAMING)),
        ("PACKAGE_NAMING_FAILS", hit(change("package sample;", "package Sample;"), NAMING)),
        ("TYPE_NAMING_FAILS", hit(change("class Sample {", "class sample {"), NAMING)),
        ("MECHANICAL_SPLIT_TYPE_NAME_PASSES",
         not hit(change("class Sample {", "class JassNative642_TriggerRegisterUnitEvent {"), NAMING)),
        ("NON_EXEMPT_UNDERSCORE_TYPE_NAME_FAILS",
         hit(change("class Sample {", "class Bad_Class {"), NAMING)),
        ("CONSTRUCTOR_CALL_NAME_PASSES",
         not hit(change("\t\tArrayList<String> items = new ArrayList<>();",
                        "\t\tObject item = new War3ID(skill);"), NAMING)),
        ("NON_EXEMPT_METHOD_NAME_WITH_CONSTRUCTOR_CALL_FAILS",
         hit(change("public int getValue()", "public int Get_Value() { new War3ID(skill); }"), NAMING)),
        ("METHOD_NAMING_FAILS", hit(change("public int getValue()", "public int Get_Value()"), NAMING)),
        ("CONSTANT_NAMING_FAILS", hit(change("private static final int LIMIT = 4;",
                                            "private static final int limit = 4;"), NAMING)),
        ("BRACES_PASSES", not hit(green, BRACES)),
        ("CONTROL_BODY_WITHOUT_BRACES_FAILS", hit(change(
            "\t\tif (items.size() > 0) {\n\t\t\treturn items.size();\n\t\t}",
            "\t\tif (items.size() > 0)\n\t\t\treturn items.size();"), BRACES)),
        ("OPENING_BRACE_ON_OWN_LINE_FAILS", hit(change("\t\tif (items.size() > 0) {",
                                                     "\t\tif (items.size() > 0)\n\t\t{"), BRACES)),
        ("ELSE_BODY_WITHOUT_BRACES_FAILS", hit(change("\t\t}\n\t\treturn LIMIT;",
                                                    "\t\t} else return 0;\n\t\treturn LIMIT;"), BRACES)),
        ("COMMENT_GAP_PASSES", not hit(green, COMMENT_GAP)),
        ("COMMENT_GAP_FAILS", hit(change("/** Javadoc. */\nclass Sample {",
                                        "/** Javadoc. */\n\nclass Sample {"), COMMENT_GAP)),
        ("HEADER_COPYRIGHT_GAP_EXEMPT", not hit(header, COMMENT_GAP)),
        ("LITERAL_NOT_FALSE_POSITIVE", not hit(change(
            "class Sample {", "\tclass Sample {\n\t\tString s = \"    indented text\";\n"), INDENT)),
        ("COMMENT_NOT_FALSE_POSITIVE", not hit(change(
            "class Sample {", "/*\n * Javadoc line\n */\nclass Sample {"), INDENT)),
        ("COMMENT_KEYWORD_NOT_FALSE_POSITIVE", not hit(change(
            "class Sample {", "// if (x) return;\nclass Sample {"), BRACES)),
        ("STRING_KEYWORD_NOT_FALSE_POSITIVE", not hit(change(
            "\tpublic int getValue() {", "\t\tString s = \"if (x) return;\";\n\tpublic int getValue() {"),
            BRACES)),
        ("GENERATED_HEADER_SKIPPED", is_generated("x/A.java", "/* made by GNU Bison 3.7.5 */\nclass A {}")),
        ("GENERATED_LIST_SKIPPED", is_generated(sorted(GENERATED_FILES)[0], "class A {}")),
        ("TODO_COMMENT_NOT_SKIPPED", not is_generated("x/A.java", "// TODO Auto-generated catch block\nclass A {}")),
        ("UNKNOWN_BASE_SKIPS", _base_revision(Path(__file__).resolve().parents[2], "__no_such_ref__") is None),
        ("SKIP_NOTE_PREFIX", _skip_note("unavailable base").startswith("SKIP:")),
    ]
    errors.extend("SELFTEST %s failed" % name for name, ok in cases if not ok)
    return errors


def run(root, base=None):
    """检查相对基线有变更的手写 Java 文件；无基线或无变更时返回 SKIP:。"""
    errors = _self_test()
    if errors:
        return errors, []
    base = base or os.environ.get(BASE_ENV) or DEFAULT_BASE
    mergebase = _base_revision(root, base)
    if mergebase is None:
        return [], [_skip_note("no resolvable base revision (use --base or %s)" % BASE_ENV)]
    changed, failure = _changed_java(root, mergebase)
    if failure:
        return [failure], []
    if not changed:
        return [], [_skip_note("no Java file changed relative to %s" % base)]
    handwritten = {rel: path for rel, path in java_source_files(root)}
    selected = sorted(rel for rel in changed if rel in handwritten)
    if not selected:
        return [], [_skip_note("no handwritten Java file changed relative to %s" % base)]
    for rel in selected:
        text = _normalize(handwritten[rel].read_text(encoding="utf-8", errors="replace"))
        for line_no, rule, message in _check_text(text, clean_java(text), rel):
            errors.append("%s:%d: %s: %s" % (rel, line_no, rule, message))
    notes = ["%d changed handwritten Java files inspected (base %s)" % (len(selected), base)]
    return errors, notes


def main(argv=None):
    parser = argparse.ArgumentParser(description="Check Java source format on changed files.")
    parser.add_argument("--base", help="base revision for the incremental format gate")
    parser.add_argument("--root", default=str(Path(__file__).resolve().parents[2]), help="repository root")
    args = parser.parse_args(argv)
    errors, notes = run(Path(args.root).resolve(), args.base)
    for line in notes:
        print(line)
    for line in errors:
        print("ERROR: " + line)
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
