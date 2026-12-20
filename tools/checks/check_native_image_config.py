#!/usr/bin/env python3
"""机械校验 GraalVM Native Image AOT 产物的配置一致性。

检查单一权威文本与引用、nativeCompile 接线与 --no-fallback、依赖版本线、
可达性元数据与资源清单、两平台 CI job 与显式步骤、Git 边界未被削弱、
既有 15 项门禁与 JVM 热更规范未被改动，以及新增配置的编码基线；
并内嵌每个维度的真红/真绿自测。
"""
import importlib.util
import json
import re
import subprocess
from pathlib import Path

CODEBUDDY_REL = "CODEBUDDY.md"
CONTRIBUTING_REL = "docs/development/contributing.md"
CONFIG_REL = "openspec/config.yaml"
DESKTOP_BUILD_REL = "desktop/build.gradle"
ROOT_BUILD_REL = "build.gradle"
CI_REL = ".github/workflows/ci.yml"
ADR_REL = "docs/explanation/decisions/0003-graalvm-native-image.md"
ADR0002_REL = "docs/explanation/decisions/0002-why-java17.md"
BUILD_AND_TEST_REL = "docs/development/build-and-test.md"
CODE_STYLE_REL = "docs/development/code-style.md"
ROADMAP_REL = "docs/development/roadmap.md"
LICENSING_REL = "docs/development/licensing.md"
HOTSWAP_SPEC_REL = "openspec/specs/java-hotswap-shape/spec.md"
SETTINGS_REL = ".codebuddy/settings.json"
GUARD_REL = "tools/guard_git_remote.py"
GATE_REL = "tools/checks/check_native_image_config.py"
CONFIG_DIR_REL = "desktop/src/main/resources/META-INF/native-image/warsmash"
SERVER_BUILD_REL = "server/build.gradle"
SERVER_CONFIG_DIR_REL = "server/src/main/resources/META-INF/native-image/warsmash-server"
SERVER_NATIVE_JOB = "server-native-linux"
SERVER_NATIVE_TASKS = "run: ./gradlew :server:nativeGameServerCompile :server:nativeLobbyServerCompile"
CI_STEP_NAME = "Run native image config gate"
CI_FETCH_COMMENT = "完整历史"

# 中文标记集中在模块级常量：函数体内只使用英文诊断，符合仓库的运行输出语言约定
AUTHORITY_MARKERS = (
    (CODEBUDDY_REL, "## GraalVM Native Image AOT 产物", "AOT authority section"),
    (CODEBUDDY_REL, "第三类产物与去 JRE 分发", "third artifact statement"),
    (CODEBUDDY_REL, "产物属性（非源码规范变更）", "artifact property statement"),
    (CODEBUDDY_REL, "源码规范与既有 CI 检查冻结", "frozen rules statement"),
    (CODEBUDDY_REL, "两平台构建", "cross-platform build statement"),
    (CODEBUDDY_REL, "元数据维护", "metadata maintenance statement"),
    (CODEBUDDY_REL, "验收与回退口径", "acceptance and rollback statement"),
    (CODEBUDDY_REL, GATE_REL, "gate reference"),
    (CONTRIBUTING_REL, "GraalVM Native Image AOT 产物", "AOT section reference"),
    (CONTRIBUTING_REL, CI_STEP_NAME, "explicit CI step reference"),
    (CONTRIBUTING_REL, GATE_REL, "gate reference"),
    (CONFIG_REL, "GraalVM Native Image AOT artifact", "AOT context statement"),
    (CONFIG_REL, GATE_REL, "gate reference in config"),
    (ADR_REL, "0003 — 引入 GraalVM Native Image AOT 产物与许可复核", "license ADR heading"),
    (ADR_REL, "非法律建议", "legal disclaimer"),
    (BUILD_AND_TEST_REL, "GraalVM Native Image AOT 产物", "build task documentation"),
    (BUILD_AND_TEST_REL, "nativeCompile", "native task reference"),
    (CODEBUDDY_REL, "helper-free", "helper-free dependency line"),
    (CODEBUDDY_REL, "graalvmNative.agent", "tracing agent metadata line"),
    (CODE_STYLE_REL, "AOT 友好形态", "AOT friendly shape statement"),
    (ROADMAP_REL, "去 JRE 分发", "roadmap entry"),
    (LICENSING_REL, "SubstrateVM", "license registration"),
)

BUILD_MARKERS = (
    (DESKTOP_BUILD_REL, "id 'org.graalvm.buildtools.native' version '1.1.20'", "plugin wiring"),
    (DESKTOP_BUILD_REL, "graalvmNative {", "native extension"),
    (DESKTOP_BUILD_REL, "'--no-fallback'", "no fallback argument"),
    (DESKTOP_BUILD_REL, "'-O3'", "optimization argument"),
    (DESKTOP_BUILD_REL, "'--diagnostics-mode'", "diagnostics mode argument"),
    (DESKTOP_BUILD_REL, "'-H:+AddAllCharsets'", "charset argument"),
    (DESKTOP_BUILD_REL, "--initialize-at-run-time", "runtime initialization argument"),
    (DESKTOP_BUILD_REL, "-H:IncludeResources", "resource inclusion argument"),
    (DESKTOP_BUILD_REL, "configurationFileDirectories", "versioned config directory"),
    (DESKTOP_BUILD_REL, "nativeImageClasspath", "local jar classpath"),
    (DESKTOP_BUILD_REL, "fallback = false", "fallback disabled"),
    (DESKTOP_BUILD_REL, "toolchainDetection = true", "toolchain detection"),
    (DESKTOP_BUILD_REL, "metadataCopy", "tracing agent merge"),
    (DESKTOP_BUILD_REL, "agent {", "tracing agent wiring"),
    (DESKTOP_BUILD_REL, "metadataCopy {", "agent merge wiring"),
    (DESKTOP_BUILD_REL, "excludedModules.addAll", "Netty metadata repository exclusion"),
    (DESKTOP_BUILD_REL, "mergeWithExisting = true", "merge with existing config"),
    (ROOT_BUILD_REL, "resolutionStrategy.eachDependency", "LWJGL override rule"),
)

VERSION_MARKERS = (
    "graalVmVersion = '25.6.5.1'",
    "nativeBuildToolsVersion = '1.1.20'",
    "reachabilityMetadataVersion = '1.0.24'",
    "lwjglVersion = '3.3.6'",
)

METADATA_FILES = (
    "reachability-metadata.json",
    "reflect-config.json",
    "resource-config.json",
    "jni-config.json",
    "proxy-config.json",
    "native-image.properties",
    "README.md",
)
METADATA_MARKERS = (
    ("reachability-metadata.json", "BLPReaderSpi", "ImageIO reader provider"),
    ("reachability-metadata.json", "BLPWriterSpi", "ImageIO writer provider"),
    ("reachability-metadata.json", "META-INF/services/.*", "service loader resources"),
    ("reachability-metadata.json", "RuntimeTypeAdapterFactory", "Gson registration"),
    ("reachability-metadata.json", "resources/Icon", "icon resources"),
    ("reachability-metadata.json", "log4j2", "logging configuration"),
    ("reachability-metadata.json", "so|dll|dylib", "platform native libraries"),
    ("reflect-config.json", "BLPReaderSpi", "reflection provider entry"),
    ("resource-config.json", "META-INF/services/.*", "resource service entry"),
    ("resource-config.json", "so|dll|dylib", "resource native library pattern"),
    ("jni-config.json", "org.lwjgl", "JNI entry"),
    ("proxy-config.json", "interfaces", "dynamic proxy entry"),
    ("native-image.properties", "--no-fallback", "no fallback properties"),
    ("reachability-metadata.json", "java.awt.Toolkit", "AWT Toolkit reflection"),
    ("reachability-metadata.json", "getDefaultToolkit", "AWT Toolkit JNI method"),
    ("reachability-metadata.json", "com.badlogic.gdx", "LibGDX internal reflection"),
    ("reachability-metadata.json", "org.lwjgl", "LWJGL reflection"),
    ("jni-config.json", "java.awt.Toolkit", "AWT Toolkit JNI entry"),
    ("reflect-config.json", "com.badlogic.gdx", "LibGDX reflection entry"),
    ("README.md", "menu", "menu path marker"),
    ("README.md", "map-loading", "map loading path marker"),
    ("README.md", "networking", "networking path marker"),
    ("README.md", "save", "save path marker"),
    ("reachability-metadata.json", "com.badlogic.gdx.graphics.g2d.GlyphLayout$GlyphRun", "GlyphRun pool reflection"),
    ("reflect-config.json", "com.badlogic.gdx.graphics.g2d.GlyphLayout$GlyphRun", "GlyphRun pool constructor entry"),
    ("reachability-metadata.json", "java.awt.image.Raster", "AWT Raster JNI fields"),
    ("reachability-metadata.json", "sampleModelTranslateX", "AWT Raster JNI field set"),
    ("reachability-metadata.json", "java.nio.ByteBuffer", "LWJGL JNI ByteBuffer bridge methods"),
    ("reachability-metadata.json", "java.awt.GraphicsEnvironment", "Linux AWT GraphicsEnvironment JNI entry"),
    ("reachability-metadata.json", "sun.awt.X11.XToolkit", "Linux X11 toolkit JNI entry"),
    ("reachability-metadata.json", "sun/java2d/cmm/profiles", "Java2D color profile resources"),
)

NATIVE_JOBS = ("native-windows", "native-linux")
SERVER_BUILD_MARKERS = (
    (SERVER_BUILD_REL, "id 'org.graalvm.buildtools.native' version '1.1.20'", "server native plugin wiring"),
    (SERVER_BUILD_REL, "create('gameServer')", "game server binary"),
    (SERVER_BUILD_REL, "create('lobbyServer')", "lobby server binary"),
    (SERVER_BUILD_REL, "'--no-fallback'", "server no fallback argument"),
    (SERVER_BUILD_REL, "metadataRepository {", "server metadata repository"),
    (SERVER_BUILD_REL, "inputTaskNames.add(\"runLobby\")", "lobby agent path"),
    (SERVER_BUILD_REL, "nativeImageClasspath", "server local jar classpath"),
)
SERVER_METADATA_MARKERS = (
    ("reachability-metadata.json", "io.netty", "Netty reflection entry"),
    ("reachability-metadata.json", "com.google.protobuf", "Protobuf reflection entry"),
    ("reachability-metadata.json", "com.google.gson", "Gson registration entry"),
    ("reachability-metadata.json", "META-INF/services", "service loader resources"),
    ("resource-config.json", "log4j2", "logging configuration"),
    ("native-image.properties", "--no-fallback", "server no fallback properties"),
    ("README.md", "runLobby", "lobby agent path marker"),
)
FROZEN_CHECKS = (
    "tools/checks/check_comment_language.py",
    "tools/checks/check_commit_messages.py",
    "tools/checks/check_copyright.py",
    "tools/checks/check_doc_links.py",
    "tools/checks/check_encoding.py",
    "tools/checks/check_git_boundary.py",
    "tools/checks/check_ini.py",
    "tools/checks/check_java_format.py",
    "tools/checks/check_java_hotswap_shape.py",
    "tools/checks/check_java_size.py",
    "tools/checks/check_openspec.py",
    "tools/checks/check_proto.py",
    "tools/checks/check_protocol.py",
    "tools/checks/check_script_conventions.py",
    "tools/checks/check_subagent_workflow.py",
)
FROZEN_MARKERS = (
    (CODEBUDDY_REL, "## Java 源码与架构原则", "hot-swap authority section"),
    (CODEBUDDY_REL, "可热更 Java 25 语法子集（单一权威口径）", "syntax subset statement"),
    (CODEBUDDY_REL, "JVM 热更友好结构（H1/H2/H3/H4）", "H1/H2/H3/H4 statement"),
    (CODEBUDDY_REL, "源文件规模红线", "source size limit"),
    (HOTSWAP_SPEC_REL, "structurally compatible with JVM hot-update", "hot-swap spec purpose"),
    (ADR0002_REL, "修订（2026-12-06）", "ADR 0002 revision section"),
    (CONFIG_REL, "H1/H2/H3/H4", "hot-swap context constraint"),
)
GATE_DIMENSIONS = (
    "authority-text", "build-wiring", "version-lines", "metadata-manifests",
    "ci-config", "git-boundary", "frozen-specs", "encoding-baseline",
)
DENY_SAMPLES = ("Bash(git push*)", "Bash(git fetch*)", "Bash(git pull*)")

# 依赖版本线 × 元数据仓库版本线的兼容矩阵：1.0.24 只含 Netty 4.1.x 旧元数据
COMPATIBILITY_RULES = (
    ("4.2.", "1.0.24",
     ("io.netty:netty-common", "io.netty:netty-buffer",
      "io.netty:netty-transport", "io.netty:netty-resolver")),
)
# tracing agent 声明应覆盖的四路径任务名
AGENT_PATH_MARKERS = ("runGameMenu", "runGameMap", "runGameNetwork", "runGameSave")
# 从 ini 运行时赋值的关键类：静态口径要求出现在 --initialize-at-run-time 清单
RUNTIME_INIT_CLASSES = ("com.etheller.warsmash.util.WarsmashConstants",)


def _read_text(root, rel, errors):
    """读取受检文本，缺失时登记英文诊断。"""
    path = root / rel
    if not path.is_file():
        errors.append("%s: required file is missing" % rel)
        return None
    return path.read_text(encoding="utf-8", errors="replace")


def _guard_module(root):
    """按文件路径加载 Git 边界拦截模块。"""
    path = root / GUARD_REL
    if not path.is_file():
        return None
    spec = importlib.util.spec_from_file_location("guard_git_remote", path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def _text_errors(texts):
    """权威文本与引用的一致性检查（纯函数，供自测复用）。"""
    problems = []
    for rel, marker, label in AUTHORITY_MARKERS:
        text = texts.get(rel)
        if text is None:
            problems.append("%s: required file is missing" % rel)
        elif marker not in text:
            problems.append("%s: missing AOT text (%s)" % (rel, label))
    return problems


def _build_errors(texts):
    """nativeCompile 接线与构建参数检查（纯函数）。"""
    problems = []
    for rel, marker, label in BUILD_MARKERS:
        text = texts.get(rel)
        if text is None:
            problems.append("%s: required file is missing" % rel)
        elif marker not in text:
            problems.append("%s: missing build wiring (%s)" % (rel, label))
    return problems


def _version_errors(root_build):
    """依赖版本线检查（纯函数）。"""
    if root_build is None:
        return ["%s: required file is missing" % ROOT_BUILD_REL]
    problems = ["%s: missing version line %s" % (ROOT_BUILD_REL, marker)
                for marker in VERSION_MARKERS if marker not in root_build]
    if "svmHelperVersion" in root_build or "gdx-svmhelper" in root_build:
        problems.append("%s: helper dependency residue must be removed" % ROOT_BUILD_REL)
    return problems


def _gap_errors(texts):
    """兼容矩阵、agent 路径覆盖与关键类白名单检查（纯函数）。"""
    problems = []
    root_build = texts.get(ROOT_BUILD_REL)
    desktop_build = texts.get(DESKTOP_BUILD_REL)
    if root_build is None or desktop_build is None:
        problems.append("%s: required file is missing"
                        % (ROOT_BUILD_REL if root_build is None else DESKTOP_BUILD_REL))
        return problems
    netty = re.search(r"nettyVersion = '([^']+)'", root_build)
    repo = re.search(r"reachabilityMetadataVersion = '([^']+)'", root_build)
    if netty is None or repo is None:
        problems.append("%s: cannot read dependency compatibility version lines" % ROOT_BUILD_REL)
    else:
        matched = [rule for rule in COMPATIBILITY_RULES
                   if netty.group(1).startswith(rule[0]) and repo.group(1) == rule[1]]
        if not matched:
            problems.append("%s: compatibility review required for Netty %s with metadata repository %s"
                            % (ROOT_BUILD_REL, netty.group(1), repo.group(1)))
        else:
            for module in matched[0][2]:
                if module not in desktop_build:
                    problems.append("%s: missing Netty exclusion (%s)" % (DESKTOP_BUILD_REL, module))
    for marker in AGENT_PATH_MARKERS:
        if marker not in desktop_build:
            problems.append("%s: missing tracing agent path (%s)" % (DESKTOP_BUILD_REL, marker))
    for cls in RUNTIME_INIT_CLASSES:
        if cls not in desktop_build:
            problems.append("%s: missing runtime initialization class (%s)" % (DESKTOP_BUILD_REL, cls))
    return problems


def _metadata_errors(files):
    """版本化元数据与资源清单检查（纯函数）。"""
    problems = []
    for name in METADATA_FILES:
        rel = "%s/%s" % (CONFIG_DIR_REL, name)
        if rel not in files:
            problems.append("%s: required metadata file is missing" % rel)
            continue
        if name.endswith(".json"):
            try:
                json.loads(files[rel])
            except ValueError as exc:
                problems.append("%s: invalid JSON: %s" % (rel, exc))
    for name, marker, label in METADATA_MARKERS:
        rel = "%s/%s" % (CONFIG_DIR_REL, name)
        if rel in files and marker not in files[rel]:
            problems.append("%s: missing metadata item (%s)" % (rel, label))
    return problems


def _ci_steps(text):
    """提取 CI 的 run 步骤行号与命令。"""
    return [(i, line.split("run:", 1)[1].strip())
            for i, line in enumerate(text.splitlines(), 1) if line.strip().startswith("run:")]


def _ci_errors(ci_text, guard):
    """两平台 native job、显式步骤与 run 步骤检查（纯函数）。"""
    if ci_text is None:
        return ["%s: required file is missing" % CI_REL], []
    problems = []
    lines = ci_text.splitlines()
    steps = _ci_steps(ci_text)
    if guard is not None and hasattr(guard, "is_blocked"):
        for line_no, command in steps:
            if guard.is_blocked(command):
                problems.append("%s:%d: remote-syncing command found in CI run step" % (CI_REL, line_no))
    explicit = next((i for i, line in enumerate(lines) if line.strip() == "- name: %s" % CI_STEP_NAME), None)
    if explicit is None:
        problems.append("%s: explicit native image config gate step is missing" % CI_REL)
    else:
        following = lines[explicit + 1].strip() if explicit + 1 < len(lines) else ""
        if not following.startswith("run:") or GATE_REL not in following:
            problems.append("%s: explicit gate step does not run the native image config check" % CI_REL)
    for job in NATIVE_JOBS:
        if "%s:" % job not in ci_text:
            problems.append("%s: native CI job %s is missing" % (CI_REL, job))
    if ci_text.count("./gradlew nativeCompile") < len(NATIVE_JOBS):
        problems.append("%s: not every native CI job runs nativeCompile" % CI_REL)
    if "fetch-depth: 0" not in ci_text or CI_FETCH_COMMENT not in ci_text:
        problems.append("%s: full-history checkout comment is missing" % CI_REL)
    if ci_text.count("run: python tools/check_all.py") < 2 or "verify-windows:" not in ci_text:
        problems.append("%s: conventions and verify-windows must share the same check entry point" % CI_REL)
    return problems, steps


def _server_errors(texts, ci_text, metadata):
    """服务器 native 产物线的接线、元数据与 CI job 检查（纯函数）。"""
    problems = []
    for rel, marker, label in SERVER_BUILD_MARKERS:
        text = texts.get(rel)
        if text is None:
            problems.append("%s: required file is missing" % rel)
        elif marker not in text:
            problems.append("%s: missing server native wiring (%s)" % (rel, label))
    if ci_text is None:
        problems.append("%s: required file is missing" % CI_REL)
    else:
        if "%s:" % SERVER_NATIVE_JOB not in ci_text:
            problems.append("%s: server native CI job %s is missing" % (CI_REL, SERVER_NATIVE_JOB))
        if SERVER_NATIVE_TASKS not in ci_text:
            problems.append("%s: server native CI tasks are missing" % CI_REL)
    checked = set()
    for name, marker, label in SERVER_METADATA_MARKERS:
        rel = "%s/%s" % (SERVER_CONFIG_DIR_REL, name)
        if rel not in metadata:
            problems.append("%s: required server metadata file is missing" % rel)
            continue
        if marker not in metadata[rel]:
            problems.append("%s: missing server metadata item (%s)" % (rel, label))
        if name.endswith(".json") and name not in checked:
            checked.add(name)
            try:
                json.loads(metadata[rel])
            except ValueError as exc:
                problems.append("%s: invalid JSON: %s" % (rel, exc))
    return problems


def _boundary_errors(guard, settings):
    """Git 操作边界未被 AOT 改动削弱（纯函数）。"""
    problems = []
    if guard is None or not hasattr(guard, "is_blocked"):
        return ["%s: guard module is missing" % GUARD_REL]
    for command in ("git push origin main", "git fetch --all", "gh pr create"):
        if not guard.is_blocked(command):
            problems.append("%s: blocked remote command is no longer detected: %s" % (GUARD_REL, command))
    if not settings:
        problems.append("%s: settings file is missing or invalid" % SETTINGS_REL)
        return problems
    deny = settings.get("permissions", {}).get("deny", [])
    for entry in DENY_SAMPLES:
        if entry not in deny:
            problems.append("%s: deny entry is missing: %s" % (SETTINGS_REL, entry))
    return problems


def _frozen_text_errors(texts):
    """冻结规范文本的标记检查（纯函数）。"""
    problems = []
    for rel, marker, label in FROZEN_MARKERS:
        text = texts.get(rel)
        if text is None:
            problems.append("%s: frozen file is missing" % rel)
        elif marker not in text:
            problems.append("%s: frozen statement was changed (%s)" % (rel, label))
    return problems


def _frozen_diff_errors(root):
    """相对基线确认冻结文件未被改动，基线不可解析时不阻断。"""
    base = subprocess.run(["git", "-C", str(root), "rev-parse", "--verify", "origin/main"],
                          capture_output=True)
    if base.returncode != 0:
        return []
    frozen = list(FROZEN_CHECKS) + [HOTSWAP_SPEC_REL, ADR0002_REL]
    result = subprocess.run(["git", "-C", str(root), "diff", "--name-only", "origin/main", "--"] + frozen,
                            capture_output=True)
    changed = [line for line in result.stdout.decode("utf-8", errors="replace").splitlines() if line.strip()]
    return ["%s: frozen file changed relative to origin/main" % rel for rel in changed]


def _autocrlf(root):
    """与 check_encoding.py 同口径判断是否需要把 CRLF 还原成 LF。"""
    result = subprocess.run(["git", "-C", str(root), "config", "--get", "core.autocrlf"],
                            capture_output=True)
    return result.returncode == 0 and result.stdout.decode("ascii", errors="replace").strip().lower() == "true"


def _encoding_errors(files, normalize):
    """新增配置文件的编码基线检查（纯函数）。"""
    problems = []
    for rel, data in sorted(files.items()):
        if data.startswith(b"\xef\xbb\xbf"):
            problems.append("%s: UTF-8 BOM found" % rel)
            data = data[3:]
        if b"\r\n" in data:
            if normalize:
                data = data.replace(b"\r\n", b"\n")
            else:
                problems.append("%s: CRLF line ending found" % rel)
        if data and not data.endswith(b"\n"):
            problems.append("%s: missing final newline" % rel)
        try:
            text = data.decode("utf-8")
        except UnicodeDecodeError:
            problems.append("%s: not valid UTF-8" % rel)
            continue
        for line_no, line in enumerate(text.split("\n"), 1):
            if line != line.rstrip():
                problems.append("%s:%d: trailing whitespace" % (rel, line_no))
    return problems


def _self_test(texts, ci_text, guard, settings, metadata, config_bytes, normalize):
    """每个门禁维度的真红/真绿自测：完整配置通过，削弱样本必须被点名。"""
    failures = []
    cases = 0

    def expect_clean(label, problems):
        nonlocal cases
        cases += 1
        if problems:
            failures.append("self-test: intact %s should produce no errors" % label)

    def expect_hit(label, problems, token):
        nonlocal cases
        cases += 1
        if not any(token in problem for problem in problems):
            failures.append("self-test: weakened %s was not detected" % label)

    expect_clean("authority text", _text_errors(texts))
    weakened = dict(texts)
    weakened[CODEBUDDY_REL] = (texts.get(CODEBUDDY_REL) or "").replace(AUTHORITY_MARKERS[0][1], "")
    expect_hit("authority text", _text_errors(weakened), "AOT authority section")
    weakened = dict(texts)
    weakened[CODEBUDDY_REL] = (texts.get(CODEBUDDY_REL) or "").replace("helper-free", "")
    expect_hit("authority text", _text_errors(weakened), "helper-free dependency line")
    weakened = dict(texts)
    weakened[CODEBUDDY_REL] = (texts.get(CODEBUDDY_REL) or "").replace("graalvmNative.agent", "")
    expect_hit("authority text", _text_errors(weakened), "tracing agent metadata line")

    expect_clean("build wiring", _build_errors(texts))
    weakened = dict(texts)
    weakened[DESKTOP_BUILD_REL] = (texts.get(DESKTOP_BUILD_REL) or "").replace("'--no-fallback'", "")
    expect_hit("build wiring", _build_errors(weakened), "no fallback argument")
    weakened = dict(texts)
    weakened[DESKTOP_BUILD_REL] = (texts.get(DESKTOP_BUILD_REL) or "").replace("agent {", "")
    expect_hit("build wiring", _build_errors(weakened), "tracing agent wiring")
    weakened = dict(texts)
    weakened[DESKTOP_BUILD_REL] = (texts.get(DESKTOP_BUILD_REL) or "").replace(
        "mergeWithExisting = true", "")
    expect_hit("build wiring", _build_errors(weakened), "merge with existing config")
    weakened = dict(texts)
    weakened[DESKTOP_BUILD_REL] = (texts.get(DESKTOP_BUILD_REL) or "").replace(
        "excludedModules.addAll", "")
    expect_hit("build wiring", _build_errors(weakened), "Netty metadata repository exclusion")
    weakened = dict(texts)
    weakened[DESKTOP_BUILD_REL] = (texts.get(DESKTOP_BUILD_REL) or "").replace(
        "'--diagnostics-mode'", "")
    expect_hit("build wiring", _build_errors(weakened), "diagnostics mode argument")

    expect_clean("version lines", _version_errors(texts.get(ROOT_BUILD_REL)))
    expect_hit("version lines", _version_errors((texts.get(ROOT_BUILD_REL) or "").replace(
        VERSION_MARKERS[0], "")), "missing version line")
    injected = (texts.get(ROOT_BUILD_REL) or "") + "\n        svmHelperVersion = '2.0.1'\n"
    expect_hit("helper residue", _version_errors(injected), "helper dependency residue")

    expect_clean("gap detection", _gap_errors(texts))
    weakened = dict(texts)
    weakened[DESKTOP_BUILD_REL] = (texts.get(DESKTOP_BUILD_REL) or "").replace(
        "io.netty:netty-buffer", "")
    expect_hit("gap detection", _gap_errors(weakened), "missing Netty exclusion")
    weakened = dict(texts)
    weakened[DESKTOP_BUILD_REL] = (texts.get(DESKTOP_BUILD_REL) or "").replace(
        "runGameNetwork", "")
    expect_hit("gap detection", _gap_errors(weakened), "missing tracing agent path")
    weakened = dict(texts)
    weakened[DESKTOP_BUILD_REL] = (texts.get(DESKTOP_BUILD_REL) or "").replace(
        "com.etheller.warsmash.util.WarsmashConstants", "")
    expect_hit("gap detection", _gap_errors(weakened), "missing runtime initialization class")
    weakened = dict(texts)
    weakened[ROOT_BUILD_REL] = (texts.get(ROOT_BUILD_REL) or "").replace(
        "nettyVersion = '4.2.21.Final'", "nettyVersion = '4.3.0.Final'")
    expect_hit("gap detection", _gap_errors(weakened), "compatibility review required")

    expect_clean("metadata manifests", _metadata_errors(metadata))
    weakened = dict(metadata)
    key = "%s/reachability-metadata.json" % CONFIG_DIR_REL
    if key in weakened:
        weakened[key] = weakened[key].replace("BLPReaderSpi", "")
    expect_hit("metadata manifests", _metadata_errors(weakened), "ImageIO reader provider")
    missing = dict(metadata)
    missing.pop("%s/proxy-config.json" % CONFIG_DIR_REL, None)
    expect_hit("metadata manifests", _metadata_errors(missing), "required metadata file is missing")
    weakened = dict(metadata)
    if key in weakened:
        weakened[key] = weakened[key].replace("java.awt.Toolkit", "")
    expect_hit("metadata manifests", _metadata_errors(weakened), "AWT Toolkit reflection")
    readme_key = "%s/README.md" % CONFIG_DIR_REL
    weakened = dict(metadata)
    if readme_key in weakened:
        weakened[readme_key] = weakened[readme_key].replace("networking", "")
    expect_hit("metadata manifests", _metadata_errors(weakened), "networking path marker")
    weakened = dict(metadata)
    if key in weakened:
        weakened[key] = weakened[key].replace("com.badlogic.gdx.graphics.g2d.GlyphLayout$GlyphRun", "")
    expect_hit("metadata manifests", _metadata_errors(weakened), "GlyphRun pool reflection")
    classic_key = "%s/reflect-config.json" % CONFIG_DIR_REL
    weakened = dict(metadata)
    if classic_key in weakened:
        weakened[classic_key] = weakened[classic_key].replace(
            "com.badlogic.gdx.graphics.g2d.GlyphLayout$GlyphRun", "")
    expect_hit("metadata manifests", _metadata_errors(weakened), "GlyphRun pool constructor entry")
    weakened = dict(metadata)
    if key in weakened:
        weakened[key] = weakened[key].replace("java.awt.image.Raster", "")
    expect_hit("metadata manifests", _metadata_errors(weakened), "AWT Raster JNI fields")
    weakened = dict(metadata)
    if key in weakened:
        weakened[key] = weakened[key].replace("sampleModelTranslateX", "")
    expect_hit("metadata manifests", _metadata_errors(weakened), "AWT Raster JNI field set")
    weakened = dict(metadata)
    if key in weakened:
        weakened[key] = weakened[key].replace("java.nio.ByteBuffer", "")
    expect_hit("metadata manifests", _metadata_errors(weakened), "LWJGL JNI ByteBuffer bridge methods")
    weakened = dict(metadata)
    if key in weakened:
        weakened[key] = weakened[key].replace("java.awt.GraphicsEnvironment", "")
    expect_hit("metadata manifests", _metadata_errors(weakened),
               "Linux AWT GraphicsEnvironment JNI entry")

    expect_clean("server native wiring", _server_errors(texts, ci_text, metadata))
    weakened = dict(texts)
    weakened[SERVER_BUILD_REL] = (texts.get(SERVER_BUILD_REL) or "").replace(
        "create('gameServer')", "")
    expect_hit("server native wiring", _server_errors(weakened, ci_text, metadata),
               "game server binary")
    expect_hit("server native wiring", _server_errors(
        texts, (ci_text or "").replace("server-native-linux:", ""), metadata),
        "server native CI job")
    server_key = "%s/reachability-metadata.json" % SERVER_CONFIG_DIR_REL
    weakened = dict(metadata)
    if server_key in weakened:
        weakened[server_key] = weakened[server_key].replace("io.netty", "")
    expect_hit("server native wiring", _server_errors(texts, ci_text, weakened),
               "Netty reflection entry")

    ci_problems, _ = _ci_errors(ci_text, guard)
    expect_clean("CI config", ci_problems)
    expect_hit("CI config", _ci_errors((ci_text or "").replace(CI_STEP_NAME, ""), guard)[0],
               "explicit native image config gate step is missing")
    expect_hit("CI config", _ci_errors((ci_text or "").replace("native-linux:", ""), guard)[0],
               "native CI job native-linux is missing")

    expect_clean("git boundary", _boundary_errors(guard, settings))
    weakened_settings = json.loads(json.dumps(settings)) if settings else {}
    deny = weakened_settings.get("permissions", {}).get("deny", [])
    if DENY_SAMPLES[0] in deny:
        deny.remove(DENY_SAMPLES[0])
    expect_hit("git boundary", _boundary_errors(guard, weakened_settings), "deny entry is missing")

    expect_clean("frozen specs", _frozen_text_errors(texts))
    weakened = dict(texts)
    weakened[HOTSWAP_SPEC_REL] = (texts.get(HOTSWAP_SPEC_REL) or "").replace(
        "structurally compatible with JVM hot-update", "")
    expect_hit("frozen specs", _frozen_text_errors(weakened), "hot-swap spec purpose")

    expect_clean("encoding baseline", _encoding_errors(config_bytes, normalize))
    if config_bytes:
        first = sorted(config_bytes)[0]
        broken = dict(config_bytes)
        broken[first] = b"\xef\xbb\xbf" + config_bytes[first]
        expect_hit("encoding baseline", _encoding_errors(broken, normalize), "UTF-8 BOM found")

    return failures, cases


def run(root):
    errors, notes = [], []
    rels = set(rel for rel, _, _ in AUTHORITY_MARKERS) | set(rel for rel, _, _ in BUILD_MARKERS)
    rels |= set(rel for rel, _, _ in FROZEN_MARKERS)
    rels |= {ROOT_BUILD_REL, SERVER_BUILD_REL, CI_REL, SETTINGS_REL, GATE_REL}
    texts = {}
    for rel in sorted(rels):
        texts[rel] = _read_text(root, rel, errors)
    guard = _guard_module(root)
    settings = None
    settings_path = root / SETTINGS_REL
    if settings_path.is_file():
        try:
            settings = json.loads(settings_path.read_text(encoding="utf-8"))
        except ValueError as exc:
            errors.append("%s: invalid JSON: %s" % (SETTINGS_REL, exc.msg))
    metadata = {}
    config_bytes = {}
    for config_dir in (root / CONFIG_DIR_REL, root / SERVER_CONFIG_DIR_REL):
        for path in sorted(config_dir.glob("*")) if config_dir.is_dir() else []:
            if path.is_file():
                rel = path.relative_to(root).as_posix()
                config_bytes[rel] = path.read_bytes()
                metadata[rel] = path.read_text(encoding="utf-8", errors="replace")
    for rel in FROZEN_CHECKS:
        if not (root / rel).is_file():
            errors.append("%s: frozen check script is missing" % rel)
    normalize = _autocrlf(root)

    errors.extend(_text_errors(texts))
    errors.extend(_build_errors(texts))
    errors.extend(_version_errors(texts.get(ROOT_BUILD_REL)))
    errors.extend(_gap_errors(texts))
    errors.extend(_metadata_errors(metadata))
    errors.extend(_server_errors(texts, texts.get(CI_REL), metadata))
    ci_problems, steps = _ci_errors(texts.get(CI_REL), guard)
    errors.extend(ci_problems)
    errors.extend(_boundary_errors(guard, settings))
    errors.extend(_frozen_text_errors(texts))
    errors.extend(_frozen_diff_errors(root))
    errors.extend(_encoding_errors(config_bytes, normalize))

    failures, cases = _self_test(texts, texts.get(CI_REL), guard, settings, metadata, config_bytes, normalize)
    errors.extend(failures)

    gap_items = len(COMPATIBILITY_RULES) + len(AGENT_PATH_MARKERS) + len(RUNTIME_INIT_CLASSES)
    inspected = (len(AUTHORITY_MARKERS) + len(BUILD_MARKERS) + len(VERSION_MARKERS)
                 + len(METADATA_FILES) + len(METADATA_MARKERS) + len(NATIVE_JOBS)
                 + len(SERVER_BUILD_MARKERS) + len(SERVER_METADATA_MARKERS) + 1
                 + len(FROZEN_CHECKS) + len(FROZEN_MARKERS) + len(GATE_DIMENSIONS)
                 + len(DENY_SAMPLES) + len(steps) + len(config_bytes) + gap_items + cases)
    notes.append("%d native image items inspected: %d authority markers, %d build markers, %d version lines, "
                 "%d metadata files, %d metadata markers, %d native jobs, %d server build markers, "
                 "%d server metadata markers, %d server CI job, %d frozen checks, "
                 "%d gate dimensions, %d CI run steps, %d encoding files, %d gap detection items, %d self-test cases"
                 % (inspected, len(AUTHORITY_MARKERS), len(BUILD_MARKERS), len(VERSION_MARKERS),
                    len(METADATA_FILES), len(METADATA_MARKERS), len(NATIVE_JOBS),
                    len(SERVER_BUILD_MARKERS), len(SERVER_METADATA_MARKERS), 1, len(FROZEN_CHECKS),
                    len(GATE_DIMENSIONS), len(steps), len(config_bytes), gap_items, cases))
    return errors, notes


if __name__ == "__main__":
    errs, nts = run(Path(__file__).resolve().parents[2])
    for line in nts:
        print(line)
    for line in errs:
        print("ERROR: " + line)
    raise SystemExit(1 if errs else 0)
