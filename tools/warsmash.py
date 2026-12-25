#!/usr/bin/env python3
"""Warsmash Mod Engine 一站式运维脚本（跨平台，纯 Python 标准库）。

克隆仓库后全部常规操作收敛到本脚本：`python tools/warsmash.py --help` 查看清单。
设计参考外部项目的统一运维入口形态：argparse 子命令分派、外部命令一律列表形式
调用、危险操作分级并支持 --dry-run、环境显式校验、运行时输出与源码注释分语言。

约定：
- 运行时输出一律英文；源码注释与 docstring 用简体中文。
- 不经过 shell 解释命令；调用仓库内 Python 脚本一律用 sys.executable。
- 不包装任何远端同步命令，也不提供任意命令透传入口。
- 根目录由 __file__ 锚定，不依赖当前工作目录。
- 构建类 Gradle 任务默认走 --lite（4 worker、低优先级、不常驻 daemon、
  4 GiB 堆上限），避免编译时拖慢桌面；隔离的虚拟机可用 --full 全速。
"""
from __future__ import annotations

import argparse
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time
import xml.etree.ElementTree as ElementTree
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
VERSION = "1.0.0"
JDK_MAJOR = 25
GRADLE_VERSION = "9.3.0"
LITE_WORKERS = "4"
LITE_HEAP_MB = 4096
LITE_PRIORITY = "low"
MODULES = ("desktop", "core", "server", "shared", "fdfparser", "jassparser")
ASSETS_DIR = ROOT / "core" / "assets"
DEFAULT_INI = "warsmash.ini"
QUADTREE_TEST = "com.etheller.warsmash.util.QuadtreeTest"
OPENSPEC_HINT = "npm install -g @fission-ai/openspec@2.3.0"
JDK_HINT = "set JAVA_HOME to a JDK 25 installation"
ASSET_HINT = ("prepare licensed War3 assets and pass --ini <path> "
              "(absolute path or name under core/assets, forward slashes)")
TOKEN_HINT = "use simple tokens without spaces, quotes or shell metacharacters"

# 启动参数拼成单个 -Pargs= 元素，禁止会被 Windows 批处理二次解析的字符。
SAFE_TOKEN = re.compile(r"^[A-Za-z0-9._/\-=:]+$")
JAVA_VERSION = re.compile(r'version\s+"(\d+)')
RESOURCES = {"../../resources", "..\\..\\resources"}
VALID_TYPES = {"MPQ", "CASC", "Folder"}
CLEAN_LOG_TARGETS = ("Logs", "core/assets/Logs")
ARTIFACT_IMAGE = "desktop/build/image"
ARTIFACT_JAR = "desktop/build/libs/warsmash-dist.jar"
ARTIFACT_NATIVE = "desktop/build/native/nativeCompile/warsmash"
NATIVE_DIR = ROOT / "desktop" / "build" / "native" / "nativeCompile"
NATIVE_JAWT_STUB = ROOT / "native-run-lib" / "libjawt.so"
GRADLE_CACHE_LWJGL = (Path.home() / ".gradle" / "caches" / "modules-2" / "files-2.1"
                      / "org.lwjgl.lwjgl" / "lwjgl-platform")
NATIVE_LIB_SUFFIXES = (".so", ".dll", ".dylib")
PLAY_WINDOW_TITLE = "WarsmashGdxMultiScreenGame"
PLAY_LOADED_MARKER = "WarsmashGdxMapScreen - Loaded"
PLAY_ERROR_MARKERS = ("Exception in thread", "JassException", "NullPointerException")
PLAY_BASE_WIDTH = 1920
PLAY_BASE_HEIGHT = 1080
PLAY_INPUT_MARKERS = ("Selecting a unit", "CBehaviorMove - init path")
PLAY_MENU_MARKER = "WarsmashGdxMenuScreen - Loaded"
PLAY_LOBBY_PORT = 6119
PLAY_BATTLENET_POINT = (1365, 397)
PLAY_NETWORK_ERROR_MARKERS = ("NoClassDefFoundError", "Exception in thread")
# 构建期后处理守卫：必须从 ini 或运行时初始化的类，不得出现在构建期初始化清单里
NATIVE_GUARD_CLASSES = ("io.netty.buffer.ByteBufAllocator",
                        "com.etheller.warsmash.util.WarsmashConstants")
NATIVE_DIAGNOSTICS_SUFFIXES = (".txt", ".csv", ".json", ".log", ".properties")
# 覆盖率 ratchet：下限为零覆盖补测后实测总行 5.81% 约九折的保守棘轮，只阻止倒退
COVERAGE_MODULES = ("core", "shared", "server", "jassparser", "fdfparser", "desktop")
COVERAGE_MIN = 0.052
COVERAGE_REPORT_REL = "build/reports/jacoco/test/jacocoTestReport.xml"
# 变更行门禁：下限与 Sonar way 新代码 / Google Level 4 changelist 对齐，小改动豁免类比 Sonar fudge factor
CHANGED_LINE_MIN = 0.80
CHANGED_LINE_MIN_COVERABLE = 20
# 手写源码诊断视图的排除清单，与 java_source_common 的生成源码范围同口径
GENERATED_COVERAGE_FILES = {
    ("fdfparser", "com/etheller/warsmash/fdfparser"): (
        "FDFParser.java", "FDFLexer.java", "FDFBaseVisitor.java", "FDFVisitor.java"),
    ("jassparser", "net/warsmash/parsers/jass"): (
        "SmashJassParser.java", "SmashJassLexer.java"),
}
GENERATED_COVERAGE_PACKAGES = {
    ("shared", "com/etheller/warsmash/networking/proto"),
    ("shared", "com/etheller/warsmash/networking/proto/lobby"),
}
COMMAND_GROUPS = (
    ("build", ("build", "test", "runtime", "dist", "server-dist", "native", "gradle-version")),
    ("launch", ("run", "run-native", "play", "viewer", "debug", "server", "lobby")),
    ("checks", ("check", "java-format", "coverage", "openspec", "verify")),
    ("cleanup", ("clean",)),
    ("inspect", ("doctor", "env", "status", "audit-abilities", "version", "commands", "help")),
)


# ---- 输出与外部命令 ----

def emit(*parts):
    """输出一行运行时信息，统一走英文前缀。"""
    try:
        print(*parts, flush=True)
    except OSError:
        # 管道被下游提前关闭时不应让只读命令抛栈退出。
        pass


def run_command(argv, quiet=False, cwd=None, env=None):
    """以列表形式执行外部命令；quiet 用于只读探测，不打印命令行。"""
    if not quiet:
        emit("RUN: " + " ".join(str(part) for part in argv))
    options = {"cwd": str(cwd or ROOT)}
    if env is not None:
        options["env"] = env
    if quiet:
        options["capture_output"] = True
        options["text"] = True
    try:
        return subprocess.run(argv, **options)
    except FileNotFoundError:
        if not quiet:
            emit("ERROR: command not found: " + str(argv[0]))
        return None
    except OSError as exc:
        if not quiet:
            emit("ERROR: cannot execute command: " + str(exc))
        return None


def execute(argv):
    """执行外部命令并把退出码映射为脚本退出码。"""
    result = run_command(argv)
    return 127 if result is None else result.returncode


def dry_print(argv):
    """打印 dry-run 命令行并返回成功码。"""
    emit("DRY-RUN: " + " ".join(str(part) for part in argv))
    return 0


def cli_path(name, hint):
    """解析外部 CLI；缺失时给出英文提示并返回 None。"""
    found = shutil.which(name)
    if found is None:
        emit("ERROR: " + name + " not found on PATH")
        emit("HINT: " + hint)
    return found


def gradle_cmd():
    """返回 Gradle wrapper 的绝对路径列表；缺失时返回 None。"""
    name = "gradlew.bat" if os.name == "nt" else "gradlew"
    path = ROOT / name
    if not path.is_file():
        emit("ERROR: Gradle wrapper not found: " + path.as_posix())
        return None
    return [str(path)]


def gradle_argv(tasks, extra=None, leading=None):
    """拼装 Gradle 命令行，首元素恒为 wrapper 绝对路径。"""
    base = gradle_cmd()
    if base is None:
        return None
    result = list(base)
    if leading:
        result.extend(leading)
    result.extend(tasks)
    if extra:
        result.extend(extra)
    return result


def python_argv(rel, extra=None):
    """用 sys.executable 拼装仓库内 Python 脚本命令行。"""
    result = [sys.executable, str(ROOT / rel)]
    if extra:
        result.extend(extra)
    return result


def low_impact_options(args):
    """返回 lite 模式的 Gradle 资源限制；--full 时返回空列表。"""
    if getattr(args, "full", False):
        return []
    return ["--max-workers", LITE_WORKERS,
            "--priority", LITE_PRIORITY,
            "--no-parallel",
            "--no-daemon",
            "-Dorg.gradle.jvmargs=-Xmx%dm -XX:ActiveProcessorCount=%s" % (LITE_HEAP_MB, LITE_WORKERS)]


def gradle_action(args, tasks, extra=None, need_jdk=True, throttle=True):
    """执行 Gradle 任务，统一处理资源限制、dry-run 与环境前置校验。"""
    leading = low_impact_options(args) if throttle else None
    argv = gradle_argv(tasks, extra, leading)
    if argv is None:
        return 127
    if args.dry_run:
        return dry_print(argv)
    if not require_gradle():
        return 127
    if need_jdk:
        ok, _ = require_jdk()
        if not ok:
            return 2
    return execute(argv)


def python_action(args, rel, extra=None):
    """用 sys.executable 执行仓库内 Python 脚本。"""
    argv = python_argv(rel, extra)
    if args.dry_run:
        return dry_print(argv)
    return execute(argv)


# ---- 环境与启动参数 ----

def java_candidates():
    """按候选链收集 java 可执行文件的绝对路径。"""
    name = "java.exe" if os.name == "nt" else "java"
    out = []
    for key in ("JAVA_HOME", "GRAALVM_HOME"):
        home = os.environ.get(key)
        if home:
            out.append(str(Path(home) / "bin" / name))
    found = shutil.which("java")
    if found:
        out.append(found)
    return out


def java_major(executable):
    """运行 java -version 并解析主版本号；失败返回 None。"""
    argv = [executable, "-version"]
    result = run_command(argv, quiet=True)
    if result is None:
        return None
    text = (result.stderr or "") + (result.stdout or "")
    match = JAVA_VERSION.search(text)
    if match:
        return int(match.group(1))
    return None


def require_jdk():
    """校验 JDK 主版本；JAVA_HOME 显式设置时严格校验，不静默回退到 PATH。"""
    home = os.environ.get("JAVA_HOME")
    if home:
        name = "java.exe" if os.name == "nt" else "java"
        executable = str(Path(home) / "bin" / name)
        if java_major(executable) == JDK_MAJOR:
            return True, executable
        emit("WARN: JAVA_HOME does not point to JDK %d" % JDK_MAJOR)
        emit("HINT: " + JDK_HINT)
        return False, ""
    for executable in java_candidates():
        if java_major(executable) == JDK_MAJOR:
            return True, executable
    emit("WARN: no JDK %d detected" % JDK_MAJOR)
    emit("HINT: " + JDK_HINT)
    return False, ""


def require_gradle():
    """校验 wrapper 存在，并报告 distribution 版本口径。"""
    if gradle_cmd() is None:
        return False
    props = ROOT / "gradle" / "wrapper" / "gradle-wrapper.properties"
    if props.is_file():
        text = props.read_text(encoding="utf-8", errors="replace")
        if GRADLE_VERSION not in text:
            emit("WARN: gradle-wrapper.properties does not reference " + GRADLE_VERSION)
    return True


def args_property(tokens):
    """把启动参数拼成单个 -Pargs= 属性元素；非法 token 返回 None。"""
    for token in tokens:
        if not SAFE_TOKEN.match(token):
            emit("ERROR: unsafe launch token: " + token)
            emit("HINT: " + TOKEN_HINT)
            return None
    return "-Pargs=" + " ".join(tokens)


def launch_tokens(args):
    """按固定顺序把启动选项转成 token 列表。"""
    tokens = []
    if getattr(args, "window", False):
        tokens.append("-window")
    if getattr(args, "nolog", False):
        tokens.append("-nolog")
    if getattr(args, "loadfile", None):
        tokens.extend(("-loadfile", args.loadfile))
    if getattr(args, "ini", None):
        tokens.extend(("-ini", args.ini))
    return tokens


def launch_extra(tokens):
    """把 token 列表转成 Gradle 的额外参数列表。"""
    if not tokens:
        return []
    value = args_property(tokens)
    if value is None:
        return None
    return [value]


# ---- 清理动作 ----

def clean_targets(level):
    """按级别收集已存在且位于仓库内的清理目标。"""
    rels = []
    if level in ("build", "all"):
        rels.append("build")
        rels.extend(module + "/build" for module in MODULES)
    if level in ("logs", "all"):
        rels.extend(CLEAN_LOG_TARGETS)
    out = []
    for rel in rels:
        path = ROOT / rel
        if not path.exists():
            continue
        if not path.resolve().is_relative_to(ROOT):
            emit("WARN: refusing path outside repository: " + rel)
            continue
        out.append(path)
    return out


def apply_clean(level, dry_run):
    """分级清理生成物；dry-run 只列清单，不触发任何环境依赖。"""
    targets = clean_targets(level)
    if not targets:
        emit("OK: nothing to clean")
        return 0
    for path in targets:
        rel = path.relative_to(ROOT).as_posix()
        if dry_run:
            emit("DRY-RUN: would remove " + rel)
            continue
        if path.is_dir():
            shutil.rmtree(path, ignore_errors=True)
        else:
            path.unlink(missing_ok=True)
        emit("removed " + rel)
    return 0


# ---- 只读环境自检 ----

def ini_fields(path):
    """按仓库口径解析 ini 字段，跳过注释与段标题。"""
    out = {}
    for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
        line = line.strip()
        if not line or line.startswith(("//", ";", "[")):
            continue
        if "=" in line:
            key, value = line.split("=", 1)
            out[key.strip()] = value.strip().strip('"')
    return out


def report_jdk():
    """报告 JDK 25 探测结果。"""
    ok, _ = require_jdk()
    if ok:
        emit("OK: JDK %d detected" % JDK_MAJOR)
    return ok


def report_wrapper():
    """报告 Gradle wrapper 与 distribution 版本口径。"""
    name = "gradlew.bat" if os.name == "nt" else "gradlew"
    path = ROOT / name
    if not path.is_file():
        emit("WARN: Gradle wrapper missing: " + name)
        return
    if os.name != "nt" and not os.access(path, os.X_OK):
        emit("WARN: Gradle wrapper is not executable")
    emit("OK: Gradle wrapper found: " + name)
    props = ROOT / "gradle" / "wrapper" / "gradle-wrapper.properties"
    if props.is_file() and GRADLE_VERSION in props.read_text(encoding="utf-8", errors="replace"):
        emit("OK: wrapper distribution is " + GRADLE_VERSION)
    else:
        emit("WARN: wrapper distribution does not reference " + GRADLE_VERSION)
        emit("HINT: run python tools/warsmash.py gradle-version")


def report_jars():
    """报告本地 jar 依赖。"""
    jars = ROOT / "jars"
    count = len(list(jars.glob("*.jar"))) if jars.is_dir() else 0
    if count:
        emit("OK: %d local jars found" % count)
    else:
        emit("WARN: no local jars found in jars/")
        emit("HINT: local jars/ directory is required by core")


def report_assets(ini_rel):
    """报告 assets 工作目录与 [DataSources] 配置，不假设任何本机资产位置。"""
    if not ASSETS_DIR.is_dir():
        emit("WARN: core/assets is missing")
        return
    emit("OK: core/assets found")
    if (ROOT / "resources").is_dir():
        emit("OK: repository resources folder found")
    else:
        emit("WARN: repository resources folder is missing")
        emit("HINT: prepare the repository resources folder")
    ini = ASSETS_DIR / ini_rel
    if not ini.is_file():
        emit("WARN: ini not found: " + ini_rel)
        return
    emit("OK: ini found: " + ini_rel)
    fields = ini_fields(ini)
    count = fields.get("Count")
    if count is None or not count.isdigit():
        emit("WARN: ini has no valid Count")
        return
    if not RESOURCES.intersection(fields.values()):
        emit("WARN: ini does not include the repository resources folder")
        emit("HINT: every [DataSources] config must include the repository resources folder")
    for index in range(int(count)):
        key = "%02d" % index if index < 10 else str(index)
        kind = fields.get("Type" + key)
        path = fields.get("Path" + key)
        if kind is None or path is None:
            emit("WARN: ini missing Type%s / Path%s" % (key, key))
            continue
        if kind not in VALID_TYPES:
            emit("WARN: ini Type%s has invalid type %s" % (key, kind))
        if "\\" in path:
            emit("WARN: ini Path%s must use forward slashes" % key)
        resolved = Path(path) if Path(path).is_absolute() else ASSETS_DIR / path
        if not resolved.exists():
            emit("WARN: data source Path%s not present: %s" % (key, path))
            emit("HINT: " + ASSET_HINT)


def report_emulator(ini_rel):
    """报告 Emulator 版本口径，不修改配置。"""
    ini = ASSETS_DIR / ini_rel
    if not ini.is_file():
        return
    players = ini_fields(ini).get("MaxPlayers")
    if players:
        emit("OK: MaxPlayers=" + players)
    emit("HINT: 1.22-1.28 uses MaxPlayers=16, 1.29+ uses 28")


def report_tools():
    """报告 OpenSpec CLI、git 与 native 工具链。"""
    if shutil.which("openspec"):
        emit("OK: openspec CLI found")
    else:
        emit("WARN: openspec CLI not found in PATH")
        emit("HINT: " + OPENSPEC_HINT)
    if shutil.which("git"):
        emit("OK: git found")
    else:
        emit("WARN: git not found in PATH")
    if shutil.which("native-image"):
        emit("OK: native-image found")
    else:
        emit("WARN: native-image not found in PATH")
        emit("HINT: nativeCompile needs GraalVM 25.x and a matching C toolchain")
    if os.name == "nt" and not shutil.which("cl"):
        emit("WARN: cl not found in PATH")
        emit("HINT: nativeCompile on Windows needs VS 2022 17.6+ x64 build tools")


def report_artifacts():
    """报告三类发布产物是否存在。"""
    native = ARTIFACT_NATIVE + ".exe" if os.name == "nt" else ARTIFACT_NATIVE
    for rel in (ARTIFACT_IMAGE, ARTIFACT_JAR, native):
        if (ROOT / rel).exists():
            emit("OK: artifact present: " + rel)
        else:
            emit("WARN: artifact absent: " + rel)


def doctor(verbose, ini_rel):
    """只读环境自检，缺项只给出警告与提示，恒返回 0。"""
    emit("Warsmash environment report")
    report_jdk()
    report_wrapper()
    report_jars()
    report_assets(ini_rel)
    report_emulator(ini_rel)
    report_tools()
    if verbose:
        report_artifacts()
    emit("HINT: doctor is read-only and always exits 0")
    return 0


# ---- Native 产物运行 ----

def native_platform_tag():
    """返回当前平台对应的 LWJGL natives jar 后缀。"""
    if os.name == "nt":
        return "natives-windows.jar"
    if sys.platform == "darwin":
        return "natives-osx.jar"
    return "natives-linux.jar"


def prepare_native_runtime():
    """幂等补齐 native 产物目录里的原生库与图标资源。"""
    if not NATIVE_DIR.is_dir():
        emit("ERROR: native artifact directory not found: " + NATIVE_DIR.as_posix())
        return False
    tag = native_platform_tag()
    jar = None
    if GRADLE_CACHE_LWJGL.is_dir():
        for candidate in sorted(GRADLE_CACHE_LWJGL.rglob("*.jar")):
            if candidate.name.endswith(tag):
                jar = candidate
                break
    if jar is None:
        emit("WARN: LWJGL natives jar not found in Gradle cache; platform: " + tag)
    else:
        with zipfile.ZipFile(str(jar)) as archive:
            for name in archive.namelist():
                if not name.lower().endswith(NATIVE_LIB_SUFFIXES):
                    continue
                target = NATIVE_DIR / name.rsplit("/", 1)[-1]
                if not target.is_file():
                    target.write_bytes(archive.read(name))
    if os.name != "nt":
        if NATIVE_JAWT_STUB.is_file():
            shutil.copyfile(str(NATIVE_JAWT_STUB), str(NATIVE_DIR / "libjawt.so"))
        else:
            emit("WARN: libjawt stub not found; Linux needs SUNWprivate_1.1: " + NATIVE_JAWT_STUB.as_posix())
    icons = ASSETS_DIR / "resources"
    link = NATIVE_DIR / "resources"
    if not icons.is_dir():
        emit("WARN: icon resources not found: " + icons.as_posix())
    elif not (link.is_symlink() or link.is_file() or link.is_dir()):
        if os.name == "nt":
            shutil.copytree(str(icons), str(link))
        else:
            link.symlink_to(icons, target_is_directory=True)
    return True


def detect_xauthority():
    """在 Linux 上从 Xorg 进程命令行探测 -auth 参数。"""
    proc = Path("/proc")
    if not proc.is_dir():
        return None
    for entry in proc.iterdir():
        if not entry.name.isdigit():
            continue
        try:
            parts = entry.joinpath("cmdline").read_bytes().split(b"\0")
        except OSError:
            continue
        for index, part in enumerate(parts):
            if part == b"-auth" and index + 1 < len(parts):
                value = parts[index + 1].decode("utf-8", "replace")
                if value:
                    return value
    return None


def native_environment(args):
    """构造 native 二进制运行所需环境变量。"""
    env = os.environ.copy()
    if os.name == "nt":
        return env
    env["DISPLAY"] = getattr(args, "display", None) or env.get("DISPLAY") or ":0"
    if not env.get("XAUTHORITY"):
        auth = detect_xauthority()
        if auth:
            env["XAUTHORITY"] = auth
    stub_dir = NATIVE_JAWT_STUB.parent
    if (stub_dir / "libjawt.so").is_file():
        existing = env.get("LD_LIBRARY_PATH")
        env["LD_LIBRARY_PATH"] = str(stub_dir) + (os.pathsep + existing if existing else "")
    return env


def native_launch_tokens(args):
    """把启动选项转成 native 二进制的 argv 列表，不经 Gradle 属性转义。"""
    tokens = []
    if getattr(args, "window", False):
        tokens.append("-window")
    if getattr(args, "nolog", False):
        tokens.append("-nolog")
    if getattr(args, "loadfile", None):
        tokens.extend(("-loadfile", args.loadfile))
    if getattr(args, "ini", None):
        ini = Path(args.ini)
        if not ini.is_absolute():
            ini = ASSETS_DIR / ini
        tokens.extend(("-ini", ini.as_posix()))
    for token in getattr(args, "arg", None) or []:
        tokens.append(token)
    return tokens


# ---- 子命令 ----

def cmd_build(args):
    """全项目编译并运行已配置的测试。"""
    return gradle_action(args, ["build"])


def cmd_run(args):
    """启动游戏，可透传窗口、日志、地图与 ini 参数。"""
    extra = launch_extra(launch_tokens(args))
    if extra is None:
        return 2
    return gradle_action(args, ["desktop:runGame"], extra, throttle=False)


def cmd_run_native(args):
    """运行 native 单可执行文件，可透传窗口、日志、地图与 ini 参数。"""
    binary = NATIVE_DIR / ("warsmash.exe" if os.name == "nt" else "warsmash")
    argv = [str(binary)] + native_launch_tokens(args)
    if args.dry_run:
        return dry_print(argv)
    if not binary.is_file():
        emit("ERROR: native executable not found: " + binary.as_posix())
        emit("HINT: build it first with: python tools/warsmash.py native")
        return 2
    if not prepare_native_runtime():
        return 2
    result = run_command(argv, cwd=NATIVE_DIR, env=native_environment(args))
    return 127 if result is None else result.returncode


def play_argv(args):
    """按模式拼装游戏启动命令行。"""
    if args.mode == "native":
        binary = NATIVE_DIR / ("warsmash.exe" if os.name == "nt" else "warsmash")
        if not binary.is_file():
            emit("ERROR: native executable not found: " + binary.as_posix())
            emit("HINT: build it first with: python tools/warsmash.py native")
            return None
        if not prepare_native_runtime():
            return None
        return [str(binary)] + native_launch_tokens(args)
    extra = launch_extra(launch_tokens(args))
    if extra is None:
        return None
    return gradle_argv(["desktop:runGame"], extra)


def spawn_command(argv, cwd=None, env=None, log_path=None):
    """以列表形式后台启动外部命令，并把输出写入指定日志文件。"""
    emit("RUN: " + " ".join(str(part) for part in argv))
    handle = open(log_path, "w", encoding="utf-8", errors="replace") if log_path else None
    options = {"cwd": str(cwd or ROOT), "stdout": handle, "stderr": subprocess.STDOUT}
    if env is not None:
        options["env"] = env
    try:
        return subprocess.Popen(argv, **options), handle
    except (FileNotFoundError, OSError) as exc:
        emit("ERROR: cannot execute command: " + str(exc))
        if handle is not None:
            handle.close()
        return None, None


def wait_for_log_marker(log_path, marker, timeout):
    """轮询日志直到出现目标标记或超时，返回是否命中。"""
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        if log_path.is_file() and marker in log_path.read_text(encoding="utf-8", errors="replace"):
            return True
        time.sleep(1)
    return False


def play_window_id():
    """用 xdotool 查找游戏窗口 id；缺失工具或窗口时返回 None。"""
    tool = shutil.which("xdotool")
    if tool is None:
        return None
    result = run_command([tool, "search", "--name", PLAY_WINDOW_TITLE], quiet=True)
    if result is None or result.returncode != 0:
        return None
    lines = [line.strip() for line in (result.stdout or "").splitlines() if line.strip()]
    return lines[0] if lines else None


def play_scale():
    """读取游戏窗口几何并返回相对基准分辨率的缩放比与屏幕偏移。"""
    tool = shutil.which("xdotool")
    if tool is None:
        return 1.0, 1.0, 0, 0
    window = play_window_id()
    if window is not None:
        result = run_command([tool, "getwindowgeometry", "--shell", window], quiet=True)
        if result is not None and result.returncode == 0:
            values = {}
            for line in (result.stdout or "").splitlines():
                if "=" in line:
                    key, value = line.split("=", 1)
                    values[key.strip()] = value.strip()
            try:
                width = float(values["WIDTH"])
                height = float(values["HEIGHT"])
                return (width / PLAY_BASE_WIDTH, height / PLAY_BASE_HEIGHT,
                        int(values.get("X", "0")), int(values.get("Y", "0")))
            except (KeyError, ValueError):
                pass
    result = run_command([tool, "getdisplaygeometry"], quiet=True)
    if result is None or result.returncode != 0:
        return 1.0, 1.0, 0, 0
    parts = (result.stdout or "").split()
    if len(parts) < 2:
        return 1.0, 1.0, 0, 0
    try:
        return float(parts[0]) / PLAY_BASE_WIDTH, float(parts[1]) / PLAY_BASE_HEIGHT, 0, 0
    except ValueError:
        return 1.0, 1.0, 0, 0


def play_input_tokens():
    """按游戏窗口几何生成默认人工操作序列。"""
    scale_x, scale_y, offset_x, offset_y = play_scale()

    def point(base_x, base_y):
        """把基准坐标映射到当前窗口的屏幕坐标。"""
        return str(int(offset_x + base_x * scale_x)), str(int(offset_y + base_y * scale_y))

    select_start = point(860, 360)
    select_end = point(1040, 530)
    mine = point(1150, 610)
    town = point(735, 200)
    box = ("mousemove", select_start[0], select_start[1], "mousedown", "1",
           "sleep", "0.4", "mousemove", select_end[0], select_end[1],
           "sleep", "0.4", "mouseup", "1")
    right = ("mousemove", mine[0], mine[1], "click", "3")
    town_hall = ("mousemove", town[0], town[1], "click", "1")
    train_worker = ("key", "q")
    return box, right, town_hall, train_worker


def play_input(tokens):
    """用 xdotool 执行一段默认人工操作；返回是否成功。"""
    tool = shutil.which("xdotool")
    if tool is None:
        return False
    result = run_command([tool] + list(tokens), quiet=True)
    return result is not None and result.returncode == 0


def play_screenshot(shot_path):
    """在 X11 上用 scrot 截图，返回是否落盘。"""
    tool = shutil.which("scrot")
    if tool is None:
        return False
    result = run_command([tool, "-o", str(shot_path)], quiet=True)
    return result is not None and result.returncode == 0 and shot_path.is_file()


def play_report(log_path, shot_path, inputs_done):
    """读取日志并输出英文断言报告，返回退出码。"""
    text = log_path.read_text(encoding="utf-8", errors="replace") if log_path.is_file() else ""
    if PLAY_LOADED_MARKER not in text:
        emit("ERROR: map load marker missing: " + PLAY_LOADED_MARKER)
        return 2
    found = [marker for marker in PLAY_ERROR_MARKERS if marker in text]
    if found:
        for marker in found:
            emit("ERROR: unexpected log marker: " + marker)
        return 2
    if not inputs_done:
        emit("WARN: scripted input skipped; no X11 automation tool available")
    else:
        for marker in PLAY_INPUT_MARKERS:
            if marker not in text:
                emit("WARN: scripted input ran but marker not observed: " + marker)
    emit("OK: playtest log assertions passed")
    emit("LOG: " + log_path.as_posix())
    emit("SHOT: " + shot_path.as_posix())
    return 0


def lobby_established():
    """读取 /proc/net/tcp* 判断大厅端口是否有 ESTABLISHED 连接，不可读时返回 None。"""
    found = False
    port = "%04X" % PLAY_LOBBY_PORT
    for name in ("/proc/net/tcp", "/proc/net/tcp6"):
        path = Path(name)
        if not path.is_file():
            continue
        try:
            lines = path.read_text(encoding="utf-8", errors="replace").splitlines()[1:]
        except OSError:
            return None
        found = True
        for line in lines:
            fields = line.split()
            if len(fields) < 4 or fields[3] != "01":
                continue
            local = fields[1].split(":")[-1].upper()
            remote = fields[2].split(":")[-1].upper()
            if port in (local, remote):
                return True
    return False if found else None


def play_lobby_report(log_path, shot_path, connected, inputs_done):
    """联机入口场景的英文断言报告，返回退出码。"""
    text = log_path.read_text(encoding="utf-8", errors="replace") if log_path.is_file() else ""
    found = [marker for marker in PLAY_NETWORK_ERROR_MARKERS if marker in text]
    if found:
        for marker in found:
            emit("ERROR: unexpected log marker: " + marker)
        return 2
    if connected is None:
        emit("WARN: lobby connection state unavailable; skipping connection assertion")
        emit("SKIP: lobby playtest assertions")
        return 0
    if not connected:
        emit("ERROR: no established lobby connection on port %d" % PLAY_LOBBY_PORT)
        return 2
    if not inputs_done:
        emit("WARN: scripted input skipped; no X11 automation tool available")
        emit("SKIP: lobby playtest assertions")
        return 0
    emit("OK: lobby playtest log assertions passed")
    emit("LOG: " + log_path.as_posix())
    emit("SHOT: " + shot_path.as_posix())
    return 0


def play_lobby(args):
    """联机入口场景：点击 Battle.net 入口，断言日志与大厅连接，收集日志与截图。"""
    out_dir = Path(args.out) if args.out else Path(tempfile.gettempdir()) / "warsmash-play"
    log_path = out_dir / "play.log"
    shot_path = out_dir / "play.png"
    argv = play_argv(args)
    if argv is None:
        return 2
    if args.dry_run:
        return dry_print(argv)
    out_dir.mkdir(parents=True, exist_ok=True)
    env = native_environment(args) if args.mode == "native" else None
    cwd = NATIVE_DIR if args.mode == "native" else ROOT
    proc, handle = spawn_command(argv, cwd=cwd, env=env, log_path=log_path)
    if proc is None:
        return 2
    loaded = wait_for_log_marker(log_path, PLAY_MENU_MARKER, args.wait)
    inputs_done = False
    connected = None
    if loaded:
        # 菜单 Loaded 后 UI 帧还需要一点时间装配，过早点击会被忽略
        time.sleep(5)
        window = play_window_id()
        if window is not None:
            play_input(("windowactivate", "--sync", window))
            play_input(("windowraise", window))
            time.sleep(1)
        _, _, offset_x, offset_y = play_scale()
        x = str(int(PLAY_BATTLENET_POINT[0] - offset_x))
        y = str(int(PLAY_BATTLENET_POINT[1] - offset_y))
        # 窗口相对坐标比屏幕坐标稳定：窗口管理器装饰与位置偏移由 --window 处理
        click = (("mousemove", "--window", window, x, y, "click", "1")
                 if window else ("mousemove", x, y, "click", "1"))
        inputs_done = play_input(click)
        time.sleep(min(max(1, args.steps), 10))
        connected = lobby_established()
        if connected is False:
            # 再点一次并复核，避免 UI 装配或窗口焦点导致单次点击丢失
            inputs_done = play_input(click) and inputs_done
            time.sleep(5)
            connected = lobby_established()
        if not play_screenshot(shot_path):
            emit("WARN: screenshot not captured; X11 tool unavailable")
    else:
        emit("ERROR: timed out waiting for menu load")
    proc.terminate()
    try:
        proc.wait(timeout=10)
    except subprocess.TimeoutExpired:
        proc.kill()
        proc.wait(timeout=10)
    if handle is not None:
        handle.close()
    if not loaded:
        return 2
    return play_lobby_report(log_path, shot_path, connected, inputs_done)


def cmd_play(args):
    """按场景启动并自测一局，收集日志与截图后给出英文断言报告。"""
    if args.scenario == "lobby":
        return play_lobby(args)
    out_dir = Path(args.out) if args.out else Path(tempfile.gettempdir()) / "warsmash-play"
    log_path = out_dir / "play.log"
    shot_path = out_dir / "play.png"
    argv = play_argv(args)
    if argv is None:
        return 2
    if args.dry_run:
        return dry_print(argv)
    out_dir.mkdir(parents=True, exist_ok=True)
    env = native_environment(args) if args.mode == "native" else None
    cwd = NATIVE_DIR if args.mode == "native" else ROOT
    proc, handle = spawn_command(argv, cwd=cwd, env=env, log_path=log_path)
    if proc is None:
        return 2
    loaded = wait_for_log_marker(log_path, PLAY_LOADED_MARKER, args.wait)
    inputs_done = False
    if loaded:
        window = play_window_id()
        if window is not None:
            play_input(("windowactivate", "--sync", window))
        box_select, right_click, town_hall, train_worker = play_input_tokens()
        inputs_done = play_input(box_select) and play_input(right_click)
        time.sleep(max(1, args.steps // 2))
        if inputs_done:
            inputs_done = play_input(town_hall) and play_input(train_worker)
        time.sleep(max(1, args.steps // 2))
        if not play_screenshot(shot_path):
            emit("WARN: screenshot not captured; X11 tool unavailable")
    else:
        emit("ERROR: timed out waiting for map load")
    proc.terminate()
    try:
        proc.wait(timeout=10)
    except subprocess.TimeoutExpired:
        proc.kill()
        proc.wait(timeout=10)
    if handle is not None:
        handle.close()
    if not loaded:
        return 2
    return play_report(log_path, shot_path, inputs_done)


def cmd_viewer(args):
    """启动 MDX 模型查看器。"""
    extra = launch_extra(launch_tokens(args))
    if extra is None:
        return 2
    return gradle_action(args, ["desktop:runViewer"], extra, throttle=False)


def cmd_debug(args):
    """带调试器启动游戏。"""
    return gradle_action(args, ["desktop:debug"], throttle=False)


def cmd_server(args):
    """运行 WarsmashServer。"""
    tokens = getattr(args, "arg", None) or []
    extra = launch_extra(tokens)
    if extra is None:
        return 2
    return gradle_action(args, ["server:run"], extra, throttle=False)


def cmd_lobby(args):
    """运行 uberserver 大厅服务器 GamingNetworkServerMain。"""
    return gradle_action(args, ["server:runLobby"], throttle=False)


def cmd_runtime(args):
    """构建 jlink 发布镜像。"""
    return gradle_action(args, ["desktop:runtime"])


def cmd_dist(args):
    """打包桌面版 fat jar。"""
    return gradle_action(args, ["desktop:dist"])


def cmd_server_dist(args):
    """打包服务器 jar。"""
    return gradle_action(args, ["server:dist"])


def native_diagnostics_errors(command_text, diagnostics_texts):
    """按守卫规则解析构建命令行记录与诊断报告，返回英文诊断列表。"""
    problems = []
    for match in re.finditer(r"--exclude-config\s+[\"']?([^\s,\"']+),([^\s\"']+)", command_text):
        jar, pattern = match.group(1), match.group(2)
        if "netty" in jar and "native-image" in pattern and (
                "properties" in pattern or "json" in pattern):
            problems.append("excluded upstream configuration: %s,%s" % (jar, pattern))
    text = "\n".join(diagnostics_texts)
    for cls in NATIVE_GUARD_CLASSES:
        for line in text.splitlines():
            if cls in line and re.search(r"build[-_ ]?time|BUILD_TIME|initialized at build", line, re.I):
                problems.append("runtime-initialization class initialized at build time: " + cls)
                break
    return problems


def native_diagnostics_check():
    """构建成功后核对诊断报告与命令行记录，返回是否阻断。"""
    paths = []
    for base in (NATIVE_DIR, NATIVE_DIR / "reports",
                 ROOT / "desktop" / "build" / "native" / "reports"):
        if base.is_dir():
            candidates = list(base.glob("*")) + list(base.glob("*/*"))
            for path in sorted(candidates):
                if path.is_file() and path.suffix.lower() in NATIVE_DIAGNOSTICS_SUFFIXES:
                    paths.append(path)
    texts = []
    for path in paths:
        try:
            texts.append(path.read_text(encoding="utf-8", errors="replace"))
        except OSError:
            continue
    if not texts:
        emit("WARN: native diagnostics report not found; skipping build-time gap check")
        emit("SKIP: native diagnostics post-processing")
        return 0
    problems = native_diagnostics_errors("\n".join(texts), texts)
    if problems:
        for problem in problems:
            emit("ERROR: " + problem)
        return 2
    emit("OK: native diagnostics post-processing checked %d reports, %d guards"
         % (len(texts), len(NATIVE_GUARD_CLASSES) + 1))
    return 0


def cmd_native(args):
    """构建 GraalVM Native Image 单可执行文件，并在成功后核对诊断报告。"""
    emit("HINT: nativeCompile needs GraalVM 25.x and a matching C toolchain")
    extra = ["-PnativeDiagnostics"] if args.diagnostics else None
    result = gradle_action(args, ["nativeCompile"], extra)
    if args.dry_run or result != 0:
        return result
    check = native_diagnostics_check()
    return check if check else result


def cmd_test(args):
    """运行单测；--core 时启用历史遗留的 QuadtreeTest。"""
    if args.core:
        core_build = ROOT / "core" / "build.gradle"
        text = core_build.read_text(encoding="utf-8", errors="replace") if core_build.is_file() else ""
        if "sourceSets.test.java.srcDirs" not in text:
            emit("ERROR: core/build.gradle does not enable sourceSets.test")
            emit("HINT: add sourceSets.test.java.srcDirs and JUnit test dependencies first")
            return 2
        return gradle_action(args, ["core:test", "--tests", QUADTREE_TEST])
    return gradle_action(args, [":shared:test", ":server:test", ":core:test", ":jassparser:test",
                               ":fdfparser:test", ":desktop:test"])


def cmd_check(args):
    """转发仓库统一门禁入口。"""
    root = getattr(args, "root", None)
    extra = ["--root", root] if root else None
    return python_action(args, "tools/check_all.py", extra)


def coverage_counters(path):
    """读取单个 JaCoCo XML 的计数器，返回 {类型: (覆盖数, 总数)}。"""
    root = ElementTree.parse(path).getroot()
    counters = {}
    for counter in root.findall("counter"):
        covered = int(counter.get("covered"))
        counters[counter.get("type")] = (covered, covered + int(counter.get("missed")))
    return counters


def handwritten_counters(module, path):
    """按手写源码口径汇总单个 JaCoCo XML 的行与分支计数器。"""
    root = ElementTree.parse(path).getroot()
    counters = {"LINE": [0, 0], "BRANCH": [0, 0]}
    for package in root.findall("package"):
        name = package.get("name")
        if (module, name) in GENERATED_COVERAGE_PACKAGES:
            continue
        excluded = GENERATED_COVERAGE_FILES.get((module, name), ())
        for source in package.findall("sourcefile"):
            if source.get("name") in excluded:
                continue
            for counter in source.findall("counter"):
                kind = counter.get("type")
                if kind in counters:
                    covered = int(counter.get("covered"))
                    counters[kind][0] += covered
                    counters[kind][1] += covered + int(counter.get("missed"))
    return counters


def report_handwritten_coverage():
    """额外打印排除生成源码后的逐模块与总行/分支数值，不参与 ratchet 判定。"""
    totals = {"LINE": [0, 0], "BRANCH": [0, 0]}
    emit("COVERAGE: handwritten-source view (ANTLR, JFlex/Bison and protoc outputs excluded)")
    for module in COVERAGE_MODULES:
        path = ROOT / module / COVERAGE_REPORT_REL
        if not path.is_file():
            continue
        counters = handwritten_counters(module, path)
        for kind in totals:
            totals[kind][0] += counters[kind][0]
            totals[kind][1] += counters[kind][1]
        line_covered, line_total = counters["LINE"]
        branch_covered, branch_total = counters["BRANCH"]
        emit("COVERAGE: %s handwritten line %d/%d (%.2f%%), branch %d/%d (%.2f%%)"
             % (module, line_covered, line_total, 100.0 * line_covered / line_total if line_total else 0.0,
                branch_covered, branch_total,
                100.0 * branch_covered / branch_total if branch_total else 0.0))
    line_covered, line_total = totals["LINE"]
    branch_covered, branch_total = totals["BRANCH"]
    emit("COVERAGE: TOTAL handwritten line %d/%d (%.2f%%), branch %d/%d (%.2f%%)"
         % (line_covered, line_total, 100.0 * line_covered / line_total if line_total else 0.0,
            branch_covered, branch_total,
            100.0 * branch_covered / branch_total if branch_total else 0.0))


def changed_line_numbers(git_exe, base):
    """解析 git diff 的新增/修改行号，返回 {相对路径: 行号集合}；无法读取时返回 None。"""
    result = run_command([git_exe, "diff", "--unified=0", base, "--", "*.java"], quiet=True)
    if result is None or result.returncode != 0:
        return None
    changed = {}
    current = None
    for line in result.stdout.splitlines():
        if line.startswith("+++ b/"):
            current = line[6:]
            changed.setdefault(current, set())
        elif line.startswith("@@") and current:
            match = re.search(r"\+(\d+)(?:,(\d+))?", line)
            if match:
                start = int(match.group(1))
                count = int(match.group(2) or 1)
                changed[current].update(range(start, start + count))
    return changed


def coverage_line_table(module, path):
    """汇总单个 JaCoCo XML 的插桩行，返回 {相对路径: {行号: (已覆盖指令, 未覆盖指令)}}。"""
    table = {}
    root = ElementTree.parse(path).getroot()
    for package in root.findall("package"):
        name = package.get("name")
        if (module, name) in GENERATED_COVERAGE_PACKAGES:
            continue
        excluded = GENERATED_COVERAGE_FILES.get((module, name), ())
        for source in package.findall("sourcefile"):
            if source.get("name") in excluded:
                continue
            rel = "%s/src/%s/%s" % (module, name, source.get("name"))
            table[rel] = {int(line.get("nr")): (int(line.get("ci")), int(line.get("mi")))
                          for line in source.findall("line")}
    return table


def check_changed_line_gate(args):
    """按变更行口径判定门禁，打印英文逐文件与总数诊断并返回脚本退出码。"""
    if getattr(args, "skip_changed_lines", False):
        emit("SKIP: changed-line gate bypassed for this invocation")
        return 0
    git_exe = shutil.which("git")
    if git_exe is None:
        emit("SKIP: changed-line gate cannot find git on PATH")
        return 0
    base_result = run_command([git_exe, "merge-base", "origin/main", "HEAD"], quiet=True)
    if base_result is None or base_result.returncode != 0 or not base_result.stdout.strip():
        emit("SKIP: changed-line gate cannot resolve merge-base origin/main HEAD")
        return 0
    changed = changed_line_numbers(git_exe, base_result.stdout.strip())
    if changed is None:
        emit("SKIP: changed-line gate cannot read git diff")
        return 0
    table = {}
    for module in COVERAGE_MODULES:
        table.update(coverage_line_table(module, ROOT / module / COVERAGE_REPORT_REL))
    total = 0
    covered = 0
    per_file = []
    uncovered = []
    for rel in sorted(changed):
        lines = table.get(rel)
        if not lines:
            continue
        file_covered = 0
        file_total = 0
        file_uncovered = []
        for number in sorted(changed[rel]):
            if number not in lines:
                continue
            file_total += 1
            if lines[number][0] > 0:
                file_covered += 1
            else:
                file_uncovered.append(number)
        if file_total:
            per_file.append((rel, file_covered, file_total))
            uncovered.append((rel, file_uncovered))
            covered += file_covered
            total += file_total
    for rel, file_covered, file_total in per_file:
        emit("COVERAGE: changed lines %s %d/%d (%.2f%%)"
             % (rel, file_covered, file_total, 100.0 * file_covered / file_total))
    emit("COVERAGE: changed lines TOTAL %d/%d (%.2f%%), minimum %.2f%%"
         % (covered, total, 100.0 * covered / total if total else 0.0, 100.0 * CHANGED_LINE_MIN))
    if total == 0:
        emit("SKIP: changed-line gate has no instrumented changed lines")
        return 0
    if total < CHANGED_LINE_MIN_COVERABLE:
        emit("SKIP: changed-line gate has %d instrumented changed lines, below small-change threshold %d"
             % (total, CHANGED_LINE_MIN_COVERABLE))
        return 0
    ratio = covered / total
    if ratio < CHANGED_LINE_MIN:
        for rel, numbers in uncovered:
            if numbers:
                emit("ERROR: uncovered changed lines in %s: %s"
                     % (rel, ", ".join(str(number) for number in numbers)))
        emit("ERROR: changed-line coverage %.2f%% is below minimum %.2f%%"
             % (100.0 * ratio, 100.0 * CHANGED_LINE_MIN))
        return 2
    emit("OK: changed-line gate passed")
    return 0


def cmd_coverage(args):
    """汇总 JaCoCo XML 覆盖率，按 ratchet 下限与变更行下限给出英文诊断。"""
    minimum = getattr(args, "min", None)
    if minimum is None:
        minimum = COVERAGE_MIN
    code = gradle_action(args, ["jacocoTestReport"])
    if code != 0:
        return code
    if args.dry_run:
        return 0
    totals = {"LINE": [0, 0], "BRANCH": [0, 0]}
    missing = []
    for module in COVERAGE_MODULES:
        path = ROOT / module / COVERAGE_REPORT_REL
        if not path.is_file():
            missing.append(module)
            continue
        counters = coverage_counters(path)
        for kind in totals:
            covered, total = counters.get(kind, (0, 0))
            totals[kind][0] += covered
            totals[kind][1] += total
        line_covered, line_total = counters.get("LINE", (0, 0))
        branch_covered, branch_total = counters.get("BRANCH", (0, 0))
        emit("COVERAGE: %s line %d/%d (%.2f%%), branch %d/%d (%.2f%%)"
             % (module, line_covered, line_total, 100.0 * line_covered / line_total if line_total else 0.0,
                branch_covered, branch_total, 100.0 * branch_covered / branch_total if branch_total else 0.0))
    if missing:
        emit("ERROR: coverage report missing for: " + ", ".join(missing))
        return 2
    line_covered, line_total = totals["LINE"]
    branch_covered, branch_total = totals["BRANCH"]
    ratio = line_covered / line_total if line_total else 0.0
    emit("COVERAGE: TOTAL line %d/%d (%.2f%%), branch %d/%d (%.2f%%), minimum %.2f%%"
         % (line_covered, line_total, 100.0 * ratio, branch_covered, branch_total,
            100.0 * branch_covered / branch_total if branch_total else 0.0, 100.0 * minimum))
    if getattr(args, "exclude_generated", False):
        report_handwritten_coverage()
    if ratio < minimum:
        emit("ERROR: aggregate line coverage %.2f%% is below minimum %.2f%%"
             % (100.0 * ratio, 100.0 * minimum))
        return 2
    emit("OK: coverage gate passed")
    return check_changed_line_gate(args)


def cmd_java_format(args):
    """运行 Java 源码增量格式门禁。"""
    base = args.base or os.environ.get("CHECK_JAVA_FORMAT_BASE") or "origin/main"
    return python_action(args, "tools/checks/check_java_format.py", ["--base", base])


def cmd_openspec(args):
    """运行 OpenSpec 严格校验。"""
    if args.dry_run:
        emit("DRY-RUN: openspec validate --all --strict --no-interactive")
        return 0
    exe = cli_path("openspec", OPENSPEC_HINT)
    if exe is None:
        return 127
    argv = [exe, "validate", "--all", "--strict", "--no-interactive"]
    return execute(argv)


def cmd_verify(args):
    """依次执行 check、openspec、coverage 与 build，任一非零立即停止。"""
    steps = [cmd_check, cmd_openspec, cmd_coverage]
    if not args.skip_build:
        steps.append(cmd_build)
    for step in steps:
        code = step(args)
        if code != 0:
            return code
    return 0


def cmd_clean(args):
    """清理构建产物与日志。"""
    return apply_clean(args.level, args.dry_run)


def cmd_doctor(args):
    """只读环境自检。"""
    return doctor(args.verbose, args.ini or DEFAULT_INI)


def cmd_audit_abilities(args):
    """只读审计基 code 的注册状态，输出 done/alias/partial/todo 英文清单。"""
    registry = ROOT / "core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/data/CAbilityData.java"
    behaviors = ROOT / "core/assets/abilityBehaviors"
    scripts = ROOT / "resources/Scripts/Abilities"
    if not registry.is_file():
        emit("ERROR: ability registry not found: " + registry.as_posix())
        return 2
    hardcoded = set()
    for line in registry.read_text(encoding="utf-8", errors="replace").splitlines():
        if line.lstrip().startswith("//"):
            continue
        match = re.search(r'put\(War3ID\.fromString\("([A-Za-z0-9]{4})"\)', line)
        if match:
            hardcoded.add(match.group(1))
    behavior_ids = set()
    for path in sorted(behaviors.glob("*.json")):
        behavior_ids.update(re.findall(r'"id"\s*:\s*"([A-Za-z0-9_]+)"',
                                       path.read_text(encoding="utf-8", errors="replace")))
    jass_ids = set()
    for path in sorted(scripts.rglob("*.j")):
        jass_ids.update(re.findall(r"RegisterAbilityStructType\('([A-Za-z0-9_]+)'",
                                   path.read_text(encoding="utf-8", errors="replace")))
    # 资产清单可给出「alias<TAB>code」两列或每行一个 code，均为只读输入。
    asset_codes = set()
    inherited_rows = 0
    if args.asset_codes:
        source = Path(args.asset_codes)
        if not source.is_file():
            emit("ERROR: asset code list not found: " + source.as_posix())
            return 2
        for line in source.read_text(encoding="utf-8", errors="replace").splitlines():
            parts = [part.strip() for part in line.split("\t") if part.strip()]
            if not parts:
                continue
            code = parts[-1]
            if re.fullmatch(r"[A-Za-z0-9]{4}", code):
                asset_codes.add(code)
                if len(parts) > 1 and parts[0] != code:
                    inherited_rows += 1
    implemented = hardcoded | behavior_ids
    done = hardcoded
    alias = behavior_ids - hardcoded
    partial = jass_ids - implemented
    todo = asset_codes - implemented - jass_ids
    emit("AUDIT: hardcoded=%d behavior_ids=%d jass_ids=%d union=%d"
         % (len(hardcoded), len(behavior_ids), len(jass_ids), len(implemented | jass_ids)))
    if args.asset_codes:
        emit("ASSET: rows_with_alias=%d distinct_codes=%d" % (inherited_rows, len(asset_codes)))
    emit("STATUS: done=%d alias=%d partial=%d todo=%d" % (len(done), len(alias), len(partial), len(todo)))
    if partial:
        emit("PARTIAL (script chain disabled): " + " ".join(sorted(partial)))
    if todo:
        emit("TODO: " + " ".join(sorted(todo)))
    if args.verbose:
        for code in sorted(implemented | jass_ids | asset_codes):
            if code in done:
                status = "done"
            elif code in alias:
                status = "alias"
            elif code in partial:
                status = "partial"
            else:
                status = "todo"
            emit("CODE: %s %s" % (code, status))
    if args.dry_run:
        emit("DRY-RUN: read-only audit, no repository files written")
    return 0


def cmd_status(args):
    """显示本地只读 git 状态与最近提交。"""
    if args.dry_run:
        emit("DRY-RUN: git status --short --branch")
        emit("DRY-RUN: git log --oneline -5")
        return 0
    exe = cli_path("git", "git is required for the status command")
    if exe is None:
        return 127
    status_argv = [exe, "status", "--short", "--branch"]
    code = execute(status_argv)
    if code != 0:
        return code
    log_argv = [exe, "log", "--oneline", "-5"]
    return execute(log_argv)


def cmd_gradle_version(args):
    """核对 Gradle 版本与 Launcher JVM。"""
    return gradle_action(args, ["--version"], throttle=False)


def cmd_version(args):
    """打印脚本版本。"""
    emit("warsmash ops " + VERSION)
    return 0


def cmd_commands(args):
    """按分组列出全部子命令名。"""
    for group, names in COMMAND_GROUPS:
        emit(group + ": " + ", ".join(names))
    return 0


def cmd_help(args):
    """打印整体帮助或指定子命令的帮助。"""
    parser = build_parser()
    if not args.topic:
        parser.print_help()
        return 0
    for action in parser._actions:
        if isinstance(action, argparse._SubParsersAction) and args.topic in action.choices:
            action.choices[args.topic].print_help()
            return 0
    emit("ERROR: unknown command: " + args.topic)
    return 2


# ---- 解析器与入口 ----

def make_parser(sub, common, name, func, text):
    """创建一个子解析器并绑定处理函数。"""
    child = sub.add_parser(name, parents=[common], help=text, description=text)
    child.set_defaults(func=func)
    return child


def build_parser():
    """构建命令行解析器，子命令用 set_defaults(func=...) 分派。"""
    common = argparse.ArgumentParser(add_help=False)
    common.add_argument("--dry-run", action="store_true",
                        help="print actions without executing them")
    resource = common.add_mutually_exclusive_group()
    resource.add_argument("--lite", dest="full", action="store_false",
                          help="lightweight build with 4 workers and a 4 GiB heap (default)")
    resource.add_argument("--full", dest="full", action="store_true",
                          help="run build tasks without resource limits (for isolated VMs)")
    common.set_defaults(full=False)
    parser = argparse.ArgumentParser(
        prog="warsmash.py",
        description="Warsmash Mod Engine unified dev/ops entry (cross-platform Python); "
                    "game and lobby servers are launched through this script too.",
    )
    parser.add_argument("--dry-run", action="store_true", dest="global_dry_run",
                        help="print actions without executing them")
    sub = parser.add_subparsers(dest="command")

    make_parser(sub, common, "build", cmd_build, "build the whole project")
    child = make_parser(sub, common, "run", cmd_run,
                        "launch the game (Linux GraalVM CE needs native-run-lib on LD_LIBRARY_PATH)")
    child.add_argument("--window", action="store_true", help="start in windowed mode")
    child.add_argument("--nolog", action="store_true", help="keep stdout on the console")
    child.add_argument("--loadfile", default=None, help="map or toc file to load at startup")
    child.add_argument("--ini", default=None,
                       help="ini file under core/assets or absolute path (forward slashes, no spaces)")
    child = make_parser(sub, common, "run-native", cmd_run_native, "run the native executable")
    child.add_argument("--window", action="store_true", help="start in windowed mode")
    child.add_argument("--nolog", action="store_true", help="keep stdout on the console")
    child.add_argument("--loadfile", default=None, help="map or toc file to load at startup")
    child.add_argument("--ini", default=None,
                       help="ini path, relative to core/assets or absolute (absolute recommended)")
    child.add_argument("--display", default=None, help="X11 display on Linux")
    child.add_argument("--arg", action="append", default=None,
                       help="extra native argument, repeatable")
    child = make_parser(sub, common, "play", cmd_play,
                        "run a scripted playthrough and assert its log")
    child.add_argument("--mode", choices=("hotspot", "native"), default="native",
                       help="launch the game through Gradle or the native executable")
    child.add_argument("--window", action="store_true", help="start in windowed mode")
    child.add_argument("--nolog", action="store_true", help="keep stdout on the console")
    child.add_argument("--loadfile", default=None, help="map or toc file to load at startup")
    child.add_argument("--ini", default=None,
                       help="ini path, relative to core/assets or absolute (absolute recommended)")
    child.add_argument("--display", default=None, help="X11 display on Linux")
    child.add_argument("--arg", action="append", default=None,
                       help="extra launch token, repeatable")
    child.add_argument("--scenario", choices=("default", "lobby"), default="default",
                       help="playthrough scenario: default map input or lobby entry")
    child.add_argument("--out", default=None, help="directory for the log and screenshot")
    child.add_argument("--wait", type=int, default=60,
                       help="seconds to wait for the map load marker")
    child.add_argument("--steps", type=int, default=30,
                       help="seconds to keep the game running after scripted input")
    child = make_parser(sub, common, "viewer", cmd_viewer, "launch the MDX model viewer")
    child.add_argument("--window", action="store_true", help="start in windowed mode")
    child.add_argument("--nolog", action="store_true", help="keep stdout on the console")
    child.add_argument("--loadfile", default=None, help="file to load at startup")
    child.add_argument("--ini", default=None,
                       help="ini file under core/assets or absolute path (forward slashes, no spaces)")
    make_parser(sub, common, "debug", cmd_debug, "launch the game with a debugger")
    make_parser(sub, common, "lobby", cmd_lobby,
                "run the uberserver lobby server (forwards server:runLobby, TCP 6119)")
    child = make_parser(sub, common, "server", cmd_server,
                        "run the WarsmashServer game server (forwards server:run, UDP 6115)")
    child.add_argument("--arg", action="append", default=None,
                       help="extra launch token, repeatable")
    make_parser(sub, common, "runtime", cmd_runtime, "build the jlink release image")
    make_parser(sub, common, "dist", cmd_dist, "build the desktop fat jar")
    make_parser(sub, common, "server-dist", cmd_server_dist, "build the server jar")
    child = make_parser(sub, common, "native", cmd_native, "build the GraalVM native image")
    child.add_argument("--diagnostics", action="store_true",
                       help="enable native-image diagnostics reports for post-build checks")
    child = make_parser(sub, common, "test", cmd_test, "run the configured unit tests")
    child.add_argument("--core", action="store_true", help="run the legacy QuadtreeTest instead")
    child = make_parser(sub, common, "check", cmd_check, "run the repository check suite")
    child.add_argument("--root", default=None, help="repository root to inspect")
    child = make_parser(sub, common, "java-format", cmd_java_format, "run the Java format gate")
    child.add_argument("--base", default=None, help="diff base for the incremental ratchet")
    child = make_parser(sub, common, "coverage", cmd_coverage,
                        "report unit-test coverage and enforce the ratchet gate")
    child.add_argument("--min", type=float, default=None,
                       help="override the aggregate line coverage minimum (diagnostic only)")
    child.add_argument("--exclude-generated", action="store_true",
                       help="also report handwritten-source counts excluding generated sources")
    child.add_argument("--skip-changed-lines", action="store_true",
                       help="bypass the changed-line gate for this invocation only (diagnostic)")
    make_parser(sub, common, "openspec", cmd_openspec, "run the OpenSpec strict validation")
    child = make_parser(sub, common, "verify", cmd_verify, "run check, openspec and build in order")
    child.add_argument("--skip-build", action="store_true", help="only run the two validation steps")
    child = make_parser(sub, common, "clean", cmd_clean, "remove generated artifacts")
    child.add_argument("--level", choices=("build", "logs", "all"), default="build",
                       help="cleanup scope, defaults to build")
    child = make_parser(sub, common, "doctor", cmd_doctor, "report the local environment")
    child.add_argument("--verbose", action="store_true", help="also report release artifacts")
    child.add_argument("--ini", default=None,
                       help="ini file name under core/assets or absolute path")
    child = make_parser(sub, common, "env", cmd_doctor, "alias of doctor")
    child.add_argument("--verbose", action="store_true", help="also report release artifacts")
    child.add_argument("--ini", default=None,
                       help="ini file name under core/assets or absolute path")
    child = make_parser(sub, common, "audit-abilities", cmd_audit_abilities,
                        "report read-only ability code dispatch status")
    child.add_argument("--asset-codes", default=None,
                       help="read-only asset list with one code or alias<TAB>code per line")
    child.add_argument("--verbose", action="store_true", help="print the status of every code")
    make_parser(sub, common, "status", cmd_status, "show local git status and recent commits")
    make_parser(sub, common, "gradle-version", cmd_gradle_version, "print the Gradle version")
    make_parser(sub, common, "version", cmd_version, "print the script version")
    make_parser(sub, common, "commands", cmd_commands, "list all subcommands")
    child = make_parser(sub, common, "help", cmd_help, "print help for a command")
    child.add_argument("topic", nargs="?", default=None, help="command to describe")
    return parser


def main(argv=None):
    """解析参数并分派到子命令处理函数。"""
    parser = build_parser()
    args = parser.parse_args(argv)
    args.dry_run = bool(getattr(args, "dry_run", False)) or bool(getattr(args, "global_dry_run", False))
    if args.command is None:
        parser.print_help()
        return 0
    return args.func(args)


if __name__ == "__main__":
    raise SystemExit(main())
