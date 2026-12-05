#!/usr/bin/env python3
"""校验手写 Java 源码是否符合 JVM 热更友好的静态形态。

对照 CODEBUDDY.md 的「Java 源码与架构原则」与 java-hotswap-shape 规格：
  H1 一文件一主体：单文件恰好一个顶层类型，禁止嵌套类型与匿名内部类；
  H2 禁止 lambda 表达式与方法引用；
  H3 禁止任何 switch 语法。
判据为词法清理后的保守静态形态，不是完整 Java 解析器：把注释、字符串与字符
字面量替换为等长空格并保留换行，再用大括号深度区分顶层与嵌套类型。
生成源码与构建产物（ANTLR/Bison/JFlex/protobuf 输出）不在检查范围内。
"""
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from java_source_common import (  # noqa: E402
    GENERATED_FILES, brace_depths, clean_java, is_generated, java_source_files, line_of,
)

TYPE_DECL = re.compile(r"(?<![\w$])(@interface|class|interface|enum|record)\s+(\w+)")
ANON_CLASS = re.compile(r"\bnew\s+[\w.$]+(?:\s*<[^>{};]*>)?\s*\([^()]*\)\s*\{")
ARROW = re.compile(r"->")
METHOD_REF = re.compile(r"::\s*(?:new|\w+)")
SWITCH = re.compile(r"\bswitch\s*\(")


def scan(cleaned):
    """返回 [(行号, 规则, 说明)]，规则为 H1a/H1b/H1c/H2/H3。"""
    depths = brace_depths(cleaned)
    issues = []
    tops = []
    nested = []

    for match in TYPE_DECL.finditer(cleaned):
        name = match.group(2)
        if depths[match.start()] == 0:
            tops.append(name)
        else:
            nested.append((line_of(cleaned, match.start()), name))

    if len(tops) > 1:
        issues.append((1, "H1a", "file declares %d top-level types (%s), SHALL split into separate .java files"
                       % (len(tops), ", ".join(tops))))
    for line, name in nested:
        issues.append((line, "H1b", "nested type '%s' generates Outer$%s, SHALL move to its own .java file"
                       % (name, name)))

    for match in ANON_CLASS.finditer(cleaned):
        issues.append((line_of(cleaned, match.start()), "H1c",
                       "anonymous inner class generates Outer$N, SHALL use a named top-level class"))

    # 箭头 switch 的 case/default 标签里的 -> 不是 lambda，编译后是 tableswitch/lookupswitch。
    switch_label_arrows = set()
    for sw in SWITCH.finditer(cleaned):
        brace = cleaned.find("{", sw.end())
        if brace < 0:
            continue
        depth = 0
        end = brace
        for i in range(brace, len(cleaned)):
            if cleaned[i] == "{":
                depth += 1
            elif cleaned[i] == "}":
                depth -= 1
                if depth == 0:
                    end = i
                    break
        block = cleaned[brace:end]
        if "->" not in block:
            continue
        for lab in re.finditer(r"\b(case|default)\b", block):
            tail = block[lab.end():]
            arr = tail.find("->")
            if arr < 0:
                continue
            if re.search(r"[;{}]", tail[:arr]):
                continue
            switch_label_arrows.add(brace + lab.end() + arr)

    for match in ARROW.finditer(cleaned):
        if match.start() in switch_label_arrows:
            continue
        line_start = cleaned.rfind("\n", 0, match.start()) + 1
        if re.search(r"\b(case|default)\b", cleaned[line_start:match.start()]):
            continue
        issues.append((line_of(cleaned, match.start()), "H2",
                       "lambda expression generates lambda$xxx$N, SHALL use a named top-level class or explicit loop"))

    for match in METHOD_REF.finditer(cleaned):
        issues.append((line_of(cleaned, match.start()), "H2",
                       "method reference changes synthetic method presence, SHALL use a named method call"))

    for sw in SWITCH.finditer(cleaned):
        issues.append((line_of(cleaned, sw.start()), "H3",
                       "switch syntax SHALL NOT be used, SHALL replace with if-else or named strategy types"))

    return sorted(set(issues))


def run_self_test():
    """形态真红自测：各规则必须报出、等价写法与排除判据不得误报。"""
    def hit(src, rule):
        return any(item[1] == rule for item in scan(clean_java(src)))

    arrow_switch = "class A { int f(int x) { return switch (x) { case 1 -> 2; default -> 3; }; } }"
    green = "class A { int f(int x) { if (x == 1) { return 2; } return 3; } }"
    generated_rel = sorted(GENERATED_FILES)[0]
    cases = [
        ("MULTI_TOP_H1a", hit("class A {} class B {}", "H1a")),
        ("NESTED_H1b", hit("class A { class B {} }", "H1b")),
        ("ANON_H1c", hit("class A { Runnable f() { return new Runnable() { public void run() {} }; } }", "H1c")),
        ("LAMBDA_H2", hit("class A { Runnable f() { return () -> {}; } }", "H2")),
        ("METHOD_REF_H2", hit("class A { void f() { Runnable r = A::new; } }", "H2")),
        ("COLON_SWITCH_H3", hit("class A { void f(int x) { switch (x) { case 1: break; default: break; } } }", "H3")),
        ("ARROW_SWITCH_H3", hit(arrow_switch, "H3")),
        ("ARROW_SWITCH_NOT_H2", not hit(arrow_switch, "H2")),
        ("STRING_NOT_FALSE_POSITIVE", not hit('class A { String f() { return "switch (x) { case 1: }"; } }', "H3")),
        ("COMMENT_NOT_FALSE_POSITIVE", not hit("class A { /* switch (x) */ void f() {} }", "H3")),
        ("IF_ELSE_GREEN", not scan(clean_java(green))),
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
        cleaned = clean_java(path.read_text(encoding="utf-8", errors="replace"))
        for line, rule, message in scan(cleaned):
            errors.append("%s:%d %s %s" % (rel, line, rule, message))
    notes = ["%d handwritten Java files inspected" % len(files)]
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
