#!/usr/bin/env python3
"""校验手写 Java 源码的类与方法有效行规模（单类 2000 / 单方法 200）。

口径：只剔除注释（// 行注释、/* */ 块注释与 Javadoc）与空行；字符串、字符
字面量与文本块内容按代码计入，import/package 计入类行数。类行数按整个文件
统计，方法行数按签名行到配对右括号所在行之间的有效行数统计（含首尾）。
阈值严格大于：2000/200 合规，2001/201 起报违规。
本仓库 Java 源码为制表符缩进，方法识别同时接受制表符与 4 空格缩进。
生成源码与构建产物（ANTLR/Bison/JFlex/protobuf 输出）不在检查范围内。
"""
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from java_source_common import (  # noqa: E402
    GENERATED_FILES, brace_depths, clean_java, is_generated, java_source_files, line_of, strip_comments,
)

CLASS_LIMIT = 2000
METHOD_LIMIT = 200
# 方法声明起点：制表符或 4 空格缩进，以字母或注解开头；包级私有方法同样计入。
METHOD_SIG = re.compile(r"^(?:\t|    )[A-Za-z@]")
CONTROL_KEYWORDS = frozenset((
    "if", "for", "while", "switch", "catch", "try", "else", "do",
    "synchronized", "return", "throw", "case", "default", "new", "assert",
))


def analyze(text):
    """返回 (类有效行数, [(方法名, 起始行号, 方法有效行数), ...])。"""
    code = strip_comments(text)
    struct = clean_java(text)
    code_lines = code.split("\n")
    struct_lines = struct.split("\n")
    class_lines = sum(1 for line in code_lines if line.strip())

    depths = brace_depths(struct)
    line_offsets = []
    offset = 0
    for line in struct_lines:
        line_offsets.append(offset)
        offset += len(line) + 1

    methods = []
    seen_braces = set()
    for idx, line in enumerate(struct_lines):
        # 只取类体层（深度 1）的声明行；注解、接口声明、控制语句与字段初始化不进这里。
        if not METHOD_SIG.match(line) or depths[line_offsets[idx]] != 1:
            continue
        brace = struct.find("{", line_offsets[idx])
        if brace < 0 or brace in seen_braces or depths[brace] != 1:
            continue
        brace_line = line_of(struct, brace)
        if brace_line - 1 - idx > 12:
            continue
        sig = " ".join(item.strip() for item in struct_lines[idx:brace_line])
        if "(" not in sig or ")" not in sig or ";" in sig.split("{", 1)[0]:
            continue
        head = sig.split("(", 1)[0]
        if "=" in head or re.search(r"\b(?:class|interface|enum|@interface)\s+\w+", head):
            continue
        first_token = head.strip().split(None, 1)[0] if head.strip() else ""
        if first_token.lstrip("@") in CONTROL_KEYWORDS:
            continue
        names = re.findall(r"(\w+)\s*\(", sig)
        if not names:
            continue
        seen_braces.add(brace)
        depth = 0
        end = brace
        for k in range(brace, len(struct)):
            if struct[k] == "{":
                depth += 1
            elif struct[k] == "}":
                depth -= 1
                if depth == 0:
                    end = k
                    break
        end_line = line_of(struct, end)
        method_lines = sum(1 for item in code_lines[brace_line - 1:end_line] if item.strip())
        methods.append((names[-1], brace_line, method_lines))
    return class_lines, methods


def violations_of(text):
    """返回 [(kind, 方法名, 行号, 有效行数)]，kind 为 CLASS / METHOD。"""
    class_lines, methods = analyze(text)
    result = []
    if class_lines > CLASS_LIMIT:
        result.append(("CLASS", "", 1, class_lines))
    for name, line, method_lines in methods:
        if method_lines > METHOD_LIMIT:
            result.append(("METHOD", name, line, method_lines))
    return result


def run_self_test():
    """口径真红自测：阈值边界、注释与空行不计、字符串/文本块、字段与排除判据。"""
    def mk_class(field_lines):
        return "class A {\n" + "\n".join("\tint x;" for _ in range(field_lines)) + "\n}\n"

    def mk_method(body_lines):
        return ("class A {\n\tvoid big() {\n"
                + "\n".join("\t\tint x;" for _ in range(body_lines))
                + "\n\t}\n}\n")

    def has_class(src):
        return any(v[0] == "CLASS" for v in violations_of(src))

    def has_method(src, name):
        return any(v[0] == "METHOD" and v[1] == name for v in violations_of(src))

    comments = "// c\n" * 200 + "\n" * 50
    block_comment = "/** doc\n" + " * line\n" * 60 + " */\n"
    string_braces = ('class A {\n\tvoid big() {\n'
                     '\t\tString s = "{ } not a brace";\n'
                     '\t\tif (true) { int y; }\n'
                     '\t}\n}\n')
    text_block = ('class A {\n\tvoid big() {\n'
                  '\t\tString s = """\n'
                  '{ not a brace }\n'
                  '""";\n'
                  '\t}\n}\n')
    field_init = "class A {\n\tprivate final Foo x = new Foo(1);\n}\n"
    imports = "\n".join("import a.B%d;" % i for i in range(10)) + "\n"
    generated_rel = sorted(GENERATED_FILES)[0]
    cases = [
        ("CLASS_OVER_2001", has_class(mk_class(1999))),
        ("CLASS_2000_GREEN", not has_class(mk_class(1998))),
        ("LINE_COMMENTS_NOT_COUNTED", not has_class(comments + mk_class(1998))),
        ("BLOCK_COMMENTS_NOT_COUNTED", not has_class(block_comment + mk_class(1998))),
        ("BLANK_LINES_NOT_COUNTED", not has_class("\n" * 300 + mk_class(1998))),
        ("METHOD_OVER_201", has_method(mk_method(199), "big")),
        ("METHOD_200_GREEN", not has_method(mk_method(198), "big")),
        ("STRING_BRACES_NO_TRUNCATE", any(n == 4 for _, _, n in analyze(string_braces)[1])),
        ("TEXT_BLOCK_NO_TRUNCATE", any(n == 5 for _, _, n in analyze(text_block)[1])),
        ("FIELD_INIT_NOT_METHOD", analyze(field_init)[1] == []),
        ("IMPORT_COUNTS_TOWARD_CLASS", has_class(imports + mk_class(1990))),
        ("GENERATED_HEADER_SKIPPED", is_generated("x/A.java", "/* made by GNU Bison 3.7.5 */\nclass A {}")),
        ("GENERATED_LIST_SKIPPED", is_generated(generated_rel, "class A {}")),
        ("TODO_COMMENT_NOT_SKIPPED", not is_generated("x/A.java", "// TODO Auto-generated catch block\nclass A {}")),
    ]
    return ["SELFTEST %s failed" % name for name, ok in cases if not ok]


def run(root):
    selftest = run_self_test()
    if selftest:
        return selftest, []
    files = java_source_files(root)
    if not files:
        return ["no handwritten Java sources found"], []
    errors = []
    for rel, path in files:
        text = path.read_text(encoding="utf-8", errors="replace")
        for kind, name, line, count in violations_of(text):
            if kind == "CLASS":
                errors.append("%s:1 CLASS_SIZE %d > %d effective lines, SHALL split the class"
                              % (rel, count, CLASS_LIMIT))
            else:
                errors.append("%s:%d METHOD_SIZE %s() %d > %d effective lines, SHALL split the method"
                              % (rel, line, name, count, METHOD_LIMIT))
    notes = ["%d handwritten Java files inspected" % len(files)]
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
