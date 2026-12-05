#!/usr/bin/env python3
"""仓库静态校验统一入口。

自动发现同目录 checks/ 下的 check_*.py，逐个调用其 run(root)，
返回 (errors, notes) 两个列表；任一检查有错误即非零退出。
notes 中以 "SKIP:" 开头的条目表示该检查无适用输入，状态打印为 [SKIP]。
"""
import argparse
import importlib.util
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CHECKS_DIR = Path(__file__).resolve().parent / "checks"


def run_all(root=ROOT):
    results = []
    for path in sorted(CHECKS_DIR.glob("check_*.py")):
        spec = importlib.util.spec_from_file_location(path.stem, path)
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        errors, notes = module.run(root)
        results.append((path.stem, errors, notes))

    total = 0
    for name, errors, notes in results:
        skipped = not errors and any(note.startswith("SKIP:") for note in notes)
        status = "FAIL" if errors else ("SKIP" if skipped else "PASS")
        print("[%s] %s" % (status, name))
        for note in notes:
            print("  " + note)
        for error in errors:
            print("  ERROR: " + error)
        total += len(errors)

    print("")
    print("Summary: %d checks, %d issues" % (len(results), total))
    return total


def main(argv=None):
    parser = argparse.ArgumentParser(description="Run the repository check suite.")
    parser.add_argument("--root", default=str(ROOT), help="repository root to inspect")
    args = parser.parse_args(argv)
    return 1 if run_all(Path(args.root).resolve()) else 0


if __name__ == "__main__":
    sys.exit(main())
